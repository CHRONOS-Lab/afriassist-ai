package com.example.afriassist.ui

import com.example.afriassist.commands.Command
import com.example.afriassist.commands.CommandType

/** What the confirmation screen shows: a title, a question, and what YES and NO do. */
internal class ConfirmUi(
    val title: String,
    val question: String,
    val onYes: () -> Unit,
    val onNo: () -> Unit
)

internal fun confirmationOf(state: HomeState, text: UiText): ConfirmUi? {
    val command = state.pending
    val suggestion = state.suggestion
    return when {
        command != null -> ConfirmUi(
            title = text.confirmTitle,
            question = questionFor(command, text),
            onYes = state::confirm,
            onNo = { state.finish(text.cancelled) }
        )

        suggestion != null -> ConfirmUi(
            title = text.suggestTitle,
            question = suggestion.sentence.replaceFirstChar { it.uppercase() },
            onYes = state::acceptSuggestion,
            onNo = { state.finish(text.cancelled) }
        )

        else -> null
    }
}

private fun questionFor(command: Command, text: UiText): String {
    if (command.type == CommandType.SEND_MONEY) {
        val tokens = command.argument.trim().split(Regex("\\s+"))
        val amount = tokens.firstOrNull { it.toIntOrNull() != null }
        val ignoredWords = setOf(
            "send", "money", "transfer", "to", "for", "a", "au", "aux", "on", "via", "par",
            "with", "avec", "mtn", "momo", "orange", "om", "fcfa", "cfa", "francs"
        )
        val recipient = tokens
            .filterNot { it in ignoredWords || it.toIntOrNull() != null }
            .joinToString(" ")
            .replaceFirstChar { it.uppercase() }
        val amountText = amount?.let { "$it FCFA" } ?: "the requested amount"
        val recipientText = recipient.ifBlank { "the selected contact" }
        return "Send $amountText to $recipientText? " +
            "The phone dialer will open and you will enter your PIN."
    }

    val name = command.argument.replaceFirstChar { it.uppercase() }
    val template = if (command.type == CommandType.CALL_CONTACT) text.askCall else text.askChat
    return template.replace("%s", name)
}
