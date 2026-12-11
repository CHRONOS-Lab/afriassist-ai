package com.example.afriassist.commands

private const val MIN_WORD_LENGTH = 3
private const val MAX_TRIES = 60
private const val LONG_WORD_LENGTH = 7
private const val MIN_SIMILARITY = 0.6
private const val MIN_SHARED_WORDS = 2

/** A command we think the user meant, and the sentence to show: "Did you mean...?". */
data class Suggestion(val sentence: String, val command: Command)

/**
 * Helps when a sentence is not understood. It fixes small typing mistakes ("flaslight"),
 * or finds the known phrase that shares the most words with what was typed.
 */
class CommandSuggester(private val parser: CommandParser) {

    // Every word of every rule. A typed word that is close to one of them can be fixed.
    private val vocabulary: Set<String> = buildSet {
        simpleRules.forEach { rule -> rule.phrases.forEach { addAll(it.split(" ")) } }
        (firstArgumentRules + contactRules + openRules).forEach { rule ->
            rule.prefixes.forEach { addAll(it.split(" ")) }
        }
        axisRules.forEach { rule ->
            addAll(rule.objects)
            addAll(rule.positiveWords)
            addAll(rule.negativeWords)
        }
    }

    fun suggest(sentence: String): Suggestion? = fixTypos(sentence) ?: closestPhrase(sentence)

    private fun fixTypos(sentence: String): Suggestion? {
        val words = compactText(normalizeText(sentence)).split(" ").filter { it.isNotEmpty() }
        val original = words.joinToString(" ")
        return combinations(words.map { candidates(it) })
            .take(MAX_TRIES)
            .map { it.joinToString(" ") }
            .filter { it != original }
            .firstNotNullOfOrNull { corrected ->
                val command = parser.parse(corrected)
                if (command.type == CommandType.UNKNOWN) null else Suggestion(corrected, command)
            }
    }

    /** The word itself, or the known words that are one or two typing mistakes away from it. */
    private fun candidates(word: String): List<String> {
        val fixable = word !in vocabulary &&
            word.length >= MIN_WORD_LENGTH &&
            !word.all { it.isDigit() }
        if (!fixable) return listOf(word)

        val allowed = if (word.length >= LONG_WORD_LENGTH) 2 else 1
        val close = vocabulary
            .map { it to editDistance(word, it) }
            .filter { (_, distance) -> distance <= allowed }
        val best = close.minOfOrNull { (_, distance) -> distance }
        return if (best == null) {
            listOf(word)
        } else {
            close.filter { (_, distance) -> distance == best }.map { it.first }.sorted()
        }
    }

    /** Every way to pick one word from each list, as a lazy sequence. */
    private fun combinations(options: List<List<String>>): Sequence<List<String>> =
        options.fold(sequenceOf(emptyList())) { sofar, choices ->
            sofar.flatMap { prefix -> choices.asSequence().map { prefix + it } }
        }

    private fun closestPhrase(sentence: String): Suggestion? {
        val typed = compactText(normalizeText(sentence)).split(" ").filter { it.isNotEmpty() }
        val typedWords = typed.toSet()
        val scored = simpleRules.flatMap { rule ->
            rule.displayPhrases.zip(rule.phrases).map { (shown, compact) ->
                Triple(rule, shown, similarity(typedWords, compact.split(" ").toSet()))
            }
        }
        val best = scored.maxOfOrNull { it.third } ?: 0.0
        val top = scored.filter { it.third == best }
        // Two different commands equally close (for example "on" and "off"): do not guess.
        val isClear = top.map { it.first.type }.toSet().size == 1
        return if (best >= MIN_SIMILARITY && isClear) {
            top.first().let { (rule, shown, _) -> Suggestion(shown, Command(rule.type)) }
        } else {
            null
        }
    }

    /** How alike two sets of words are, from 0 to 1. Zero when fewer than 2 words are shared. */
    private fun similarity(typed: Set<String>, phrase: Set<String>): Double {
        val shared = typed.intersect(phrase).size
        if (shared < MIN_SHARED_WORDS) return 0.0
        return 2.0 * shared / (typed.size + phrase.size)
    }

    private fun editDistance(first: String, second: String): Int {
        var previous = IntArray(second.length + 1) { it }
        for (i in 1..first.length) {
            val current = IntArray(second.length + 1)
            current[0] = i
            for (j in 1..second.length) {
                val cost = if (first[i - 1] == second[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            previous = current
        }
        return previous[second.length]
    }
}
