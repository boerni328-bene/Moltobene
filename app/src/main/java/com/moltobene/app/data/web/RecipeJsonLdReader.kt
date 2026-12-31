package com.moltobene.app.data.web

import com.moltobene.app.data.RecipeYield
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.net.URL

/**
 * Liest ein Rezept im Standard schema.org/Recipe (JSON-LD) – so, wie Koch-Portale es unsichtbar in ihre Seiten
 * einbetten und wie Moltobene es beim Teilen als Rezeptdatei schreibt (#54, #55). Verträgt die üblichen
 * Spielarten: „@graph“, „@type“ als Liste, Zubereitung als Text, Liste, HowToStep oder HowToSection, Portionen
 * und Fotos in verschiedenen Formen, HTML und Sonderzeichen im Text. Fremde Inhalte gelten als unsicher:
 * Größe, Tiefe und Anzahl der Einträge sind begrenzt. Reines Kotlin, per Unit-Test prüfbar.
 */
object RecipeJsonLdReader {

    private val json = Json { isLenient = true }

    /** Das erste Rezept in [text]; null, wenn keins darin steht. [baseUrl] macht relative Links absolut. */
    fun read(text: String, baseUrl: String? = null): WebRecipe? {
        if (text.length > MAX_CHARS) return null
        val element = parse(text) ?: return null
        val recipe = findRecipe(element, 0) ?: return null
        val byId = mutableMapOf<String, JsonObject>()
        collectIds(element, 0, byId)
        return toRecipe(recipe, baseUrl, byId)
    }

    /**
     * Manche Seiten schreiben das Foto nur einmal in den „@graph“ und verweisen im Rezept darauf: {"@id": "…#foto"}.
     * Gesammelt werden alle Einträge mit Kennung, die mehr als nur der Verweis selbst sind.
     */
    private fun collectIds(element: JsonElement, depth: Int, into: MutableMap<String, JsonObject>) {
        if (depth > MAX_DEPTH || into.size >= MAX_IDS) return
        when (element) {
            is JsonObject -> {
                if (element.size > 1) (element["@id"] as? JsonPrimitive)?.content?.let { id -> if (id !in into) into[id] = element }
                element.values.forEach { collectIds(it, depth + 1, into) }
            }
            is JsonArray -> element.take(MAX_ITEMS).forEach { collectIds(it, depth + 1, into) }
            else -> Unit
        }
    }

    /** Auch nicht ganz korrektes JSON wird gelesen: mit HTML-Kommentaren, Zeilenumbrüchen in Texten oder Komma am Ende. */
    internal fun parse(text: String): JsonElement? {
        val cleaned = text.trim()
            .removePrefix(BYTE_ORDER_MARK)
            // Kommentare ohne Daten fallen ganz weg; um die Daten gelegte Kommentarzeichen nur die Zeichen selbst.
            .replace(TEXT_COMMENT, "")
            .replace("<!--", "").replace("-->", "")
            .replace("<![CDATA[", "").replace("]]>", "")
            .replace('\n', ' ').replace('\r', ' ').replace('\t', ' ')
            .trim()
            .trimEnd(';')
        return runCatching { json.parseToJsonElement(cleaned) }.getOrNull()
            ?: runCatching { json.parseToJsonElement(cleaned.replace(TRAILING_COMMA, "$1")) }.getOrNull()
    }

    /** Sucht das Rezept: direkt, in einer Liste, im „@graph“ oder als Hauptinhalt einer Seite. */
    private fun findRecipe(element: JsonElement, depth: Int): JsonObject? {
        if (depth > MAX_DEPTH) return null
        return when (element) {
            is JsonObject -> if (isRecipe(element)) element else element.values.firstNotNullOfOrNull { findRecipe(it, depth + 1) }
            is JsonArray -> element.take(MAX_ITEMS).firstNotNullOfOrNull { findRecipe(it, depth + 1) }
            else -> null
        }
    }

    private fun isRecipe(item: JsonObject): Boolean = types(item).any { it.equals("Recipe", ignoreCase = true) }

