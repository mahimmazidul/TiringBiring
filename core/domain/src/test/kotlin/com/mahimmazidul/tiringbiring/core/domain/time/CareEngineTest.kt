@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.domain.time

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.jupiter.api.Test

class CareEngineTest {

    private val zone = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 12, 25)

    @Test
    fun `a person inside their cadence is not due`() {
        val person = person(lastContactedDaysAgo = 3, cadenceDays = 14)

        assertThat(CareEngine.daysSinceContact(person, today, zone)).isEqualTo(3)
        assertThat(CareEngine.overdueDays(person, today, zone)).isEqualTo(-11)
        assertThat(CareEngine.isDueForContact(person, today, zone)).isFalse()
    }

    @Test
    fun `a lapsed cadence reports how many days late`() {
        val person = person(lastContactedDaysAgo = 20, cadenceDays = 14)

        assertThat(CareEngine.overdueDays(person, today, zone)).isEqualTo(6)
        assertThat(CareEngine.isDueForContact(person, today, zone)).isTrue()
    }

    @Test
    fun `someone never contacted is measured from the day they were added`() {
        val person = person(lastContactedDaysAgo = null, cadenceDays = 30, addedDaysAgo = 45)

        assertThat(CareEngine.daysSinceContact(person, today, zone)).isNull()
        assertThat(CareEngine.overdueDays(person, today, zone)).isEqualTo(15)
        assertThat(CareEngine.isDueForContact(person, today, zone)).isTrue()
    }

    @Test
    fun `a person without a cadence is never chased`() {
        val person = person(lastContactedDaysAgo = 400, cadenceDays = null)

        assertThat(CareEngine.cadenceOf(person)).isNull()
        assertThat(CareEngine.overdueDays(person, today, zone)).isEqualTo(0)
        assertThat(CareEngine.isDueForContact(person, today, zone)).isFalse()
    }

    @Test
    fun `archived people drop out of the attention list`() {
        val archived = person(lastContactedDaysAgo = 90, cadenceDays = 7, archived = true)

        assertThat(CareEngine.isDueForContact(archived, today, zone)).isFalse()
        assertThat(CareEngine.rankForAttention(listOf(archived), today, zone)).isEmpty()
    }

    @Test
    fun `the attention list puts the most overdue person first`() {
        val slightly = person(lastContactedDaysAgo = 10, cadenceDays = 7, name = "Slightly late")
        val very = person(lastContactedDaysAgo = 60, cadenceDays = 7, name = "Very late")
        val fine = person(lastContactedDaysAgo = 1, cadenceDays = 7, name = "Fine")

        val ranked = CareEngine.rankForAttention(listOf(slightly, very, fine), today, zone)

        assertThat(ranked.map { it.name }).containsExactly("Very late", "Slightly late").inOrder()
    }

    @Test
    fun `contact labels are relative to today`() {
        assertThat(CareEngine.lastContactedLabel(person(0, 7), today, zone))
            .isEqualTo(CareEngine.ContactLabel.Today)
        assertThat(CareEngine.lastContactedLabel(person(1, 7), today, zone))
            .isEqualTo(CareEngine.ContactLabel.Yesterday)
        assertThat(CareEngine.lastContactedLabel(person(4, 7), today, zone))
            .isEqualTo(CareEngine.ContactLabel.DaysAgo(4))
        assertThat(CareEngine.lastContactedLabel(person(40, 7), today, zone))
            .isEqualTo(CareEngine.ContactLabel.LongAgo(40))
        assertThat(CareEngine.lastContactedLabel(person(null, 7, addedDaysAgo = 9), today, zone))
            .isEqualTo(CareEngine.ContactLabel.Never(sinceAdded = 9))
    }

    private fun person(
        lastContactedDaysAgo: Int?,
        cadenceDays: Int?,
        name: String = "Friend",
        addedDaysAgo: Long = 0,
        archived: Boolean = false,
    ): Person {
        val created = today.minusDays(addedDaysAgo).atStartOfDay(zone).toInstant()

        return Person(
            id = name,
            name = name,
            lastContactedAt = lastContactedDaysAgo
                ?.let { today.minusDays(it.toLong()).atStartOfDay(zone).toInstant() },
            contactCadenceDays = cadenceDays,
            isArchived = archived,
            createdAt = created,
            updatedAt = created,
        )
    }
}
