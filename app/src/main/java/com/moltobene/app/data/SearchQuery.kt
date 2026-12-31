package com.moltobene.app.data

import java.util.Locale

/**
 * Macht aus einer Sucheingabe sichere Suchwörter für die Datenbank. Jedes Wort zählt als Wortanfang („Kart“ findet
 * „Kartoffeln“) und ab [MIN_INSIDE] Zeichen auch mitten im Wort („Kuchen“ findet „Apfelkuchen“). Reines Kotlin, per
 * Unit-Test prüfbar.
 */
object SearchQuery {

    private val SEPARATORS = Regex("[^\\p{L}\\p{N}]+")

    /** Kürzere Wörter stecken in fast jedem anderen („ei“ in „Reis“). */
    private const val MIN_INSIDE = 3

    /** Mehr Wörter tippt niemand; so bleibt die Abfrage klein. */
    private const val MAX_WORDS = 8

    /**
     * Ein Suchwort.
     * @param match Anfrage für das Suchverzeichnis (FTS): Wortanfang, auch mit „ss“ statt „ß“ und umgekehrt
     * @param inside Muster für `LIKE`, die das Wort mitten in einem anderen finden; leer bei kurzen Wörtern
     */
    data class Word(val text: String, val match: String, val inside: List<String>)

    /**
     * Zerlegt die Eingabe in Wörter. Sonderzeichen werden entfernt und alles klein geschrieben, damit weder die
     * Suchsprache der Datenbank (z. B. die Befehle OR, AND, NOT, NEAR) noch die Platzhalter von `LIKE` ausgelöst werden.
     * Leer, wenn nichts Suchbares übrig bleibt.
     */
    fun words(input: String): List<Word> =
        input.split(SEPARATORS).filter { it.isNotBlank() }.map { it.lowercase(Locale.ROOT) }.distinct().take(MAX_WORDS).map { word ->
            val spellings = listOf(word, word.replace("ss", "ß"), word.replace("ß", "ss")).distinct()
            Word(
                text = word,
                match = spellings.joinToString(" OR ") { "$it*" },
                inside = if (word.length < MIN_INSIDE) emptyList() else spellings.flatMap(::patterns).distinct(),
            )
        }

    /** `LIKE` unterscheidet bei Umlauten Groß und Klein: „äpfel“ soll auch „Äpfel“ finden. */
    private fun patterns(word: String): List<String> {
        val first = word.first()
        val capital = if (first.code > 127) "%${first.uppercaseChar()}${word.drop(1)}%" else null
        return listOfNotNull("%$word%", capital)
    }

    /** Kommen alle Wörter der Suche im Titel vor? Solche Treffer stehen oben. */
    fun matchesTitle(title: String, input: String): Boolean {
        val folded = TextFolding.fold(title)
        return words(input).all { TextFolding.fold(it.text) in folded }
    }

    /** Kennungen der mitgelieferten Schlagwörter, in deren angezeigtem Namen ([labels]: Kennung → Text) ein Wort so beginnt. */
    fun tagKeys(word: Word, labels: Map<String, String>): List<String> {
        if (word.text.length < MIN_INSIDE) return emptyList()
        val folded = TextFolding.fold(word.text)
        return labels.filterValues { label -> TextFolding.fold(label).split(SEPARATORS).any { it.startsWith(folded) } }.keys.toList()
    }
}
