package com.mahimmazidul.tiringbiring.core.domain.usecase

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.mahimmazidul.tiringbiring.core.domain.alarm.AlarmScheduler
import com.mahimmazidul.tiringbiring.core.domain.model.ParsedReminder
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import com.mahimmazidul.tiringbiring.core.domain.repository.ReminderRepository
import com.mahimmazidul.tiringbiring.core.domain.time.ClockProvider
import com.mahimmazidul.tiringbiring.core.domain.time.SystemClockProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class ReminderUseCasesTest {

    private val zone = ZoneId.of("Asia/Dhaka")
    private val fixedInstant = Instant.parse("2026-12-25T04:30:00Z")
    private val clockProvider: ClockProvider = SystemClockProvider(Clock.fixed(fixedInstant, zone))
    private val reminderRepository: ReminderRepository = mockk(relaxed = true)
    private val alarmScheduler: AlarmScheduler = mockk(relaxed = true)

    @Test
    fun `a created reminder is stored, then armed`() = runTest {
        val stored = slot<Reminder>()
        coEvery { reminderRepository.upsert(capture(stored)) } returns Unit
        val remindAt = fixedInstant.plusSeconds(3600)
        val parsed = ParsedReminder(
            title = "Call mum",
            remindAt = remindAt,
            repeat = ReminderRepeat.WEEKLY,
            matchedTime = true,
        )

        val id = CreateReminderUseCase(reminderRepository, alarmScheduler, clockProvider)(parsed)

        assertThat(stored.captured.id).isEqualTo(id)
        assertThat(stored.captured.title).isEqualTo("Call mum")
        assertThat(stored.captured.remindAt).isEqualTo(remindAt)
        assertThat(stored.captured.repeat).isEqualTo(ReminderRepeat.WEEKLY)
        assertThat(stored.captured.createdAt).isEqualTo(fixedInstant)
        assertThat(stored.captured.isCompleted).isFalse()
        verify { alarmScheduler.schedule(stored.captured) }
    }

    @Test
    fun `snoozing measures ten minutes from now, not from the original time`() = runTest {
        val overdue = reminder(remindAt = fixedInstant.minusSeconds(7200))
        coEvery { reminderRepository.findById(REMINDER_ID) } returns overdue
        val snoozed = slot<Reminder>()
        coEvery { reminderRepository.upsert(capture(snoozed)) } returns Unit

        SnoozeReminderUseCase(reminderRepository, alarmScheduler, clockProvider)(REMINDER_ID)

        assertThat(snoozed.captured.remindAt).isEqualTo(fixedInstant.plusSeconds(600))
        assertThat(snoozed.captured.updatedAt).isEqualTo(fixedInstant)
        verify { alarmScheduler.schedule(snoozed.captured) }
    }

    @Test
    fun `snoozing takes an explicit length when asked`() = runTest {
        coEvery { reminderRepository.findById(REMINDER_ID) } returns reminder(remindAt = fixedInstant)
        val snoozed = slot<Reminder>()
        coEvery { reminderRepository.upsert(capture(snoozed)) } returns Unit

        SnoozeReminderUseCase(reminderRepository, alarmScheduler, clockProvider)(REMINDER_ID, minutes = 30)

        assertThat(snoozed.captured.remindAt).isEqualTo(fixedInstant.plusSeconds(1800))
    }

    @Test
    fun `snoozing a reminder that is gone does nothing`() = runTest {
        coEvery { reminderRepository.findById(REMINDER_ID) } returns null

        SnoozeReminderUseCase(reminderRepository, alarmScheduler, clockProvider)(REMINDER_ID)

        coVerify(exactly = 0) { reminderRepository.upsert(any()) }
        verify(exactly = 0) { alarmScheduler.schedule(any()) }
    }

    @Test
    fun `completing marks the row and disarms the alarm`() = runTest {
        CompleteReminderUseCase(reminderRepository, alarmScheduler)(REMINDER_ID)

        coVerify { reminderRepository.setCompleted(REMINDER_ID, completed = true) }
        verify { alarmScheduler.cancel(REMINDER_ID) }
    }

    @Test
    fun `deleting disarms before the row disappears`() = runTest {
        DeleteReminderUseCase(reminderRepository, alarmScheduler)(REMINDER_ID)

        coVerify { reminderRepository.delete(REMINDER_ID) }
        verify { alarmScheduler.cancel(REMINDER_ID) }
    }

    @Test
    fun `upcoming reminders come back soonest first`() = runTest {
        val later = reminder(id = "later", remindAt = fixedInstant.plusSeconds(7200))
        val sooner = reminder(id = "sooner", remindAt = fixedInstant.plusSeconds(60))
        coEvery { reminderRepository.observeUpcoming() } returns flowOf(listOf(later, sooner))

        ObserveUpcomingRemindersUseCase(reminderRepository)().test {
            assertThat(awaitItem().map(Reminder::id)).containsExactly("sooner", "later").inOrder()
            awaitComplete()
        }
    }

    private fun reminder(id: String = REMINDER_ID, remindAt: Instant): Reminder = Reminder(
        id = id,
        title = "Call mum",
        remindAt = remindAt,
        createdAt = fixedInstant,
        updatedAt = fixedInstant,
    )

    private companion object {
        const val REMINDER_ID = "reminder-1"
    }
}
