package com.mahimmazidul.tiringbiring.core.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.model.Note
import com.mahimmazidul.tiringbiring.core.domain.repository.NoteRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

/**
 * Notes are small enough that the rules are the whole feature: which day a line belongs to, what a
 * blank field means, and exactly which rows each clear verb is allowed to take. The two clear
 * scopes are the only destructive thing in the app that can take a morning's writing away, so they
 * are checked against a clock rather than against "today" as the machine happens to believe it.
 */
class NoteUseCasesTest {

    private val zone = ZoneId.of("Asia/Dhaka")
    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val today = LocalDate.of(2026, 12, 25)
    private val clockProvider: ClockProvider = SystemClockProvider(Clock.fixed(fixedInstant, zone))
    private val repository: NoteRepository = mockk(relaxed = true)

    @Test
    fun `a note is stamped with the phone's day, not the day of the file's time zone`() = runTest {
        // Half past six in the evening in UTC is half past midnight in Dhaka: the same moment is the
        // twenty-fifth to one clock and the twenty-sixth to the other, and the phone is the one that
        // decides which day a note was written on.
        val justAfterMidnight = SystemClockProvider(
            Clock.fixed(Instant.parse("2026-12-25T18:30:00Z"), zone),
        )
        val stored = slot<Note>()
        coEvery { repository.upsert(capture(stored)) } returns Unit

        SaveNoteUseCase(repository, justAfterMidnight)("the boiler man comes at four")

        assertThat(stored.captured.day).isEqualTo(LocalDate.of(2026, 12, 26))
        assertThat(stored.captured.day).isNotEqualTo(today)
        assertThat(stored.captured.createdAt).isEqualTo(Instant.parse("2026-12-25T18:30:00Z"))
    }

    @Test
    fun `a blank line is refused instead of stored empty`() = runTest {
        val result = SaveNoteUseCase(repository, clockProvider)("   \n  ")

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull())
            .isInstanceOf(SaveNoteUseCase.BlankNoteException::class.java)
        coVerify(exactly = 0) { repository.upsert(any()) }
    }

    @Test
    fun `a new note is trimmed and given a fresh id`() = runTest {
        val stored = slot<Note>()
        coEvery { repository.upsert(capture(stored)) } returns Unit

        val result = SaveNoteUseCase(repository, clockProvider)("  two lines\nof thought  ")

        assertThat(result.isSuccess).isTrue()
        assertThat(stored.captured.text).isEqualTo("two lines\nof thought")
        assertThat(result.getOrNull()).isEqualTo(stored.captured.id)
    }

    @Test
    fun `editing keeps the day it was written on and only moves the update stamp`() = runTest {
        val written = Note(
            id = "n1",
            text = "walked it off",
            day = LocalDate.of(2026, 12, 20),
            createdAt = Instant.parse("2026-12-20T03:00:00Z"),
            updatedAt = Instant.parse("2026-12-20T03:00:00Z"),
        )
        coEvery { repository.byId("n1") } returns written
        val stored = slot<Note>()
        coEvery { repository.upsert(capture(stored)) } returns Unit

        SaveNoteUseCase(repository, clockProvider)("walked it off properly", noteId = "n1")

        // An edit is not a new note: the day stays put, so an old line does not jump into today.
        assertThat(stored.captured.id).isEqualTo("n1")
        assertThat(stored.captured.day).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(stored.captured.createdAt).isEqualTo(written.createdAt)
        assertThat(stored.captured.updatedAt).isEqualTo(fixedInstant)
    }

    @Test
    fun `clearing previous days never touches today's`() = runTest {
        val askedFor = slot<LocalDate>()
        coEvery { repository.deleteBefore(capture(askedFor)) } returns 6

        val deleted = ClearNotesUseCase(repository, clockProvider)(ClearScope.BEFORE_TODAY)

        assertThat(deleted).isEqualTo(6)
        assertThat(askedFor.captured).isEqualTo(today)
        coVerify(exactly = 0) { repository.deleteAll() }
    }

    @Test
    fun `clearing everything says how many rows went`() = runTest {
        coEvery { repository.deleteAll() } returns 9

        val deleted = ClearNotesUseCase(repository, clockProvider)(ClearScope.ALL)

        assertThat(deleted).isEqualTo(9)
        coVerify(exactly = 0) { repository.deleteBefore(any()) }
    }

    @Test
    fun `the count offered before a clear is the count that clear would take`() = runTest {
        coEvery { repository.countBefore(today) } returns 4
        coEvery { repository.listAll() } returns List(7) { note(it, today) }

        val useCase = ClearNotesUseCase(repository, clockProvider)

        assertThat(useCase.pending(ClearScope.BEFORE_TODAY)).isEqualTo(4)
        assertThat(useCase.pending(ClearScope.ALL)).isEqualTo(7)
    }

    private fun note(index: Int, day: LocalDate) = Note(
        id = "n$index",
        text = "line $index",
        day = day,
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )
}
