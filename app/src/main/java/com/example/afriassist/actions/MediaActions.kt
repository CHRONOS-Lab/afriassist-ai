package com.example.afriassist.actions

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.util.Log
import android.view.KeyEvent

private const val LOG_TAG = "AfriAssist"

/** Commands that control the sound, the music that is playing, and the flashlight. */
class MediaActions(private val context: Context) {

    fun pauseMusic(): ActionResult = pressKey(KeyEvent.KEYCODE_MEDIA_PAUSE, "Music paused.")

    fun resumeMusic(): ActionResult = pressKey(KeyEvent.KEYCODE_MEDIA_PLAY, "Playing the music.")

    fun volumeUp(): ActionResult = changeVolume(AudioManager.ADJUST_RAISE, "Volume up.")

    fun volumeDown(): ActionResult = changeVolume(AudioManager.ADJUST_LOWER, "Volume down.")

    fun mute(): ActionResult = changeVolume(AudioManager.ADJUST_MUTE, "Sound muted.")

    fun flashlight(on: Boolean): ActionResult {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        return try {
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                val characteristics = manager.getCameraCharacteristics(id)
                characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId == null) {
                ActionResult(false, "This phone has no flashlight.")
            } else {
                manager.setTorchMode(cameraId, on)
                ActionResult(true, if (on) "Flashlight on." else "Flashlight off.")
            }
        } catch (error: CameraAccessException) {
            Log.w(LOG_TAG, "Flashlight failed", error)
            ActionResult(false, "I could not use the flashlight.")
        }
    }

    private fun changeVolume(direction: Int, message: String): ActionResult {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
        return ActionResult(true, message)
    }

    private fun pressKey(keyCode: Int, message: String): ActionResult {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        return ActionResult(true, message)
    }
}
