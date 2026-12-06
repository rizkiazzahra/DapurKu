package com.example.dapurku

import android.app.Activity
import android.content.Context

object ThemeManager {

    private const val PREF_THEME = "PengaturanTema"
    private const val KEY_DARK_MODE = "dark_mode"

    fun isDarkMode(context: Context): Boolean {
        val prefs = context.getSharedPreferences(
            PREF_THEME,
            Context.MODE_PRIVATE
        )

        return prefs.getBoolean(KEY_DARK_MODE, false)
    }

    fun applyTheme(activity: Activity) {
        if (isDarkMode(activity)) {
            activity.setTheme(R.style.Theme_DapurKu_Dark)
        } else {
            activity.setTheme(R.style.Theme_DapurKu_Light)
        }
    }

    fun setDarkMode(context: Context, darkMode: Boolean) {
        context.getSharedPreferences(
            PREF_THEME,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean(KEY_DARK_MODE, darkMode)
            .apply()
    }
}
