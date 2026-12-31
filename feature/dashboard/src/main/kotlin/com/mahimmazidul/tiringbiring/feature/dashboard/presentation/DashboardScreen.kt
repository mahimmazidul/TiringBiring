package com.mahimmazidul.tiringbiring.feature.dashboard.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Quote
import com.mahimmazidul.tiringbiring.core.domain.model.Reminder
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.domain.time.DayPhase
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedCheckbox
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.ProgressRing
import com.mahimmazidul.tiringbiring.core.ui.components.StaggeredEntrance
import com.mahimmazidul.tiringbiring.core.ui.components.TypewriterText
import com.mahimmazidul.tiringbiring.core.ui.components.VoiceButton
import com.mahimmazidul.tiringbiring.core.ui.components.rememberDictation
import com.mahimmazidul.tiringbiring.core.ui.format.formatTrackedTime
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.adaptive.ShellInsets
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.AnniversaryCard
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.ComingUpCard
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.HabitSheet
import com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components.HabitsCard
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Today, in the order the day happens: the date and the ring, the greeting, one line about what is
 * left, the field you add the next thing to, the list itself, then the two small readings at the
 * bottom — how long you have focused, and whose birthday is close. The quote is the last thing on
 * the page, where you have to pass it to leave.
 */
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onOpenTasks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuotes: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenPeople: () -> Unit = {},
    onCreateTask: (String) -> Unit = {},
    onToggleTask: (String) -> Unit = {},
    onToggleHabit: (String, Boolean) -> Unit = { _, _ -> },
    onAddHabit: (String, Set<DayOfWeek>) -> Unit = { _, _ -> },
    onRemoveHabit: (String) -> Unit = {},
    onRenameHabit: (Habit, String) -> Unit = { _, _ -> },
    onArchiveHabit: (Habit) -> Unit = {},
    onMoveHabit: (Habit, Int) -> Unit = { _, _ -> },
    onOpenNotes: () -> Unit = {},
) {
    val colors = TiringTheme.colors

    Box(modifier = modifier.fillMaxSize().background(colors.paper)) {
        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                (fadeIn(TiringTween.enter()) + scaleIn(initialScale = CONTENT_ENTRY_SCALE)) togetherWith
                    fadeOut(TiringTween.exit())
            },
            // Keyed on the state's class, so ticking a task updates the screen in place. A new
            // Ready object is not a new screen, and rebuilding it mid-scroll is what made the
            // scroll stutter and jump back to the top.
            contentKey = { state -> state::class },
            label = "dashboardState",
        ) { state ->
            when (state) {
                DashboardUiState.Loading -> DashboardLoading()
                is DashboardUiState.Ready -> DashboardContent(
                    state = state,
                    onOpenSettings = onOpenSettings,
                    onOpenQuotes = onOpenQuotes,
                    onOpenTasks = onOpenTasks,
                    onOpenPeople = onOpenPeople,
                    onCreateTask = onCreateTask,
                    onToggleTask = onToggleTask,
                    onToggleHabit = onToggleHabit,
                    onAddHabit = onAddHabit,
                    onRemoveHabit = onRemoveHabit,
                    onRenameHabit = onRenameHabit,
                    onArchiveHabit = onArchiveHabit,
                    onMoveHabit = onMoveHabit,
                    onOpenNotes = onOpenNotes,
                )
            }
        }
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState.Ready,
    onOpenSettings: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenPeople: () -> Unit,
    onCreateTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleHabit: (String, Boolean) -> Unit,
    onAddHabit: (String, Set<DayOfWeek>) -> Unit,
    onRemoveHabit: (String) -> Unit,
    onRenameHabit: (Habit, String) -> Unit,
    onArchiveHabit: (Habit) -> Unit,
    onMoveHabit: (Habit, Int) -> Unit,
    onOpenNotes: () -> Unit,
) {
    var habitsOpen by rememberSaveable { mutableStateOf(false) }

    TodayBody(
        state = state,
        onOpenSettings = onOpenSettings,
        onOpenQuotes = onOpenQuotes,
        onOpenTasks = onOpenTasks,
        onOpenPeople = onOpenPeople,
        onCreateTask = onCreateTask,
        onToggleTask = onToggleTask,
        onToggleHabit = onToggleHabit,
        onManageHabits = { habitsOpen = true },
        onOpenNotes = onOpenNotes,
    )

    if (habitsOpen) {
        HabitSheet(
            habits = state.habits,
            onAdd = onAddHabit,
            onRename = onRenameHabit,
            onArchive = onArchiveHabit,
            onRemove = onRemoveHabit,
            onMove = onMoveHabit,
            onDismiss = { habitsOpen = false },
        )
    }
}


