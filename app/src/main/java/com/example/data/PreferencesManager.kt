package com.example.data

import android.content.Context
import com.example.ui.theme.ThemeMode

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("ai_voice_prefs", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = runCatching {
            ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.DARK.name) ?: ThemeMode.DARK.name)
        }.getOrDefault(ThemeMode.DARK)
        set(value) {
            prefs.edit().putString(KEY_THEME, value.name).apply()
        }

    var defaultVoiceId: String
        get() = prefs.getString(KEY_VOICE, "Puck") ?: "Puck"
        set(value) {
            prefs.edit().putString(KEY_VOICE, value).apply()
        }

    var defaultLanguageCode: String
        get() = prefs.getString(KEY_LANGUAGE, "hi-IN") ?: "hi-IN"
        set(value) {
            prefs.edit().putString(KEY_LANGUAGE, value).apply()
        }

    private companion object {
        const val KEY_THEME = "theme_mode"
        const val KEY_VOICE = "default_voice"
        const val KEY_LANGUAGE = "default_language"
    }
}
