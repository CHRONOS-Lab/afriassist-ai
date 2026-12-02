
package com.example.afriassist

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

class BrightnessManager(context: Context) {

    private val appContext = context.applicationContext

    // Check whether AfriAssist can modify screen brightness
    fun hasPermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
                Settings.System.canWrite(appContext)
    }

    // Open Android settings to request permission
    fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            !hasPermission()
        ) {
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${appContext.packageName}")
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        }
    }

    // Set brightness from 0 to 100 percent
    fun setBrightness(percent: Int): Boolean {
        if (!hasPermission()) return false

        val safePercent = percent.coerceIn(0, 100)
        val brightnessValue = safePercent * 255 / 100

        return Settings.System.putInt(
            appContext.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            brightnessValue
        )
    }

    // Read current brightness percentage
    fun getBrightnessPercent(): Int {
        val brightness = Settings.System.getInt(
            appContext.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            128
        )

        return brightness * 100 / 255
    }
}

