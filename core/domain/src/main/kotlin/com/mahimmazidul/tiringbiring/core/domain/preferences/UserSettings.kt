package com.mahimmazidul.tiringbiring.core.domain.preferences

import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig

data class UserSettings(
    val displayName: String = DEFAULT_DISPLAY_NAME,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    /** A hue-free twin of whichever lightness is on screen; orthogonal to [themeMode]. */
    val monochrome: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val dailyQuoteHour: Int = DEFAULT_QUOTE_HOUR,
    val dailyQuoteMinute: Int = DEFAULT_QUOTE_MINUTE,
    val peopleContactCadenceDays: Int = DEFAULT_CONTACT_CADENCE_DAYS,
    val focusMinutes: Int = DEFAULT_FOCUS_MINUTES,
    val shortBreakMinutes: Int = DEFAULT_SHORT_BREAK_MINUTES,
    val longBreakMinutes: Int = DEFAULT_LONG_BREAK_MINUTES,
) {
    /** The timer reads its shape from here, so a profile survives a restart. */
    val pomodoroConfig: PomodoroConfig
        get() = PomodoroConfig(
            focusMinutes = focusMinutes,
            shortBreakMinutes = shortBreakMinutes,
            longBreakMinutes = longBreakMinutes,
            longBreakInterval = PomodoroConfig.DEFAULT_LONG_BREAK_INTERVAL,
        )

    companion object {
        const val DEFAULT_DISPLAY_NAME = ""
        const val DEFAULT_QUOTE_HOUR = 8
        const val DEFAULT_QUOTE_MINUTE = 0
        const val DEFAULT_CONTACT_CADENCE_DAYS = 30
        const val DEFAULT_FOCUS_MINUTES = PomodoroConfig.DEFAULT_FOCUS_MINUTES
        const val DEFAULT_SHORT_BREAK_MINUTES = PomodoroConfig.DEFAULT_SHORT_BREAK_MINUTES
        const val DEFAULT_LONG_BREAK_MINUTES = PomodoroConfig.DEFAULT_LONG_BREAK_MINUTES
    }
}
