package com.example.afriassist.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.afriassist.actions.ActionExecutor
import com.example.afriassist.actions.MobileMoneyManager
import com.example.afriassist.commands.Command
import com.example.afriassist.commands.CommandParser
import com.example.afriassist.commands.CommandSuggester
import com.example.afriassist.commands.CommandType
import com.example.afriassist.commands.Suggestion

private val needsConfirmation = setOf(
    CommandType.CALL_CONTACT,
    CommandType.WHATSAPP_CHAT,
    CommandType.SEND_MONEY,
    CommandType.MOBILE_MONEY
)
private val financialCommands = setOf(CommandType.SEND_MONEY, CommandType.MOBILE_MONEY)

/** Everything the home screen remembers, including voice security and spoken feedback. */
class HomeState(
    private val parser: CommandParser,
    private val executor: ActionExecutor,
    private val store: LanguageStore,
    private val themeStore: ThemeStore? = null,
    val securityStore: VoiceSecurityStore? = null,
    private val speaker: VoiceFeedbackSpeaker? = null
) {
    private val suggester = CommandSuggester(parser)

    var language by mutableStateOf(store.load())
        private set
    var confirmRequired by mutableStateOf(themeStore?.isConfirmRequired() ?: true)
        private set
    var voiceLockEnabled by mutableStateOf(securityStore?.isVoiceLockEnabled() ?: false)
    var ownerEnrolled by mutableStateOf(securityStore?.isOwnerEnrolled() ?: false)
    var spokenFeedbackEnabled by mutableStateOf(true)
    var input by mutableStateOf("")
    var answer by mutableStateOf<String?>(null)
        private set
    var pending by mutableStateOf<Command?>(null)
        private set
    var lockedCommand by mutableStateOf<Command?>(null)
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

    fun unlockAndRun(spokenPhrase: String) {
        val command = lockedCommand ?: return
        if (securityStore?.verifySpeaker(spokenPhrase) == true) {
            lockedCommand = null
            proceedAfterSecurity(command)
        } else {
            say("Voice verification failed. Access to Mobile Money denied.")
        }
    }

    fun cancelSecurityLock() {
        lockedCommand = null
        say("Mobile Money action cancelled.")
    }

    fun send() {
        if (pending != null || suggestion != null || lockedCommand != null) return
        val command = parser.parse(input)
        if (command.type != CommandType.UNKNOWN) {
            handle(command)
        } else {
            val found = suggester.suggest(input)
            if (found == null) say(uiTextFor(language).notUnderstood) else suggestion = found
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
        say(message)
        pending = null
        suggestion = null
        lockedCommand = null
    }

    fun say(message: String) {
        answer = message
        if (spokenFeedbackEnabled) speaker?.speak(message, language.code)
    }

    private fun handle(command: Command) {
        val locked = voiceLockEnabled && ownerEnrolled && command.type in financialCommands
        if (locked) {
            lockedCommand = command
            say("Voice lock active. Speak your owner passphrase to unlock Mobile Money.")
        } else {
            proceedAfterSecurity(command)
        }
    }

    private fun proceedAfterSecurity(command: Command) {
        if (command.type == CommandType.SEND_MONEY) {
            val amount = command.argument
                .split(Regex("\\s+"))
                .firstNotNullOfOrNull { it.toIntOrNull() }
            if (amount == null || !MobileMoneyManager.isValidTransferAmount(amount)) {
                say(
                    "Enter an amount between ${MobileMoneyManager.MIN_TRANSFER_AMOUNT} and " +
                        "${MobileMoneyManager.MAX_TRANSFER_AMOUNT} FCFA."
                )
                return
            }
        }
        val confirmationRequired = confirmRequired || command.type in financialCommands
        if (confirmationRequired && command.type in needsConfirmation) {
            pending = command
            say("Confirm ${command.argument.ifBlank { command.type.name }}? Tap Yes or No.")
        } else {
            say(executor.execute(command).message)
        }
    }
}
