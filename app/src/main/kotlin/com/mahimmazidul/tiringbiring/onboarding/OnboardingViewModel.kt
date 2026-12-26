package com.mahimmazidul.tiringbiring.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahimmazidul.tiringbiring.core.domain.preferences.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    /** Finishing onboarding is the only thing that closes it; the name may be empty. */
    fun complete(displayName: String) {
        viewModelScope.launch { settingsRepository.completeOnboarding(displayName) }
    }
}