/** The greeting, the ring, and the line you add the day's first thing to. */
@Composable
private fun TodayTop(
    state: DashboardUiState.Ready,
    onOpenSettings: () -> Unit,
    onCreateTask: (String) -> Unit,
) {
    StaggeredEntrance(index = 0) {
        TodayHeader(
            displayName = state.displayName,
            dayPhase = state.dayPhase,
            date = state.date,
            summary = state.taskSummary,
            nextReminder = state.nextReminder,
            onOpenSettings = onOpenSettings,
        )
    }

    StaggeredEntrance(index = 1) {
        QuickAddRow(onCreateTask = onCreateTask)
    }
}

/** Everything Today scrolls through, in the order the drawing sets it. */
@Composable
private fun TodayBody(
    state: DashboardUiState.Ready,
    onOpenSettings: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenPeople: () -> Unit,
    onCreateTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleHabit: (String, Boolean) -> Unit,
    onManageHabits: () -> Unit,
    onOpenNotes: () -> Unit,
) {
    val spacing = TiringTheme.spacing
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        // The bar floats over this column, so the page starts below it and scrolls under it.
        Spacer(modifier = Modifier.height(spacing.md + LocalChromeTopInset.current))

        TodayTop(
            state = state,
            onOpenSettings = onOpenSettings,
            onCreateTask = onCreateTask,
        )

        StaggeredEntrance(index = 2) {
            SectionHeading(
                title = stringResource(R.string.dashboard_on_today),
                action = stringResource(R.string.dashboard_all_tasks),
                onAction = onOpenTasks,
            )
        }

        StaggeredEntrance(index = 3) {
            TodayTasks(
                tasks = state.openTasks,
                doneTasks = state.doneTasks,
                today = state.date,
                onOpenTasks = onOpenTasks,
                onToggleTask = onToggleTask,
            )
        }

        StaggeredEntrance(index = 4) {
            UtilityCards(state = state)
        }

        LaterCards(state, onToggleHabit, onManageHabits, onOpenQuotes, onOpenPeople, onOpenNotes)

        Spacer(modifier = Modifier.height(spacing.xxl + ShellInsets.bottomBar))
    }
}

/** What comes after the day's arithmetic: the long arcs, the marriage, and the quote. */
@Composable
private fun LaterCards(
    state: DashboardUiState.Ready,
    onToggleHabit: (String, Boolean) -> Unit,
    onManageHabits: () -> Unit,
    onOpenQuotes: () -> Unit,
    onOpenPeople: () -> Unit,
    onOpenNotes: () -> Unit,
) {
    StaggeredEntrance(index = 5) {
        HabitsCard(
            habits = state.habits,
            onToggle = onToggleHabit,
            onManage = onManageHabits,
        )
    }

    state.nextAnniversary?.let { anniversary ->
        StaggeredEntrance(index = 6) {
            AnniversaryCard(anniversary = anniversary)
        }
    }

    if (state.upcomingMoments.isNotEmpty()) {
        StaggeredEntrance(index = 6) {
            ComingUpCard(moments = state.upcomingMoments, onOpenPeople = onOpenPeople)
        }
    }

    state.dailyQuote?.let { quote ->
        StaggeredEntrance(index = 7) {
            DailyQuoteCard(quote = quote, onOpenQuotes = onOpenQuotes)
        }
    }

    StaggeredEntrance(index = 8) {
        NotesCard(latestNote = state.latestNote, onOpenNotes = onOpenNotes)
    }
}

