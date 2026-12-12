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
    val name = command.argument.replaceFirstChar { it.uppercase() }
    val template = if (command.type == CommandType.CALL_CONTACT) text.askCall else text.askChat
    return template.replace("%s", name)
}
