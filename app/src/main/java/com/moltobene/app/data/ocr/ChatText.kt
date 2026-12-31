package com.moltobene.app.data.ocr

/**
 * Kopierter Text aus Nachrichten und sozialen Netzwerken: „*Zutaten:*“, „▢ 200 g Mehl“, „👉 2 Eier“, „1️⃣ Zwiebeln
 * schneiden“. Auszeichnungen und Bildzeichen fallen weg oder werden zu dem, was sie meinen (Aufzählung, Nummer), damit die
 * Zeilen wie gewöhnlicher Text eingeordnet werden. Der übernommene Text selbst bleibt unverändert gespeichert.
 */
object ChatText {

    /** Unsichtbare Zeichen, die Bildzeichen färben oder verbinden. */
    private val JOINERS = Regex("[\uFE0E\uFE0F\u200D]")

    /** „1️⃣“: Ziffer im Kästchen; am Zeilenanfang eine Nummer. */
    private val KEYCAP_FIRST = Regex("^\\s*(\\d)\u20E3\\s*")
    private val KEYCAP = Regex("(\\d)\u20E3")

    /** Kästchen, Haken und Pfeile vor einer Zeile sind Aufzählungszeichen; ebenso ein Bildzeichen direkt vor einer Menge. */
    private val CHECKBOX = Regex("^\\s*(?:[▢☐☑☒✅✔✓❏❑◻◽▫▪●○■□◦➤➔➜→►▶▸‣👉🔸🔹🔶🔷]\\s*)+")

    /** Alle Bildzeichen; Grad-, Durchmesser- und Malzeichen bleiben. */
    private val SYMBOLS = Regex("(?![°℃℉⌀✕✖])[\\p{So}\\x{1F3FB}-\\x{1F3FF}]")

    private val HEADING_MARK = Regex("^\\s{0,3}#{1,6}\\s+")
    private val QUOTE_MARK = Regex("^\\s*>\\s+")
    private val HASHTAGS_ONLY = Regex("^\\s*(?:#[\\p{L}\\p{N}_]+[\\s,]*)+$")

    /** „*fett*“, „_kursiv_“, „~durchgestrichen~“ und „**fett**“; ein einzelner Stern (Aufzählung, Fußnote) bleibt. */
    private val MARKED = listOf("\\*\\*", "__", "\\*", "_", "~").map { mark ->
        Regex("(?<![\\p{L}\\p{N}])$mark(?=\\S)([^\\n]*?\\S)$mark(?![\\p{L}\\p{N}])")
    }
    private val SPACES = Regex(" {2,}")

    fun clean(text: String): String = text.lines().joinToString("\n", transform = ::cleanLine)

    private fun cleanLine(raw: String): String {
        var line = raw.replace(JOINERS, "")
            .replace(KEYCAP_FIRST) { "${it.groupValues[1]}. " }
            .replace(KEYCAP, "$1")
            .replace(QUOTE_MARK, "")
            .replace(HEADING_MARK, "")
        val bullet = CHECKBOX.containsMatchIn(line)
        line = line.replace(CHECKBOX, "").replace(SYMBOLS, " ")
        MARKED.forEach { mark -> line = line.replace(mark, "$1") }
        line = line.replace(SPACES, " ").trim()
        if (HASHTAGS_ONLY.matches(line)) return ""
        // „- “ statt des Kästchens: So bleibt die Zeile als Teil einer Liste erkennbar; Überschriften („👉 Zutaten“) nicht.
        return if (bullet && line.isNotEmpty() && line.first().isLetterOrDigit() && !isHeading(line)) "- $line" else line
    }

    private fun isHeading(line: String): Boolean =
        line.endsWith(":") || RecipeTextParser.isIngredientHeading(line) || RecipeTextParser.isStepsHeading(line)
}
