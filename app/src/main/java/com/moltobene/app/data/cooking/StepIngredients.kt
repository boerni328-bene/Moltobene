package com.moltobene.app.data.cooking

import com.moltobene.app.data.TextFolding

/**
 * Welche Zutaten ein Zubereitungsschritt braucht: So stehen beim Kochen die Mengen direkt beim aktuellen Schritt, ohne
 * zurück zu den Zutaten zu wechseln. Gesucht wird nach dem Hauptwort jeder Zutat („3 EL Olivenöl“ → „Olivenöl“); auch die
 * Kurzform im Text zählt („Öl“, „Zwiebeln“ für „Zwiebel“). Lieber eine Zutat zu wenig als eine falsche: Unklare Wörter
 * zählen nicht. Reines Kotlin, per Unit-Test prüfbar.
 */
object StepIngredients {

    /** Nennt ein Schritt mehr („alle Zutaten“), hilft die Aufzählung nicht mehr. */
    const val MAX = 8

    /** Eine Zutat: [index] in der Liste des Rezepts und [name] ohne die Menge, z. B. „reife Tomaten“. */
    data class Item(val index: Int, val name: String)

    private val WORD = Regex("""\p{L}+""")

    /** Was hinter der Zutat steht, gehört nicht zum Namen: „Zwiebel, fein gehackt“, „Butter (weich)“, „Mehl zum Bestäuben“. */
    private val TAIL = Regex("""[,;(–]| - |\s(?:zum|zur|für|nach|in|aus|oder|ohne|mit|for|to|or|with|from|per|pour|para)\s""", RegexOption.IGNORE_CASE)

    private val LIST = Regex("""[,&+]|\s(?:und|and|e|et|y)\s""", RegexOption.IGNORE_CASE)

    /** Hauptwörter, die in einer Zutat stehen, aber keine sind (ohne Umlautpunkte, wie [fold] sie liefert). */
    private val NO_FOOD = setOf(
        "stuck", "stucke", "prise", "prisen", "bund", "dose", "dosen", "glas", "becher", "packung", "packchen", "wurfel", "zehe", "zehen",
        "scheibe", "scheiben", "zweig", "zweige", "blatt", "blatter", "stange", "stangen", "handvoll", "schuss", "spritzer", "tropfen", "rest",
        "type", "typ", "grosse", "essloffel", "teeloffel", "tasse", "tassen", "liter", "gramm", "abrieb", "schale", "bio",
    )

    /** Verbindungswörter in Zutaten anderer Sprachen („160 g di riso“, “zest of 2 lemons”). */
    private val SMALL_WORDS = setOf(
        "di", "de", "del", "della", "dei", "d", "du", "des", "la", "le", "les", "il", "lo", "gli", "el", "los", "las", "of", "the", "a", "an",
    )

    /** „Knoblauchzehen“ steht im Schritt meist als „Knoblauch“, „Basilikumblätter“ als „Basilikum“. */
    private val COMPOUND_TAILS = listOf("zehen", "zehe", "blatter", "blatt", "stangen", "stange", "wurfel")

    /** Diese Wörter meinen im Schritt meist das ganze Gericht: Sie zählen nur, wenn die Zutat genauso heißt. */
    private val WHOLE_DISH = setOf("sauce", "sosse", "teig", "masse", "suppe", "fullung", "creme", "mischung")

    /** Die Positionen der Zutaten, die [step] nennt; leer, wenn keine oder zu viele passen. */
    fun match(step: String, items: List<Item>, language: String?): List<Int> {
        val stepWords = WORD.findAll(step).map { fold(it.value) }.filter { it.length >= 2 }.toSet()
        if (stepWords.isEmpty()) return emptyList()
        val found = items.filter { item -> keywords(item.name, language).any { key -> stepWords.any { matches(key, it) } } }
        return if (found.size in 1..MAX) found.map { it.index } else emptyList()
    }

