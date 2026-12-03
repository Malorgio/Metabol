package com.metabol.app.data.nutrition

import java.text.Normalizer

/** Normalização de texto em português para casamento com a base de alimentos. */
object TextNormalizer {

    private val diacritics = "\\p{InCombiningDiacriticalMarks}+".toRegex()

    fun stripAccents(text: String): String =
        diacritics.replace(Normalizer.normalize(text, Normalizer.Form.NFD), "")

    /**
     * Minúsculas, sem acentos, frações unicode convertidas, vírgula decimal virando ponto,
     * números separados de letras ("150g" → "150 g") e pontuação de separação virando " | ".
     */
    fun normalize(text: String): String {
        var t = stripAccents(text.lowercase())
            .replace("½", " 1/2 ").replace("¼", " 1/4 ").replace("¾", " 3/4 ")
        t = t.replace(Regex("(\\d),(\\d)"), "$1.$2")
        t = t.replace(Regex("(\\d)([a-z])"), "$1 $2").replace(Regex("([a-z])(\\d)"), "$1 $2")
        t = t.replace(Regex("[,;+\\n\\r]"), " | ")
        t = t.replace(Regex("[^a-z0-9./| ]"), " ")
        t = t.replace(Regex("\\.(?!\\d)"), " ")
        return t.replace(Regex("\\s+"), " ").trim()
    }

    fun tokenize(text: String): List<String> =
        normalize(text).split(' ').filter { it.isNotBlank() }

    /** Singularização simples e simétrica (aplicada ao texto e aos apelidos). */
    fun singular(token: String): String {
        if (token.length <= 3 || token.any { it.isDigit() }) return token
        return when {
            token.endsWith("oes") || token.endsWith("aes") -> token.dropLast(3) + "ao"
            token.endsWith("eis") -> token.dropLast(3) + "el"
            token.endsWith("eses") -> token.dropLast(3)
            token.endsWith("ns") -> token.dropLast(2) + "m"
            token.endsWith("res") || token.endsWith("zes") -> token.dropLast(2)
            token.endsWith("s") -> token.dropLast(1)
            else -> token
        }
    }

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(curr[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            val tmp = prev; prev = curr; curr = tmp
        }
        return prev[b.length]
    }
}
