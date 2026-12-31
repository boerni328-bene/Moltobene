package com.moltobene.app.data.cooking

import com.moltobene.app.data.AmountScaling

/**
 * Findet Zeitangaben in einem Zubereitungsschritt („20 Minuten köcheln lassen“, „1 Std. 30 Min.“, “for 10 minutes”), damit
 * die Rezeptansicht dafür einen Timer anbietet. Bei einem Bereich („10–15 Minuten“) zählt die kürzere Zeit: Nachsehen
 * kommt vor dem Anbrennen. Reines Kotlin, per Unit-Test prüfbar.
 */
object StepTimers {

    /** Mehr Timer je Schritt wären unübersichtlich. */
    const val MAX_PER_STEP = 3

    /** Längere Zeiten („12 Stunden im Kühlschrank“) sind nichts für einen Timer, der nur bei geöffneter App klingelt. */
    const val MAX_SECONDS = 4 * 3600

    private const val NUMBER = """\d+[ \u00A0]+\d/\d|\d*[ \u00A0]?[½¼¾]|\d+/\d+|\d+(?:[.,]\d+)?"""

    /** Ausgeschriebene Zahlen vor einer Zeit, wie sie in Rezepten vorkommen („eine Stunde“, “half an hour”). */
    private val WORDS: Map<String, Double> = mapOf(
        "eine halbe" to 0.5, "einer halben" to 0.5, "halbe" to 0.5, "half an" to 0.5, "mezz'" to 0.5, "mezza" to 0.5,
        "une demi" to 0.5, "media" to 0.5,
        "eine" to 1.0, "einer" to 1.0, "ein" to 1.0, "an" to 1.0, "one" to 1.0, "a" to 1.0, "un'" to 1.0, "un" to 1.0, "una" to 1.0, "une" to 1.0,
        "anderthalb" to 1.5, "eineinhalb" to 1.5,
        "zwei" to 2.0, "two" to 2.0, "due" to 2.0, "deux" to 2.0, "dos" to 2.0,
        "drei" to 3.0, "three" to 3.0, "vier" to 4.0, "four" to 4.0, "fünf" to 5.0, "five" to 5.0,
        "zehn" to 10.0, "ten" to 10.0, "zwanzig" to 20.0, "twenty" to 20.0, "dreißig" to 30.0, "thirty" to 30.0,
    )

    private val UNITS: Map<String, Int> = buildMap {
        listOf("sekunden", "sekunde", "sek", "seconds", "second", "secs", "sec", "secondi", "secondo", "secondes", "seconde", "segundos", "segundo")
            .forEach { put(it, 1) }
        listOf("minuten", "minute", "min", "minutes", "mins", "minuti", "minuto", "minutos").forEach { put(it, 60) }
        listOf("stunden", "stunde", "std", "h", "hours", "hour", "hrs", "hr", "ore", "ora", "heures", "heure", "horas", "hora").forEach { put(it, 3600) }
    }

    private val UNIT = UNITS.keys.sortedByDescending { it.length }.joinToString("|")
    private val WORD = WORDS.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }

    /** Zahl (auch als Bereich) und Einheit; danach höchstens ein Punkt, aber kein weiterer Buchstabe („Minz“). */
    private val DURATION = Regex(
        """(?<![\p{L}\d.,/])(?:($NUMBER)(?:\s*(?:[-–—]|bis|to|a|à|o)\s*(?:$NUMBER))?|($WORD))[\s\u00A0-]*($UNIT)(?!\p{L})\.?""",
        RegexOption.IGNORE_CASE,
    )

    /** Zwischen „1 Std.“ und „30 Min.“ darf nur das stehen, damit beide eine gemeinsame Zeit ergeben. */
    private val JOIN = Regex("""^\s*(?:,|und|and|e|et|y)?\s*$""", RegexOption.IGNORE_CASE)

    /** „alle 10 Minuten wenden“, “every 5 minutes”: ein Takt, keine Garzeit. */
    private val REPEATED = Regex("""(?:\b(?:alle|aller|every|ogni|toutes les|tous les|cada))\s*$""", RegexOption.IGNORE_CASE)

    private class Found(val range: IntRange, val seconds: Int, val unit: Int)

    /** Die Zeiten eines Schritts in Sekunden, in der Reihenfolge im Text, jede Dauer nur einmal. */
    fun find(step: String): List<Int> {
        val found = DURATION.findAll(step).mapNotNull { match ->
            val unit = UNITS[match.groupValues[3].lowercase()] ?: return@mapNotNull null
            val value = if (match.groupValues[1].isNotBlank()) {
                AmountScaling.parseInput(match.groupValues[1])
            } else {
                WORDS[match.groupValues[2].lowercase()]
            } ?: return@mapNotNull null
            if (REPEATED.containsMatchIn(step.substring(0, match.range.first))) return@mapNotNull null
            Found(match.range, (value * unit).toInt(), unit)
        }.toList()
        val result = mutableListOf<Found>()
        for (next in found) {
            val last = result.lastOrNull()
            // „1 Stunde 30 Minuten“ ist eine Zeit: Die kleinere Einheit folgt direkt auf die größere.
            if (last != null && next.unit < last.unit && JOIN.matches(step.substring(last.range.last + 1, next.range.first))) {
                result[result.lastIndex] = Found(last.range.first..next.range.last, last.seconds + next.seconds, next.unit)
            } else {
                result += next
            }
        }
        return result.map { it.seconds }.filter { it in 1..MAX_SECONDS }.distinct().take(MAX_PER_STEP)
    }
}
