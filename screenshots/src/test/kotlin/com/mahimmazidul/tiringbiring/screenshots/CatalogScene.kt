@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.TimerMode
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase
import com.mahimmazidul.tiringbiring.core.ui.adaptive.AdaptiveScaffold
import com.mahimmazidul.tiringbiring.core.ui.components.BottomBarItem
import com.mahimmazidul.tiringbiring.core.ui.components.MiniTimer
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSection
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardScreen
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardUiState
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.HabitSheet
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.QuickAction
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.QuickAddSpeedDial
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleScreen
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleUiState
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonCardUi
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonEditor
import com.mahimmazidul.tiringbiring.feature.people.presentation.SinceContact
import com.mahimmazidul.tiringbiring.feature.people.presentation.detail.MomentComposer
import com.mahimmazidul.tiringbiring.feature.people.presentation.detail.PersonDetailScreen
import com.mahimmazidul.tiringbiring.feature.people.presentation.detail.PersonDetailUiState
import com.mahimmazidul.tiringbiring.feature.quotes.presentation.QuotesScreen
import com.mahimmazidul.tiringbiring.feature.quotes.presentation.QuotesUiState
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.ReminderPreview
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersScreen
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksView
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.AddTaskSheet
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.BoardManageSheet
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.CalendarPickerSheet
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.RepeatPicker
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.TaskEditSheet
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskEditDraft
import com.mahimmazidul.tiringbiring.feature.timers.presentation.TimersScreen
import com.mahimmazidul.tiringbiring.feature.timers.presentation.TimersUiState
import java.time.Duration

/**
 * Every catalogued screen or state, drawn once per condition.
 *
 * A scene is the shipping composable plus a state — no mockups, no props drawn by hand — so an
 * image that looks wrong is the app looking wrong. The catalogue key is the same one
 * `visual_check.yml` counts by, which is what lets the report say "rendered" and mean it.
 */
internal object CatalogScene {

    @Composable
    fun Render(
        stateId: String,
        light: Boolean,
        monochrome: Boolean = false,
        dynamic: Boolean = false,
    ) {
        val themeMode = if (light) ThemeMode.LIGHT else ThemeMode.DARK
        val surface = stateId.substringBefore('.')
        TiringBiringTheme(
            themeMode = themeMode,
            useDynamicColor = dynamic,
            monochrome = monochrome,
            reduceMotion = true,
            section = sectionOf(surface),
        ) {
            when (surface) {
                "dashboard" -> Dashboard(stateId)
                "tasks_board" -> Tasks(stateId, TasksView.BOARD)
                "tasks_calendar" -> Tasks(stateId, TasksView.CALENDAR)
                "tasks_week" -> Tasks(stateId, TasksView.WEEK)
                "tasks_done" -> Tasks(stateId, TasksView.DONE)
                "task_detail" -> TaskDetail(stateId)
                "timers" -> Timers(stateId)
                "people" -> People(stateId)
                "person_detail" -> PersonDetail(stateId)
                "quotes" -> Quotes(stateId)
                "reminders" -> Reminders(stateId)
                "shell" -> Shell(stateId)
                else -> error("No scene for $stateId")
            }
        }
    }

    private fun sectionOf(surface: String): TiringSection = when (surface) {
        "dashboard", "shell" -> TiringSection.TODAY
        "tasks_board", "tasks_calendar", "tasks_week", "tasks_done", "task_detail" -> TiringSection.TASKS
        "timers" -> TiringSection.TIMERS
        "people", "person_detail" -> TiringSection.PEOPLE
        "quotes" -> TiringSection.QUOTES
        else -> TiringSection.REMINDERS
    }

    // ── dashboard ────────────────────────────────────────────────────────────