/**
 * The way into Notes from the screen people actually open.
 *
 * It shows the last line rather than a label alone, because "Today · 09:12" and the words you wrote
 * this morning are what make the card worth pressing — and a card that says nothing but "Notes"
 * never tells you whether you already wrote one.
 */
@Composable
private fun NotesCard(latestNote: NoteLineSummary?, onOpenNotes: () -> Unit) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    PaperCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenNotes),
        contentPadding = PaddingValues(spacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Kicker(
                    text = latestNote?.let { note -> "Notes · today ${note.time}" } ?: "Notes",
                    color = colors.faint,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = latestNote?.text ?: "Nothing written today. A line is enough.",
                    style = if (latestNote == null) TiringTheme.type.meta else TiringTheme.type.body,
                    color = if (latestNote == null) colors.faint else colors.ink,
                    maxLines = MAX_NOTE_LINES,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(text = "Open", style = TiringTheme.type.meta, color = colors.accent)
        }
    }
}

/**
 * The date, the ring and the greeting. The ring sits at the top right where the hand expects a
 * clock, and says the day's arithmetic in numbers rather than degrees, so an arc that looks half
 * full cannot mean 2 of 5 and 4 of 9 at the same time.
 */
@Composable
private fun TodayHeader(
    displayName: String,
    dayPhase: DayPhase,
    date: LocalDate,
    summary: TaskSummary,
    nextReminder: Reminder?,
    onOpenSettings: () -> Unit,
) {
    val type = TiringTheme.type
    val first = displayName.trim().substringBefore(" ")
    val greeting = greetingFor(dayPhase)

    // One row: the words on the left, the ring at the top right. The ring belongs beside the
    // greeting, not in a row of its own above it — a row of its own is what left the gap.
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(WEIGHT_FILL),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DateRow(date = date, onOpenSettings = onOpenSettings)

            TypewriterText(
                text = if (first.isBlank()) "$greeting." else "$greeting,\n$first.",
                style = type.hero,
                modifier = Modifier.fillMaxWidth(),
                accentSuffix = if (first.isBlank()) null else "$first.",
            )

            Text(
                text = summaryLine(summary = summary, nextReminder = nextReminder),
                style = type.body,
                color = TiringTheme.colors.soft,
            )
        }

        DayRing(summary = summary)
    }
}

/** The date, and the way into settings. */
@Composable
private fun DateRow(date: LocalDate, onOpenSettings: () -> Unit) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .clickable(
                onClickLabel = stringResource(R.string.dashboard_settings),
                onClick = onOpenSettings,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Kicker(text = dateLabel(date))
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = null,
            tint = colors.faint,
            modifier = Modifier.size(SETTINGS_GLYPH),
        )
    }
}

/**
 * The day's arithmetic in numbers, so an arc that looks half full cannot mean 2 of 5 and 4 of 9 at
 * the same time. What got done is ink, what the day holds is faint.
 */
@Composable
private fun DayRing(summary: TaskSummary) {
    val colors = TiringTheme.colors
    val done = summary.completed.coerceAtMost(summary.total)
    val progress = if (summary.total == 0) 0f else done.toFloat() / summary.total

    ProgressRing(
        progress = progress,
        size = RING_SIZE,
        stroke = RING_STROKE,
        color = colors.accent,
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.SemiBold)) {
                    append(done.toString())
                }
                withStyle(SpanStyle(color = colors.faint, fontWeight = FontWeight.Normal)) {
                    append("/")
                    append(summary.total.toString())
                }
            },
            style = TiringTheme.type.mono.copy(fontSize = 12.sp),
            textAlign = TextAlign.Center,
        )
    }
}

/** One line: what is left, and the next thing the day will remind you of. */
@Composable
private fun summaryLine(summary: TaskSummary, nextReminder: Reminder?): String {
    val open = (summary.total - summary.completed).coerceAtLeast(0)
    val base = if (summary.total == 0) {
        stringResource(R.string.dashboard_summary_empty)
    } else {
        pluralStringResource(R.plurals.dashboard_still_on, open, open)
    }
    val reminder = nextReminder?.let { reminder ->
        stringResource(R.string.dashboard_reminder_next, clockLabel(reminder.remindAt.toEpochMilli()))
    }
    return if (reminder == null) base else "$base · $reminder"
}

