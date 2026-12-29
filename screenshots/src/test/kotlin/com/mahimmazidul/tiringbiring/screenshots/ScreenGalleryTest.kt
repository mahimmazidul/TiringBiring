@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.model.HabitWeek
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.ReminderRepeat
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase
import com.mahimmazidul.tiringbiring.core.ui.adaptive.AdaptiveScaffold
import com.mahimmazidul.tiringbiring.core.ui.components.BottomBarItem
import com.mahimmazidul.tiringbiring.core.ui.components.MiniTimer
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringDarkColors
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSection
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardScreen
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardUiState
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleScreen
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleUiState
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonCardUi
import com.mahimmazidul.tiringbiring.feature.people.presentation.SinceContact
import com.mahimmazidul.tiringbiring.feature.quotes.presentation.QuotesScreen
import com.mahimmazidul.tiringbiring.feature.quotes.presentation.QuotesUiState
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.ReminderPreview
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersScreen
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksView
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksUiState
import com.mahimmazidul.tiringbiring.feature.timers.presentation.TimersScreen
import com.mahimmazidul.tiringbiring.feature.timers.presentation.TimersUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.ProjectSummary
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneId
import org.junit.Rule
import org.junit.Test

/**
 * Renders the shipping screens — the real composables, the real strings, the real theme — to
 * PNG files on the JVM. These are the images in `docs/screenshots/`, so the README cannot drift
 * away from what the app actually looks like.
 */
class ScreenGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun shell() {
        paparazzi.snapshot {
            TiringBiringTheme(
                themeMode = ThemeMode.DARK,
                reduceMotion = true,
                section = TiringSection.TIMERS,
            ) {
                AdaptiveScaffold(
                    items = listOf(
                        BottomBarItem("Today", Icons.Rounded.WbSunny, TiringDarkColors.tomato),
                        BottomBarItem("Tasks", Icons.Rounded.CheckCircle, TiringDarkColors.tomato),
                        BottomBarItem("Focus", Icons.Rounded.Timer, TiringDarkColors.sun),
                        BottomBarItem("People", Icons.Rounded.People, TiringDarkColors.rose),
                        BottomBarItem("Quotes", Icons.Rounded.FormatQuote, TiringDarkColors.lake),
                        BottomBarItem(
                            "Reminders",
                            Icons.Rounded.NotificationsActive,
                            TiringDarkColors.leaf,
                        ),
                    ),
                    selectedIndex = 2,
                    onSelect = {},
                    miniTimer = {
                        MiniTimer(
                            remaining = Duration.ofMinutes(18).plusSeconds(42),
                            isRunning = true,
                            label = "Focus",
                            onClick = {},
                        )
                    },
                ) { _ ->
                    TimersScreen(
                        uiState = TimersUiState(
                            phase = PomodoroPhase.FOCUS,
                            remaining = Duration.ofMinutes(18).plusSeconds(42),
                            total = Duration.ofMinutes(25),
                            isRunning = true,
                            completedFocusSessions = 2,
                            config = PomodoroConfig(focusMinutes = 25, shortBreakMinutes = 5),
                        ),
                        onIntent = {},
                    )
                }
            }
        }
    }

    @Test
    fun dashboard() {
        paparazzi.snapshot {
            DashboardFixture(themeMode = ThemeMode.DARK)
        }
    }

    @Test
    fun dashboardLight() {
        paparazzi.snapshot {
            DashboardFixture(themeMode = ThemeMode.LIGHT)
        }
    }

    @Test
    fun dashboardMono() {
        paparazzi.snapshot {
            DashboardFixture(themeMode = ThemeMode.DARK, monochrome = true)
        }
    }

    @Test
    fun dashboardMonoLight() {
        paparazzi.snapshot {
            DashboardFixture(themeMode = ThemeMode.LIGHT, monochrome = true)
        }
    }

    @Test
    fun tasks() {
        paparazzi.snapshot { TasksFixture(themeMode = ThemeMode.DARK) }
    }

    @Test
    fun tasksMono() {
        paparazzi.snapshot { TasksFixture(themeMode = ThemeMode.DARK, monochrome = true) }
    }

    @Test
    fun tasksLight() {
        paparazzi.snapshot { TasksFixture(themeMode = ThemeMode.LIGHT) }
    }

    @Test
    fun tasksMonoLight() {
        paparazzi.snapshot { TasksFixture(themeMode = ThemeMode.LIGHT, monochrome = true) }
    }

    @Test
    fun tasksCalendar() {
        paparazzi.snapshot { TasksFixture(themeMode = ThemeMode.DARK, view = TasksView.CALENDAR) }
    }

    @Test
    fun tasksCalendarLight() {
        paparazzi.snapshot { TasksFixture(themeMode = ThemeMode.LIGHT, view = TasksView.CALENDAR) }
    }

    @Test
    fun tasksDone() {
        paparazzi.snapshot { TasksFixture(themeMode = ThemeMode.DARK, view = TasksView.DONE) }
    }

    @Test
    fun tasksDoneLight() {
        paparazzi.snapshot { TasksFixture(themeMode = ThemeMode.LIGHT, view = TasksView.DONE) }
    }

    @Test
    fun timers() {
        paparazzi.snapshot { TimersFixture(themeMode = ThemeMode.DARK) }
    }

    @Test
    fun timersMonoLight() {
        paparazzi.snapshot { TimersFixture(themeMode = ThemeMode.LIGHT, monochrome = true) }
    }

    @Test
    fun timersMono() {
        paparazzi.snapshot { TimersFixture(themeMode = ThemeMode.DARK, monochrome = true) }
    }

    @Test
    fun timersLight() {
        paparazzi.snapshot { TimersFixture(themeMode = ThemeMode.LIGHT) }
    }

    @Test
    fun people() {
        paparazzi.snapshot { PeopleFixture(themeMode = ThemeMode.DARK) }
    }

    @Test
    fun peopleMono() {
        paparazzi.snapshot { PeopleFixture(themeMode = ThemeMode.DARK, monochrome = true) }
    }

    @Test
    fun peopleMonoLight() {
        paparazzi.snapshot { PeopleFixture(themeMode = ThemeMode.LIGHT, monochrome = true) }
    }

    @Test
    fun peopleLight() {
        paparazzi.snapshot { PeopleFixture(themeMode = ThemeMode.LIGHT) }
    }

    @Test
    fun quotes() {
        paparazzi.snapshot {
            TiringBiringTheme(
                themeMode = ThemeMode.DARK,
                reduceMotion = true,
                section = TiringSection.QUOTES,
            ) {
                QuotesScreen(
                    uiState = QuotesUiState(
                        isLoading = false,
                        daily = Quote(
                            id = 7,
                            text = "The days are long, but the years are short.",
                            author = "Gretchen Rubin",
                            category = "Time",
                            isDailyRotation = true,
                            isFavourite = true,
                        ),
                        library = LIBRARY,
                    ),
                    onIntent = {},
                    onShare = {},
                )
            }
        }
    }

    @Test
    fun reminders() {
        paparazzi.snapshot {
            TiringBiringTheme(
                themeMode = ThemeMode.DARK,
                reduceMotion = true,
                section = TiringSection.REMINDERS,
            ) {
                RemindersScreen(
                    uiState = RemindersUiState(
                        isLoading = false,
                        input = "call mum tomorrow at 6pm",
                        preview = ReminderPreview(
                            title = "call mum",
                            whenLabel = "Tomorrow · 18:00",
                            repeatLabel = null,
                            matchedTime = true,
                        ),
                        upcoming = listOf(
                            Reminder(
                                id = "r1",
                                title = "call mum",
                                remindAt = NOW.plusSeconds(64_800),
                                repeat = ReminderRepeat.WEEKLY,
                                createdAt = NOW,
                                updatedAt = NOW,
                            ),
                            Reminder(
                                id = "r2",
                                title = "water the plants",
                                remindAt = NOW.plusSeconds(172_800),
                                createdAt = NOW,
                                updatedAt = NOW,
                            ),
                        ),
                        missed = listOf(
                            Task(
                                id = "m1",
                                title = "Send the invoice",
                                dueAt = NOW.minusSeconds(86_400),
                                createdAt = NOW,
                                updatedAt = NOW,
                            ),
                        ),
                    ),
                    onIntent = {},
                )
            }
        }
    }

    private companion object {
        val NOW: Instant = Instant.parse("2026-12-25T09:00:00Z")

        val TASKS = listOf(
            Task(
                id = "t1",
                title = "Call the dentist about the crown",
                priority = Priority.P1,
                dueAt = Instant.parse("2026-12-25T06:00:00Z"),
                sortIndex = 0.0,
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "t2",
                title = "Draft the Q1 plan",
                priority = Priority.P2,
                projectId = "p1",
                spentMillis = 80 * 60_000L,
                sortIndex = 1.0,
                repeat = RepeatRule.Weekdays(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "t3",
                title = "Water the plants",
                isCompleted = true,
                completedAt = NOW,
                sortIndex = 2.0,
                createdAt = NOW,
                updatedAt = NOW,
            ),
        )

        /** The day the gallery is rendered on, so the calendar always has something on today. */
        val TODAY: LocalDate = LocalDate.now()

        private fun on(day: LocalDate, hour: Int, minute: Int): Instant =
            day.atTime(hour, minute).atZone(ZoneId.systemDefault()).toInstant()

        /** Three rules and two one-offs: a month with something on most of its days. */
        val CALENDAR_TASKS = listOf(
            Task(
                id = "c1",
                title = "Take the tablets",
                priority = Priority.P1,
                dueAt = on(TODAY, 9, 0),
                repeat = RepeatRule.Every(1),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "c2",
                title = "Water the plants",
                dueAt = on(TODAY, 18, 0),
                repeat = RepeatRule.Cycle(on = 3, off = 2),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "c3",
                title = "Call Ammu",
                dueAt = on(TODAY, 20, 30),
                repeat = RepeatRule.Weekdays(setOf(DayOfWeek.FRIDAY)),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "c4",
                title = "Send the December invoice",
                priority = Priority.P2,
                dueAt = on(TODAY.plusDays(4), 11, 0),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "c5",
                title = "Book the tickets for Eid",
                dueAt = on(TODAY.plusDays(11), 15, 0),
                createdAt = NOW,
                updatedAt = NOW,
            ),
        )

        /** The record: two days ago, yesterday and today, newest first. */
        val DONE_TASKS = listOf(
            Task(
                id = "h1",
                title = "Take the tablets",
                isCompleted = true,
                completedAt = on(TODAY, 9, 2),
                repeat = RepeatRule.Every(1),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "h2",
                title = "Water the plants",
                isCompleted = true,
                completedAt = on(TODAY, 8, 10),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "h3",
                title = "Pay the electricity bill",
                priority = Priority.P1,
                isCompleted = true,
                completedAt = on(TODAY.minusDays(1), 20, 5),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "h4",
                title = "Call the dentist about the crown",
                isCompleted = true,
                completedAt = on(TODAY.minusDays(1), 11, 40),
                createdAt = NOW,
                updatedAt = NOW,
            ),
            Task(
                id = "h5",
                title = "Draft the Q1 plan",
                isCompleted = true,
                completedAt = on(TODAY.minusDays(4), 16, 0),
                spentMillis = 45 * 60_000L,
                createdAt = NOW,
                updatedAt = NOW,
            ),
        )

        val PEOPLE = listOf(
            person("p1", "Ayesha", "Sister", PersonAccent.LAVENDER),
            person("p2", "Rafiq", "Old friend", PersonAccent.SAGE),
            person("p3", "Nusrat", "Mentor", PersonAccent.AMBER),
            person("p4", "Tanvir", "Cousin", PersonAccent.CLAY),
        )

        val LIBRARY = listOf(
            Quote(
                id = 8,
                text = "Amateurs sit and wait for inspiration.",
                author = "Chuck Close",
                category = "Work",
            ),
            Quote(
                id = 9,
                text = "What you do every day matters more.",
                author = "Gretchen Rubin",
                category = "Habits",
            ),
            Quote(
                id = 10,
                text = "Write it down, then it is real.",
                author = "Anonymous",
                category = "Notes",
            ),
        )

        fun person(id: String, name: String, relationship: String, accent: PersonAccent) = Person(
            id = id,
            name = name,
            relationship = relationship,
            birthday = MonthDay.of(3, 14),
            birthYear = 1994,
            lastContactedAt = NOW.minusSeconds(777_600),
            contactCadenceDays = 30,
            accent = accent,
            createdAt = NOW,
            updatedAt = NOW,
        )
    }

    private val timersState = TimersUiState(
        phase = PomodoroPhase.FOCUS,
        remaining = Duration.ofMinutes(18).plusSeconds(42),
        total = Duration.ofMinutes(25),
        isRunning = true,
        completedFocusSessions = 2,
        focusTaskId = "d2",
        focusTaskTitle = "Water the plants",
        openTasks = DASHBOARD_TASKS.filterNot(Task::isCompleted),
        config = PomodoroConfig(focusMinutes = 25, shortBreakMinutes = 5),
        history = listOf(
            TimerSession(
                id = "s1",
                phase = PomodoroPhase.FOCUS,
                startedAt = NOW.minusSeconds(1500),
                endedAt = NOW,
                planned = Duration.ofMinutes(25),
                actual = Duration.ofMinutes(25),
                wasCompleted = true,
            ),
        ),
    )

    private val tasksBoard = TasksUiState(
        isLoading = false,
        tasks = TASKS,
        project = ProjectSummary(
            project = Project(
                id = "p1",
                name = "Q1 planning",
                createdAt = NOW,
                updatedAt = NOW,
            ),
            done = 3,
            total = 7,
            subtasksLeft = 2,
            label = Tag(id = "g2", name = "Work", tint = 1, createdAt = NOW, updatedAt = NOW),
        ),
        tags = listOf(
            Tag(id = "g1", name = "Home", createdAt = NOW, updatedAt = NOW),
            Tag(id = "g2", name = "Work", tint = 1, createdAt = NOW, updatedAt = NOW),
            Tag(id = "g3", name = "Health", tint = 2, createdAt = NOW, updatedAt = NOW),
        ),
        tagsByTask = mapOf(
            "t2" to listOf(Tag(id = "g2", name = "Work", tint = 1, createdAt = NOW, updatedAt = NOW)),
        ),
        subtasksByParent = mapOf(
            "t2" to listOf(
                Task(
                    id = "t2a",
                    title = "List the three outcomes",
                    parentTaskId = "t2",
                    sortIndex = 0.0,
                    createdAt = NOW,
                    updatedAt = NOW,
                ),
                Task(
                    id = "t2b",
                    title = "Ask Rumi for the numbers",
                    parentTaskId = "t2",
                    isCompleted = true,
                    completedAt = NOW,
                    sortIndex = 1.0,
                    createdAt = NOW,
                    updatedAt = NOW,
                ),
            ),
        ),
        nextAnniversary = DASHBOARD_ANNIVERSARY,
    )

    /** The board the calendar and the record read: dated tasks, and a history behind them. */
    private val datedBoard
        get() = tasksBoard.copy(tasks = CALENDAR_TASKS, subtasksByParent = emptyMap(), done = DONE_TASKS)

    @Composable
    private fun TasksFixture(
        themeMode: ThemeMode,
        monochrome: Boolean = false,
        view: TasksView = TasksView.BOARD,
    ) {
        TiringBiringTheme(
            themeMode = themeMode,
            monochrome = monochrome,
            reduceMotion = true,
            section = TiringSection.TASKS,
        ) {
            TasksScreen(
                uiState = if (view == TasksView.BOARD) tasksBoard else datedBoard,
                onIntent = {},
                onOpenTask = {},
                initialView = view,
            )
        }
    }

    @Composable
    private fun PeopleFixture(themeMode: ThemeMode, monochrome: Boolean = false) {
        TiringBiringTheme(
            themeMode = themeMode,
            monochrome = monochrome,
            reduceMotion = true,
            section = TiringSection.PEOPLE,
        ) {
            PeopleScreen(
                uiState = PeopleUiState(
                    isLoading = false,
                    cards = PEOPLE.map { person ->
                        PersonCardUi(
                            person = person,
                            sinceContact = SinceContact.DaysAgo(9),
                            overdueDays = 0,
                        )
                    },
                    reachOut = listOf(
                        PersonCardUi(
                            person = PEOPLE.first(),
                            sinceContact = SinceContact.DaysAgo(41),
                            overdueDays = 11,
                        ),
                    ),
                ),
                onIntent = {},
                onOpenPerson = {},
            )
        }
    }

    @Composable
    private fun TimersFixture(themeMode: ThemeMode, monochrome: Boolean = false) {
        TiringBiringTheme(
            themeMode = themeMode,
            monochrome = monochrome,
            reduceMotion = true,
            section = TiringSection.TIMERS,
        ) {
            TimersScreen(uiState = timersState, onIntent = {})
        }
    }

}