    /**
     * [key] ist die Zutat, [word] ein Wort des Schritts: gleich bis auf die Beugung, oder der Schritt nennt nur das Ende
     * eines zusammengesetzten Worts („Mehl“ für „Weizenmehl“, „Öl“ für „Olivenöl“).
     */
    private fun matches(key: String, word: String): Boolean {
        val keyStem = stem(key)
        val wordStem = stem(word)
        if (key == word || keyStem == wordStem) return true
        if (word == "ol") return key.endsWith("ol")
        if (word in WHOLE_DISH || word.length < MIN_ENDING || key.length - word.length < 2) return false
        return key.endsWith(word) || (wordStem.length >= MIN_ENDING && keyStem.endsWith(wordStem))
    }

    /** Die Hauptwörter einer Zutat, klein und ohne Akzente; bei „Salz, Pfeffer“ und „Salz und Pfeffer“ beide. */
    internal fun keywords(name: String, language: String?): Set<String> {
        val german = language == null || language == "de"
        // Zeigt die Zeile nur einzelne Wörter („Salz, Pfeffer“), sind es mehrere Zutaten; „Zwiebel, fein gehackt“ ist eine.
        val parts = LIST.split(name).map { it.trim() }
        val several = parts.size > 1 && parts.all { part ->
            val words = WORD.findAll(part).toList()
            words.size == 1 && (!german || words.single().value.first().isUpperCase())
        }
        val pieces = if (several) parts else listOf(TAIL.split(name.trim(), limit = 2).first().ifBlank { name })
        return pieces.flatMap { headWords(it, german, language) }
            .map { shorten(fold(it)) }
            .filter { it.length >= MIN_KEY || it == "ol" || it == "ei" }
            .toSet()
    }

    private fun headWords(piece: String, german: Boolean, language: String?): List<String> {
        val all = WORD.findAll(piece).map { it.value }.filter { fold(it) !in SMALL_WORDS && fold(it) !in NO_FOOD }.toList()
        if (all.isEmpty()) return emptyList()
        return when {
            // Im Deutschen sind Hauptwörter groß: „festkochende Kartoffeln“ → „Kartoffeln“. Am Zeilenanfang ist auch ein
            // Eigenschaftswort groß: Bei „Getrocknete Tomaten“ zählt nur „Tomaten“.
            german -> {
                val nouns = all.filter { it.first().isUpperCase() }
                val adjectiveFirst = nouns.size > 1 && all[0] == nouns[0] && all[1] == nouns[1] && ADJECTIVE_ENDINGS.any { nouns[0].endsWith(it) }
                (if (adjectiveFirst) nouns.drop(1) else nouns).ifEmpty { listOf(all.last()) }
            }
            // Im Englischen steht das Hauptwort am Ende: “soft butter” → “butter”.
            language == "en" -> listOf(all.last())
            // In den romanischen Sprachen steht es vorn: „parmigiano grattugiato“ → „parmigiano“.
            else -> listOf(all.first())
        }
    }

    private fun shorten(word: String): String {
        val tail = COMPOUND_TAILS.firstOrNull { word.length - it.length >= MIN_STEM && word.endsWith(it) } ?: return word
        return word.dropLast(tail.length)
    }

    private fun fold(word: String): String = TextFolding.fold(word)

    /** Einfache Beugung abschneiden, damit „Zwiebeln“ und „Zwiebel“, „eggs“ und „egg“ zusammenfinden. */
    private fun stem(word: String): String {
        if (word == "eier" || word == "eiern") return "ei"
        // Kurze Mehrzahl mit „s“ (“eggs”, “peas”); „Nuss“ bleibt.
        if (word.length == 4 && word.endsWith("s") && !word.endsWith("ss")) return word.dropLast(1)
        val ending = ENDINGS.firstOrNull { word.length - it.length >= MIN_STEM && word.endsWith(it) } ?: return word
        return word.dropLast(ending.length)
    }

    private val ADJECTIVE_ENDINGS = listOf("e", "er", "es", "en")
    private val ENDINGS = listOf("ern", "en", "er", "es", "n", "e", "s", "i", "a", "o")
    private const val MIN_STEM = 4
    private const val MIN_KEY = 3
    private const val MIN_ENDING = 4
}