/**
 * The field the day gets written into. It is the same single line the redesign promised: type it
 * or say it, and it lands at the top of the list without a sheet in the way.
 */
@Composable
private fun QuickAddRow(onCreateTask: (String) -> Unit) {
    val type = TiringTheme.type
    var draft by remember { mutableStateOf("") }

    val dictation = rememberDictation(
        prompt = stringResource(R.string.dashboard_quick_hint),
    ) { spoken ->
        draft = if (draft.isBlank()) spoken else "$draft $spoken"
    }

    fun submit() {
        val title = draft.trim()
        if (title.isNotEmpty()) {
            onCreateTask(title)
            draft = ""
        }
    }

    PaperCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickAddMark()
            Box(modifier = Modifier.weight(WEIGHT_FILL)) {
                if (draft.isEmpty()) {
                    Text(
                        text = stringResource(R.string.dashboard_quick_hint),
                        style = type.body,
                        color = TiringTheme.colors.faint,
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    textStyle = type.body.copy(color = TiringTheme.colors.ink),
                    cursorBrush = SolidColor(TiringTheme.colors.accent),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = QUICK_ADD_DESCRIPTION },
                )
            }
            QuickAddTrailing(
                draft = draft,
                listening = dictation.listening,
                dictationAvailable = dictation.available,
                onAdd = { submit() },
                onDictate = dictation.start,
            )
        }
    }
}

/** The circle the "+" sits in — sage washed back so it reads as a suggestion, not a button. */
@Composable
private fun QuickAddMark() {
    val colors = TiringTheme.colors

    Box(
        modifier = Modifier
            .size(QUICK_ADD_MARK)
            .background(colors.sageSoft, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = colors.sage,
            modifier = Modifier.size(QUICK_ADD_GLYPH),
        )
    }
}

/** Speak it while the line is empty; commit it once there is something to commit. */
@Composable
private fun QuickAddTrailing(
    draft: String,
    listening: Boolean,
    dictationAvailable: Boolean,
    onAdd: () -> Unit,
    onDictate: () -> Unit,
) {
    when {
        draft.isNotBlank() -> Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.dashboard_quick_add),
            tint = TiringTheme.colors.accent,
            modifier = Modifier
                .size(QUICK_ADD_MARK)
                .clickable(onClick = onAdd),
        )

        dictationAvailable -> VoiceButton(
            contentDescription = stringResource(R.string.dashboard_quick_dictate),
            listening = listening,
            onClick = onDictate,
        )

        else -> Unit
    }
}

@Composable
private fun SectionHeading(title: String, action: String, onAction: () -> Unit) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Kicker(text = title)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.clickable(onClick = onAction),
        ) {
            Text(text = action, style = TiringTheme.type.meta, color = colors.soft)
            Icon(
                imageVector = Icons.Rounded.ArrowForward,
                contentDescription = null,
                tint = colors.faint,
                modifier = Modifier.size(ACTION_GLYPH),
            )
        }
    }
}

/**
 * What is still open, in the order you put it in, with the last couple of finished rows left in
 * place underneath. Ticking a row off is one tap, not a trip: the line stays where it was and
 * crosses itself out, so the work done today is visible rather than only counted.
 */
@Composable
private fun TodayTasks(
    tasks: List<Task>,
    doneTasks: List<Task>,
    today: LocalDate,
    onOpenTasks: () -> Unit,
    onToggleTask: (String) -> Unit,
) {
    val colors = TiringTheme.colors
    val rows = tasks.take(MAX_TODAY_ROWS) + doneTasks.take(MAX_DONE_ROWS)

    PaperCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 4.dp),
    ) {
        if (rows.isEmpty()) {
            Text(
                text = stringResource(R.string.dashboard_list_empty),
                style = TiringTheme.type.body,
                color = colors.faint,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenTasks)
                    .padding(horizontal = 16.dp, vertical = 18.dp),
            )
            return@PaperCard
        }

        rows.forEachIndexed { index, task ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Edges.hairline)
                        .background(colors.line),
                )
            }
            TodayTaskRow(
                task = task,
                today = today,
                onToggle = { onToggleTask(task.id) },
                onOpen = onOpenTasks,
            )
        }
    }
}

