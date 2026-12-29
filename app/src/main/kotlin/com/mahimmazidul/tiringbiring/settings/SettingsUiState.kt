package com.mahimmazidul.tiringbiring.settings

import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode

data class SettingsUiState(
    val displayName: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val monochrome: Boolean = false,
    val quoteHour: Int = 8,
    val quoteMinute: Int = 0,
    val contactCadenceDays: Int = 30,
    val focusMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val message: String? = null,
    val isLoading: Boolean = true,
)

sealed interface SettingsIntent {
    data class DisplayNameChanged(val value: String) : SettingsIntent

    data class ThemeChanged(val mode: ThemeMode) : SettingsIntent

    data class DynamicColorChanged(val enabled: Boolean) : SettingsIntent

    data class MonochromeChanged(val enabled: Boolean) : SettingsIntent

    data class QuoteHourChanged(val hour: Int) : SettingsIntent

    data class QuoteMinuteChanged(val minute: Int) : SettingsIntent

    data class ContactCadenceChanged(val days: Int) : SettingsIntent

    data class FocusMinutesChanged(val minutes: Int) : SettingsIntent

    data class ShortBreakMinutesChanged(val minutes: Int) : SettingsIntent

    data class ExportRequested(val uri: String) : SettingsIntent

    data class ImportRequested(val uri: String) : SettingsIntent

    /** Writes the starter week into an app that has nothing in it yet. */
    data object SeedSampleWeek : SettingsIntent

    data object MessageShown : SettingsIntent
}
