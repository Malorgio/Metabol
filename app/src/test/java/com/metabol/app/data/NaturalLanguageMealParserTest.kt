package com.metabol.app.data

import com.metabol.app.data.nutrition.NaturalLanguageMealParser
import com.metabol.app.data.nutrition.PortionUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NaturalLanguageMealParserTest {

    private val parser = NaturalLanguageMealParser()

    @Test
    fun `pao de queijo e cafe sem acucar`() {
        val r = parser.parse("2 pães de queijo e 1 café sem açúcar")
        assertEquals(listOf("pao_queijo", "cafe"), r.foods.map { it.food.id })
        assertEquals(50.0, r.foods[0].grams, 0.01)
        assertEquals(50.0, r.foods[1].grams, 0.01)
        assertTrue(r.unrecognized.isEmpty())
    }

    @Test
    fun `longest alias wins`() {
        val r = parser.parse("café com leite, pão francês com manteiga")
        assertEquals(listOf("cafe_leite", "pao_frances", "manteiga"), r.foods.map { it.food.id })
    }

    @Test
    fun `units grams and spoons`() {
        val r = parser.parse("150g de frango, 4 colheres de sopa de arroz e meia xícara de aveia; 1 colher de chá de açúcar")
        assertEquals(listOf("frango", "arroz_branco", "aveia", "acucar"), r.foods.map { it.food.id })
        assertEquals(150.0, r.foods[0].grams, 0.01)
        assertEquals(100.0, r.foods[1].grams, 0.01)
        assertEquals(40.0, r.foods[2].grams, 0.01)
        assertEquals(PortionUnit.TSP, r.foods[3].unit)
        assertEquals(5.0, r.foods[3].grams, 0.01)
    }

    @Test
    fun `trailing weight size modifiers and plurals`() {
        val r = parser.parse("arroz 200g + 1 banana grande + 2 pães franceses")
        assertEquals(200.0, r.foods[0].grams, 0.01)
        assertEquals(91.0, r.foods[1].grams, 0.01)
        assertEquals("pao_frances", r.foods[2].food.id)
        assertEquals(100.0, r.foods[2].grams, 0.01)
    }

    @Test
    fun `negation and unknown fragments`() {
        val r = parser.parse("tapioca sem manteiga, 3 jabuticabas")
        assertEquals(listOf("tapioca"), r.foods.map { it.food.id })
        assertEquals(listOf("3 jabuticabas"), r.unrecognized)
    }

    @Test
    fun `typo tolerance and number words`() {
        val r = parser.parse("duas bananna e um ovo frito")
        assertEquals(listOf("banana", "ovo_frito"), r.foods.map { it.food.id })
        assertEquals(140.0, r.foods[0].grams, 0.01)
    }
}
