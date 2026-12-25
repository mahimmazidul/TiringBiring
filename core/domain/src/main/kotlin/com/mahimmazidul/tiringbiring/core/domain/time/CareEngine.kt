package com.mahimmazidul.tiringbiring.core.domain.time

import com.mahimmazidul.tiringbiring.core.domain.model.Person
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * The "haven't talked in a while" logic. A person carries a cadence — the number of days
 * between conversations you want to keep — and this engine decides how overdue they are.
 *
 * Nothing here reads the clock; callers pass [today], so the result is deterministic.
 */
object CareEngine {

    /** Used when someone has no explicit cadence but is still listed as an active contact. */
    const val DEFAULT_CADENCE_DAYS = 30

    fun lastContactDate(person: Person, zone: ZoneId): LocalDate? =
        person.lastContactedAt?.let { LocalDate.ofInstant(it, zone) }

    /** Days since the last recorded contact, or null when this person was never contacted. */
    fun daysSinceContact(person: Person, today: LocalDate, zone: ZoneId): Long? {
        val lastContact = lastContactDate(person, zone) ?: return null
        return ChronoUnit.DAYS.between(lastContact, today)
    }

    /** The cadence in days, or null when this person is not being tracked for contact. */
    fun cadenceOf(person: Person): Int? = person.contactCadenceDays

    /**
     * How many days past the cadence this person is. Zero or negative means there is still
     * time; a positive number is how late you are. A person never contacted is overdue by the
     * full cadence counted from the day they were added.
     */
    fun overdueDays(person: Person, today: LocalDate, zone: ZoneId): Long {
        val cadence = cadenceOf(person) ?: return 0L
        val since = daysSinceContact(person, today, zone)
            ?: ChronoUnit.DAYS.between(LocalDate.ofInstant(person.createdAt, zone), today)

        return since - cadence
    }

    fun isDueForContact(person: Person, today: LocalDate, zone: ZoneId): Boolean =
        cadenceOf(person) != null && !person.isArchived && overdueDays(person, today, zone) > 0L

    /**
     * The people worth reaching out to, most overdue first. Archived people and people with
     * no cadence configured are left out.
     */
    fun rankForAttention(people: List<Person>, today: LocalDate, zone: ZoneId): List<Person> =
        people.filter { isDueForContact(it, today, zone) }
            .sortedByDescending { overdueDays(it, today, zone) }

    fun lastContactedLabel(person: Person, today: LocalDate, zone: ZoneId): ContactLabel {
        val since = daysSinceContact(person, today, zone) ?: return ContactLabel.Never(
            sinceAdded = ChronoUnit.DAYS.between(LocalDate.ofInstant(person.createdAt, zone), today),
        )

        return when {
            since <= TODAY -> ContactLabel.Today
            since == YESTERDAY -> ContactLabel.Yesterday
            since <= THIS_WEEK -> ContactLabel.DaysAgo(since)
            else -> ContactLabel.LongAgo(since)
        }
    }

    sealed interface ContactLabel {
        data object Today : ContactLabel

        data object Yesterday : ContactLabel

        data class DaysAgo(val days: Long) : ContactLabel

        data class LongAgo(val days: Long) : ContactLabel

        data class Never(val sinceAdded: Long) : ContactLabel
    }

    private const val TODAY = 0L
    private const val YESTERDAY = 1L
    private const val THIS_WEEK = 6L
}