/** The sample day the Today snapshots draw, kept out of the fixture so it stays short. */
private val DASHBOARD_NOW: Instant = Instant.parse("2026-12-25T09:00:00Z")

private val DASHBOARD_TASKS = listOf(
    Task(
        id = "d1",
        title = "Send the invoice",
        priority = Priority.P1,
        dueAt = DASHBOARD_NOW,
        sortIndex = 0.0,
        createdAt = DASHBOARD_NOW,
        updatedAt = DASHBOARD_NOW,
    ),
    Task(
        id = "d2",
        title = "Water the plants",
        priority = Priority.P2,
        sortIndex = 1.0,
        createdAt = DASHBOARD_NOW,
        updatedAt = DASHBOARD_NOW,
    ),
    Task(
        id = "d3",
        title = "Call the dentist",
        priority = Priority.P3,
        isCompleted = true,
        completedAt = Instant.parse("2026-12-25T11:20:00Z"),
        sortIndex = 2.0,
        createdAt = DASHBOARD_NOW,
        updatedAt = DASHBOARD_NOW,
    ),
)

private val DASHBOARD_HABITS = listOf(
    HabitWeek(
        habit = Habit(
            id = "h1",
            name = "Read 20 pages",
            createdAt = DASHBOARD_NOW,
            updatedAt = DASHBOARD_NOW,
        ),
        days = (0..6L).map { back -> LocalDate.of(2026, 12, 25).minusDays(6 - back) },
        checked = listOf(0L, 1L, 3L, 4L, 5L).map { back -> LocalDate.of(2026, 12, 25).minusDays(back) }.toSet(),
        streak = 12,
    ),
    HabitWeek(
        habit = Habit(
            id = "h2",
            name = "Walk after dinner",
            createdAt = DASHBOARD_NOW,
            updatedAt = DASHBOARD_NOW,
        ),
        days = (0..6L).map { back -> LocalDate.of(2026, 12, 25).minusDays(6 - back) },
        checked = listOf(4L, 5L, 6L).map { back -> LocalDate.of(2026, 12, 25).minusDays(back) }.toSet(),
        streak = 3,
    ),
    HabitWeek(
        habit = Habit(
            id = "h3",
            name = "Water the plants",
            days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
            createdAt = DASHBOARD_NOW,
            updatedAt = DASHBOARD_NOW,
        ),
        days = (0..6L).map { back -> LocalDate.of(2026, 12, 25).minusDays(6 - back) },
        checked = listOf(2L, 4L).map { back -> LocalDate.of(2026, 12, 25).minusDays(back) }.toSet(),
        streak = 2,
    ),
)

