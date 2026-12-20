package com.nikitazernyshkin.kernix

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import java.util.Locale

object AppSettings {
    enum class Language {
        SYSTEM, RUSSIAN, ENGLISH;

        val labelRes: Int
            get() = when (this) {
                SYSTEM -> R.string.settings_language_system
                RUSSIAN -> R.string.settings_language_russian
                ENGLISH -> R.string.settings_language_english
            }
    }

    enum class NavigationStyle {
        CLASSIC, SLIM, FLOATING;

        val labelRes: Int
            get() = when (this) {
                CLASSIC -> R.string.settings_nav_classic
                SLIM -> R.string.settings_nav_slim
                FLOATING -> R.string.settings_nav_floating
            }
    }

    private const val PREFS_NAME = "kernix_settings"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_NAVIGATION_STYLE = "navigation_style"

    private lateinit var preferences: SharedPreferences
    private val languageState = mutableStateOf(Language.SYSTEM)
    private val navigationStyleState = mutableStateOf(NavigationStyle.FLOATING)

    var language: Language
        get() = languageState.value
        set(value) {
            languageState.value = value
            preferences.edit().putString(KEY_LANGUAGE, value.name).apply()
        }

    var navigationStyle: NavigationStyle
        get() = navigationStyleState.value
        set(value) {
            navigationStyleState.value = value
            preferences.edit().putString(KEY_NAVIGATION_STYLE, value.name).apply()
        }

    fun init(context: Context) {
        preferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedLanguage = preferences.getString(KEY_LANGUAGE, Language.SYSTEM.name)
        languageState.value = Language.entries.firstOrNull { it.name == savedLanguage } ?: Language.SYSTEM
        val savedStyle = preferences.getString(KEY_NAVIGATION_STYLE, NavigationStyle.FLOATING.name)
        navigationStyleState.value =
            NavigationStyle.entries.firstOrNull { it.name == savedStyle } ?: NavigationStyle.FLOATING
    }

    fun applyLocale(context: Context) {
        val locale =
            when (language) {
                Language.SYSTEM -> Locale.getDefault()
                Language.RUSSIAN -> Locale.forLanguageTag("ru")
                Language.ENGLISH -> Locale.forLanguageTag("en")
            }
        Locale.setDefault(locale)
        @Suppress("DEPRECATION")
        context.resources.updateConfiguration(
            context.resources.configuration.apply { setLocale(locale) },
            context.resources.displayMetrics,
        )
    }
}