package com.example.afriassist.ui

import android.content.Context
import androidx.core.content.edit
import kotlin.math.abs

data class VoiceSignature(val pitchHz: Float, val energyRms: Float)

/** Stores and verifies the owner's enrolled voice passphrase and acoustic signature for MoMo security. */
class VoiceSecurityStore(context: Context) {
    private val prefs = context.getSharedPreferences("afriassist_security", Context.MODE_PRIVATE)

    fun isVoiceLockEnabled(): Boolean = prefs.getBoolean(KEY_LOCK_ENABLED, false)

    fun setVoiceLockEnabled(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_LOCK_ENABLED, enabled) }
    }

    fun isOwnerEnrolled(): Boolean = getEnrolledPhrase().isNotBlank()

    fun getEnrolledPhrase(): String = prefs.getString(KEY_PASSPHRASE, "").orEmpty()

    fun enrollOwner(passphrase: String, signature: VoiceSignature? = null) {
        val cleanPhrase = normalizePhrase(passphrase)
        prefs.edit {
            putString(KEY_PASSPHRASE, cleanPhrase)
            putBoolean(KEY_LOCK_ENABLED, cleanPhrase.isNotBlank())
            if (signature != null) {
                putFloat(KEY_PITCH_HZ, signature.pitchHz)
                putFloat(KEY_ENERGY_RMS, signature.energyRms)
            }
        }
    }

    fun clearEnrollment() {
        prefs.edit {
            remove(KEY_PASSPHRASE)
            remove(KEY_PITCH_HZ)
            remove(KEY_ENERGY_RMS)
            putBoolean(KEY_LOCK_ENABLED, false)
        }
    }

    fun verifySpeaker(spokenPhrase: String, candidateSignature: VoiceSignature? = null): Boolean {
        val expected = getEnrolledPhrase()
        val phraseMatches = expected.isNotBlank() && normalizePhrase(spokenPhrase) == expected
        val voiceMatches = candidateSignature == null || matchesAcousticProfile(candidateSignature)
        return phraseMatches && voiceMatches
    }

    private fun matchesAcousticProfile(candidate: VoiceSignature): Boolean {
        val savedPitch = prefs.getFloat(KEY_PITCH_HZ, UNSET_METRIC)
        val savedEnergy = prefs.getFloat(KEY_ENERGY_RMS, UNSET_METRIC)
        val pitchOk = savedPitch <= 0f || abs(candidate.pitchHz - savedPitch) <= PITCH_TOLERANCE_HZ
        val energyOk =
            savedEnergy <= 0f || abs(candidate.energyRms - savedEnergy) <= ENERGY_TOLERANCE
        return pitchOk && energyOk
    }

    private fun normalizePhrase(raw: String): String =
        raw.lowercase().filter { it.isLetterOrDigit() || it.isWhitespace() }.trim()

    companion object {
        private const val KEY_LOCK_ENABLED = "voice_lock_enabled"
        private const val KEY_PASSPHRASE = "owner_passphrase"
        private const val KEY_PITCH_HZ = "owner_pitch_hz"
        private const val KEY_ENERGY_RMS = "owner_energy_rms"
        private const val UNSET_METRIC = -1f
        private const val PITCH_TOLERANCE_HZ = 45f
        private const val ENERGY_TOLERANCE = 0.35f
    }
}
