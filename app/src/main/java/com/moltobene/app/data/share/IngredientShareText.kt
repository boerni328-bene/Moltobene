package com.moltobene.app.data.share

/**
 * „Zutaten teilen“: die Zutaten eines Rezepts als einfacher Text, eine je Zeile, z. B. für die Einkaufsliste oder eine
 * Nachricht. Abgehakte Zutaten sind schon da und bleiben weg; ist alles abgehakt, kommen alle mit.
 */
object IngredientShareText {

    /** [text] so, wie die Zeile angezeigt wird, also auch umgerechnet. */
    data class Line(val text: String, val isHeading: Boolean = false, val checked: Boolean = false)

    fun create(title: String, lines: List<Line>): String {
        val open = lines.filter { it.isHeading || !it.checked }
        val shown = if (open.any { !it.isHeading }) open else lines
        // Eine Zwischenüberschrift ohne eigene Zutaten fällt weg.
        val useful = shown.filterIndexed { index, line -> !line.isHeading || shown.getOrNull(index + 1)?.isHeading == false }
        return buildString {
            append(title.trim())
            append("\n\n")
            useful.forEachIndexed { index, line ->
                if (line.isHeading && index > 0) append('\n')
                append(line.text.trim())
                append('\n')
            }
        }.trim()
    }
}
