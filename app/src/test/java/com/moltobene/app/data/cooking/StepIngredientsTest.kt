package com.moltobene.app.data.cooking

import org.junit.Assert.assertEquals
import org.junit.Test

class StepIngredientsTest {

    private fun match(step: String, vararg names: String, language: String? = "de"): List<String> {
        val items = names.mapIndexed { index, name -> StepIngredients.Item(index, name) }
        return StepIngredients.match(step, items, language).map { names[it] }
    }

    private val sauce = arrayOf("reife Tomaten", "Zwiebel", "Knoblauchzehen", "Olivenöl", "Basilikum", "Salz, Pfeffer")

    @Test
    fun zutatenDesSchritts() {
        assertEquals(
            listOf("Zwiebel", "Knoblauchzehen", "Olivenöl"),
            match("Zwiebel und Knoblauch fein hacken und im Olivenöl glasig dünsten.", *sauce),
        )
        assertEquals(listOf("reife Tomaten"), match("Tomaten würfeln, dazugeben und 20 Minuten offen köcheln lassen.", *sauce))
        assertEquals(
            listOf("Basilikum", "Salz, Pfeffer"),
            match("Basilikum zupfen, unterrühren und mit Salz und Pfeffer abschmecken.", *sauce),
        )
    }

    @Test
    fun einzahlMehrzahlUndKurzform() {
        assertEquals(listOf("Eier"), match("Das Ei trennen.", "Eier", "Mehl"))
        assertEquals(listOf("Weizenmehl", "Rapsöl"), match("Mehl sieben und das Öl zugießen.", "Weizenmehl", "Rapsöl", "Milch"))
        assertEquals(listOf("große Zwiebel, fein gehackt"), match("Die Zwiebeln anschwitzen.", "große Zwiebel, fein gehackt"))
        assertEquals(listOf("Parmesankäse"), match("Mit dem Käse bestreuen.", "Parmesankäse", "Reis"))
    }

    @Test
    fun falscheTrefferBleibenWeg() {
        // „ein“ steckt in „Rotwein“, „Sauce“ in „Sojasauce“: beides ist hier nicht gemeint.
        assertEquals(emptyList<String>(), match("Alles in ein Glas füllen.", "Rotwein"))
        assertEquals(emptyList<String>(), match("Die Sauce aufkochen.", "Sojasauce"))
        // „Getrocknete Tomaten“: „getrocknete“ allein reicht nicht.
        assertEquals(emptyList<String>(), match("Getrocknete Kräuter zugeben.", "Getrocknete Tomaten"))
        assertEquals(emptyList<String>(), match("", "Mehl"))
    }

    @Test
    fun andereSprachen() {
        assertEquals(
            listOf("soft butter", "eggs"),
            match("Beat the butter, then add one egg.", "soft butter", "eggs", "zest of 2 lemons", language = "en"),
        )
        assertEquals(
            listOf("di riso Carnaroli", "di brodo vegetale"),
            match("Tostare il riso, poi aggiungere il brodo caldo.", "di riso Carnaroli", "di brodo vegetale", "scalogno", language = "it"),
        )
    }

    @Test
    fun zuVieleZutatenWerdenNichtAufgezaehlt() {
        val names = listOf("Mehl", "Milch", "Butter", "Zucker", "Salz", "Hefe", "Vanille", "Zimt", "Rosinen")
        assertEquals(emptyList<String>(), match(names.joinToString(", ") + " verrühren.", *names.toTypedArray()))
    }
}
