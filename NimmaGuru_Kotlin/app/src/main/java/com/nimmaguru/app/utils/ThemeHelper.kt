package com.nimmaguru.app.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/**
 * Utility to manage application theme (Light/Dark).
 */
object ThemeHelper {
    private const val THEME_PREF = "NimmaGuruThemePrefs"
    private const val IS_DARK_MODE = "is_dark_mode"

    fun applyTheme(context: Context) {
        val isDark = isDarkMode(context)
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    fun setDarkMode(context: Context, isDark: Boolean) {
        val prefs = context.getSharedPreferences(THEME_PREF, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(IS_DARK_MODE, isDark).apply()
        applyTheme(context)
    }

    fun isDarkMode(context: Context): Boolean {
        val prefs = context.getSharedPreferences(THEME_PREF, Context.MODE_PRIVATE)
        return prefs.getBoolean(IS_DARK_MODE, false)
    }
}