private val DASHBOARD_ANNIVERSARY = UpcomingAnniversary(
    person = Person(
        id = "p9",
        name = "Amma & Abbu",
        anniversary = MonthDay.of(3, 12),
        anniversaryYear = 1993,
        accent = PersonAccent.SAGE,
        createdAt = DASHBOARD_NOW,
        updatedAt = DASHBOARD_NOW,
    ),
    date = LocalDate.of(2027, 3, 12),
    daysAway = 77,
    years = 34,
)

private val DASHBOARD_REMINDER = Reminder(
    id = "r1",
    title = "Stand up and walk",
    remindAt = Instant.parse("2026-12-25T16:00:00Z"),
    createdAt = DASHBOARD_NOW,
    updatedAt = DASHBOARD_NOW,
)

private val DASHBOARD_BIRTHDAY = UpcomingBirthday(
    person = Person(
        id = "p0",
        name = "Amma",
        relationship = "Mother",
        birthday = MonthDay.of(12, 25),
        birthYear = 1965,
        accent = PersonAccent.SAGE,
        createdAt = DASHBOARD_NOW,
        updatedAt = DASHBOARD_NOW,
    ),
    date = LocalDate.of(2026, 12, 25),
    daysAway = 0,
    ageTurning = 61,
)

/**
 * The dashboard in whichever palette is asked for — the mono twins need no separate fixture, just
 * the same screen with `monochrome` on.
 */
