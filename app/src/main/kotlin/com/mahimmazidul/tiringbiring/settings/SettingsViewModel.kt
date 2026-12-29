package com.mahimmazidul.tiringbiring.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.backup.BackupRepository
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.BackupSummary
import com.mahimmazidul.tiringbiring.core.domain.preferences.SettingsRepository
import com.mahimmazidul.tiringbiring.core.domain.usecase.SeedSampleWeekUseCase
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val backupRepository: BackupRepository,
    private val seedSampleWeek: SeedSampleWeekUseCase,
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        message,
    ) { settings, currentMessage ->
        SettingsUiState(
            displayName = settings.displayName,
            themeMode = settings.themeMode,
            useDynamicColor = settings.useDynamicColor,
            monochrome = settings.monochrome,
            quoteHour = settings.dailyQuoteHour,
            quoteMinute = settings.dailyQuoteMinute,
            contactCadenceDays = settings.peopleContactCadenceDays,
            focusMinutes = settings.focusMinutes,
            shortBreakMinutes = settings.shortBreakMinutes,
            message = currentMessage,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SettingsUiState(),
    )

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.DisplayNameChanged -> update { setDisplayName(intent.value) }
            is SettingsIntent.ThemeChanged -> update { setThemeMode(intent.mode) }
            is SettingsIntent.DynamicColorChanged -> update { setDynamicColor(intent.enabled) }
            is SettingsIntent.MonochromeChanged -> update { settingsRepository.setMonochrome(intent.enabled) }
            is SettingsIntent.QuoteHourChanged ->
                update { settingsRepository.setDailyQuoteTime(intent.hour, uiState.value.quoteMinute) }
            is SettingsIntent.QuoteMinuteChanged ->
                update { settingsRepository.setDailyQuoteTime(uiState.value.quoteHour, intent.minute) }
            is SettingsIntent.ContactCadenceChanged -> update { setContactCadenceDays(intent.days) }
            is SettingsIntent.FocusMinutesChanged -> update { setFocusMinutes(intent.minutes) }
            is SettingsIntent.ShortBreakMinutesChanged -> update { setShortBreakMinutes(intent.minutes) }
            is SettingsIntent.ExportRequested -> export(intent.uri)
            is SettingsIntent.ImportRequested -> importBackup(intent.uri)
            SettingsIntent.SeedSampleWeek -> seedSample()
            SettingsIntent.MessageShown -> message.value = null
        }
    }

    private fun update(action: suspend () -> Unit) {
        viewModelScope.launch { action() }
    }

    private fun export(uri: String) {
        viewModelScope.launch {
            message.value = backupRepository.export(uri).fold(
                onSuccess = { summary -> summary.exportMessage() },
                onFailure = { throwable -> "Export failed: ${throwable.message}" },
            )
        }
    }

    /** Fills an empty app with a week that already looks used. See [SeedSampleWeekUseCase]. */
    private fun seedSample() {
        viewModelScope.launch {
            val written = seedSampleWeek()
            message.value = if (written > 0) {
                "Wrote $written rows to start from."
            } else {
                "There are already tasks or people here, so nothing was written."
            }
        }
    }

    private fun importBackup(uri: String) {
        viewModelScope.launch {
            message.value = backupRepository.import(uri).fold(
                onSuccess = { summary -> summary.importMessage() },
                onFailure = { throwable -> "Import failed: ${throwable.message}" },
            )
        }
    }

    private fun BackupSummary.exportMessage(): String =
        "Export wrote $total rows ($tasks tasks, $projects projects, $tags tags, $habits habits)."

    private fun BackupSummary.importMessage(): String =
        "Import merged $total rows ($tasks tasks, $projects projects, $tags tags, $habits habits)."

    private suspend fun setDisplayName(value: String) {
        if (value.length <= MAX_NAME_LENGTH) settingsRepository.setDisplayName(value)
    }

    private suspend fun setThemeMode(mode: ThemeMode) {
        settingsRepository.setThemeMode(mode)
    }

    private suspend fun setDynamicColor(enabled: Boolean) {
        settingsRepository.setDynamicColor(enabled)
    }

    private suspend fun setContactCadenceDays(days: Int) {
        settingsRepository.setContactCadenceDays(days)
    }

    private suspend fun setFocusMinutes(minutes: Int) {
        settingsRepository.setTimerProfile(currentProfile().copy(focusMinutes = minutes))
    }

    private suspend fun setShortBreakMinutes(minutes: Int) {
        settingsRepository.setTimerProfile(currentProfile().copy(shortBreakMinutes = minutes))
    }

    private fun currentProfile(): PomodoroConfig = PomodoroConfig(
        focusMinutes = uiState.value.focusMinutes,
        shortBreakMinutes = uiState.value.shortBreakMinutes,
        longBreakMinutes = PomodoroConfig.DEFAULT_LONG_BREAK_MINUTES,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MAX_NAME_LENGTH = 40
    }
}
