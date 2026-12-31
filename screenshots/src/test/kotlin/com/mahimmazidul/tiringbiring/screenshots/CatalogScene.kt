@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.core.app.ActivityOptionsCompat
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroConfig
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.RepeatRule
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TimerMode
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.domain.routine.ExamRoutineParser
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase
import com.mahimmazidul.tiringbiring.core.ui.adaptive.AdaptiveScaffold
import com.mahimmazidul.tiringbiring.core.ui.components.BottomBarItem
import com.mahimmazidul.tiringbiring.core.ui.components.MiniTimer
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSection
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardScreen
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.DashboardUiState
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.QuickAction
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.QuickAddSpeedDial
import com.mahimmazidul.tiringbiring.feature.notes.presentation.NoteDay
import com.mahimmazidul.tiringbiring.feature.notes.presentation.NoteLine
import com.mahimmazidul.tiringbiring.feature.notes.presentation.NotesScreen
import com.mahimmazidul.tiringbiring.feature.notes.presentation.NotesUiState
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
import com.mahimmazidul.tiringbiring.feature.quotes.share.QuoteShareImage
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.ReminderPreview
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersScreen
import com.mahimmazidul.tiringbiring.feature.reminders.presentation.RemindersUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.ProjectSummary
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.TasksView
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.RepeatPicker
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskDetailUiState
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail.TaskEditDraft
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.paste.PasteRow
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.paste.PasteScreen
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.paste.PasteUiState
import com.mahimmazidul.tiringbiring.feature.timers.presentation.TimersScreen
import com.mahimmazidul.tiringbiring.feature.timers.presentation.TimersUiState
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalTime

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
        TiringBiringTheme(
            themeMode = if (light) ThemeMode.LIGHT else ThemeMode.DARK,
            useDynamicColor = dynamic,
            monochrome = monochrome,
            reduceMotion = true,
            section = sectionOf(stateId.substringBefore('.')),
        ) {
            // The person editor opens the photo picker, and a picker asks for a result registry:
            // inside a real window it finds the activity's, and here there is no activity. The
            // stand-in below launches nothing, which is exactly what a screenshot wants.
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides SandboxResultOwner) {
                Scene(stateId)
            }
        }
    }

    /**
     * The same scene, inside the shell. At 600dp and 840dp the shell draws a rail instead of the
     * floating bar, and a screen photographed without it would be a picture of the wrong layout.
     */
    @Composable
    fun RenderInShell(stateId: String, light: Boolean) {
        TiringBiringTheme(
            themeMode = if (light) ThemeMode.LIGHT else ThemeMode.DARK,
            reduceMotion = true,
            section = sectionOf(stateId.substringBefore('.')),
        ) {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides SandboxResultOwner) {
                AdaptiveScaffold(items = items(), selectedIndex = 0, onSelect = {}) {
                    Scene(stateId)
                }
            }
        }
    }

    /** The catalogue, one branch per surface. The state itself is built by [stateOf]. */
    @Composable
    private fun Scene(stateId: String) {
        when (stateId.substringBefore('.')) {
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
            "notes" -> Notes(stateId)
            "paste" -> Paste(stateId)
            else -> Shell(stateId)
        }
    }

    private fun sectionOf(surface: String): TiringSection = when (surface) {
        "dashboard", "shell" -> TiringSection.TODAY
        "tasks_board", "tasks_calendar", "tasks_week", "tasks_done", "task_detail" -> TiringSection.TASKS
        "timers" -> TiringSection.TIMERS
        "people", "person_detail" -> TiringSection.PEOPLE
        "quotes" -> TiringSection.QUOTES
        "paste" -> TiringSection.TASKS
        "notes" -> TiringSection.TODAY
        else -> TiringSection.REMINDERS
    }

    // ── notes ────────────────────────────────────────────────────────────────

    @Composable
    private fun Notes(stateId: String) {
        val notes = if (stateId == "notes.empty") emptyList() else NOTES_DAYS
        NotesScreen(
            uiState = NotesUiState(
                isLoading = false,
                days = notes,
                today = CatalogData.TODAY,
                draft = if (stateId == "notes.draft") "The boiler man comes at four." else "",
            ),
            onBack = {},
            onDraftChange = {},
            onAdd = {},
            onStartEditing = { _, _ -> },
            onEditingChange = {},
            onSaveEditing = {},
            onCancelEditing = {},
            onDelete = {},
            onAskClear = {},
            onCancelClear = {},
            onConfirmClear = {},
            onDismissMessage = {},
        )
    }

    // ── paste ────────────────────────────────────────────────────────────────

    /**
     * The real parser running over a real routine: the preview is only worth a picture if the rows
     * in it were read rather than typed into the fixture.
     */
    @Composable
    private fun Paste(stateId: String) {
        val text = SAMPLE_ROUTINE
        val parsed = ExamRoutineParser().parse(text, today = CatalogData.TODAY).mapIndexed { index, row ->
            PasteRow(
                id = index,
                subject = row.subject,
                day = row.day,
                time = row.time,
                isIncluded = index != 1,
                raw = row.raw,
            )
        }
        PasteScreen(
            uiState = when (stateId) {
                "paste.empty" -> PasteUiState()
                "paste.added" -> PasteUiState(text = text, rows = parsed, addedTasks = parsed.size - 1)
                "paste.preview" -> PasteUiState(text = text, rows = parsed)
                else -> PasteUiState(text = text, rows = parsed)
            },
            onBack = {},
            onTextChange = {},
            onToggleRow = {},
            onAdd = {},
        )
    }

    // ── dashboard ────────────────────────────────────────────────────────────

    private fun dashboardState(stateId: String): DashboardUiState {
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
            nextBirthday = data.BIRTHDAY_SOON,
        )
        return when (stateId) {
            "dashboard.loading" -> DashboardUiState.Loading
            "dashboard.ready_empty" -> ready.copy(
                taskSummary = data.SUMMARY.copy(total = 0, completed = 0),
                dailyQuote = null,
                openTasks = emptyList(),
                doneTasks = emptyList(),
                focusMillisToday = 0L,
                focusSessionsToday = 0,
                habits = emptyList(),
                nextBirthday = null,
            )
            "dashboard.birthday_and_anniversary" -> ready.copy(
                nextAnniversary = data.ANNIVERSARY,
                upcomingMoments = data.COMING_UP,
            )
            else -> ready.copy(upcomingMoments = data.COMING_UP)
        }
    }

    @Composable
    private fun Dashboard(stateId: String) {
        Box(modifier = Modifier.fillMaxSize()) {
            DashboardScreen(
                uiState = dashboardState(stateId),
                onOpenTasks = {},
                onOpenSettings = {},
                onOpenQuotes = {},
            )
            when (stateId) {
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

    private fun tasksState(stateId: String): TasksUiState {
        val data = CatalogData
        val base = TasksUiState(
            isLoading = false,
            tasks = data.TASKS,
            projects = listOf(data.PROJECT, data.READ_PROJECT),
            tags = listOf(data.TAG_ERRAND, data.TAG_DEEP),
            tagsByTask = data.TAGS_BY_TASK,
            subtasksByParent = data.SUBTASKS,
            templates = data.TEMPLATES,
            project = ProjectSummary(
                project = data.PROJECT,
                done = 1,
                total = 3,
                subtasksLeft = 2,
                label = data.TAG_DEEP,
            ),
            done = data.DONE_TASKS,
        )
        return when (stateId) {
            "tasks_board.empty", "tasks_calendar.empty", "tasks_week.empty", "tasks_done.empty" ->
                base.copy(tasks = emptyList(), done = emptyList())
            "tasks_board.tag_filtered" -> base.copy(activeTagId = data.TAG_DEEP.id)
            "tasks_board.bulk_selecting" -> base.copy(selecting = true, selection = setOf("t1", "t3"))
            "tasks_board.pending_undo" -> base.copy(pendingUndo = listOf(data.TASKS.first()))
            "tasks_board.add_task_sheet" -> base.copy(isEditorVisible = true)
            "tasks_calendar.populated", "tasks_week.populated", "tasks_done.populated" ->
                base.copy(tasks = data.DATED_TASKS)
            else -> base
        }
    }

    @Composable
    private fun Tasks(stateId: String, view: TasksView) {
        Box(modifier = Modifier.fillMaxSize()) {
            TasksScreen(
                uiState = tasksState(stateId),
                onIntent = {},
                onOpenTask = {},
                initialView = view,
            )
            // The repeat picker is a row of pills inside the page, not a dialog, so it composes
            // here the way it composes in the app. The rest of the drawers are sheets, and a sheet
            // is a dialog window: those states are device states in visual_check.yml.
            if (stateId == "tasks_board.repeat_picker") {
                RepeatPicker(rule = RepeatRule.Weekdays(DayOfWeek.entries.toSet()), onChange = {})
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

    private fun timersState(stateId: String): TimersUiState {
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
        return when (stateId) {
            "timers.flow_mode", "timers.flow_break_available" -> flowState(idle, stateId)
            "timers.history_populated" -> idle.copy(history = data.SESSIONS, completedFocusSessions = 3)
            else -> pomodoroState(idle, stateId)
        }
    }

    private fun pomodoroState(idle: TimersUiState, stateId: String): TimersUiState = when (stateId) {
        "timers.pomodoro_focus_running" -> idle.copy(
            remaining = Duration.ofMinutes(17).plusSeconds(12),
            isRunning = true,
            completedFocusSessions = 2,
        )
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
        else -> idle
    }

    private fun flowState(idle: TimersUiState, stateId: String): TimersUiState = when (stateId) {
        "timers.flow_mode" -> idle.copy(
            mode = TimerMode.FLOW,
            remaining = Duration.ZERO,
            total = Duration.ZERO,
            isRunning = true,
            flowElapsed = Duration.ofMinutes(48),
            flowBudget = Duration.ofMinutes(6),
        )
        else -> idle.copy(
            mode = TimerMode.FLOW,
            isRunning = true,
            flowElapsed = Duration.ofMinutes(71),
            flowBudget = Duration.ofMinutes(12),
            flowBreakRemaining = Duration.ofMinutes(3),
        )
    }

    @Composable
    private fun Timers(stateId: String) {
        TimersScreen(uiState = timersState(stateId), onIntent = {})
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

    /** The card the share sheet writes: a bitmap, not a screen, so it is drawn rather than laid out. */
    @Composable
    private fun ShareCard() {
        val bitmap = remember { QuoteShareImage.render(CatalogData.QUOTE).asImageBitmap() }
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillWidth,
        )
    }

    @Composable
    private fun Quotes(stateId: String) {
        val data = CatalogData
        if (stateId == "quotes.share_image") {
            ShareCard()
            return
        }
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

/** A result registry that launches nothing: a screenshot never picks a photo. */
private object SandboxResultRegistry : ActivityResultRegistry() {
    override fun <I, O> onLaunch(
        requestCode: Int,
        contract: ActivityResultContract<I, O>,
        input: I,
        options: ActivityOptionsCompat?,
    ) = Unit
}

private object SandboxResultOwner : ActivityResultRegistryOwner {
    override val activityResultRegistry: ActivityResultRegistry = SandboxResultRegistry

    private val NOTES_DAYS: List<NoteDay> = listOf(
        NoteDay(
            day = CatalogData.TODAY,
            isToday = true,
            notes = listOf(
                NoteLine(
                    id = "n1",
                    text = "Slept badly, but the walk fixed most of it.",
                    time = LocalTime.of(9, 12),
                ),
                NoteLine(
                    id = "n2",
                    text = "Ayesha called back. She sounds better than in March.",
                    time = LocalTime.of(7, 40),
                ),
            ),
        ),
        NoteDay(
            day = CatalogData.TODAY.minusDays(1),
            isToday = false,
            notes = listOf(
                NoteLine(
                    id = "n3",
                    text = "Spent the afternoon on the board and got nowhere.",
                    time = LocalTime.of(18, 5),
                ),
            ),
        ),
        NoteDay(
            day = CatalogData.TODAY.minusDays(4),
            isToday = false,
            notes = listOf(
                NoteLine(
                    id = "n4",
                    text = "The exam routine is out. Two papers in the first week.",
                    time = LocalTime.of(21, 30),
                ),
            ),
        ),
    )

    private val SAMPLE_ROUTINE = """
        Dhaka Education Board — HSC Examination 2027
        Exam Centre: 1234, Narayanganj  Page 1 of 2
        Date        Day       Subject                       Time
        12/01/2027  Tuesday   Physics 1st Paper             10:00 AM
        14/01/2027  Thursday  Mathematics 1st Paper         10:00 AM
        18 Jan 2027 Monday    Chemistry 1st Paper            2:00 PM
        22 January 2027 Friday  English 1st Paper           2:00 PM
    """.trimIndent()
}