    @Composable
    private fun Dashboard(stateId: String) {
        val data = CatalogData
        val ready = DashboardUiState.Ready(
            displayName = "Mahim",
            dayPhase = DayPhase.MORNING,
            taskSummary = data.SUMMARY,
            dailyQuote = data.QUOTE,
            date = data.TODAY,
            openTasks = data.TASKS,
            doneTasks = data.DONE_TASKS.take(2),
            focusMillisToday = 75 * 60_000L,
            focusSessionsToday = 3,
            habits = data.HABITS,
        )
        val state: DashboardUiState = if (stateId.endsWith("loading")) {
            DashboardUiState.Loading
        } else {
            when (stateId) {
                "dashboard.ready_empty" -> ready.copy(
                    taskSummary = data.SUMMARY.copy(total = 0, completed = 0),
                    dailyQuote = null,
                    openTasks = emptyList(),
                    doneTasks = emptyList(),
                    focusMillisToday = 0L,
                    focusSessionsToday = 0,
                    habits = emptyList(),
                )
                "dashboard.birthday_and_anniversary" -> ready.copy(
                    nextBirthday = data.BIRTHDAY,
                    nextAnniversary = data.ANNIVERSARY,
                    upcomingMoments = data.COMING_UP,
                )
                "dashboard.ready_populated" -> ready.copy(
                    nextBirthday = data.BIRTHDAY,
                    upcomingMoments = data.COMING_UP,
                )
                else -> ready
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            DashboardScreen(
                uiState = state,
                onOpenTasks = {},
                onOpenSettings = {},
                onOpenQuotes = {},
            )
            when (stateId) {
                "dashboard.habits_sheet" -> HabitSheet(
                    habits = data.HABITS,
                    onAdd = { _, _ -> },
                    onRename = { _, _ -> },
                    onArchive = {},
                    onRemove = {},
                    onMove = { _, _ -> },
                    onDismiss = {},
                )
                "dashboard.quick_add_speed_dial" -> QuickAddSpeedDial(
                    actions = listOf(
                        QuickAction("Task", Icons.Rounded.Add, {}),
                        QuickAction("Focus", Icons.Rounded.Timer, {}),
                        QuickAction("Moment", Icons.Rounded.People, {}),
                        QuickAction("Quote", Icons.Rounded.FormatQuote, {}),
                    ),
                )
                else -> Unit
            }
        }
    }

    // ── tasks ────────────────────────────────────────────────────────────────

    @Composable
    private fun Tasks(stateId: String, view: TasksView) {
        val data = CatalogData
        val base = TasksUiState(
            isLoading = stateId.endsWith("loading"),
            tasks = data.TASKS,
            projects = listOf(data.PROJECT, data.READ_PROJECT),
            tags = listOf(data.TAG_ERRAND, data.TAG_DEEP),
            tagsByTask = data.TAGS_BY_TASK,
            subtasksByParent = data.SUBTASKS,
            templates = data.TEMPLATES,
            project = com.mahimmazidul.tiringbiring.feature.tasks.presentation.ProjectSummary(
                project = data.PROJECT,
                done = 1,
                total = 3,
                subtasksLeft = 2,
                label = data.TAG_DEEP,
            ),
            done = data.DONE_TASKS,
        )
        val state = when (stateId) {
            "tasks_board.empty", "tasks_calendar.empty", "tasks_week.empty", "tasks_done.empty" ->
                base.copy(tasks = emptyList(), done = emptyList())
            "tasks_board.tag_filtered" -> base.copy(activeTagId = data.TAG_DEEP.id)
            "tasks_board.bulk_selecting" ->
                base.copy(selecting = true, selection = setOf("t1", "t3"))
            "tasks_board.pending_undo" -> base.copy(pendingUndo = listOf(data.TASKS.first()))
            "tasks_board.add_task_sheet" -> base.copy(isEditorVisible = true)
            "tasks_calendar.populated", "tasks_week.populated", "tasks_done.populated" ->
                base.copy(tasks = data.DATED_TASKS)
            else -> base
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (view == TasksView.DONE) {
                TasksScreen(uiState = state, onIntent = {}, onOpenTask = {}, initialView = TasksView.DONE)
            } else {
                TasksScreen(uiState = state, onIntent = {}, onOpenTask = {}, initialView = view)
            }
            when (stateId) {
                "tasks_board.add_task_sheet" -> AddTaskSheet(
                    onDismiss = {},
                    onCreate = {},
                    templates = data.TEMPLATES,
                )
                "tasks_board.edit_task_sheet" -> TaskEditSheet(
                    draft = TaskEditDraft.of(data.TASKS.first()),
                    onIntent = {},
                )
                "tasks_board.repeat_picker" -> RepeatPicker(
                    rule = RepeatRule.Weekdays(java.time.DayOfWeek.entries.toSet()),
                    onChange = {},
                )
                "tasks_board.calendar_picker_sheet" -> CalendarPickerSheet(
                    initial = data.TODAY,
                    onDismiss = {},
                    onPick = {},
                    marks = data.DATED_TASKS
                        .mapNotNull { task -> task.dueAt }
                        .groupingBy { instant ->
                            instant.atZone(CatalogData.ZONE).toLocalDate()
                        }
                        .eachCount(),
                )
                "tasks_board.board_manage_sheet" -> BoardManageSheet(
                    tags = listOf(data.TAG_ERRAND, data.TAG_DEEP),
                    projects = listOf(data.PROJECT, data.READ_PROJECT),
                    onRenameTag = { _, _ -> },
                    onDeleteTag = {},
                    onCreateTag = {},
                    onRenameProject = { _, _ -> },
                    onDeleteProject = {},
                    onCreateProject = {},
                    onDismiss = {},
                )
                else -> Unit
            }
        }
    }

    @Composable
    private fun TaskDetail(stateId: String) {
        val data = CatalogData
        val state: TaskDetailUiState = when (stateId) {
            "task_detail.loading" -> TaskDetailUiState.Loading
            "task_detail.minimal" -> TaskDetailUiState.Ready(task = data.TASKS[3])
            "task_detail.edit_sheet" -> TaskDetailUiState.Ready(
                task = data.TASKS.first(),
                projects = listOf(data.PROJECT, data.READ_PROJECT),
                tags = listOf(data.TAG_ERRAND, data.TAG_DEEP),
                tagIds = setOf(data.TAG_ERRAND.id),
                editor = TaskEditDraft.of(data.TASKS.first()),
            )
            else -> TaskDetailUiState.Ready(
                task = data.TASKS.first(),
                voiceNotes = data.VOICE_NOTES,
                attachments = data.ATTACHMENTS,
                projects = listOf(data.PROJECT, data.READ_PROJECT),
                tags = listOf(data.TAG_ERRAND, data.TAG_DEEP),
                tagIds = setOf(data.TAG_ERRAND.id),
            )
        }
        TaskDetailScreen(uiState = state, onBack = {}, onToggleCompletion = {}, onDelete = {})
    }

    // ── timers ───────────────────────────────────────────────────────────────

    @Composable
    private fun Timers(stateId: String) {
        val data = CatalogData
        val focusTask = data.TASKS[1]
        val idle = TimersUiState(
            mode = TimerMode.POMODORO,
            phase = PomodoroPhase.FOCUS,
            remaining = Duration.ofMinutes(25),
            total = Duration.ofMinutes(25),
            config = PomodoroConfig.Default,
            focusTaskId = focusTask.id,
            focusTaskTitle = focusTask.title,
            openTasks = data.TASKS,
        )
        val state = when (stateId) {
            "timers.pomodoro_focus_running" -> idle.copy(
                remaining = Duration.ofMinutes(17).plusSeconds(12),
                isRunning = true,
                completedFocusSessions = 2,
            )
            "timers.pomodoro_idle" -> idle
            "timers.pomodoro_short_break" -> idle.copy(
                phase = PomodoroPhase.SHORT_BREAK,
                remaining = Duration.ofMinutes(4).plusSeconds(30),
                total = Duration.ofMinutes(10),
                isRunning = true,
                config = PomodoroConfig(
                    focusMinutes = 50,
                    shortBreakMinutes = 10,
                    longBreakMinutes = 20,
                    longBreakInterval = 3,
                ),
            )
            "timers.pomodoro_long_break" -> idle.copy(
                phase = PomodoroPhase.LONG_BREAK,
                remaining = Duration.ofMinutes(17),
                total = Duration.ofMinutes(20),
                isRunning = true,
                config = PomodoroConfig(
                    focusMinutes = 90,
                    shortBreakMinutes = 10,
                    longBreakMinutes = 20,
                    longBreakInterval = 2,
                ),
            )
            "timers.flow_mode" -> idle.copy(
                mode = TimerMode.FLOW,
                remaining = Duration.ZERO,
                total = Duration.ZERO,
                isRunning = true,
                flowElapsed = Duration.ofMinutes(48),
                flowBudget = Duration.ofMinutes(6),
            )
            "timers.flow_break_available" -> idle.copy(
                mode = TimerMode.FLOW,
                isRunning = true,
                flowElapsed = Duration.ofMinutes(71),
                flowBudget = Duration.ofMinutes(12),
                flowBreakRemaining = Duration.ofMinutes(3),
            )
            "timers.history_populated" -> idle.copy(
                history = data.SESSIONS,
                completedFocusSessions = 3,
                isRunning = false,
            )
            else -> idle
        }
        TimersScreen(uiState = state, onIntent = {})
    }

    // ── people ───────────────────────────────────────────────────────────────

    @Composable
    private fun People(stateId: String) {
        val data = CatalogData
        val cards = data.PEOPLE.map { person ->
            PersonCardUi(
                person = person,
                sinceContact = when (person.id) {
                    data.AYESHA.id -> SinceContact.DaysAgo(9)
                    data.RAFIQ.id -> SinceContact.DaysAgo(40)
                    data.NUSRAT.id -> SinceContact.DaysAgo(3)
                    else -> SinceContact.Never
                },
                overdueDays = when (person.id) {
                    data.RAFIQ.id -> 26
                    else -> 0
                },
            )
        }
        val state = when (stateId) {
            "people.empty" -> PeopleUiState(isLoading = false)
            "people.reach_out_overdue" -> PeopleUiState(
                isLoading = false,
                cards = cards.filter { it.person.id != data.RAFIQ.id },
                reachOut = cards.filter { it.overdueDays > 0 },
                birthdays = listOf(data.BIRTHDAY),
            )
            "people.archived_section" -> PeopleUiState(
                isLoading = false,
                cards = cards,
                archived = listOf(data.ARCHIVED),
            )
            "people.editor_add_sheet" -> PeopleUiState(
                isLoading = false,
                cards = cards,
                editor = PersonEditor(),
            )
            "people.editor_edit_sheet" -> PeopleUiState(
                isLoading = false,
                cards = cards,
                editor = PersonEditor(
                    personId = data.AYESHA.id,
                    name = data.AYESHA.name,
                    relationship = data.AYESHA.relationship.orEmpty(),
                    birthdayText = "1/9",
                    birthYearText = "1994",
                    cadenceDays = 30,
                ),
            )
            else -> PeopleUiState(
                isLoading = false,
                cards = cards,
                reachOut = cards.filter { it.overdueDays > 0 },
                birthdays = listOf(data.BIRTHDAY),
            )
        }
        PeopleScreen(uiState = state, onIntent = {}, onOpenPerson = {})
    }

    @Composable
    private fun PersonDetail(stateId: String) {
        val data = CatalogData
        val base = PersonDetailUiState(
            isLoading = false,
            person = data.AYESHA,
            sinceContact = SinceContact.DaysAgo(9),
            overdueDays = 0,
            nextBirthday = data.BIRTHDAY,
            moments = data.MOMENTS,
            today = data.TODAY,
            reminderScheduled = true,
        )
        val state = when (stateId) {
            "person_detail.no_moments" -> base.copy(moments = emptyList(), reminderScheduled = false)
            "person_detail.moment_composer" -> base.copy(
                composer = MomentComposer(
                    isOpen = true,
                    kind = com.mahimmazidul.tiringbiring.core.domain.model.MomentKind.EVENT,
                    note = "Mos",
                    date = data.TODAY.plusDays(16),
                ),
            )
            "person_detail.edit_sheet" -> base.copy(
                editor = PersonEditor(
                    personId = data.AYESHA.id,
                    name = data.AYESHA.name,
                    relationship = data.AYESHA.relationship.orEmpty(),
                    birthdayText = "1/9",
                    birthYearText = "1994",
                    cadenceDays = 30,
                ),
            )
            else -> base
        }
        PersonDetailScreen(
            uiState = state,
            onBack = {},
            onMarkContacted = {},
            onRemindMe = {},
            onOpenComposer = {},
            onCloseComposer = {},
            onKindChanged = {},
            onNoteChanged = {},
            onDateChanged = {},
            onSaveMoment = {},
            onDeleteMoment = {},
            onArchive = {},
            onEdit = {},
            onEditorIntent = {},
            onForget = {},
        )
    }

    // ── quotes and reminders ─────────────────────────────────────────────────

    @Composable
    private fun Quotes(stateId: String) {
        val data = CatalogData
        val state = when (stateId) {
            "quotes.spotlight" -> QuotesUiState(
                daily = data.QUOTE,
                library = data.LIBRARY,
                isLoading = false,
                spotlight = data.LIBRARY[2],
            )
            "quotes.search_and_favourites" -> QuotesUiState(
                daily = data.QUOTE,
                library = data.LIBRARY.filter { it.isFavourite },
                query = "the work",
                favouritesOnly = true,
                isLoading = false,
            )
            "quotes.empty" -> QuotesUiState(isLoading = false, query = "the work")
            else -> QuotesUiState(
                daily = data.QUOTE,
                library = data.LIBRARY,
                isLoading = false,
            )
        }
        QuotesScreen(uiState = state, onIntent = {}, onShare = {})
    }

    @Composable
    private fun Reminders(stateId: String) {
        val data = CatalogData
        val state = when (stateId) {
            "reminders.empty" -> RemindersUiState(isLoading = false)
            "reminders.missed_sweep" -> RemindersUiState(
                isLoading = false,
                upcoming = data.REMINDERS,
                missed = listOf(data.TASKS[0], data.TASKS[2]),
            )
            else -> RemindersUiState(
                isLoading = false,
                input = "call mum tomorrow at 6pm",
                preview = ReminderPreview(
                    title = "call mum",
                    whenLabel = "Tomorrow · 18:00",
                    repeatLabel = null,
                    matchedTime = true,
                ),
                upcoming = data.REMINDERS,
                missed = listOf(data.TASKS[0]),
            )
        }
        RemindersScreen(uiState = state, onIntent = {})
    }

    // ── the shell ────────────────────────────────────────────────────────────

    @Composable
    private fun Shell(stateId: String) {
        val data = CatalogData
        val miniTimer = if (stateId == "shell.compact_mini_timer") {
            @Composable {
                MiniTimer(
                    remaining = Duration.ofMinutes(12).plusSeconds(30),
                    isRunning = true,
                    label = "Focus",
                    onClick = {},
                )
            }
        } else {
            null
        }
        AdaptiveScaffold(
            items = items(),
            selectedIndex = 0,
            onSelect = {},
            miniTimer = miniTimer,
        ) {
            DashboardScreen(
                uiState = DashboardUiState.Ready(
                    displayName = "Mahim",
                    dayPhase = DayPhase.MORNING,
                    taskSummary = data.SUMMARY,
                    dailyQuote = data.QUOTE,
                    date = data.TODAY,
                    openTasks = data.TASKS,
                    habits = data.HABITS,
                ),
                onOpenTasks = {},
                onOpenSettings = {},
                onOpenQuotes = {},
            )
        }
    }

    private fun items(): List<BottomBarItem> = listOf(
        BottomBarItem("Today", Icons.Rounded.WbSunny),
        BottomBarItem("Tasks", Icons.Rounded.CheckCircle),
        BottomBarItem("Focus", Icons.Rounded.Timer),
        BottomBarItem("People", Icons.Rounded.People),
        BottomBarItem("Quotes", Icons.Rounded.FormatQuote),
        BottomBarItem("Reminders", Icons.Rounded.NotificationsActive),
    )
}
