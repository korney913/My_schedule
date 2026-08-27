package com.example.myschedule

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.myschedule.data.local.preferences.LanguagePreferences
import com.example.myschedule.data.local.preferences.ThemePreferences
import com.example.myschedule.presentation.MainScreen
import com.example.myschedule.ui.theme.LocalThemeHandler
import com.example.myschedule.ui.theme.MyScheduleTheme
import com.example.myschedule.ui.theme.ThemeHandler
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val lang = LanguagePreferences(newBase).languageTag
        val locale = Locale.forLanguageTag(lang)
        Locale.setDefault(locale)

        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        val localizedContext = newBase.createConfigurationContext(config)

        super.attachBaseContext(localizedContext)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themePrefs = remember { ThemePreferences(context) }
            val systemIsDark = isSystemInDarkTheme()
            var isDarkTheme by remember {
                mutableStateOf(themePrefs.isDarkTheme ?: systemIsDark)
            }
            val themeHandler = remember(isDarkTheme) {
                ThemeHandler(
                    isDarkTheme = isDarkTheme,
                    onThemeChanged = { newIsDark ->
                        isDarkTheme = newIsDark
                        themePrefs.isDarkTheme = newIsDark
                    }
                )
            }
            CompositionLocalProvider(
                LocalThemeHandler provides themeHandler
            ) {
                MyScheduleTheme(darkTheme = isDarkTheme) {
                    MainScreen()
                }
            }
        }
    }
}

