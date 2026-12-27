package com.example.afriassist.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.afriassist.actions.ActionExecutor
import com.example.afriassist.commands.CommandParser

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val speaker = VoiceFeedbackSpeaker(application)

    val state = HomeState(
        parser = CommandParser(),
        executor = ActionExecutor(application),
        store = LanguageStore(application),
        themeStore = ThemeStore(application),
        securityStore = VoiceSecurityStore(application),
        speaker = speaker
    )

    override fun onCleared() {
        speaker.shutdown()
        super.onCleared()
    }
}
