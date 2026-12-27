package com.example.afriassist.commands

/**
 * The "brain": reads a sentence and decides which command it is.
 * It is rule based. It only understands the rules in CommandRules.kt, not free sentences.
 */
class CommandParser {

    // Polite or speed words across English, French, Pidgin, and Fulfulde.
    private val fillerPhrases = listOf(
        "s il te plait", "s il vous plait", "peux tu", "pouvez vous", "can you", "could you",
        "right now", "tout de suite", "please", "quickly", "maintenant", "now", "vite", "stp",
        "svp", "abeg", "useni", "tino"
    )

    fun parse(sentence: String): Command {
        val text = removeFillers(normalizeText(sentence))
        return when {
            text.isEmpty() -> Command(CommandType.UNKNOWN)

            looksLikeTransfer(text) && hasMalformedAmount(sentence) ->
                Command(CommandType.UNKNOWN, text)

            else ->
                matchAmountTransfer(text)
                    ?: matchArgument(text, firstArgumentRules)
                    ?: matchPhrase(text)
                    ?: matchArgument(text, moneyRules)
                    ?: matchArgument(text, contactRules)
                    ?: matchAxis(text)
                    ?: matchArgument(text, openRules)
                    ?: Command(CommandType.UNKNOWN, text)
        }
    }

    private fun matchAmountTransfer(text: String): Command? {
        val prefixes = listOf("send ", "transfer ", "envoie ", "envoyer ")
        val matched = prefixes.firstOrNull { text.startsWith(it) } ?: return null
        val rest = text.removePrefix(matched).trim()
        val firstWord = rest.substringBefore(" ")
        return if (firstWord.toIntOrNull() != null) Command(CommandType.SEND_MONEY, rest) else null
    }

    private fun matchArgument(text: String, rules: List<ArgumentRule>): Command? =
        rules.firstNotNullOfOrNull { rule ->
            val prefix = rule.prefixes.firstOrNull { text == it || text.startsWith("$it ") }
            val argument = prefix?.let { cleanArgument(text.removePrefix(it).trim(), rule) }
            argument?.let { Command(rule.type, it) }
        }

    private fun cleanArgument(rest: String, rule: ArgumentRule): String? {
        val suffix = rule.suffixes.firstOrNull { rest == it || rest.endsWith(" $it") }
        if (suffix == null && rule.requireSuffix) return null
        val withoutSuffix = if (suffix == null) rest else rest.removeSuffix(suffix).trim()
        return if (rule.keepArticles) withoutSuffix else compactText(withoutSuffix)
    }

    private fun matchPhrase(text: String): Command? {
        val padded = " ${compactText(text)} "
        val rule = simpleRules.firstOrNull { rule -> rule.phrases.any { padded.contains(" $it ") } }
        return rule?.let { Command(it.type, if (it.keepText) text else "") }
    }

    private fun matchAxis(text: String): Command? {
        val words = compactText(text).split(" ").toSet()
        return axisRules.firstNotNullOfOrNull { rule -> decide(rule, words) }
    }

    /** A thing and exactly one direction ("flashlight" and "on") give a command. */
    private fun decide(rule: AxisRule, words: Set<String>): Command? {
        val hasThing = words.any { it in rule.objects }
        val positive = words.any { it in rule.positiveWords }
        val negative = words.any { it in rule.negativeWords }
        return when {
            !hasThing -> null
            positive && !negative -> Command(rule.positive)
            negative && !positive -> Command(rule.negative)
            else -> null
        }
    }

    private fun removeFillers(text: String): String {
        var padded = " $text "
        for (filler in fillerPhrases) {
            padded = padded.replace(" $filler ", " ")
        }
        return padded.trim().replace(Regex(" +"), " ")
    }

    private fun looksLikeTransfer(text: String): Boolean = text.startsWith("send ") ||
        text.startsWith("transfer ") ||
        text.startsWith("send money ") ||
        text.startsWith("transfer money ") ||
        text.startsWith("momo ") ||
        text.startsWith("orange money ") ||
        text.startsWith("envoie ") ||
        text.startsWith("envoyer ") ||
        text.startsWith("transfere ") ||
        text.startsWith("transferer ")

    private fun hasMalformedAmount(sentence: String): Boolean =
        Regex("""-\d+|\d+[.,]\d+""").containsMatchIn(sentence)
}
