package com.example.afriassist.ui

import android.content.Context
import androidx.core.content.edit

/** Remembers whether the user enabled Dark Theme or confirmation prompts. */
class ThemeStore(context: Context) {
    private val prefs = context.getSharedPreferences("afriassist_prefs", Context.MODE_PRIVATE)

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, false)

    fun setDarkTheme(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_DARK_THEME, enabled) }
    }

    fun isConfirmRequired(): Boolean = prefs.getBoolean(KEY_CONFIRM_REQUIRED, true)

    fun setConfirmRequired(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_CONFIRM_REQUIRED, enabled) }
    }

    companion object {
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_CONFIRM_REQUIRED = "confirm_required"
    }
}
