package com.example.myschedule.data.local.preferences

import android.content.Context

class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("theme_settings", Context.MODE_PRIVATE)

    // null = системная тема по умолчанию, true = темная, false = светлая
    var isDarkTheme: Boolean?
        get() = when (prefs.getInt("theme_mode", -1)) {
            0 -> false
            1 -> true
            else -> null
        }
        set(value) {
            val mode = when (value) {
                false -> 0
                true -> 1
                null -> -1
            }
            prefs.edit().putInt("theme_mode", mode).apply()
        }
}