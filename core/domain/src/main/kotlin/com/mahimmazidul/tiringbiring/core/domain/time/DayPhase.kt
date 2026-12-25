package com.mahimmazidul.tiringbiring.core.domain.time

import java.time.LocalTime

enum class DayPhase {
    DAWN,
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT,
}

object DayPhaseResolver {

    private const val DAWN_FROM_HOUR = 5
    private const val MORNING_FROM_HOUR = 9
    private const val AFTERNOON_FROM_HOUR = 12
    private const val EVENING_FROM_HOUR = 17
    private const val NIGHT_FROM_HOUR = 21

    fun resolve(time: LocalTime): DayPhase {
        val hour = time.hour
        return when {
            hour >= NIGHT_FROM_HOUR || hour < DAWN_FROM_HOUR -> DayPhase.NIGHT
            hour >= EVENING_FROM_HOUR -> DayPhase.EVENING
            hour >= AFTERNOON_FROM_HOUR -> DayPhase.AFTERNOON
            hour >= MORNING_FROM_HOUR -> DayPhase.MORNING
            else -> DayPhase.DAWN
        }
    }
}
