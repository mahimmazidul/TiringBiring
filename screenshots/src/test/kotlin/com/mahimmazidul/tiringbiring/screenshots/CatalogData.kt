@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.model.HabitWeek
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskAttachment
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.model.TaskTemplate
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingMoment
import com.mahimmazidul.tiringbiring.core.domain.model.VoiceNote
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.time.ZoneId

/**
 * The data every catalogue render stands on: one fixed day, one fixed clock, and enough rows that a
 * screen has to lay something out rather than print an empty state by accident.
 *
 * The date is fixed rather than read from the machine, because a screenshot that says "in 3 days"
 * today says "in 2 days" tomorrow and stops being a reference.
 */
internal object CatalogData {

    val NOW: Instant = Instant.parse("2026-12-31T04:00:00Z")
    val TODAY: LocalDate = LocalDate.of(2026, 12, 31)
    val ZONE: ZoneId = ZoneId.systemDefault()

    fun at(day: LocalDate, hour: Int, minute: Int = 0): Instant =
        day.atTime(LocalTime.of(hour, minute)).atZone(ZONE).toInstant()

    // ── tasks ────────────────────────────────────────────────────────────────

    val PROJECT = Project(
        id = "p1",
        name = "The shop",
        tint = 1,
        createdAt = NOW,
        updatedAt = NOW,
    )

    val READ_PROJECT = Project(
        id = "p2",
        name = "Reading",
        tint = 2,
        createdAt = NOW,
        updatedAt = NOW,
    )

    val TAG_ERRAND = Tag(id = "g1", name = "errand", tint = 0, createdAt = NOW, updatedAt = NOW)
    val TAG_DEEP = Tag(id = "g2", name = "deep work", tint = 1, createdAt = NOW, updatedAt = NOW)

