package com.example.afriassist.commands

import java.text.Normalizer

private val accentMarks = Regex("\\p{InCombiningDiacriticalMarks}+")
private val notLetterOrDigit = Regex("[^\\p{L}\\p{N}]+")

/**
 * Lowercases the text, removes accents and punctuation, and keeps single spaces.
 * Letters from other alphabets, such as the Fulfulde letters, are kept.
 */
fun normalizeText(input: String): String {
    val withoutAccents = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        .replace(accentMarks, "")
    return withoutAccents.replace(notLetterOrDigit, " ").trim()
}
