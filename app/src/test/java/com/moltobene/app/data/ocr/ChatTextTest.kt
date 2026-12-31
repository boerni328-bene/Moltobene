package com.moltobene.app.data.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatTextTest {

    @Test
    fun auszeichnungenFallenWeg() {
        assertEquals("Zutaten:", ChatText.clean("*Zutaten:*"))
        assertEquals("Zubereitung", ChatText.clean("## Zubereitung"))
        assertEquals("sehr lecker und schnell", ChatText.clean("_sehr lecker_ und ~schnell~"))
        assertEquals("Wichtig: kalt stellen", ChatText.clean("**Wichtig:** kalt stellen"))
    }

    @Test
    fun mengenUndAufzaehlungenBleiben() {
        assertEquals("* 200 g Mehl", ChatText.clean("* 200 g Mehl"))
        assertEquals("Mehl* und Salz", ChatText.clean("Mehl* und Salz"))
        assertEquals("2 x 250 g Quark (~ 500 g)", ChatText.clean("2 x 250 g Quark (~ 500 g)"))
        assertEquals("Bei 180 °C backen", ChatText.clean("Bei 180 °C backen 🔥"))
    }

    @Test
    fun kaestchenUndPfeileSindAufzaehlungen() {
        assertEquals("- 200 g Mehl\n- 2 Eier\n- Salz", ChatText.clean("▢ 200 g Mehl\n✅ 2 Eier\n👉🏻 Salz"))
        assertEquals("Zutaten:", ChatText.clean("👉 Zutaten:"))
        assertEquals("1. Zwiebeln schneiden", ChatText.clean("1️⃣ Zwiebeln schneiden"))
    }

    @Test
    fun zeilenNurMitSchlagwoerternFallenWeg() {
        assertEquals("Guten Appetit!\n", ChatText.clean("Guten Appetit!\n#rezept #lecker #abendessen"))
    }

    @Test
    fun rezeptAusEinerNachricht() {
        val text = """
            🍝 *Omas Nudelsalat* 🥗

            🛒 *Zutaten (für 4 Personen):*
            ▢ 500 g Nudeln
            ▢ 1 Glas Gewürzgurken
            ▢ Salz

            👩‍🍳 *Und so geht's:*
            1️⃣ Nudeln kochen.
            2️⃣ Alles mischen.

            #nudelsalat #party
        """.trimIndent()
        val recipe = RecipeTextParser.parse(text, "de", typed = true)
        assertEquals("Omas Nudelsalat", recipe.title)
        assertEquals(4, recipe.servings)
        assertEquals(listOf("500 g Nudeln", "1 Glas Gewürzgurken", "Salz"), recipe.ingredients)
        assertEquals(listOf("Nudeln kochen.", "Alles mischen."), recipe.steps)
    }

    @Test
    fun weitereUeberschriften() {
        listOf("Zutatenliste", "Die Zutaten:", "Das braucht ihr:", "Ihr braucht:", "Das brauchst du").forEach {
            assertTrue(it, RecipeTextParser.isIngredientHeading(it))
        }
        listOf("Und so geht's:", "Zubereitungsschritte", "Die Zubereitung", "So geht es:", "Schritt für Schritt").forEach {
            assertTrue(it, RecipeTextParser.isStepsHeading(it))
        }
        // Sätze der Zubereitung sind keine Überschriften.
        assertFalse(RecipeTextParser.isIngredientHeading("Die Zutaten gut verrühren."))
        assertFalse(RecipeTextParser.isStepsHeading("Die Zubereitung ist einfach."))
    }

    @Test
    fun aufgezaehlteSchritteBleibenGetrennt() {
        val text = "Zutaten\n👉 2 Eier\n👉 Salz\n\n👉 Zubereitung\n👉 Eier kochen\n👉 Eier schälen und salzen"
        val recipe = RecipeTextParser.parse(text, "de", typed = true)
        assertEquals(listOf("2 Eier", "Salz"), recipe.ingredients)
        assertEquals(listOf("Eier kochen", "Eier schälen und salzen"), recipe.steps)
    }
}
