package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.mahimmazidul.tiringbiring.core.domain.preferences.SettingsRepository
import com.mahimmazidul.tiringbiring.core.domain.preferences.UserSettings
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveUserSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<UserSettings> = settingsRepository.settings
}
