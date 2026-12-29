package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.model.PersonDraft
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonMomentRepository
import com.mahimmazidul.tiringbiring.core.domain.repository.PersonRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class PersonUseCasesTest {

    private val zone = ZoneId.of("Asia/Dhaka")
    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val clockProvider: ClockProvider = SystemClockProvider(Clock.fixed(fixedInstant, zone))
    private val personRepository: PersonRepository = mockk(relaxed = true)
    private val momentRepository: PersonMomentRepository = mockk(relaxed = true)

    @Test
    fun `a blank name is rejected before anything is written`() = runTest {
        val useCase = UpsertPersonUseCase(personRepository, clockProvider)

        val result = useCase(PersonDraft(name = "   "))

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull())
            .isInstanceOf(UpsertPersonUseCase.BlankNameException::class.java)
        coVerify(exactly = 0) { personRepository.upsert(any()) }
    }

    @Test
    fun `a new person is trimmed, stamped and given a fresh id`() = runTest {
        val stored = slot<Person>()
        coEvery { personRepository.upsert(capture(stored)) } returns Unit

        val result = UpsertPersonUseCase(personRepository, clockProvider)(
            PersonDraft(
                name = "  Rafiq  ",
                relationship = "  brother ",
                notes = "   ",
                accent = PersonAccent.CLAY,
            ),
        )

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEqualTo(stored.captured.id)
        assertThat(stored.captured.name).isEqualTo("Rafiq")
        assertThat(stored.captured.relationship).isEqualTo("brother")
        assertThat(stored.captured.notes).isNull()
        assertThat(stored.captured.accent).isEqualTo(PersonAccent.CLAY)
        assertThat(stored.captured.createdAt).isEqualTo(fixedInstant)
    }

    @Test
    fun `updating keeps the original id and creation stamp`() = runTest {
        val existing = person(id = "person-1", createdAt = fixedInstant.minusSeconds(86_400))
        coEvery { personRepository.findPerson("person-1") } returns existing
        val stored = slot<Person>()
        coEvery { personRepository.upsert(capture(stored)) } returns Unit

        UpsertPersonUseCase(personRepository, clockProvider)(
            draft = PersonDraft(name = "Rafiq Ahmed"),
            personId = "person-1",
        )

        assertThat(stored.captured.id).isEqualTo("person-1")
        assertThat(stored.captured.createdAt).isEqualTo(existing.createdAt)
        assertThat(stored.captured.updatedAt).isEqualTo(fixedInstant)
        assertThat(stored.captured.name).isEqualTo("Rafiq Ahmed")
    }

    @Test
    fun `an edit writes the photo that was chosen`() = runTest {
        val existing = person(id = "person-1", createdAt = fixedInstant.minusSeconds(86_400))
        coEvery { personRepository.findPerson("person-1") } returns existing
        val stored = slot<Person>()
        coEvery { personRepository.upsert(capture(stored)) } returns Unit

        UpsertPersonUseCase(personRepository, clockProvider)(
            draft = PersonDraft(name = "Rafiq", photoPath = "/files/avatars/rafiq.jpg"),
            personId = "person-1",
        )

        assertThat(stored.captured.photoPath).isEqualTo("/files/avatars/rafiq.jpg")
    }

    @Test
    fun `an edit writes the birthday, the year and the notes`() = runTest {
        val existing = person(id = "person-1", createdAt = fixedInstant.minusSeconds(86_400))
        coEvery { personRepository.findPerson("person-1") } returns existing
        val stored = slot<Person>()
        coEvery { personRepository.upsert(capture(stored)) } returns Unit

        UpsertPersonUseCase(personRepository, clockProvider)(
            draft = PersonDraft(
                name = "Rafiq",
                birthday = java.time.MonthDay.of(3, 14),
                birthYear = 1991,
                notes = "  Takes his tea without sugar  ",
            ),
            personId = "person-1",
        )

        assertThat(stored.captured.birthYear).isEqualTo(1991)
        assertThat(stored.captured.birthday).isEqualTo(java.time.MonthDay.of(3, 14))
        assertThat(stored.captured.notes).isEqualTo("Takes his tea without sugar")
    }

    @Test
    fun `deleting a person delegates straight to storage`() = runTest {
        DeletePersonUseCase(personRepository)("person-1")

        coVerify { personRepository.delete("person-1") }
    }

    @Test
    fun `contact is recorded from the clock`() = runTest {
        coEvery { personRepository.findPerson("person-1") } returns person(id = "person-1")

        MarkPersonContactedUseCase(personRepository, clockProvider)("person-1")

        coVerify { personRepository.markContacted(personId = "person-1", contactedAt = fixedInstant) }
    }

    @Test
    fun `contacting someone who is gone is a no-op`() = runTest {
        coEvery { personRepository.findPerson("person-1") } returns null

        MarkPersonContactedUseCase(personRepository, clockProvider)("person-1")

        coVerify(exactly = 0) { personRepository.markContacted(any(), any()) }
    }

    @Test
    fun `a moment needs a person to belong to`() = runTest {
        coEvery { personRepository.findPerson("person-1") } returns null

        val id = AddPersonMomentUseCase(personRepository, momentRepository, clockProvider)(
            personId = "person-1",
            kind = MomentKind.CALL,
        )

        assertThat(id).isNull()
        coVerify(exactly = 0) { momentRepository.addMoment(any()) }
    }

    @Test
    fun `a moment is stored with a trimmed note`() = runTest {
        coEvery { personRepository.findPerson("person-1") } returns person(id = "person-1")
        val stored = slot<PersonMoment>()
        coEvery { momentRepository.addMoment(capture(stored)) } returns Unit

        val id = AddPersonMomentUseCase(personRepository, momentRepository, clockProvider)(
            personId = "person-1",
            kind = MomentKind.CALL,
            note = "  talked for an hour ",
        )

        assertThat(id).isEqualTo(stored.captured.id)
        assertThat(stored.captured.note).isEqualTo("talked for an hour")
        assertThat(stored.captured.occurredAt).isEqualTo(fixedInstant)
        assertThat(stored.captured.kind).isEqualTo(MomentKind.CALL)
    }

    private fun person(id: String, createdAt: Instant = fixedInstant): Person = Person(
        id = id,
        name = "Rafiq",
        createdAt = createdAt,
        updatedAt = createdAt,
    )
}