    /** „@type“ ohne Vorsatz: „Recipe“, „schema:Recipe“ und „https://schema.org/Recipe“ zählen gleich. */
    private fun types(item: JsonObject): List<String> = when (val type = item["@type"]) {
        is JsonPrimitive -> listOf(type.content)
        is JsonArray -> type.mapNotNull { (it as? JsonPrimitive)?.content }
        else -> emptyList()
    }.map { it.substringAfterLast('/').substringAfterLast(':').substringAfterLast('#') }

    private fun toRecipe(item: JsonObject, baseUrl: String?, byId: Map<String, JsonObject>): WebRecipe {
        val yieldText = yieldText(item["recipeYield"] ?: item["yield"])
        val servings = RecipeYield.parse(yieldText)
        val prep = RecipeDuration.minutes(text(item["prepTime"]))
        val cook = RecipeDuration.minutes(text(item["cookTime"]))
        val total = RecipeDuration.minutes(text(item["totalTime"]))
            ?: if (prep != null || cook != null) (prep ?: 0) + (cook ?: 0) else null
        val url = listOfNotNull(text(item["url"]), idOf(item["mainEntityOfPage"]))
            .firstOrNull { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
        return WebRecipe(
            title = HtmlText.inline(text(item["name"]) ?: text(item["headline"])).ifEmpty { null },
            description = HtmlText.inline(text(item["description"])).ifEmpty { null },
            yieldText = yieldText,
            servings = servings?.count,
            servingsUnit = servings?.unit,
            ingredients = ingredients(item["recipeIngredient"] ?: item["ingredients"]),
            steps = steps(item["recipeInstructions"], 0).take(MAX_STEPS),
            imageUrls = images(item["image"], baseUrl, byId),
            prepMinutes = prep,
            totalMinutes = total,
            language = language(text(item["inLanguage"])),
            url = url,
            sourceName = HtmlText.inline(text(item["isBasedOn"]))
                .takeIf { it.isNotEmpty() && !it.startsWith("http", ignoreCase = true) },
            videoUrl = video(item["video"], listOfNotNull(url, baseUrl), 0),
            keywords = tagWords(item["keywords"]),
            categories = tagWords(item["recipeCategory"]),
        )
    }

    /**
     * Stichwörter oder Kategorien (schema.org keywords, recipeCategory): ein Text mit Kommas oder Semikolons, ein Feld
     * oder eine Liste. Höchstens [MAX_TAG_WORDS], jedes höchstens [MAX_TAG_LENGTH] Zeichen, ohne Doppelte.
     */
    internal fun tagWords(element: JsonElement?): List<String> {
        val parts: List<String> = when (element) {
            is JsonPrimitive -> listOf(element.content)
            is JsonArray -> element.mapNotNull { (it as? JsonPrimitive)?.content }
            else -> emptyList()
        }
        return parts.flatMap { it.split(',', ';') }
            .map { HtmlText.inline(it).trim() }
            .filter { it.isNotEmpty() && it.length <= MAX_TAG_LENGTH }
            .distinctBy { it.lowercase() }
            .take(MAX_TAG_WORDS)
    }

    /**
     * Video zum Rezept (VideoObject, Link oder Liste): ein YouTube-Video als einfacher Link zum Video, sonst
     * der Link „url“, wie Moltobene ihn in Rezeptdateien schreibt. Links zu Videodateien („contentUrl“) und
     * Verweise auf die Seite selbst zählen nicht.
     */
    private fun video(element: JsonElement?, page: List<String>, depth: Int): String? {
        if (element == null || depth > 2) return null
        // Paare aus Link und ob er im Feld „url“ stand.
        val links = when (element) {
            is JsonPrimitive -> listOfNotNull(text(element)?.let { it.trim() to true })
            is JsonObject -> listOf("url", "embedUrl", "contentUrl").mapNotNull { key -> text(element[key])?.let { it.trim() to (key == "url") } }
            is JsonArray -> return element.take(MAX_ITEMS).firstNotNullOfOrNull { video(it, page, depth + 1) }
        }
        links.firstNotNullOfOrNull { (link, _) -> YouTube.videoId(link) }?.let { return YouTube.watchUrl(it) }
        val samePage = page.map { it.substringBefore('#') }
        return links.firstOrNull { (link, isUrl) ->
            isUrl && link.startsWith("https://", ignoreCase = true) && link.none { it.isWhitespace() } && link.substringBefore('#') !in samePage
        }?.first
    }

    /** Text eines Feldes: Text, Zahl, das erste Element einer Liste oder „name“/„text“/„@value“ eines Objekts. */
    private fun text(element: JsonElement?): String? = when (element) {
        null, JsonNull -> null
        is JsonPrimitive -> element.content.takeIf { it.isNotBlank() }
        is JsonArray -> element.firstNotNullOfOrNull { text(it) }
        is JsonObject -> text(element["@value"]) ?: text(element["name"]) ?: text(element["text"])
    }

    private fun idOf(element: JsonElement?): String? = when (element) {
        is JsonObject -> text(element["@id"]) ?: text(element["url"])
        else -> text(element)
    }

    /** Portionen: bei einer Liste wie ["4", "4 Portionen"] die aussagekräftigste Angabe (mit Wort). */
    private fun yieldText(element: JsonElement?): String? {
        val values = when (element) {
            is JsonArray -> element.mapNotNull { quantity(it) }
            else -> listOfNotNull(quantity(element))
        }.map { HtmlText.inline(it) }.filter { it.isNotEmpty() }
        return values.firstOrNull { value -> value.any { it.isLetter() } && value.any { it.isDigit() } } ?: values.firstOrNull()
    }

    /** Eine Menge als Text; auch als eigenes Objekt (QuantitativeValue): {"value": 4, "unitText": "Portionen"}. */
    private fun quantity(element: JsonElement?): String? {
        val value = (element as? JsonObject)?.let { text(it["value"]) } ?: return text(element)
        return listOfNotNull(value, text(element["unitText"])).joinToString(" ")
    }

    private fun ingredients(element: JsonElement?): List<String> {
        val raw = when (element) {
            is JsonArray -> element.take(MAX_ITEMS).flatMap { item ->
                when (item) {
                    is JsonPrimitive -> listOf(item.content)
                    is JsonObject -> listOfNotNull(text(item["text"]) ?: text(item["name"]))
                    else -> emptyList()
                }
            }
            is JsonPrimitive -> HtmlText.lines(element.content)
            else -> emptyList()
        }
        return raw.map { HtmlText.inline(it) }.filter { it.isNotEmpty() }.take(MAX_INGREDIENTS)
    }

    /**
     * Schritte der Zubereitung. Abschnitte (HowToSection, z. B. „Teig“) werden dem ersten ihrer Schritte
     * vorangestellt, weil die Zubereitung keine Zwischenüberschriften kennt: „Teig: Mehl und Butter verkneten.“
     */
    private fun steps(element: JsonElement?, depth: Int): List<String> {
        if (element == null || depth > MAX_DEPTH) return emptyList()
        return when (element) {
            is JsonPrimitive -> stepLines(element.content)
            is JsonArray -> element.take(MAX_ITEMS).flatMap { steps(it, depth + 1) }
            is JsonObject -> {
                val children = element["itemListElement"] ?: element["steps"]
                val listed = element["item"]
                if (children == null && listed is JsonObject) {
                    // ListItem: Der Schritt selbst steht in „item“.
                    steps(listed, depth + 1)
                } else if (children != null) {
                    val inner = steps(children, depth + 1)
                    val name = HtmlText.inline(text(element["name"]))
                    if (name.isEmpty() || inner.isEmpty() || inner.first().startsWith(name)) {
                        inner
                    } else {
                        listOf("${name.trimEnd(':')}: ${inner.first()}") + inner.drop(1)
                    }
                } else {
                    val stepText = text(element["text"]) ?: text(element["name"]) ?: text(element["description"])
                    stepLines(stepText)
                }
            }
        }
    }

    private fun stepLines(value: String?): List<String> =
        HtmlText.lines(value).flatMap(::splitNumbered).map(::withoutNumber).filter { it.isNotEmpty() }

    /**
     * Eine ganze Zubereitung in einer Zeile: „1. Mehl sieben. 2. Eier zugeben. 3. Backen.“ wird aufgeteilt, wenn sie mit 1
     * beginnt und die Nummern ohne Lücke steigen. Bei nur zwei Nummern muss davor ein Satz enden („Stufe 2. Dann …“).
     */
    internal fun splitNumbered(line: String): List<String> {
        if (!line.startsWith("1.") && !line.startsWith("1)")) return listOf(line)
        val starts = mutableListOf(0)
        for (match in NUMBER_INSIDE.findAll(line)) {
            if (match.groupValues[1].toIntOrNull() == starts.size + 1) starts += match.range.first
        }
        val sentences = starts.drop(1).all { line.substring(0, it).trimEnd().last() in ".!?:;)" }
        if (starts.size < 2 || (starts.size == 2 && !sentences)) return listOf(line)
        return starts.mapIndexed { index, start -> line.substring(start, starts.getOrElse(index + 1) { line.length }).trim() }
    }

    /**
     * Fotos: Link, Liste von Links, ImageObject oder Verweis auf eines in [byId]; das breiteste zuerst, falls Breiten
     * angegeben sind.
     */
    private fun images(element: JsonElement?, baseUrl: String?, byId: Map<String, JsonObject>): List<String> {
        val found = mutableListOf<Pair<String, Int>>()
        fun add(value: JsonElement?, depth: Int) {
            if (depth > MAX_DEPTH) return
            when (value) {
                is JsonPrimitive -> absolute(value.content, baseUrl)?.let { found += it to 0 }
                is JsonObject -> {
                    val id = text(value["@id"])
                    val referred = if (value["url"] == null && value["contentUrl"] == null) id?.let { byId[it] } else null
                    val image = referred ?: value
                    // Eine Kennung mit Sprungmarke („…/#foto“) ist kein Link auf eine Bilddatei.
                    val url = text(image["url"]) ?: text(image["contentUrl"]) ?: id?.takeIf { '#' !in it }
                    val width = text(image["width"])?.filter { it.isDigit() }?.take(6)?.toIntOrNull() ?: 0
                    absolute(url, baseUrl)?.let { found += it to width }
                }
                is JsonArray -> value.take(MAX_ITEMS).forEach { add(it, depth + 1) }
                null -> Unit
            }
        }
        add(element, 0)
        return found.sortedByDescending { it.second }.map { it.first }.distinct().take(MAX_IMAGES)
    }

    /** Nur Links ins Internet (http/https) oder eingebettete Fotos (data:) zählen; relative werden absolut. */
    internal fun absolute(value: String?, baseUrl: String?): String? {
        val link = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        if (link.startsWith("data:image/", ignoreCase = true)) return link
        val resolved = runCatching { if (!baseUrl.isNullOrBlank()) URL(URL(baseUrl), link).toString() else URL(link).toString() }
            .getOrNull() ?: return null
        return resolved.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
    }

    /** Sprache als Kürzel aus zwei Buchstaben, z. B. „de-DE“ → „de“. */
    internal fun language(value: String?): String? =
        value?.trim()?.lowercase()?.substringBefore('-')?.substringBefore('_')?.takeIf { LANGUAGE.matches(it) }

    /** Nummern am Anfang eines Schritts („1.“, „Schritt 2:“) fallen weg; die App nummeriert selbst. */
    internal fun withoutNumber(step: String): String = step.replace(STEP_NUMBER, "").trim()

    /** Unsichtbares Zeichen, mit dem manche Dateien beginnen (als Zahl geschrieben, damit es im Quelltext sichtbar bleibt). */
    internal val BYTE_ORDER_MARK = 0xFEFF.toChar().toString()

    private const val MAX_CHARS = 2_000_000
    private const val MAX_DEPTH = 8
    private const val MAX_ITEMS = 300
    private const val MAX_INGREDIENTS = 200
    private const val MAX_STEPS = 100
    private const val MAX_TAG_WORDS = 20
    private const val MAX_TAG_LENGTH = 30
    private const val MAX_IMAGES = 5
    private const val MAX_IDS = 200
    private val NUMBER_INSIDE = Regex("(?<=\\s)(\\d{1,2})[.)]\\s+(?=\\S)")
    private val TRAILING_COMMA = Regex(",\\s*([}\\]])")
    private val TEXT_COMMENT = Regex("<!--[^{\\[]*?-->")
    private val LANGUAGE = Regex("[a-z]{2}")
    private val STEP_NUMBER = Regex(
        "^(?:(?:schritt|step|passo|passaggio|étape|etape|paso)\\s*)?\\d{1,2}\\s*[.):](?!\\d)\\s*",
        RegexOption.IGNORE_CASE,
    )
}
