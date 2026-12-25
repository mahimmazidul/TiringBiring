package com.mahimmazidul.tiringbiring.core.domain.preferences

data class UserSettings(
    val displayName: String = DEFAULT_DISPLAY_NAME,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val dailyQuoteHour: Int = DEFAULT_QUOTE_HOUR,
    val dailyQuoteMinute: Int = DEFAULT_QUOTE_MINUTE,
    val peopleContactCadenceDays: Int = DEFAULT_CONTACT_CADENCE_DAYS,
) {
    companion object {
        const val DEFAULT_DISPLAY_NAME = ""
        const val DEFAULT_QUOTE_HOUR = 8
        const val DEFAULT_QUOTE_MINUTE = 0
        const val DEFAULT_CONTACT_CADENCE_DAYS = 30
    }
}
