@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import java.time.LocalDate
import java.time.MonthDay
import org.junit.jupiter.api.Test

class BirthdayEngineTest {

    private val today = LocalDate.of(2026, 12, 25)

    @Test
    fun `a birthday later this year stays in this year`() {
        val next = BirthdayEngine.nextOccurrence(MonthDay.of(12, 31), today)

        assertThat(next).isEqualTo(LocalDate.of(2026, 12, 31))
        assertThat(BirthdayEngine.daysUntil(MonthDay.of(12, 31), today)).isEqualTo(6)
    }

    @Test
    fun `a birthday already gone rolls over to next year`() {
        val next = BirthdayEngine.nextOccurrence(MonthDay.of(1, 9), today)

        assertThat(next).isEqualTo(LocalDate.of(2027, 1, 9))
        assertThat(BirthdayEngine.daysUntil(MonthDay.of(1, 9), today)).isEqualTo(15)
    }

    @Test
    fun `a birthday today is zero days away`() {
        val birthday = MonthDay.of(12, 25)

        assertThat(BirthdayEngine.daysUntil(birthday, today)).isEqualTo(0)
        assertThat(BirthdayEngine.isToday(birthday, today)).isTrue()
    }

    @Test
    fun `february 29th falls back to the last day of february in a common year`() {
        val next = BirthdayEngine.nextOccurrence(MonthDay.of(2, 29), LocalDate.of(2027, 1, 1))

        assertThat(next).isEqualTo(LocalDate.of(2027, 2, 28))
    }

    @Test
    fun `february 29th keeps its day in a leap year`() {
        val next = BirthdayEngine.nextOccurrence(MonthDay.of(2, 29), LocalDate.of(2028, 1, 1))

        assertThat(next).isEqualTo(LocalDate.of(2028, 2, 29))
    }

    @Test
    fun `the age turning needs a birth year`() {
        val birthday = MonthDay.of(1, 9)

        assertThat(BirthdayEngine.ageTurning(birthday, birthYear = 1994, from = today)).isEqualTo(33)
        assertThat(BirthdayEngine.ageTurning(birthday, birthYear = null, from = today)).isNull()
    }

    @Test
    fun `a birth year in the future yields no age`() {
        val age = BirthdayEngine.ageTurning(MonthDay.of(12, 31), birthYear = 2030, from = today)

        assertThat(age).isNull()
    }
}
