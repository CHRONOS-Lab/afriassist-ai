package com.example.afriassist.commands

import java.text.Normalizer

private val accentMarks = Regex("\\p{InCombiningDiacriticalMarks}+")
private val notLetterOrDigit = Regex("[^\\p{L}\\p{N}]+")

// People write these as two words, or in another way. They all become one word.
private val joinedWords = listOf(
    "wi fi" to "wifi",
    "flash light" to "flashlight",
    "blue tooth" to "bluetooth",
    "whats app" to "whatsapp",
    "what s app" to "whatsapp"
)

// Small words that do not change what a command means.
private val articles = setOf(
    "the", "a", "an", "my", "le", "la", "les", "l", "un", "une", "mon", "ma", "mes", "de", "du",
    "des"
)

/**
 * Lowercases the text, removes accents and punctuation, and keeps single spaces.
 * Letters from other alphabets, such as the Fulfulde letters, are kept.
 * "Wi-Fi" and "wifi", or "flash light" and "flashlight", become the same word.
 */
fun normalizeText(input: String): String {
    val withoutAccents = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        .replace(accentMarks, "")
    val cleaned = withoutAccents.replace(notLetterOrDigit, " ").trim()
    return joinedWords.fold(cleaned) { text, (apart, together) -> text.replace(apart, together) }
}

/** Removes the small words ("the", "my", "la", "mon"...) from text that is already normalized. */
fun compactText(text: String): String =
    text.split(" ").filter { it.isNotEmpty() && it !in articles }.joinToString(" ")
