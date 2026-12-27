package com.mahimmazidul.tiringbiring.core.domain.preferences

import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun completeOnboarding(displayName: String)

    suspend fun setDisplayName(displayName: String)

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setMonochrome(enabled: Boolean)

    suspend fun setDailyQuoteTime(hour: Int, minute: Int)

    suspend fun setContactCadenceDays(days: Int)

    suspend fun setTimerProfile(config: PomodoroConfig)
}
