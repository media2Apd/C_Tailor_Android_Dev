@file:Suppress("unused")
package com.cuso.tailor.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

enum class AppThemeMode(val storageKey: String, val label: String) {
    LIGHT("light", "Light"),
    DARK("dark", "Dark")
}

object AppThemeManager {
    private const val PREFS_NAME = "cuso_theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    var currentMode by mutableStateOf(AppThemeMode.LIGHT)
        private set

    val isDarkTheme: Boolean
        get() = currentMode == AppThemeMode.DARK

    /**
     * Loads the saved theme preference once at app startup.
     */
    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_THEME_MODE, AppThemeMode.LIGHT.storageKey)
        currentMode = if (saved == AppThemeMode.DARK.storageKey) {
            AppThemeMode.DARK
        } else {
            AppThemeMode.LIGHT
        }
    }

    /**
     * Updates the active theme immediately and saves it to SharedPreferences.
     */
    fun setThemeMode(context: Context, mode: AppThemeMode) {
        currentMode = mode
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit {
                putString(KEY_THEME_MODE, mode.storageKey)
            }
    }
}