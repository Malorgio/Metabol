package com.metabol.app.data.nutrition

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.core.JsonValue
import com.anthropic.models.messages.JsonOutputFormat
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.OutputConfig
import com.anthropic.models.messages.StopReason
import com.metabol.app.domain.engine.MetabolicCalculator
import com.metabol.app.domain.model.FoodCategory
import com.metabol.app.domain.model.FoodItem
import com.metabol.app.domain.model.NutritionSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

/**
 * Extração nutricional por IA (Claude, via SDK oficial da Anthropic) para alimentos que não
 * estão na base local. Usa *structured outputs* (JSON Schema estrito), então a resposta
 * sempre respeita o formato esperado.
 *
 * ⚠️ Produção: não embarque a chave da API no APK. Exponha um endpoint no seu backend que
 * faça esta chamada e aponte o app para ele (veja README).
 */
class ClaudeNutritionAnalyzer(
    apiKey: String,
    private val model: String = DEFAULT_MODEL,
) {
    private val client: AnthropicClient by lazy {
        AnthropicOkHttpClient.builder().apiKey(apiKey).build()
    }
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun extractFoods(text: String): List<FoodItem> = withContext(Dispatchers.IO) {
        val params = MessageCreateParams.builder()
            .model(model)
            .maxTokens(16000L)
            .system(SYSTEM_PROMPT)
            .outputConfig(
                OutputConfig.builder()
                    .effort(OutputConfig.Effort.LOW) // extração simples: baixo esforço = mais rápido/barato
                    .format(JsonOutputFormat.builder().schema(responseSchema()).build())
                    .build(),
            )
            // Fallback no servidor caso o modelo recuse a requisição.
            .putAdditionalHeader("anthropic-beta", "server-side-fallback-2026-07-01")
            .putAdditionalBodyProperty("fallbacks", JsonValue.from("default"))
            .addUserMessage("Refeição: $text")
            .build()

        val response = client.messages().create(params)
        if (response.stopReason().orElse(null) == StopReason.REFUSAL) return@withContext emptyList()

        val body = response.content()
            .mapNotNull { block -> block.text().orElse(null)?.text() }
            .joinToString("")
        if (body.isBlank()) return@withContext emptyList()

        json.decodeFromString(AiMealResponse.serializer(), body).foods.map { it.toFoodItem() }
    }

    companion object {
        const val DEFAULT_MODEL = "claude-opus-5-5"

        private val CATEGORIES = FoodCategory.entries.map { it.name }

        private val SYSTEM_PROMPT = """
            Você é um nutricionista especialista em alimentos brasileiros (tabela TACO/IBGE).
            Receberá a descrição em linguagem natural de uma refeição. Identifique cada alimento,
            a porção (use medidas caseiras brasileiras típicas quando não houver peso explícito)
            e retorne os valores nutricionais DA PORÇÃO consumida (não por 100 g).
            - glycemic_index: índice glicêmico (glicose = 100); 0 se o alimento não tiver carboidrato.
            - insulin_index: Food Insulin Index (Holt et al., 1997; glicose = 100). Considere que
              laticínios e whey são fortemente insulinogênicos mesmo com IG baixo, carnes moderadamente.
            - category: uma de ${CATEGORIES.joinToString(", ")}.
            Se o texto não contiver alimentos, retorne a lista vazia.
        """.trimIndent()

        private fun prop(type: String, description: String? = null): Map<String, Any> =
            buildMap {
                put("type", type)
                description?.let { put("description", it) }
            }

        fun responseSchema(): JsonOutputFormat.Schema {
            val food = mapOf(
                "type" to "object",
                "additionalProperties" to false,
                "required" to listOf(
                    "name", "portion_description", "grams", "kcal", "carbs_g", "fiber_g",
                    "protein_g", "fat_g", "glycemic_index", "insulin_index", "category", "contains_dairy",
                ),
                "properties" to mapOf(
                    "name" to prop("string", "Nome do alimento em português"),
                    "portion_description" to prop("string", "Ex.: '2 unidades', '1 xícara'"),
                    "grams" to prop("number"),
                    "kcal" to prop("number"),
                    "carbs_g" to prop("number"),
                    "fiber_g" to prop("number"),
                    "protein_g" to prop("number"),
                    "fat_g" to prop("number"),
                    "glycemic_index" to prop("integer"),
                    "insulin_index" to prop("integer"),
                    "category" to mapOf("type" to "string", "enum" to CATEGORIES),
                    "contains_dairy" to prop("boolean"),
                ),
            )
            return JsonOutputFormat.Schema.builder()
                .putAdditionalProperty("type", JsonValue.from("object"))
                .putAdditionalProperty("additionalProperties", JsonValue.from(false))
                .putAdditionalProperty("required", JsonValue.from(listOf("foods")))
                .putAdditionalProperty(
                    "properties",
                    JsonValue.from(mapOf("foods" to mapOf("type" to "array", "items" to food))),
                )
                .build()
        }
    }
}

@Serializable
internal data class AiMealResponse(val foods: List<AiFood> = emptyList())

@Serializable
internal data class AiFood(
    val name: String,
    @SerialName("portion_description") val portionDescription: String = "",
    val grams: Double = 0.0,
    val kcal: Double = 0.0,
    @SerialName("carbs_g") val carbs: Double = 0.0,
    @SerialName("fiber_g") val fiber: Double = 0.0,
    @SerialName("protein_g") val protein: Double = 0.0,
    @SerialName("fat_g") val fat: Double = 0.0,
    @SerialName("glycemic_index") val glycemicIndex: Int = 0,
    @SerialName("insulin_index") val insulinIndex: Int = -1,
    val category: String = "OTHER",
    @SerialName("contains_dairy") val containsDairy: Boolean = false,
) {
    fun toFoodItem(): FoodItem {
        val cat = FoodCategory.fromString(category)
        val gi = glycemicIndex.coerceIn(0, 110)
        val ii = if (insulinIndex in 0..200) insulinIndex else MetabolicCalculator.estimateInsulinIndex(
            kcal, (carbs - fiber).coerceAtLeast(0.0), protein, gi, cat, containsDairy,
        )
        return FoodItem(
            name = name.replaceFirstChar { it.titlecase(Locale("pt", "BR")) },
            quantityLabel = "$portionDescription (${grams.toInt()} g)",
            grams = grams, kcal = kcal, carbs = carbs, fiber = fiber, protein = protein, fat = fat,
            glycemicIndex = gi, insulinIndex = ii, category = cat,
            containsDairy = containsDairy || cat == FoodCategory.DAIRY,
            source = NutritionSource.AI,
        )
    }
}
