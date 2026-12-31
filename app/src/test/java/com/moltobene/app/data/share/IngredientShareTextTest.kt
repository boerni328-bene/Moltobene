package com.moltobene.app.data.share

import com.moltobene.app.data.share.IngredientShareText.Line
import org.junit.Assert.assertEquals
import org.junit.Test

class IngredientShareTextTest {

    @Test
    fun abgehakteZutatenBleibenWeg() {
        val text = IngredientShareText.create(
            "Tomatensoße",
            listOf(Line("800 g Tomaten"), Line("1 Zwiebel", checked = true), Line("Salz")),
        )
        assertEquals("Tomatensoße\n\n800 g Tomaten\nSalz", text)
    }

    @Test
    fun allesAbgehaktTeiltAlles() {
        val text = IngredientShareText.create("Brot", listOf(Line("500 g Mehl", checked = true), Line("Salz", checked = true)))
        assertEquals("Brot\n\n500 g Mehl\nSalz", text)
    }

    @Test
    fun ueberschriftenOhneOffeneZutatenFallenWeg() {
        val text = IngredientShareText.create(
            "Kuchen",
            listOf(
                Line("Teig", isHeading = true),
                Line("200 g Mehl", checked = true),
                Line("Belag", isHeading = true),
                Line("500 g Äpfel"),
                Line("Guss", isHeading = true),
                Line("1 Ei"),
            ),
        )
        assertEquals("Kuchen\n\nBelag\n500 g Äpfel\n\nGuss\n1 Ei", text)
    }

    @Test
    fun ohneTitel() {
        assertEquals("Salz", IngredientShareText.create("", listOf(Line("Salz"))))
    }
}
