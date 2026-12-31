package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.every
import io.mockk.mockk
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

/**
 * Today only shows moments that are still ahead of it: a trip next week, a wedding in March, and
 * nothing at all for the lunch somebody logged last month. These tests are the arithmetic, because
 * an "in 3 days" that is off by one is worse than no card at all.
 */
class UpcomingMomentsTest {

    private val zone = ZoneId.of("Asia/Dhaka")
    private val clockProvider: ClockProvider =
        SystemClockProvider(Clock.fixed(Instant.parse("2026-12-25T04:30:00Z"), zone))
    private val personRepository: PersonRepository = mockk()
    private val momentRepository: PersonMomentRepository = mockk()

    @Test
    fun `only the days ahead inside the horizon are coming up, soonest first`() = runTest {
        val soon = person(id = "amma", name = "Amma")
        val later = person(id = "rafiq", name = "Rafiq")
        every { personRepository.observePeople() } returns flowOf(listOf(soon, later))
        every { momentRepository.observeAllMoments() } returns flowOf(
            listOf(
                moment(id = "1", person = later, days = 9),
                moment(id = "2", person = soon, days = 4),
                moment(id = "3", person = soon, days = -3),
                moment(id = "4", person = later, days = 40),
            ),
        )

        val upcoming = ObserveUpcomingMomentsUseCase(personRepository, momentRepository, clockProvider)().first()

        assertThat(upcoming.map { it.moment.id }).containsExactly("2", "1").inOrder()
        assertThat(upcoming.map { it.daysAway }).containsExactly(4L, 9L).inOrder()
    }

    @Test
    fun `a moment whose person was forgotten or archived never shows`() = runTest {
        val kept = person(id = "amma", name = "Amma")
        val archived = person(id = "gone", name = "Gone", archived = true)
        every { personRepository.observePeople() } returns flowOf(listOf(kept, archived))
        every { momentRepository.observeAllMoments() } returns flowOf(
            listOf(
                moment(id = "kept", person = kept, days = 2),
                moment(id = "archived", person = archived, days = 1),
                moment(id = "orphan", person = person(id = "nobody", name = "Nobody"), days = 1),
            ),
        )

        val upcoming = ObserveUpcomingMomentsUseCase(personRepository, momentRepository, clockProvider)().first()

        assertThat(upcoming.map { it.moment.id }).containsExactly("kept")
    }

    @Test
    fun `today itself counts as coming up`() = runTest {
        val amma = person(id = "amma", name = "Amma")
        every { personRepository.observePeople() } returns flowOf(listOf(amma))
        every { momentRepository.observeAllMoments() } returns
            flowOf(listOf(moment(id = "now", person = amma, days = 0)))

        val upcoming = ObserveUpcomingMomentsUseCase(personRepository, momentRepository, clockProvider)().first()

        assertThat(upcoming).hasSize(1)
        assertThat(upcoming.single().daysAway).isEqualTo(0L)
        assertThat(upcoming.single().date).isEqualTo(clockProvider.today())
    }

    @Test
    fun `the list is capped, because a card on Today is not a calendar`() = runTest {
        val amma = person(id = "amma", name = "Amma")
        every { personRepository.observePeople() } returns flowOf(listOf(amma))
        every { momentRepository.observeAllMoments() } returns flowOf(
            (1..6).map { day -> moment(id = "m$day", person = amma, days = day.toLong()) },
        )

        val upcoming = ObserveUpcomingMomentsUseCase(personRepository, momentRepository, clockProvider)().first()

        assertThat(upcoming).hasSize(ObserveUpcomingMomentsUseCase.LIMIT)
        assertThat(upcoming.map { it.daysAway }).containsExactly(1L, 2L, 3L).inOrder()
    }

    private fun moment(id: String, person: Person, days: Long): PersonMoment = PersonMoment(
        id = id,
        personId = person.id,
        kind = MomentKind.EVENT,
        occurredAt = clockProvider.today().plusDays(days).atTime(12, 0).atZone(zone).toInstant(),
        note = "Something on day $days",
    )

    private fun person(id: String, name: String, archived: Boolean = false): Person = Person(
        id = id,
        name = name,
        isArchived = archived,
        createdAt = clockProvider.now(),
        updatedAt = clockProvider.now(),
    )
}
