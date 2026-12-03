package com.metabol.app.data.nutrition

import com.metabol.app.data.nutrition.TextNormalizer.singular
import com.metabol.app.domain.model.FoodItem
import com.metabol.app.domain.model.NutritionSource
import java.util.Locale

/** Um alimento reconhecido no texto, ainda ligado ao registro da base. */
data class ParsedFood(
    val food: FoodData,
    val quantity: Double,
    val unit: PortionUnit,
    val grams: Double,
    val explicitQuantity: Boolean,
) {
    val quantityLabel: String
        get() = when (unit) {
            PortionUnit.GRAM -> "${fmt(grams)} g"
            PortionUnit.ML -> "${fmt(grams)} ml"
            else -> "${fmt(quantity)} ${unit.label(quantity)} (${fmt(grams)} g)"
        }

    fun toFoodItem(): FoodItem {
        val f = grams / 100.0
        return FoodItem(
            name = food.name,
            quantityLabel = quantityLabel,
            grams = grams,
            kcal = food.kcal * f,
            carbs = food.carbs * f,
            fiber = food.fiber * f,
            protein = food.protein * f,
            fat = food.fat * f,
            glycemicIndex = food.glycemicIndex,
            insulinIndex = food.insulinIndex,
            category = food.category,
            containsDairy = food.containsDairy,
            source = NutritionSource.LOCAL_DATABASE,
        )
    }

    private fun fmt(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString()
        else String.format(Locale("pt", "BR"), "%.1f", v)
}

data class ParseResult(val foods: List<ParsedFood>, val unrecognized: List<String>)

/**
 * Analisador de linguagem natural para refeições em português.
 *
 * Exemplos suportados:
 *  - "2 pães de queijo e 1 café sem açúcar"
 *  - "arroz com feijão, 1 bife e salada"
 *  - "150g de frango, 4 colheres de sopa de arroz, meia xícara de aveia"
 *  - "1 banana grande + 1 scoop de whey com 200ml de leite"
 *  - "pão sem manteiga" (negação: manteiga não é contabilizada)
 *
 * Estratégia: tokeniza o texto, e a cada posição procura o apelido de alimento MAIS LONGO
 * (ex.: "cafe com leite" vence "cafe"; "pao de queijo" vence "pao" e "queijo"). Quantidades
 * e unidades encontradas antes do alimento ficam "pendentes" e são aplicadas a ele; peso
 * explícito depois do alimento ("arroz 150g") também é aceito.
 */
class NaturalLanguageMealParser(foods: List<FoodData> = BrazilianFoodDatabase.foods) {

    private data class Alias(val tokens: List<String>, val food: FoodData)

    private val aliases: List<Alias> = foods
        .flatMap { food ->
            (food.aliases + food.name).map { alias ->
                Alias(TextNormalizer.tokenize(alias).filter { it != "|" }.map(::singular), food)
            }
        }
        .filter { it.tokens.isNotEmpty() }
        .distinctBy { it.tokens to it.food.id }
        .sortedByDescending { it.tokens.size }

    private val singleTokenAliases = aliases.filter { it.tokens.size == 1 }

    private val numberWords = mapOf(
        "um" to 1.0, "uma" to 1.0, "meio" to 0.5, "meia" to 0.5, "dois" to 2.0, "duas" to 2.0,
        "tres" to 3.0, "quatro" to 4.0, "cinco" to 5.0, "seis" to 6.0, "sete" to 7.0,
        "oito" to 8.0, "nove" to 9.0, "dez" to 10.0, "doze" to 12.0, "duzia" to 12.0,
    )

    /** Unidades → (unidade, multiplicador para converter a quantidade). */
    private val unitWords: Map<String, Pair<PortionUnit, Double>> = mapOf(
        "g" to (PortionUnit.GRAM to 1.0), "gr" to (PortionUnit.GRAM to 1.0),
        "grama" to (PortionUnit.GRAM to 1.0), "kg" to (PortionUnit.GRAM to 1000.0),
        "quilo" to (PortionUnit.GRAM to 1000.0), "ml" to (PortionUnit.ML to 1.0),
        "l" to (PortionUnit.ML to 1000.0), "litro" to (PortionUnit.ML to 1000.0),
        "unidade" to (PortionUnit.UNIT to 1.0), "un" to (PortionUnit.UNIT to 1.0),
        "und" to (PortionUnit.UNIT to 1.0), "pote" to (PortionUnit.UNIT to 1.0),
        "barra" to (PortionUnit.UNIT to 1.0), "fatia" to (PortionUnit.SLICE to 1.0),
        "rodela" to (PortionUnit.SLICE to 1.0), "colher" to (PortionUnit.TBSP to 1.0),
        "colherada" to (PortionUnit.TBSP to 1.0), "cs" to (PortionUnit.TBSP to 1.0),
        "xicara" to (PortionUnit.CUP to 1.0), "xic" to (PortionUnit.CUP to 1.0),
        "caneca" to (PortionUnit.CUP to 1.0), "copo" to (PortionUnit.GLASS to 1.0),
        "taca" to (PortionUnit.GLASS to 1.0), "garrafa" to (PortionUnit.GLASS to 1.0),
        "concha" to (PortionUnit.LADLE to 1.0), "pedaco" to (PortionUnit.PIECE to 1.0),
        "scoop" to (PortionUnit.SCOOP to 1.0), "dose" to (PortionUnit.SCOOP to 1.0),
        "medida" to (PortionUnit.SCOOP to 1.0), "file" to (PortionUnit.FILLET to 1.0),
        "lata" to (PortionUnit.CAN to 1.0), "latinha" to (PortionUnit.CAN to 1.0),
        "porcao" to (PortionUnit.PORTION to 1.0), "prato" to (PortionUnit.PORTION to 1.0),
        "tigela" to (PortionUnit.PORTION to 1.0), "cumbuca" to (PortionUnit.PORTION to 1.0),
        "bowl" to (PortionUnit.PORTION to 1.0),
    )

    private val spoonKinds = setOf("sopa", "cha", "sobremesa", "cafe")

    private val sizeWords = mapOf(
        "grande" to 1.3, "cheia" to 1.3, "cheio" to 1.3, "generosa" to 1.3, "generoso" to 1.3,
        "pequeno" to 0.7, "pequena" to 0.7, "rasa" to 0.7, "raso" to 0.7, "mini" to 0.5,
        "medio" to 1.0, "media" to 1.0,
    )

    private val stopWords = setOf(
        "de", "do", "da", "dos", "das", "com", "e", "a", "o", "os", "as", "no", "na", "em",
        "x", "tipo", "cerca", "aprox", "aproximadamente", "mais", "ou", "menos", "meu", "minha",
        "comi", "tomei", "bebi", "almocei", "jantei", "lanchei", "hoje", "agora", "pouco",
        "para", "pra", "acompanhado", "acompanhada", "tambem",
    )

    fun parse(text: String): ParseResult {
        val raw = TextNormalizer.tokenize(text)
        val tokens = raw.map(::singular)
        val results = mutableListOf<ParsedFood>()
        val unknown = mutableListOf<String>()

        var pendingQty: Double? = null
        var pendingUnit: PortionUnit? = null
        var pendingSize = 1.0
        var negate = false
        var unknownRun = mutableListOf<String>()
        var lastFoodEnd = -1

        fun flushUnknown(consumePending: Boolean = true) {
            if (unknownRun.isNotEmpty() && !consumePending) {
                // Adjetivos entre quantidade e alimento ("2 deliciosos pães de queijo"): ignora.
                unknownRun = mutableListOf()
            } else if (unknownRun.isNotEmpty()) {
                val prefix = buildString {
                    pendingQty?.let { append(it.toString().removeSuffix(".0")).append(' ') }
                    pendingUnit?.let { append(it.label(pendingQty ?: 1.0)).append(" de ") }
                }
                unknown += (prefix + unknownRun.joinToString(" ")).trim()
                unknownRun = mutableListOf()
                pendingQty = null; pendingUnit = null; pendingSize = 1.0
            }
        }

        var i = 0
        while (i < tokens.size) {
            val tok = tokens[i]
            val rawTok = raw[i]

            if (tok == "|") {
                flushUnknown()
                pendingQty = null; pendingUnit = null; pendingSize = 1.0; negate = false
                i++; continue
            }

            // 1) Alimento (apelido mais longo primeiro)
            val match = matchAlias(tokens, i)
            if (match != null) {
                flushUnknown(consumePending = false)
                val (alias, length) = match
                i += length
                if (negate) { negate = false; continue }

                val food = alias.food
                var qty = pendingQty ?: 1.0
                var unit = pendingUnit ?: food.defaultUnit
                val explicit = pendingQty != null || pendingUnit != null

                var grams: Double
                if (!explicit) {
                    // Peso depois do alimento: "arroz 150g", "leite 200 ml"
                    val trailing = trailingWeight(raw, tokens, i)
                    if (trailing != null) {
                        qty = trailing.first; unit = trailing.second; i += trailing.third
                    }
                }
                grams = qty * food.gramsFor(unit) * pendingSize
                if (unit == PortionUnit.GRAM || unit == PortionUnit.ML) {
                    grams = qty
                }
                results += ParsedFood(food, qty, unit, grams, explicit || unit != food.defaultUnit)
                lastFoodEnd = i
                pendingQty = null; pendingUnit = null; pendingSize = 1.0
                continue
            }

            // 2) Quantidade
            val q = parseQuantity(rawTok)
            if (q != null) {
                flushUnknown()
                pendingQty = (pendingQty ?: 0.0).let { if (it > 0 && q == 0.5) it + q else q }
                i++; continue
            }

            // 3) Unidade (com "colher de sopa/chá")
            val u = unitWords[tok]
            if (u != null) {
                var unit = u.first
                var consumed = 1
                if (unit == PortionUnit.TBSP) {
                    // "colher de sopa", "colher de chá", "colher sobremesa"...
                    val next = tokens.getOrNull(i + 1)
                    val next2 = tokens.getOrNull(i + 2)
                    val kind = when {
                        next in spoonKinds -> { consumed = 2; next }
                        next == "de" && next2 in spoonKinds -> { consumed = 3; next2 }
                        else -> null
                    }
                    if (kind == "cha" || kind == "sobremesa" || kind == "cafe") unit = PortionUnit.TSP
                }
                if (unknownRun.isNotEmpty()) flushUnknown()
                pendingQty = (pendingQty ?: 1.0) * u.second
                pendingUnit = unit
                i += consumed; continue
            }

            // 4) Modificador de tamanho — antes ("uma colher cheia") ou depois ("banana grande")
            val size = sizeWords[rawTok]
            if (size != null) {
                if (lastFoodEnd == i && results.isNotEmpty()) {
                    val last = results.removeAt(results.lastIndex)
                    results += last.copy(grams = last.grams * size)
                    lastFoodEnd = i + 1
                } else {
                    pendingSize *= size
                }
                i++; continue
            }

            // 5) Negação
            if (rawTok == "sem") { negate = true; i++; continue }

            // 6) Palavras de ligação e desconhecidas
            if (rawTok in stopWords || tok in stopWords) {
                if (lastFoodEnd == i) lastFoodEnd = i + 1
                i++; continue
            }
            negate = false
            unknownRun += rawTok
            i++
        }
        flushUnknown()
        return ParseResult(results, unknown)
    }

    private fun matchAlias(tokens: List<String>, start: Int): Pair<Alias, Int>? {
        for (alias in aliases) {
            val n = alias.tokens.size
            if (start + n > tokens.size) continue
            var ok = true
            for (k in 0 until n) {
                if (tokens[start + k] != alias.tokens[k]) { ok = false; break }
            }
            if (ok) return alias to n
        }
        // Tolerância a erros de digitação em palavras longas ("banan", "fejao")
        val tok = tokens[start]
        if (tok.length >= 5 && tok !in unitWords && tok !in stopWords) {
            singleTokenAliases
                .filter { it.tokens[0].length >= 5 }
                .firstOrNull { TextNormalizer.levenshtein(it.tokens[0], tok) <= 1 }
                ?.let { return it to 1 }
        }
        return null
    }

    /** Retorna (quantidade, unidade, tokens consumidos) para "150 g" / "200 ml" logo após o alimento. */
    private fun trailingWeight(raw: List<String>, tokens: List<String>, start: Int): Triple<Double, PortionUnit, Int>? {
        var idx = start
        if (tokens.getOrNull(idx) == "de" || tokens.getOrNull(idx) == "com") idx++
        val q = raw.getOrNull(idx)?.let(::parseQuantity) ?: return null
        val u = tokens.getOrNull(idx + 1)?.let { unitWords[it] } ?: return null
        if (u.first != PortionUnit.GRAM && u.first != PortionUnit.ML) return null
        // Não roubar a quantidade do próximo alimento: "arroz 2 g" ok, "arroz 2 ovos" não chega aqui.
        return Triple(q * u.second, u.first, idx + 2 - start)
    }

    private fun parseQuantity(token: String): Double? {
        numberWords[token]?.let { return it }
        token.toDoubleOrNull()?.let { return if (it > 0) it else null }
        val frac = Regex("^(\\d+)/(\\d+)$").find(token)
        if (frac != null) {
            val (a, b) = frac.destructured
            val den = b.toDouble()
            if (den > 0) return a.toDouble() / den
        }
        return null
    }
}
