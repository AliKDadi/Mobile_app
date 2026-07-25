package com.example.studentportal

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/**
 * Stores and applies the user's chosen appearance (Light, Dark or System).
 *
 * The choice is saved in SharedPreferences so it survives closing the app,
 * and applied through AppCompatDelegate.setDefaultNightMode(), which tells
 * AppCompat which colour resource set to resolve: values/ for light,
 * values-night/ for dark.
 */
object ThemeManager {

    private const val PREFS = "theme_prefs"
    private const val KEY_MODE = "night_mode"

    /** Index positions used by the Settings dialog. */
    const val MODE_SYSTEM = 0
    const val MODE_LIGHT = 1
    const val MODE_DARK = 2

    /** Reads the saved choice, defaulting to "follow system". */
    fun getSavedMode(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_MODE, MODE_SYSTEM)

    /** Saves the choice and applies it immediately. */
    fun setMode(context: Context, mode: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_MODE, mode).apply()
        applyMode(mode)
    }

    /** Applies a mode without saving it — used at startup. */
    fun applyMode(mode: Int) {
        AppCompatDelegate.setDefaultNightMode(
            when (mode) {
                MODE_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                MODE_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
    }

    /** Applies whatever was previously saved. Called when each activity starts. */
    fun applySavedMode(context: Context) = applyMode(getSavedMode(context))
}
