@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.gallery

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.mahimmazidul.tiringbiring.notification.NotificationAccess
import com.mahimmazidul.tiringbiring.onboarding.OnboardingScreen
import com.mahimmazidul.tiringbiring.settings.LicencesScreen
import com.mahimmazidul.tiringbiring.settings.SettingsScreen
import com.mahimmazidul.tiringbiring.settings.SettingsUiState
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSection
import org.junit.Rule
import org.junit.Test

/**
 * The four screens that live in the application module rather than in a feature module: Settings,
 * Licences, and the three pages of onboarding.
 *
 * They were the part of the catalogue no gallery could reach — a feature module cannot depend on an
 * application — so they were the only screens in the app nobody had ever looked at in a picture.
 * They are plain composables taking state, so the module they sit in can record them itself.
 */
class AppCatalogGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun dark_settings_populated() = paparazzi.snapshot { Scene("settings.populated", light = false) }

    @Test
    fun light_settings_populated() = paparazzi.snapshot { Scene("settings.populated", light = true) }

    @Test
    fun dark_settings_message_banner() = paparazzi.snapshot {
        Scene("settings.message_banner", light = false)
    }

    @Test
    fun light_settings_message_banner() = paparazzi.snapshot {
        Scene("settings.message_banner", light = true)
    }

    @Test
    fun dark_licences_default() = paparazzi.snapshot { Scene("licences.default", light = false) }

    @Test
    fun light_licences_default() = paparazzi.snapshot { Scene("licences.default", light = true) }

    @Test
    fun dark_onboarding_welcome() = paparazzi.snapshot { Scene("onboarding.welcome", light = false) }

    @Test
    fun light_onboarding_welcome() = paparazzi.snapshot { Scene("onboarding.welcome", light = true) }

    @Test
    fun dark_onboarding_permission_allowed() = paparazzi.snapshot {
        Scene("onboarding.permission_allowed", light = false)
    }

    @Test
    fun light_onboarding_permission_allowed() = paparazzi.snapshot {
        Scene("onboarding.permission_allowed", light = true)
    }

    @Test
    fun dark_onboarding_permission_undecided() = paparazzi.snapshot {
        Scene("onboarding.permission_undecided", light = false)
    }

    @Test
    fun light_onboarding_permission_undecided() = paparazzi.snapshot {
        Scene("onboarding.permission_undecided", light = true)
    }

    @Test
    fun dark_onboarding_permission_denied() = paparazzi.snapshot {
        Scene("onboarding.permission_denied", light = false)
    }

    @Test
    fun light_onboarding_permission_denied() = paparazzi.snapshot {
        Scene("onboarding.permission_denied", light = true)
    }

    @Test
    fun dark_onboarding_purpose() = paparazzi.snapshot { Scene("onboarding.purpose", light = false) }

    @Test
    fun light_onboarding_purpose() = paparazzi.snapshot { Scene("onboarding.purpose", light = true) }

    @androidx.compose.runtime.Composable
    private fun Scene(stateId: String, light: Boolean) {
        TiringBiringTheme(
            themeMode = if (light) ThemeMode.LIGHT else ThemeMode.DARK,
            reduceMotion = true,
            section = TiringSection.TODAY,
        ) {
            when (stateId) {
                "settings.message_banner" -> Settings(
                    state = SETTINGS.copy(message = "Exported 24 tasks to a file"),
                )
                "settings.populated" -> Settings(state = SETTINGS)
                "licences.default" -> LicencesScreen(onBack = {})
                "onboarding.welcome" -> Onboarding(access = NotificationAccess.Allowed)
                "onboarding.permission_allowed" -> Onboarding(
                    access = NotificationAccess.Allowed,
                    page = PERMISSION_PAGE,
                )
                "onboarding.permission_undecided" -> Onboarding(
                    access = NotificationAccess.Askable,
                    page = PERMISSION_PAGE,
                )
                "onboarding.permission_denied" -> Onboarding(
                    access = NotificationAccess.NeedsSettings,
                    page = PERMISSION_PAGE,
                )
                else -> Onboarding(access = NotificationAccess.Allowed, page = PURPOSE_PAGE)
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun Settings(state: SettingsUiState) {
        SettingsScreen(
            uiState = state,
            onIntent = {},
            onBack = {},
            onExport = {},
            onImport = {},
            onOpenLicences = {},
        )
    }

    @androidx.compose.runtime.Composable
    private fun Onboarding(access: NotificationAccess, page: Int = 0) {
        OnboardingScreen(
            onFinish = {},
            notificationAccess = access,
            onRequestNotifications = {},
            initialPage = page,
            initialName = if (page == 0) "" else "Mahim",
        )
    }

    private companion object {
        const val PERMISSION_PAGE = 1
        const val PURPOSE_PAGE = 2

        val SETTINGS = SettingsUiState(
            displayName = "Mahim",
            themeMode = ThemeMode.DARK,
            useDynamicColor = false,
            monochrome = false,
            quoteHour = 8,
            quoteMinute = 30,
            contactCadenceDays = 30,
            focusMinutes = 25,
            shortBreakMinutes = 5,
            isLoading = false,
        )
    }
}
