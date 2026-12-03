package com.metabol.app.data.nutrition

import com.metabol.app.domain.model.FoodCategory

/** Unidades caseiras reconhecidas no texto livre. */
enum class PortionUnit(val singular: String, val plural: String, val genericGrams: Double) {
    GRAM("g", "g", 1.0),
    ML("ml", "ml", 1.0),
    UNIT("unidade", "unidades", 50.0),
    SLICE("fatia", "fatias", 25.0),
    TBSP("colher de sopa", "colheres de sopa", 15.0),
    TSP("colher de chá", "colheres de chá", 5.0),
    CUP("xícara", "xícaras", 160.0),
    GLASS("copo", "copos", 200.0),
    LADLE("concha", "conchas", 100.0),
    PIECE("pedaço", "pedaços", 50.0),
    SCOOP("scoop", "scoops", 30.0),
    FILLET("filé", "filés", 120.0),
    CAN("lata", "latas", 350.0),
    PORTION("porção", "porções", 100.0);

    fun label(quantity: Double): String = if (quantity > 1.0) plural else singular
}

/**
 * Registro da base local — valores por 100 g (ou 100 ml).
 *
 * Fontes: TACO/UNICAMP (composição), International Tables of GI (Atkinson et al., 2021)
 * e Food Insulin Index (Holt et al., 1997; Bell, 2014). Valores marcados como estimados
 * em [estimated] foram aproximados por similaridade de composição.
 */
data class FoodData(
    val id: String,
    val name: String,
    val aliases: List<String>,
    val kcal: Double,
    val carbs: Double,
    val fiber: Double,
    val protein: Double,
    val fat: Double,
    val glycemicIndex: Int,
    val insulinIndex: Int,
    val category: FoodCategory,
    val defaultUnit: PortionUnit,
    val unitGrams: Map<PortionUnit, Double>,
    val containsDairy: Boolean = category == FoodCategory.DAIRY,
    val estimated: Boolean = false,
) {
    fun gramsFor(unit: PortionUnit): Double = when (unit) {
        PortionUnit.GRAM, PortionUnit.ML -> 1.0
        else -> unitGrams[unit] ?: unit.genericGrams
    }
}