@Composable
private fun TodayTaskRow(task: Task, today: LocalDate, onToggle: () -> Unit, onOpen: () -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnimatedCheckbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggle() },
            contentDescription = stringResource(R.string.dashboard_task_done, task.title),
        )

        Column(modifier = Modifier.weight(WEIGHT_FILL), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = task.title,
                style = type.subtitle,
                color = if (task.isCompleted) colors.soft else colors.ink,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
            )
            if (task.isCompleted) {
                Text(
                    text = doneMeta(task),
                    style = type.meta,
                    color = colors.faint,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PriorityDot(priority = task.priority)
                    Text(
                        text = taskMeta(task = task, today = today),
                        style = type.meta,
                        color = colors.faint,
                    )
                }
            }
        }
    }
}

/** "done 11:20" — when it was ticked, because that is the only fact a finished row still has. */
@Composable
private fun doneMeta(task: Task): String =
    stringResource(R.string.dashboard_done_at, clockLabel(task.completedAt?.toEpochMilli() ?: 0L))

/** "high · due today" — the two facts a row can carry without becoming a table. */
@Composable
private fun taskMeta(task: Task, today: LocalDate): String {
    val priority = stringResource(priorityLabel(task.priority))
    val due = task.dueAt?.let { dueAt ->
        val day = java.time.Instant.ofEpochMilli(dueAt.toEpochMilli())
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        if (day == today) stringResource(R.string.dashboard_due_today) else dayLabel(day)
    }
    return if (due == null) priority else "$priority · $due"
}

/** The two readings under the list: minutes focused today, and the closest birthday. */
@Composable
private fun UtilityCards(state: DashboardUiState.Ready) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm),
    ) {
        Box(modifier = Modifier.weight(WEIGHT_FILL).fillMaxHeight()) {
            ReadingCard(
                title = stringResource(R.string.dashboard_focus_title),
                value = state.focusMillisToday
                    .takeIf { it > 0L }
                    ?.let(::formatTrackedTime)
                    ?: stringResource(R.string.dashboard_focus_none),
                detail = pluralStringResource(
                    R.plurals.dashboard_focus_sessions,
                    state.focusSessionsToday,
                    state.focusSessionsToday,
                ),
            )
        }
        Box(modifier = Modifier.weight(WEIGHT_FILL).fillMaxHeight()) {
            ReadingCard(
                title = stringResource(R.string.dashboard_reach_title),
                value = state.nextBirthday?.let { birthday ->
                    stringResource(R.string.dashboard_reach_name, birthday.person.name)
                } ?: stringResource(R.string.dashboard_reach_none),
                detail = state.nextBirthday?.let { birthdayDetail(it) }
                    ?: stringResource(R.string.dashboard_reach_none_detail),
            )
        }
    }
}

@Composable
private fun ReadingCard(title: String, value: String, detail: String) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    PaperCard(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(),
        contentPadding = PaddingValues(14.dp),
        // Two cards side by side draw the same box even when one line of detail wraps to two.
        stretch = true,
    ) {
        Kicker(text = title)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = value, style = type.number, color = colors.ink)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = detail, style = type.meta, color = colors.faint)
    }
}

@Composable
private fun birthdayDetail(birthday: UpcomingBirthday): String {
    // A property from another module cannot be smart-cast, so the nullable reads into a local.
    val turning = birthday.ageTurning
    return when {
        birthday.daysAway == 0L && turning != null ->
            stringResource(R.string.dashboard_reach_today, turning)

        birthday.daysAway == 0L -> stringResource(R.string.dashboard_reach_today_bare)
        turning != null -> stringResource(R.string.dashboard_reach_soon, birthday.daysAway, turning)
        else -> stringResource(R.string.dashboard_reach_soon_bare, birthday.daysAway)
    }
}

/**
 * Today's line, on paper rather than on a coloured card: the dashboard already spends its one
 * colour on the ring, and a quote is read, not announced.
 */
