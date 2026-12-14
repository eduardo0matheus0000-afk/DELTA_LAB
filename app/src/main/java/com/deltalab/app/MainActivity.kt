package com.deltalab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.deltalab.app.core.design.DeltaTheme
import com.deltalab.app.core.navigation.DeltaApp

class MainActivity : ComponentActivity() {
    private var darkTheme by mutableStateOf(true)
    private val preferences by lazy { getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        darkTheme = preferences.getBoolean(KEY_DARK_THEME, true)
        setContent {
            DeltaTheme(darkTheme = darkTheme) {
                DeltaApp(
                    darkTheme = darkTheme,
                    onThemeChanged = { enabled ->
                        darkTheme = enabled
                        preferences.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
                    }
                )
            }
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "delta_lab_preferences"
        const val KEY_DARK_THEME = "dark_theme"
    }
}
