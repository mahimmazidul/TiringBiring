package com.mahimmazidul.tiringbiring.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.preferences.SettingsRepository
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.domain.preferences.UserSettings
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

@Singleton
class UserSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences -> preferences.toUserSettings() }

    override suspend fun completeOnboarding(displayName: String) {
        dataStore.edit { preferences ->
            preferences[KEY_DISPLAY_NAME] = displayName.trim()
            preferences[KEY_ONBOARDING_COMPLETED] = true
        }
    }

    override suspend fun setDisplayName(displayName: String) {
        dataStore.edit { preferences ->
            preferences[KEY_DISPLAY_NAME] = displayName.trim()
        }
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = themeMode.name
        }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_DYNAMIC_COLOR] = enabled
        }
    }

    override suspend fun setMonochrome(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_MONOCHROME] = enabled
        }
    }

    override suspend fun setDailyQuoteTime(hour: Int, minute: Int) {
        dataStore.edit { preferences ->
            preferences[KEY_QUOTE_HOUR] = hour.coerceIn(MIN_HOUR, MAX_HOUR)
            preferences[KEY_QUOTE_MINUTE] = minute.coerceIn(MIN_MINUTE, MAX_MINUTE)
        }
    }

    override suspend fun setContactCadenceDays(days: Int) {
        dataStore.edit { preferences ->
            preferences[KEY_CONTACT_CADENCE_DAYS] = days.coerceIn(MIN_CADENCE_DAYS, MAX_CADENCE_DAYS)
        }
    }

    override suspend fun setTimerProfile(config: PomodoroConfig) {
        dataStore.edit { preferences ->
            preferences[KEY_FOCUS_MINUTES] = config.focusMinutes.coerceIn(MIN_FOCUS_MINUTES, MAX_FOCUS_MINUTES)
            preferences[KEY_SHORT_BREAK_MINUTES] =
                config.shortBreakMinutes.coerceIn(MIN_BREAK_MINUTES, MAX_BREAK_MINUTES)
            preferences[KEY_LONG_BREAK_MINUTES] =
                config.longBreakMinutes.coerceIn(MIN_BREAK_MINUTES, MAX_BREAK_MINUTES)
        }
    }

    private fun Preferences.toUserSettings(): UserSettings {
        val defaults = UserSettings()
        return UserSettings(
            displayName = this[KEY_DISPLAY_NAME] ?: defaults.displayName,
            themeMode = this[KEY_THEME_MODE]?.toThemeMode() ?: defaults.themeMode,
            useDynamicColor = this[KEY_DYNAMIC_COLOR] ?: defaults.useDynamicColor,
            monochrome = this[KEY_MONOCHROME] ?: defaults.monochrome,
            onboardingCompleted = this[KEY_ONBOARDING_COMPLETED] ?: defaults.onboardingCompleted,
            dailyQuoteHour = this[KEY_QUOTE_HOUR] ?: defaults.dailyQuoteHour,
            dailyQuoteMinute = this[KEY_QUOTE_MINUTE] ?: defaults.dailyQuoteMinute,
            peopleContactCadenceDays = this[KEY_CONTACT_CADENCE_DAYS] ?: defaults.peopleContactCadenceDays,
            focusMinutes = this[KEY_FOCUS_MINUTES] ?: defaults.focusMinutes,
            shortBreakMinutes = this[KEY_SHORT_BREAK_MINUTES] ?: defaults.shortBreakMinutes,
            longBreakMinutes = this[KEY_LONG_BREAK_MINUTES] ?: defaults.longBreakMinutes,
        )
    }

    private fun String.toThemeMode(): ThemeMode =
        ThemeMode.entries.firstOrNull { it.name == this } ?: ThemeMode.SYSTEM

    private companion object {
        val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_MONOCHROME = booleanPreferencesKey("monochrome")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_QUOTE_HOUR = intPreferencesKey("quote_hour")
        val KEY_QUOTE_MINUTE = intPreferencesKey("quote_minute")
        val KEY_CONTACT_CADENCE_DAYS = intPreferencesKey("contact_cadence_days")
        val KEY_FOCUS_MINUTES = intPreferencesKey("focus_minutes")
        val KEY_SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
        val KEY_LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")

        const val MIN_HOUR = 0
        const val MAX_HOUR = 23
        const val MIN_MINUTE = 0
        const val MAX_MINUTE = 59
        const val MIN_CADENCE_DAYS = 1
        const val MAX_CADENCE_DAYS = 365
        const val MIN_FOCUS_MINUTES = 5
        const val MAX_FOCUS_MINUTES = 180
        const val MIN_BREAK_MINUTES = 1
        const val MAX_BREAK_MINUTES = 60
    }
}