@Composable
private fun DailyQuoteCard(quote: Quote, onOpenQuotes: () -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    PaperCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = stringResource(R.string.dashboard_quote_open),
                onClick = onOpenQuotes,
            ),
        contentPadding = PaddingValues(18.dp),
    ) {
        Text(text = "“${quote.text}”", style = type.quote, color = colors.ink)

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = "${quote.author} · ${quote.category}".uppercase(),
            style = type.kicker,
            color = colors.faint,
        )
    }
}

@Composable
private fun DashboardLoading() {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val infinite = rememberInfiniteTransition(label = "dashboardLoading")

    val shimmer by infinite.animateFloat(
        initialValue = MIN_GLOW,
        targetValue = MAX_GLOW,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SHIMMER_DURATION_MILLIS, easing = TiringEasing.standard),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmer",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Spacer(modifier = Modifier.height(spacing.lg))

        Text(
            text = stringResource(R.string.dashboard_loading),
            style = TiringTheme.type.title,
            color = colors.soft.copy(alpha = shimmer),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SHIMMER_BLOCK_HEIGHT)
                .clip(RoundedCornerShape(SHIMMER_RADIUS))
                .background(colors.card.copy(alpha = shimmer)),
        )
    }
}

@Composable
private fun greetingFor(dayPhase: DayPhase): String = stringResource(
    when (dayPhase) {
        DayPhase.DAWN -> R.string.dashboard_greeting_dawn
        DayPhase.MORNING -> R.string.dashboard_greeting_morning
        DayPhase.AFTERNOON -> R.string.dashboard_greeting_afternoon
        DayPhase.EVENING -> R.string.dashboard_greeting_evening
        DayPhase.NIGHT -> R.string.dashboard_greeting_night
    },
)

private fun priorityLabel(priority: Priority): Int = when (priority) {
    Priority.P1 -> R.string.dashboard_priority_high
    Priority.P2 -> R.string.dashboard_priority_medium
    Priority.P3 -> R.string.dashboard_priority_low
    Priority.P4 -> R.string.dashboard_priority_none
}

/**
 * The dot beside a row, drawn the way the mock draws it: ember when it is loud, a hollow ring when
 * it is medium, a pale slate when it is low, and a hairline when it carries no priority.
 */
@Composable
private fun PriorityDot(priority: Priority) {
    val colors = TiringTheme.colors
    val hollow = priority == Priority.P2
    val fill = when (priority) {
        Priority.P1 -> colors.ember
        Priority.P2 -> colors.sunk
        Priority.P3 -> colors.tintSlate
        Priority.P4 -> colors.line
    }

    Box(
        modifier = Modifier
            .size(PRIORITY_DOT)
            .background(fill, CircleShape)
            .then(
                if (hollow) Modifier.border(Edges.hairline, colors.lineStrong, CircleShape) else Modifier,
            ),
    )
}

/** "THURSDAY, 25 DECEMBER" — the date, in the app's own shouting, upper-cased by the kicker. */
private fun dateLabel(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

/** "16:00" — a reminder is a clock time, so it is written like one. */
private fun clockLabel(epochMillis: Long): String = java.time.Instant.ofEpochMilli(epochMillis)
    .atZone(ZoneId.systemDefault())
    .toLocalTime()
    .format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))

private fun dayLabel(day: LocalDate): String =
    day.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))

private val RING_SIZE = 58.dp
private val RING_STROKE = 3.4.dp
private val PRIORITY_DOT = 6.dp
private val QUICK_ADD_MARK = 24.dp
private val QUICK_ADD_GLYPH = 16.dp
private val SETTINGS_GLYPH = 13.dp
private val ACTION_GLYPH = 12.dp
private const val MAX_TODAY_ROWS = 4
private const val MAX_DONE_ROWS = 2
private const val WEIGHT_FILL = 1f
private const val CONTENT_ENTRY_SCALE = 0.98f
private const val MIN_GLOW = 0.25f
private const val MAX_NOTE_LINES = 3
private const val MAX_GLOW = 0.6f
private const val SHIMMER_DURATION_MILLIS = 900
private val SHIMMER_BLOCK_HEIGHT = 96.dp
private val SHIMMER_RADIUS = 20.dp
private const val QUICK_ADD_DESCRIPTION = "Quick add"
