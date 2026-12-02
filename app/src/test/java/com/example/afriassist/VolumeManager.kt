
package com.example.afriassist

import android.content.Context
import android.media.AudioManager
import kotlin.math.roundToInt

class VolumeManager(context: Context) {

    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    // Increase media volume
    fun increaseVolume() {
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_RAISE,
            AudioManager.FLAG_SHOW_UI
        )
    }

    // Decrease media volume
    fun decreaseVolume() {
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_LOWER,
            AudioManager.FLAG_SHOW_UI
        )
    }

    // Get current media volume
    fun getCurrentVolume(): Int {
        return audioManager.getStreamVolume(
            AudioManager.STREAM_MUSIC
        )
    }

    // Get maximum media volume
    fun getMaxVolume(): Int {
        return audioManager.getStreamMaxVolume(
            AudioManager.STREAM_MUSIC
        )
    }

    // Set volume using a percentage (0 to 100)
    fun setVolumePercent(percent: Int) {
        val safePercent = percent.coerceIn(0, 100)

        val targetVolume = (
            safePercent * getMaxVolume() / 100.0
        ).roundToInt()

        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            targetVolume,
            AudioManager.FLAG_SHOW_UI
        )
    }
}

