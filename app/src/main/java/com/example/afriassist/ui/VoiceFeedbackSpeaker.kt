package com.example.afriassist.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Speaks assistant answers and YES/NO confirmation prompts aloud offline using Android TTS. */
class VoiceFeedbackSpeaker(context: Context) {
    private var isReady = false
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
        }
    }

    fun speak(message: String, languageCode: String = "EN") {
        val engine = tts ?: return
        if (!isReady || message.isBlank()) return
        val locale = if (languageCode == "FR") Locale.FRENCH else Locale.US
        engine.language = locale
        engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    companion object {
        private const val UTTERANCE_ID = "afriassist_tts"
    }
}
