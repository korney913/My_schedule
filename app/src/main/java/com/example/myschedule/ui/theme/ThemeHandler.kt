package com.example.myschedule.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

class ThemeHandler(
    val isDarkTheme: Boolean,
    val onThemeChanged: (Boolean) -> Unit
)

val LocalThemeHandler = staticCompositionLocalOf {
    ThemeHandler(
        isDarkTheme = false,
        onThemeChanged = {}
    )
}