package com.moltobene.app.data.cooking

import org.junit.Assert.assertEquals
import org.junit.Test

class StepTimersTest {

    private fun minutes(step: String) = StepTimers.find(step).map { it / 60 }

    @Test
    fun minutenImSatz() {
        assertEquals(listOf(20), minutes("Tomaten würfeln, dazugeben und 20 Minuten offen köcheln lassen."))
        assertEquals(listOf(20), minutes("Ca. 20 Min. backen."))
        assertEquals(listOf(20), minutes("20min ziehen lassen"))
    }

    @Test
    fun beimBereichZaehltDieKuerzereZeit() {
        assertEquals(listOf(10), minutes("10–15 Minuten rösten"))
        assertEquals(listOf(10), minutes("10 bis 15 Minuten rösten"))
        assertEquals(listOf(25), minutes("Bake for 25 to 30 minutes."))
    }

    @Test
    fun stundenUndMinutenGehoerenZusammen() {
        assertEquals(listOf(90), minutes("1 Std. 30 Min. schmoren"))
        assertEquals(listOf(75), minutes("1 Stunde und 15 Minuten backen"))
        assertEquals(listOf(90), minutes("1 1/2 Stunden ziehen lassen"))
        assertEquals(listOf(90), minutes("1½ Stunden ziehen lassen"))
        assertEquals(listOf(90), minutes("1,5 Stunden ziehen lassen"))
    }

    @Test
    fun ausgeschriebeneZeiten() {
        assertEquals(listOf(60), minutes("Zugedeckt eine Stunde gehen lassen."))
        assertEquals(listOf(30), minutes("Eine halbe Stunde ruhen lassen."))
        assertEquals(listOf(30), minutes("Rest for half an hour."))
    }

    @Test
    fun mehrereZeitenInEinemSchritt() {
        assertEquals(listOf(5, 20), minutes("5 Minuten anbraten, dann 20 Minuten schmoren."))
        // Dieselbe Dauer nur einmal.
        assertEquals(listOf(3), minutes("3 Minuten braten, wenden und weitere 3 Minuten braten."))
    }

    @Test
    fun sekundenUndAndereSprachen() {
        assertEquals(listOf(30), StepTimers.find("30 Sekunden blanchieren"))
        assertEquals(listOf(5), minutes("aggiungere i funghi e cuocere per 5 minuti"))
        assertEquals(listOf(18), minutes("Dopo circa 18 minuti mantecare"))
        assertEquals(listOf(60), minutes("Laisser reposer 1 heure"))
    }

    @Test
    fun keineTimerOhnePassendeZeit() {
        assertEquals(emptyList<Int>(), StepTimers.find("Bei 180 °C backen, bis alles goldbraun ist."))
        assertEquals(emptyList<Int>(), StepTimers.find("2 Minzblätter und 500 ml Milch dazugeben."))
        assertEquals(emptyList<Int>(), StepTimers.find("Alle 10 Minuten wenden."))
        assertEquals(emptyList<Int>(), StepTimers.find("12 Stunden in den Kühlschrank stellen."))
        assertEquals(emptyList<Int>(), StepTimers.find("In 3 Portionen teilen."))
    }
}
