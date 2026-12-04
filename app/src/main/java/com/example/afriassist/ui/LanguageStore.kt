package com.example.afriassist.ui

import android.content.Context

private const val PREFS_NAME = "afriassist"
private const val KEY_LANGUAGE = "language"

/** Remembers the chosen language, even after the app is closed. */
class LanguageStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppLanguage {
        val saved = prefs.getString(KEY_LANGUAGE, null)
        return AppLanguage.entries.firstOrNull { it.name == saved } ?: AppLanguage.ENGLISH
    }

    fun save(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    }
}
