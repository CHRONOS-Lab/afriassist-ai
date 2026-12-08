package com.example.afriassist.actions

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings

private const val SWITCH_MESSAGE =
    "Android does not let apps use this switch. Please tap it yourself."

/** Commands that open a screen or an app of the phone. */
class SystemScreens(private val context: Context) {

    fun settings(): ActionResult =
        context.startScreen(Intent(Settings.ACTION_SETTINGS), "Opening the settings.")

    fun wifi(): ActionResult {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_INTERNET_CONNECTIVITY
        } else {
            Settings.ACTION_WIFI_SETTINGS
        }
        return context.startScreen(Intent(action), SWITCH_MESSAGE)
    }

    fun bluetooth(): ActionResult =
        context.startScreen(Intent(Settings.ACTION_BLUETOOTH_SETTINGS), SWITCH_MESSAGE)

    fun camera(): ActionResult {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        return context.startScreen(intent, "Opening the camera.")
    }

    fun takePhoto(): ActionResult {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        return context.startScreen(intent, "Press the button to take the photo.")
    }

    fun gallery(): ActionResult {
        val intent = Intent(Intent.ACTION_VIEW, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        return context.startScreen(intent, "Opening your photos.")
    }

    fun contacts(): ActionResult {
        val intent = Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI)
        return context.startScreen(intent, "Opening your contacts.")
    }

    fun musicApp(): ActionResult {
        val intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
        return context.startScreen(intent, "Opening the music app.")
    }
}