@Composable
private fun DashboardFixture(themeMode: ThemeMode, monochrome: Boolean = false) {
    TiringBiringTheme(
        themeMode = themeMode,
        monochrome = monochrome,
        reduceMotion = true,
        section = TiringSection.TODAY,
    ) {
        DashboardScreen(
            uiState = DashboardUiState.Ready(
                displayName = "Mahim",
                dayPhase = DayPhase.EVENING,
                taskSummary = TaskSummary(total = 5, completed = 2),
                dailyQuote = Quote(
                    id = 1,
                    text = "What stands in the way becomes the way.",
                    author = "Marcus Aurelius",
                    category = "Stoicism",
                ),
                date = LocalDate.of(2026, 12, 25),
                openTasks = DASHBOARD_TASKS.filterNot(Task::isCompleted),
                doneTasks = DASHBOARD_TASKS.filter(Task::isCompleted),
                nextReminder = DASHBOARD_REMINDER,
                focusMillisToday = 80 * 60_000L,
                focusSessionsToday = 3,
                nextBirthday = DASHBOARD_BIRTHDAY,
                habits = DASHBOARD_HABITS,
                nextAnniversary = DASHBOARD_ANNIVERSARY,
            ),
            onOpenTasks = {},
            onOpenSettings = {},
            onOpenQuotes = {},
        )
    }
}
