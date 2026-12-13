package com.example.afriassist.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.afriassist.actions.ActionExecutor
import com.example.afriassist.commands.Command
import com.example.afriassist.commands.CommandParser
import com.example.afriassist.commands.CommandSuggester
import com.example.afriassist.commands.CommandType
import com.example.afriassist.commands.Suggestion

/** Commands that can ask for a YES before they run, because they call or write to a person. */
private val needsConfirmation = setOf(CommandType.CALL_CONTACT, CommandType.WHATSAPP_CHAT)

/** Everything the home screen remembers, and what happens when the user taps something. */
class HomeState(
    private val parser: CommandParser,
    private val executor: ActionExecutor,
    private val store: LanguageStore,
    private val themeStore: ThemeStore? = null
) {
    private val suggester = CommandSuggester(parser)

    var language by mutableStateOf(store.load())
        private set
    var confirmRequired by mutableStateOf(themeStore?.isConfirmRequired() ?: true)
        private set
    var input by mutableStateOf("")
    var answer by mutableStateOf<String?>(null)
        private set
    var pending by mutableStateOf<Command?>(null)
        private set
    var suggestion by mutableStateOf<Suggestion?>(null)
        private set

    fun chooseLanguage(chosen: AppLanguage) {
        language = chosen
        store.save(chosen)
    }

    fun setConfirmBeforeActions(enabled: Boolean) {
        confirmRequired = enabled
        themeStore?.setConfirmRequired(enabled)
    }

    fun send() {
        if (pending != null || suggestion != null) return
        val command = parser.parse(input)
        if (command.type != CommandType.UNKNOWN) {
            handle(command)
        } else {
            val found = suggester.suggest(input)
            if (found == null) answer = uiTextFor(language).notUnderstood else suggestion = found
        }
    }

    fun acceptSuggestion() {
        val found = suggestion ?: return
        suggestion = null
        handle(found.command)
    }

    fun confirm() {
        val command = pending ?: return
        finish(executor.execute(command).message)
    }

    fun finish(message: String) {
        answer = message
        pending = null
        suggestion = null
    }

    fun say(message: String) {
        answer = message
    }

    private fun handle(command: Command) {
        val shouldConfirm = confirmRequired &&
            command.type in needsConfirmation &&
            command.argument.isNotBlank()
        if (shouldConfirm) {
            pending = command
        } else {
            answer = executor.execute(command).message
        }
    }
}
