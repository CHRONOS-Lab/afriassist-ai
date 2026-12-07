package com.example.afriassist.commands

/**
 * The "brain": reads a sentence and decides which command it is.
 * It is rule based. It only understands the fixed phrases below, not free sentences.
 * Phrases are written without accents, because the text is normalized first.
 */
class CommandParser {

    private data class ArgumentRule(
        val type: CommandType,
        val prefixes: List<String>,
        val suffixes: List<String> = emptyList(),
        val keepArticles: Boolean = false
    )

    // Longest prefix first, so "search for" is tried before "search".
    private val argumentRules = listOf(
        ArgumentRule(
            type = CommandType.WHATSAPP_CHAT,
            prefixes = listOf(
                "envoie un message a",
                "write to",
                "message",
                "ecris a",
                "ecrire a",
                "text"
            ),
            suffixes = listOf("on whatsapp", "sur whatsapp")
        ),
        ArgumentRule(
            type = CommandType.OPEN_APP,
            prefixes = listOf("open", "launch", "start", "ouvre", "ouvrir", "lance", "lancer")
        ),
        ArgumentRule(
            type = CommandType.SEARCH_WEB,
            prefixes = listOf(
                "search for",
                "look up",
                "search",
                "google",
                "cherche",
                "recherche",
                "rechercher"
            ),
            keepArticles = true
        ),
        ArgumentRule(
            type = CommandType.CALL_CONTACT,
            prefixes = listOf("telephoner a", "telephone a", "call", "phone", "appelle", "appeler")
        )
    )

    private val simpleRules = listOf(
        CommandType.BRIGHTNESS_UP to listOf(
            "increase brightness",
            "brightness up",
            "more brightness",
            "brighter",
            "augmente luminosite",
            "plus de luminosite",
            "plus lumineux"
        ),
        CommandType.BRIGHTNESS_DOWN to listOf(
            "reduce brightness",
            "decrease brightness",
            "lower brightness",
            "brightness down",
            "dim screen",
            "baisse luminosite",
            "diminue luminosite",
            "reduis luminosite",
            "moins lumineux"
        ),
        CommandType.VOLUME_UP to listOf(
            "volume up",
            "turn up volume",
            "increase volume",
            "louder",
            "augmente volume",
            "monte volume",
            "monte son",
            "plus fort"
        ),
        CommandType.VOLUME_DOWN to listOf(
            "volume down",
            "turn down volume",
            "lower volume",
            "decrease volume",
            "reduce volume",
            "quieter",
            "baisse volume",
            "baisse son",
            "moins fort"
        ),
        CommandType.MUTE to listOf("mute", "silence", "coupe son", "mets en silence"),
        CommandType.HELP to listOf("help", "what can i say", "aide", "que puis je dire")
    )

    // Polite or speed words that do not change the meaning ("appelle vite maman").
    private val fillerPhrases = listOf(
        "s il te plait",
        "s il vous plait",
        "peux tu",
        "pouvez vous",
        "can you",
        "could you",
        "please",
        "quickly",
        "maintenant",
        "now",
        "vite",
        "stp",
        "svp"
    )

    private val articles = setOf(
        "the",
        "a",
        "an",
        "my",
        "le",
        "la",
        "les",
        "l",
        "un",
        "une",
        "mon",
        "ma",
        "mes",
        "de",
        "du",
        "des"
    )

    fun parse(sentence: String): Command {
        val text = removeFillers(normalizeText(sentence))
        if (text.isEmpty()) return Command(CommandType.UNKNOWN)

        val padded = " ${withoutArticles(text)} "
        return matchArgumentRule(text)
            ?: simpleRules.firstOrNull { (_, phrases) -> phrases.any { padded.contains(" $it ") } }
                ?.let { (type, _) -> Command(type) }
            ?: Command(CommandType.UNKNOWN, text)
    }

    private fun matchArgumentRule(text: String): Command? =
        argumentRules.firstNotNullOfOrNull { rule ->
            rule.prefixes
                .firstOrNull { text == it || text.startsWith("$it ") }
                ?.let { prefix ->
                    Command(rule.type, cleanArgument(text.removePrefix(prefix), rule))
                }
        }

    private fun cleanArgument(raw: String, rule: ArgumentRule): String {
        val trimmed = raw.trim()
        val suffix = rule.suffixes.firstOrNull { trimmed == it || trimmed.endsWith(" $it") }
        val withoutSuffix = if (suffix == null) trimmed else trimmed.removeSuffix(suffix).trim()
        return if (rule.keepArticles) withoutSuffix else withoutArticles(withoutSuffix)
    }

    private fun removeFillers(text: String): String {
        var padded = " $text "
        for (filler in fillerPhrases) {
            padded = padded.replace(" $filler ", " ")
        }
        return padded.trim().replace(Regex(" +"), " ")
    }

    private fun withoutArticles(text: String): String =
        text.split(" ").filter { it.isNotEmpty() && it !in articles }.joinToString(" ")
}
