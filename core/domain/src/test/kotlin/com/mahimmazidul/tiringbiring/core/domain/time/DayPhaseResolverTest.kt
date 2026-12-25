package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import java.time.LocalTime
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class DayPhaseResolverTest {

    @ParameterizedTest(name = "hour {0} resolves to {1}")
    @CsvSource(
        "0, NIGHT",
        "4, NIGHT",
        "5, DAWN",
        "8, DAWN",
        "9, MORNING",
        "11, MORNING",
        "12, AFTERNOON",
        "16, AFTERNOON",
        "17, EVENING",
        "20, EVENING",
        "21, NIGHT",
        "23, NIGHT",
    )
    fun `resolves the day phase for an hour`(hour: Int, expected: DayPhase) {
        val phase = DayPhaseResolver.resolve(LocalTime.of(hour, TRANSITION_MINUTE))

        assertThat(phase).isEqualTo(expected)
    }

    @Test
    fun `clock provider reports wall clock time in its zone`() {
        val instant = Instant.parse("2026-12-25T04:30:00Z")
        val provider = SystemClockProvider(Clock.fixed(instant, ZoneId.of("Asia/Dhaka")))

        assertThat(provider.today())
            .isEqualTo(LocalDate.of(EXPECTED_YEAR, EXPECTED_MONTH, EXPECTED_DAY))
        assertThat(provider.localTime())
            .isEqualTo(LocalTime.of(EXPECTED_LOCAL_HOUR, TRANSITION_MINUTE))
    }

    private companion object {
        const val TRANSITION_MINUTE = 30
        const val EXPECTED_YEAR = 2026
        const val EXPECTED_MONTH = 12
        const val EXPECTED_DAY = 25
        const val EXPECTED_LOCAL_HOUR = 10
    }
}
