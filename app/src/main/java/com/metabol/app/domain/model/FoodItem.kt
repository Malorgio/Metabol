package com.metabol.app.domain.model

import kotlin.math.max

/** Categoria nutricional — usada para estimar o efeito insulinogênico da proteína. */
enum class FoodCategory {
    GRAIN_STARCH, BAKERY, TUBER, LEGUME, DAIRY, MEAT, FISH, EGG, FRUIT,
    VEGETABLE, NUTS, FAT_OIL, SWEET, BEVERAGE, SUGARY_DRINK, SNACK, OTHER;

    companion object {
        fun fromString(value: String?): FoodCategory =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OTHER
    }
}

enum class NutritionSource { LOCAL_DATABASE, AI }

/**
 * Um alimento já porcionado dentro de uma refeição. Todos os valores nutricionais
 * referem-se à PORÇÃO consumida (não a 100 g).
 *
 * @param glycemicIndex Índice glicêmico (glicose = 100).
 * @param insulinIndex  Food Insulin Index (FII, Holt et al. 1997): resposta insulínica
 *                      de uma porção isoenergética (1000 kJ) relativa à glicose = 100.
 */
data class FoodItem(
    val name: String,
    val quantityLabel: String,
    val grams: Double,
    val kcal: Double,
    val carbs: Double,
    val fiber: Double,
    val protein: Double,
    val fat: Double,
    val glycemicIndex: Int,
    val insulinIndex: Int,
    val category: FoodCategory,
    val containsDairy: Boolean = category == FoodCategory.DAIRY,
    val source: NutritionSource = NutritionSource.LOCAL_DATABASE,
) {
    /** Carboidratos disponíveis (líquidos) = carboidratos totais − fibras. */
    val netCarbs: Double get() = max(0.0, carbs - fiber)

    /** Carga glicêmica do item: IG × carboidratos disponíveis / 100. */
    val glycemicLoad: Double get() = glycemicIndex * netCarbs / 100.0
}