    val TASKS: List<Task> = listOf(
        Task(
            id = "t1",
            title = "Call the dentist about the crown",
            description = "The temporary one is loose again. Ask about the 14th.",
            priority = Priority.P1,
            dueAt = at(TODAY, 11),
            sortIndex = 0.0,
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "t2",
            title = "Draft the January plan",
            priority = Priority.P2,
            projectId = PROJECT.id,
            repeat = RepeatRule.Weekdays(setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)),
            spentMillis = 80 * 60_000L,
            sortIndex = 1.0,
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "t3",
            title = "Water the plants",
            dueAt = at(TODAY, 18),
            repeat = RepeatRule.Cycle(on = 3, off = 2),
            sortIndex = 2.0,
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "t4",
            title = "Take the tablets",
            repeat = RepeatRule.Every(1),
            streakCount = 12,
            sortIndex = 3.0,
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "t5",
            title = "Finish chapter four",
            projectId = READ_PROJECT.id,
            dueAt = at(TODAY.plusDays(3), 21),
            sortIndex = 4.0,
            createdAt = NOW,
            updatedAt = NOW,
        ),
    )

    val DONE_TASKS: List<Task> = listOf(
        Task(
            id = "h1",
            title = "Take the tablets",
            isCompleted = true,
            completedAt = at(TODAY, 9, 2),
            repeat = RepeatRule.Every(1),
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "h2",
            title = "Water the plants",
            isCompleted = true,
            completedAt = at(TODAY, 8, 10),
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "h3",
            title = "Pay the electricity bill",
            priority = Priority.P1,
            isCompleted = true,
            completedAt = at(TODAY.minusDays(1), 20, 30),
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "h4",
            title = "Send the December invoice",
            isCompleted = true,
            completedAt = at(TODAY.minusDays(2), 17, 5),
            createdAt = NOW,
            updatedAt = NOW,
        ),
    )

    val DATED_TASKS: List<Task> = TASKS + listOf(
        Task(
            id = "c1",
            title = "Book the tickets for Eid",
            dueAt = at(TODAY.plusDays(11), 15),
            sortIndex = 5.0,
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "c2",
            title = "Amma's check-up",
            priority = Priority.P2,
            dueAt = at(TODAY.plusDays(4), 10),
            sortIndex = 6.0,
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Task(
            id = "c3",
            title = "Renew the library books",
            dueAt = at(TODAY.minusDays(2), 12),
            sortIndex = 7.0,
            createdAt = NOW,
            updatedAt = NOW,
        ),
    )

    val SUBTASKS: Map<String, List<Task>> = mapOf(
        "t2" to listOf(
            Task(
                id = "s1",
                title = "List what shipped in December",
                parentTaskId = "t2",
                isCompleted = true,
                completedAt = NOW,
                sortIndex = 0.0,
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "s2",
                title = "Ask Rafiq for the numbers",
                parentTaskId = "t2",
                sortIndex = 1.0,
                createdAt = NOW,
                updatedAt = NOW,
            ),
        ),
    )

    val TAGS_BY_TASK: Map<String, List<Tag>> = mapOf(
        "t1" to listOf(TAG_ERRAND),
        "t2" to listOf(TAG_DEEP),
        "t5" to listOf(TAG_DEEP),
    )

    val TEMPLATES: List<TaskTemplate> = listOf(
        TaskTemplate(
            id = "tp1",
            title = "Weekly review",
            notes = "Three questions, ten minutes.",
            priority = Priority.P2,
            createdAt = NOW,
        ),
        TaskTemplate(id = "tp2", title = "Call Amma", priority = Priority.P1, createdAt = NOW),
    )

    val SUMMARY = TaskSummary(total = 9, completed = 4)

    // ── people ───────────────────────────────────────────────────────────────

    val AYESHA = Person(
        id = "n1",
        name = "Ayesha",
        relationship = "Sister",
        birthday = MonthDay.of(1, 9),
        birthYear = 1994,
        anniversary = MonthDay.of(6, 2),
        anniversaryYear = 2019,
        lastContactedAt = NOW.minusSeconds(9 * 86_400),
        contactCadenceDays = 30,
        accent = PersonAccent.LAVENDER,
        notes = "Doing the diploma. Ask about it.",
        createdAt = NOW,
        updatedAt = NOW,
    )

    val RAFIQ = Person(
        id = "n2",
        name = "Rafiq",
        relationship = "Old friend",
        birthday = MonthDay.of(3, 22),
        lastContactedAt = NOW.minusSeconds(40 * 86_400),
        contactCadenceDays = 14,
        accent = PersonAccent.SAGE,
        createdAt = NOW,
        updatedAt = NOW,
    )

    val NUSRAT = Person(
        id = "n3",
        name = "Nusrat",
        relationship = "Mentor",
        lastContactedAt = NOW.minusSeconds(3 * 86_400),
        contactCadenceDays = 30,
        accent = PersonAccent.AMBER,
        notes = "Retired in November. Sends the good articles.",
        createdAt = NOW,
        updatedAt = NOW,
    )

    val TANVIR = Person(
        id = "n4",
        name = "Tanvir",
        relationship = "Cousin",
        accent = PersonAccent.CLAY,
        createdAt = NOW,
        updatedAt = NOW,
    )

    val ARCHIVED = Person(
        id = "n5",
        name = "Imran",
        relationship = "Former colleague",
        isArchived = true,
        accent = PersonAccent.SAGE,
        createdAt = NOW,
        updatedAt = NOW,
    )

    val PEOPLE = listOf(AYESHA, RAFIQ, NUSRAT, TANVIR)

    val MOMENTS: List<PersonMoment> = listOf(
        PersonMoment(
            id = "m1",
            personId = AYESHA.id,
            kind = MomentKind.CALL,
            occurredAt = at(TODAY.minusDays(9), 20, 15),
            note = "An hour about the diploma, and the cat",
        ),
        PersonMoment(
            id = "m2",
            personId = AYESHA.id,
            kind = MomentKind.EVENT,
            occurredAt = at(TODAY.minusDays(3), 12),
            note = "Started the new job",
        ),
        PersonMoment(
            id = "m3",
            personId = AYESHA.id,
            kind = MomentKind.GIFT,
            occurredAt = at(TODAY.minusDays(24), 12),
            note = "Sent the book she wanted",
        ),
        PersonMoment(
            id = "m4",
            personId = AYESHA.id,
            kind = MomentKind.EVENT,
            occurredAt = at(TODAY.plusDays(4), 12),
            note = "Exhibition at the art school",
        ),
    )

    // ── habits, quotes, reminders, focus ─────────────────────────────────────

    val HABITS: List<HabitWeek> = listOf(
        habitWeek("hb1", "Read ten pages", streak = 6, checkedDays = setOf(0, 1, 2, 4, 5, 6)),
        habitWeek("hb2", "Walk before work", streak = 2, checkedDays = setOf(1, 3, 6)),
        habitWeek("hb3", "No phone in bed", streak = 0, checkedDays = setOf(0)),
    )

    private fun habitWeek(id: String, name: String, streak: Int, checkedDays: Set<Int>): HabitWeek {
        val days = (6 downTo 0).map { back -> TODAY.minusDays(back.toLong()) }
        return HabitWeek(
            habit = Habit(id = id, name = name, createdAt = NOW, updatedAt = NOW),
            days = days,
            checked = checkedDays.map { back -> TODAY.minusDays(back.toLong()) }.toSet(),
            streak = streak,
        )
    }

    val QUOTE = Quote(
        id = 1,
        text = "Nothing matters except doing this task with sophistication.",
        author = "Amma, on the phone",
        category = "work",
        isDailyRotation = true,
    )

    val LIBRARY: List<Quote> = listOf(
        QUOTE,
        Quote(id = 2, text = "A little every day is still every day.", author = "Rafiq", category = "life"),
        Quote(
            id = 3,
            text = "The work is the reward; the rest is applause.",
            author = "Nusrat",
            category = "work",
            isFavourite = true,
        ),
        Quote(
            id = 4,
            text = "Sleep is a skill, not a reward.",
            author = "Unknown",
            category = "health",
            isFavourite = true,
        ),
        Quote(id = 5, text = "Say the kind thing before the clever one.", author = "Tanvir", category = "life"),
    )

    val REMINDERS: List<Reminder> = listOf(
        Reminder(
            id = "r1",
            title = "call Amma",
            remindAt = at(TODAY, 19),
            repeat = ReminderRepeat.WEEKLY,
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Reminder(
            id = "r2",
            title = "water the plants",
            remindAt = at(TODAY.plusDays(2), 8),
            createdAt = NOW,
            updatedAt = NOW,
        ),
        Reminder(
            id = "r3",
            title = "pay the gas bill",
            remindAt = at(TODAY.plusDays(5), 10),
            repeat = ReminderRepeat.MONTHLY,
            createdAt = NOW,
            updatedAt = NOW,
        ),
    )

    val SESSIONS: List<TimerSession> = listOf(
        TimerSession(
            id = "f1",
            phase = com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase.FOCUS,
            startedAt = at(TODAY, 9, 25),
            endedAt = at(TODAY, 9, 50),
            planned = Duration.ofMinutes(25),
            actual = Duration.ofMinutes(25),
            wasCompleted = true,
        ),
        TimerSession(
            id = "f2",
            phase = com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase.SHORT_BREAK,
            startedAt = at(TODAY, 9, 50),
            endedAt = at(TODAY, 9, 55),
            planned = Duration.ofMinutes(5),
            actual = Duration.ofMinutes(5),
            wasCompleted = true,
        ),
        TimerSession(
            id = "f3",
            phase = com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase.FOCUS,
            startedAt = at(TODAY, 10, 0),
            endedAt = at(TODAY, 10, 25),
            planned = Duration.ofMinutes(25),
            actual = Duration.ofMinutes(25),
            wasCompleted = true,
        ),
    )

    val ATTACHMENTS: List<TaskAttachment> = listOf(
        TaskAttachment(
            id = "a1",
            taskId = "t1",
            label = "dentist-receipt.pdf",
            path = "/files/a1",
            sizeBytes = 182_000,
            createdAt = NOW,
        ),
        TaskAttachment(
            id = "a2",
            taskId = "t1",
            label = "plan-screenshot.png",
            path = "/files/a2",
            sizeBytes = 940_000,
            createdAt = NOW,
        ),
    )

    val VOICE_NOTES: List<VoiceNote> = listOf(
        VoiceNote(
            id = "v1",
            taskId = "t1",
            filePath = "/files/v1.m4a",
            durationMillis = 42_000,
            createdAt = NOW,
        ),
        VoiceNote(
            id = "v2",
            taskId = "t1",
            filePath = "/files/v2.m4a",
            durationMillis = 8_000,
            createdAt = NOW,
        ),
    )

    // ── the few cross-screen models the dashboard reads ──────────────────────

    val BIRTHDAY = UpcomingBirthday(
        person = AYESHA,
        date = TODAY,
        daysAway = 0,
        ageTurning = 32,
    )

    /** The same birthday four days out: the ordinary day, where the card counts down instead. */
    val BIRTHDAY_SOON = BIRTHDAY.copy(date = TODAY.plusDays(4), daysAway = 4)

    val ANNIVERSARY = UpcomingAnniversary(
        person = NUSRAT,
        date = TODAY.plusDays(6),
        daysAway = 6,
        years = 9,
    )

    val COMING_UP: List<UpcomingMoment> = listOf(
        UpcomingMoment(
            person = AYESHA,
            moment = MOMENTS.last(),
            date = TODAY.plusDays(4),
            daysAway = 4,
        ),
        UpcomingMoment(
            person = NUSRAT,
            moment = PersonMoment(
                id = "m5",
                personId = NUSRAT.id,
                kind = MomentKind.EVENT,
                occurredAt = at(TODAY.plusDays(11), 12),
                note = "Retirement lunch",
            ),
            date = TODAY.plusDays(11),
            daysAway = 11,
        ),
    )
}
