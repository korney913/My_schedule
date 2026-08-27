package com.example.myschedule.data.local.preferences

import android.content.Context

class LanguagePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("language_settings", Context.MODE_PRIVATE)

    var languageTag: String
        get() = prefs.getString("app_language", "ru") ?: "ru" // По умолчанию "ru"
        set(value) = prefs.edit().putString("app_language", value).apply()
}