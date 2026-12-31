package com.moltobene.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchQueryTest {

    private fun match(input: String) = SearchQuery.words(input).map { it.match }

    @Test
    fun jedesWortWirdAlsWortanfangGesucht() {
        assertEquals(listOf("kart*", "salat*"), match("Kart Salat"))
    }

    @Test
    fun sonderzeichenUndBefehleDerSuchspracheWerdenEntschaerft() {
        // „OR“ wäre sonst ein Befehl der Datenbanksuche; klein geschrieben ist es ein normales Wort.
        assertEquals(listOf("käse*", "or*", "nudeln*", "not*"), match("\"Käse\" OR* (Nudeln)- NOT"))
        assertEquals(listOf("%100%"), SearchQuery.words("100%_").single().inside)
    }

    @Test
    fun leereEingabeErgibtKeineSuche() {
        assertTrue(SearchQuery.words("  *\"()  ").isEmpty())
    }

    @Test
    fun mittenImWortErstAbDreiZeichen() {
        assertEquals(listOf("%kuchen%"), SearchQuery.words("Kuchen").single().inside)
        assertEquals(emptyList<String>(), SearchQuery.words("ei").single().inside)
        assertEquals(listOf("%äpfel%", "%Äpfel%"), SearchQuery.words("Äpfel").single().inside)
    }

    @Test
    fun scharfesSUndDoppelS() {
        assertEquals("sosse* OR soße*", SearchQuery.words("Sosse").single().match)
        assertEquals("soße* OR sosse*", SearchQuery.words("Soße").single().match)
    }

    @Test
    fun trefferImTitel() {
        assertTrue(SearchQuery.matchesTitle("Omas Apfelkuchen", "kuchen"))
        assertTrue(SearchQuery.matchesTitle("Käsesoße", "kase sosse"))
        assertFalse(SearchQuery.matchesTitle("Pfannkuchen", "kuchen apfel"))
    }

    @Test
    fun mitgelieferteSchlagwoerterNachIhremNamen() {
        val labels = mapOf("soup" to "Suppen", "cake" to "Kuchen", "bread" to "Brot")
        assertEquals(listOf("soup"), SearchQuery.tagKeys(SearchQuery.words("Suppe").single(), labels))
        assertEquals(emptyList<String>(), SearchQuery.tagKeys(SearchQuery.words("Su").single(), labels))
    }
}
