package com.example.afriassist

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

private const val MAX_PERCENT = 100
private const val MAX_BRIGHTNESS_VALUE = 255
private const val DEFAULT_BRIGHTNESS_VALUE = 128

class BrightnessManager(context: Context) {

    private val appContext = context.applicationContext

    // Check whether AfriAssist can modify screen brightness
    fun hasPermission(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
        Settings.System.canWrite(appContext)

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

        val safePercent = percent.coerceIn(0, MAX_PERCENT)
        val brightnessValue = safePercent * MAX_BRIGHTNESS_VALUE / MAX_PERCENT

        // Switch off automatic brightness first, or some phones (HiOS, XOS) ignore the change
        Settings.System.putInt(
            appContext.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )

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
            DEFAULT_BRIGHTNESS_VALUE
        )

        return brightness * MAX_PERCENT / MAX_BRIGHTNESS_VALUE
    }
}
