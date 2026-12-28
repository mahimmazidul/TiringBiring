package com.mahimmazidul.tiringbiring.core.domain.usecase

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.QuoteRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneId
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class PeopleAndQuoteFlowUseCasesTest {

    private val zone = ZoneId.of("Asia/Dhaka")
    private val today = LocalDate.of(2026, 12, 25)
    private val fixedInstant = today.atTime(9, 0).atZone(zone).toInstant()
    private val clockProvider: ClockProvider = SystemClockProvider(Clock.fixed(fixedInstant, zone))
    private val personRepository: PersonRepository = mockk(relaxed = true)
    private val momentRepository: PersonMomentRepository = mockk(relaxed = true)
    private val quoteRepository: QuoteRepository = mockk(relaxed = true)

    @Test
    fun `the people list hides the archived and sorts by name`() = runTest {
        every { personRepository.observePeople() } returns flowOf(
            listOf(
                person(id = "b", name = "zara"),
                person(id = "a", name = "Amina"),
                person(id = "c", name = "Gone", archived = true),
            ),
        )

        ObservePeopleUseCase(personRepository)().test {
            assertThat(awaitItem().map(Person::id)).containsExactly("a", "b").inOrder()
            awaitComplete()
        }
    }

    @Test
    fun `only people past their cadence are worth a nudge, most overdue first`() = runTest {
        every { personRepository.observePeople() } returns flowOf(
            listOf(
                person(id = "recent", cadence = 7, lastContact = today.minusDays(2)),
                person(id = "late", cadence = 7, lastContact = today.minusDays(30)),
                person(id = "noCadence"),
                person(id = "archived", cadence = 7, lastContact = today.minusDays(90), archived = true),
            ),
        )

        ObservePeopleToReachUseCase(personRepository, clockProvider)().test {
            assertThat(awaitItem().map(Person::id)).containsExactly("late")
            awaitComplete()
        }
    }

    @Test
    fun `birthdays land inside the window, soonest first`() = runTest {
        every { personRepository.observePeople() } returns flowOf(
            listOf(
                person(id = "far", birthday = today.plusDays(20)),
                person(id = "soon", birthday = today.plusDays(3)),
                person(id = "outside", birthday = today.plusDays(90)),
                person(id = "none"),
            ),
        )

        ObserveUpcomingBirthdaysUseCase(personRepository, clockProvider)().test {
            val upcoming = awaitItem()
            assertThat(upcoming.map { it.person.id }).containsExactly("soon", "far").inOrder()
            assertThat(upcoming.first().daysAway).isEqualTo(3L)
            awaitComplete()
        }
    }

    @Test
    fun `a birthday window can be narrowed for a widget`() = runTest {
        every { personRepository.observePeople() } returns flowOf(
            listOf(
                person(id = "soon", birthday = today.plusDays(3)),
                person(id = "later", birthday = today.plusDays(10)),
            ),
        )

        ObserveUpcomingBirthdaysUseCase(personRepository, clockProvider)(windowDays = 5).test {
            assertThat(awaitItem().map(UpcomingBirthday::daysAway)).containsExactly(3L)
            awaitComplete()
        }
    }

    @Test
    fun `moments are passed through untouched for one person`() = runTest {
        val moments = listOf(
            PersonMoment(
                id = "m1",
                personId = "a",
                kind = MomentKind.NOTE,
                occurredAt = fixedInstant,
            ),
        )
        every { momentRepository.observeMoments("a") } returns flowOf(moments)

        ObservePersonMomentsUseCase(momentRepository)("a").test {
            assertThat(awaitItem()).isEqualTo(moments)
            awaitComplete()
        }
    }

    @Test
    fun `the library can be searched across text, author and category`() = runTest {
        every { quoteRepository.observeLibrary() } returns flowOf(QUOTES)
        val useCase = ObserveQuoteLibraryUseCase(quoteRepository)

        useCase("seneca").test {
            // Only quote 1 is attributed to Seneca; quote 2 is Marcus Aurelius.
            assertThat(awaitItem().map(Quote::id)).containsExactly(1)
            cancelAndIgnoreRemainingEvents()
        }

        useCase("stoic").test {
            assertThat(awaitItem().map(Quote::id)).containsExactly(1, 2)
            cancelAndIgnoreRemainingEvents()
        }

        useCase("morning").test {
            assertThat(awaitItem().map(Quote::id)).containsExactly(3)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `the favourites filter keeps only kept lines`() = runTest {
        every { quoteRepository.observeLibrary() } returns flowOf(QUOTES)

        ObserveQuoteLibraryUseCase(quoteRepository)(favouritesOnly = true).test {
            assertThat(awaitItem().map(Quote::id)).containsExactly(3)
            awaitComplete()
        }
    }

    @Test
    fun `the daily quote is stable for a given day and drawn from the curated pool`() = runTest {
        every { quoteRepository.observeDailyPool() } returns flowOf(
            QUOTES.map { quote -> quote.copy(isDailyRotation = quote.id != 3) },
        )

        ObserveDailyQuoteUseCase(quoteRepository, clockProvider)().test {
            val first = awaitItem()
            assertThat(first).isNotNull()
            assertThat(first!!.id).isNotEqualTo(3)
            awaitComplete()
        }
    }

    @Test
    fun `favouriting a quote goes straight to storage`() = runTest {
        ToggleQuoteFavouriteUseCase(quoteRepository)(quoteId = 2, favourite = true)

        coVerify { quoteRepository.setFavourite(quoteId = 2, favourite = true) }
    }

    @Test
    fun `the next anniversary is whichever comes round soonest, and today counts`() = runTest {
        every { personRepository.observePeople() } returns flowOf(
            listOf(
                person(
                    id = "later",
                    anniversary = LocalDate.of(1993, 6, 2),
                    anniversaryYear = 1993,
                ),
                person(
                    id = "soon",
                    anniversary = LocalDate.of(1992, 12, 25),
                    anniversaryYear = 1992,
                ),
                person(id = "none"),
            ),
        )

        ObserveUpcomingAnniversaryUseCase(personRepository, clockProvider)().test {
            val next = awaitItem()
            assertThat(next?.person?.id).isEqualTo("soon")
            assertThat(next?.date).isEqualTo(LocalDate.of(2026, 12, 25))
            assertThat(next?.daysAway).isEqualTo(0)
            assertThat(next?.years).isEqualTo(34)
            awaitComplete()
        }
    }

    @Test
    fun `an anniversary already gone this year rolls to next year`() = runTest {
        every { personRepository.observePeople() } returns flowOf(
            listOf(person(id = "amma", anniversary = LocalDate.of(1993, 3, 12), anniversaryYear = 1993)),
        )

        ObserveUpcomingAnniversaryUseCase(personRepository, clockProvider)().test {
            val next = awaitItem()
            assertThat(next?.date).isEqualTo(LocalDate.of(2027, 3, 12))
            assertThat(next?.years).isEqualTo(34)
            awaitComplete()
        }
    }

    private fun person(
        id: String,
        name: String = "Person $id",
        cadence: Int? = null,
        lastContact: LocalDate? = null,
        archived: Boolean = false,
        birthday: LocalDate? = null,
        anniversary: LocalDate? = null,
        anniversaryYear: Int? = null,
    ): Person = Person(
        id = id,
        name = name,
        birthday = birthday?.let { MonthDay.of(it.monthValue, it.dayOfMonth) },
        anniversary = anniversary?.let { MonthDay.of(it.monthValue, it.dayOfMonth) },
        anniversaryYear = anniversaryYear,
        lastContactedAt = lastContact?.atTime(9, 0)?.atZone(zone)?.toInstant(),
        contactCadenceDays = cadence,
        isArchived = archived,
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )

    private companion object {
        val QUOTES = listOf(
            Quote(id = 1, text = "Begin again", author = "Seneca", category = "Stoic"),
            Quote(id = 2, text = "Waste no more time", author = "Marcus Aurelius", category = "Stoic"),
            Quote(
                id = 3,
                text = "The morning decides",
                author = "Anonymous",
                category = "Morning",
                isFavourite = true,
            ),
        )
    }
}
