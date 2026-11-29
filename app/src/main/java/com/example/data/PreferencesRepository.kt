package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.snapSpendDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "snapspend_preferences"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val LANGUAGE = stringPreferencesKey("language")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val FRONT_FLASH_TONE = stringPreferencesKey("front_flash_tone")
        val HIDE_FRONT_FLASH_WARNING = booleanPreferencesKey("hide_front_flash_warning")
    }

    val userSettings: Flow<UserSettings> = context.snapSpendDataStore.data.map { prefs ->
        UserSettings(
            userName = prefs[Keys.USER_NAME].orEmpty(),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            accent = AccentOption.fromKey(prefs[Keys.ACCENT_COLOR]),
            frontFlashTone = FrontFlashTone.fromKey(prefs[Keys.FRONT_FLASH_TONE]),
            hideFrontFlashWarning = prefs[Keys.HIDE_FRONT_FLASH_WARNING] ?: false,
            isLoaded = true
        )
    }

    suspend fun setUserName(name: String) {
        val trimmed = name.trim()
        context.snapSpendDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = trimmed
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.snapSpendDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.snapSpendDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = isDark
        }
    }

    suspend fun setAccent(accent: AccentOption) {
        context.snapSpendDataStore.edit { prefs ->
            prefs[Keys.ACCENT_COLOR] = accent.key
        }
    }

    suspend fun setFrontFlashTone(tone: FrontFlashTone) {
        context.snapSpendDataStore.edit { prefs ->
            prefs[Keys.FRONT_FLASH_TONE] = tone.key
        }
    }

    suspend fun setHideFrontFlashWarning(hide: Boolean) {
        context.snapSpendDataStore.edit { prefs ->
            prefs[Keys.HIDE_FRONT_FLASH_WARNING] = hide
        }
    }
}
