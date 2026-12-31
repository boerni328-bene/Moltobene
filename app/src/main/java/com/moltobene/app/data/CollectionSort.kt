package com.moltobene.app.data

import java.text.CollationKey
import java.text.Collator
import java.util.Locale

/** Reihenfolge des Kochbuchs (#57). Gespeichert wird der Name der Auswahl, daher nie umbenennen. */
enum class CollectionSort {
    /** Nach Titel, A–Z; Umlaute und Akzente stehen bei ihrem Buchstaben. */
    TITLE,

    /** Zuletzt hinzugefügte Rezepte zuerst. */
    RECENT,

    /** Kürzeste Gesamtzeit zuerst; Rezepte ohne Zeitangabe stehen am Ende. */
    FASTEST,
    ;

    companion object {
        /** Standard wie bisher: nach Titel. */
        val DEFAULT = TITLE

        fun fromName(name: String?): CollectionSort = entries.firstOrNull { it.name == name } ?: DEFAULT

        /**
         * Bringt [items] in die gewählte Reihenfolge. Titel werden nach den Regeln der Sprache verglichen (`Collator`,
         * Groß- und Kleinschreibung zählt nicht): „Äpfel“ steht vor „Zwiebelkuchen“, „Rezept 2“ vor „Rezept 10“. Gleiche
         * Titel und gleiche Zeitpunkte behalten ihre Reihenfolge von vorher (stabil).
         */
        fun <T> order(
            items: List<T>,
            sort: CollectionSort,
            locale: Locale,
            title: (T) -> String,
            createdAt: (T) -> Long,
            minutes: (T) -> Int? = { null },
        ): List<T> {
            val collator = Collator.getInstance(locale).apply { strength = Collator.SECONDARY }
            // Der Schlüssel je Titel wird nur einmal berechnet; das Vergleichen selbst ist dann schnell.
            val keyed = items.map { Keyed(it, collator.getCollationKey(numbersPadded(title(it)))) }
            val byTitle = Comparator<Keyed<T>> { a, b -> a.key.compareTo(b.key) }
            val order = when (sort) {
                TITLE -> byTitle
                RECENT -> compareByDescending<Keyed<T>> { createdAt(it.item) }.then(byTitle)
                FASTEST -> compareBy<Keyed<T>> { minutes(it.item) ?: Int.MAX_VALUE }.then(byTitle)
            }
            return keyed.sortedWith(order).map { it.item }
        }

        private class Keyed<T>(val item: T, val key: CollationKey)

        /** Zahlen mit Nullen aufgefüllt, damit sie als Zahl zählen und nicht Ziffer für Ziffer. */
        private fun numbersPadded(title: String): String = DIGITS.replace(title) { it.value.padStart(NUMBER_LENGTH, '0') }

        private val DIGITS = Regex("\\d+")
        private const val NUMBER_LENGTH = 8
    }
}
