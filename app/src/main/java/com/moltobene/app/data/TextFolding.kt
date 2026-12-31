package com.moltobene.app.data

import java.text.Normalizer
import java.util.Locale

/** Text zum Vergleichen: klein, ohne Akzente und Umlautpunkte, „ß“ wie „ss“ („Käsesoße“ → „kasesosse“). */
object TextFolding {
    private val MARKS = Regex("""\p{M}+""")

    fun fold(text: String): String =
        Normalizer.normalize(text.lowercase(Locale.ROOT).replace("ß", "ss"), Normalizer.Form.NFD).replace(MARKS, "")
}
