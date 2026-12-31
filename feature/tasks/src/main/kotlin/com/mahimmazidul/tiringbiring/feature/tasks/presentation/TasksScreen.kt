package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.components.AnniversaryCard
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.ProgressRing
import com.mahimmazidul.tiringbiring.core.ui.components.SegmentedPills
import com.mahimmazidul.tiringbiring.core.ui.components.StaggeredEntrance
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.RowShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.AddTaskSheet
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.CalendarPanel
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.WeekPanel
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.DonePanel
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.BoardManageSheet
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.ProjectCard
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.SubtaskRow
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.SwipeableTaskRow
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.TagsRow
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun TasksScreen(
    uiState: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onOpenTask: (String) -> Unit,
    modifier: Modifier = Modifier,
    onManage: TasksManageHandler = TasksManageHandler.Empty,
    initialView: TasksView = TasksView.BOARD,
    onOpenPaste: () -> Unit = {},
) {
    val colors = TiringTheme.colors
    var manageOpen by rememberSaveable { mutableStateOf(false) }
    var view by rememberSaveable { mutableStateOf(initialView) }
    var addForDay by remember { mutableStateOf<LocalDate?>(null) }

    // Picking rows is a mode; back leaves the mode. Everything else on this screen is a sheet,
    // and a sheet already answers back by itself.
    BackHandler(enabled = uiState.isSelecting) { onIntent(TasksIntent.ClearSelection) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper),
    ) {
        TasksPane(
            view = view,
            uiState = uiState,
            onIntent = onIntent,
            onOpenTask = onOpenTask,
            onViewChanged = { picked ->
                // Picking belongs to the list; a view that cannot show what is picked should not
                // leave a bar behind saying it is.
                onIntent(TasksIntent.ClearSelection)
                view = picked
            },
            onManageOpen = { manageOpen = true },
            onAddForDay = { day -> addForDay = day },
            onOpenPaste = onOpenPaste,
        )

        // An empty board already draws its own Add task button in the middle of the card; a second
        // pill floating over it was two buttons for one job.
        if (!(view == TasksView.BOARD && uiState.isEmpty)) {
            AddTaskButton(onAdd = { onIntent(TasksIntent.OpenEditor) })
        }

        ManageDrawer(
            state = uiState,
            isOpen = manageOpen,
            onDismiss = { manageOpen = false },
            onManage = onManage,
        )

        UndoBar(
            visible = uiState.pendingUndo.isNotEmpty(),
            onUndo = { onIntent(TasksIntent.UndoDelete) },
            onDismiss = { onIntent(TasksIntent.DismissUndo) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = Clearances.UNDO),
        )
    }

    TaskEditor(
        state = uiState,
        day = addForDay,
        onIntent = onIntent,
        onDayHandled = { addForDay = null },
    )
}

/**
 * The page itself: its own words, the four-way switch, the picking bar when it is on, and whichever
 * view was picked.
 */
@Composable
private fun TasksPane(
    view: TasksView,
    uiState: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onOpenTask: (String) -> Unit,
    onViewChanged: (TasksView) -> Unit,
    onManageOpen: () -> Unit,
    onAddForDay: (LocalDate) -> Unit,
    onOpenPaste: () -> Unit,
) {
    val spacing = TiringTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenGutter),
    ) {
        TasksBody(
            view = view,
            state = uiState,
            onIntent = onIntent,
            onOpenTask = onOpenTask,
            onViewChanged = onViewChanged,
            onOpenManage = onManageOpen,
            onAddForDay = onAddForDay,
            onOpenPaste = onOpenPaste,
        )
    }
}

/** The page's own words, which are about the month on the calendar and about the past on Done. */
@Composable
private fun TasksIntro(view: TasksView) {
    when (view) {
        TasksView.BOARD -> PageIntro(
            kicker = stringResource(R.string.tasks_kicker),
            title = stringResource(R.string.tasks_heading),
            accent = stringResource(R.string.tasks_heading_accent),
            description = stringResource(R.string.tasks_heading_sub),
        )

        TasksView.CALENDAR -> PageIntro(
            kicker = stringResource(R.string.tasks_calendar_kicker),
            title = stringResource(R.string.tasks_calendar_heading),
            accent = stringResource(R.string.tasks_calendar_heading_accent),
            description = stringResource(R.string.tasks_calendar_heading_sub),
        )

        TasksView.WEEK -> PageIntro(
            kicker = stringResource(R.string.tasks_week_heading_kicker),
            title = stringResource(R.string.tasks_week_heading),
            accent = stringResource(R.string.tasks_week_heading_accent),
            description = stringResource(R.string.tasks_week_heading_sub),
        )

        TasksView.DONE -> PageIntro(
            kicker = stringResource(R.string.tasks_done_kicker),
            title = stringResource(R.string.tasks_done_heading),
            accent = stringResource(R.string.tasks_done_heading_accent),
            description = stringResource(R.string.tasks_done_heading_sub),
        )
    }
}

/** Three ways to look at the same pile: what is open, what is due when, and what is finished. */
@Composable
private fun ViewSwitch(view: TasksView, onSelect: (TasksView) -> Unit) {
    val labels = TasksView.entries.map { option -> option to viewLabel(option) }.toMap()

    SegmentedPills(
        options = TasksView.entries.toList(),
        selected = view,
        onSelect = onSelect,
        modifier = Modifier.fillMaxWidth(),
        label = { option -> labels.getValue(option) },
    )
}

@Composable
private fun viewLabel(view: TasksView): String = when (view) {
    TasksView.BOARD -> stringResource(R.string.tasks_view_board)
    TasksView.CALENDAR -> stringResource(R.string.tasks_view_calendar)
    TasksView.WEEK -> stringResource(R.string.tasks_view_week)
    TasksView.DONE -> stringResource(R.string.tasks_view_done)
}

@Composable
private fun TasksBody(
    view: TasksView,
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onOpenTask: (String) -> Unit,
    onViewChanged: (TasksView) -> Unit,
    onOpenManage: () -> Unit,
    onAddForDay: (LocalDate) -> Unit,
    onOpenPaste: () -> Unit,
) {
    val toggle = { taskId: String -> onIntent(TasksIntent.ToggleCompletion(taskId)) }

    // Board, Calendar and Done are one screen with three faces, so the move between them slides in
    // the direction the pills were tapped rather than cutting.
    AnimatedContent(
        targetState = view,
        transitionSpec = {
            val forward = targetState.ordinal > initialState.ordinal
            val offset = { full: Int -> if (forward) full / VIEW_SLIDE_DIVISOR else -full / VIEW_SLIDE_DIVISOR }
            (slideInHorizontally(TiringTween.enter()) { offset(it) } + fadeIn(TiringTween.enter()))
                .togetherWith(
                    slideOutHorizontally(TiringTween.exit()) { full -> -offset(full) } +
                        fadeOut(TiringTween.exit()),
                )
        },
        label = "tasksView",
        modifier = Modifier.fillMaxSize(),
    ) { shown ->
        when (shown) {
            TasksView.BOARD -> BoardPage(
                view = shown,
                state = state,
                onIntent = onIntent,
                onOpenTask = onOpenTask,
                onViewChanged = onViewChanged,
                onOpenManage = onOpenManage,
                onOpenPaste = onOpenPaste,
            )

            else -> PanelPage(
                view = shown,
                state = state,
                onIntent = onIntent,
                onOpenTask = onOpenTask,
                onViewChanged = onViewChanged,
                onAddForDay = onAddForDay,
                toggle = toggle,
            )
        }
    }
}

/**
 * The words, the switch and the picking bar: the part of the page that belongs to every face. The
 * board puts it inside its list so the page can pass under the top bar; the other faces keep it
 * above a panel that scrolls by itself.
 */
@Composable
private fun PageHeader(
    view: TasksView,
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onViewChanged: (TasksView) -> Unit,
) {
    val spacing = TiringTheme.spacing

    TasksIntro(view = view)
    Spacer(modifier = Modifier.height(spacing.md))
    ViewSwitch(view = view, onSelect = onViewChanged)
    SelectionPanel(state = state, onIntent = onIntent)
}

/** Calendar, week and done: a heading that stays, over a panel that scrolls. */
@Composable
private fun PanelPage(
    view: TasksView,
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onOpenTask: (String) -> Unit,
    onViewChanged: (TasksView) -> Unit,
    onAddForDay: (LocalDate) -> Unit,
    toggle: (String) -> Unit,
) {
    val spacing = TiringTheme.spacing

    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(modifier = Modifier.height(spacing.md + LocalChromeTopInset.current))
        PageHeader(view = view, state = state, onIntent = onIntent, onViewChanged = onViewChanged)
        Spacer(modifier = Modifier.height(spacing.lg))

        when (view) {
            TasksView.CALENDAR -> CalendarPanel(
                tasks = state.datedTasks,
                onAddForDay = onAddForDay,
                onOpenTask = onOpenTask,
                onToggleTask = toggle,
                modifier = Modifier.fillMaxSize(),
            )

            TasksView.WEEK -> WeekPanel(
                tasks = state.datedTasks,
                onAddForDay = onAddForDay,
                onOpenTask = onOpenTask,
                onToggleTask = toggle,
                modifier = Modifier.fillMaxSize(),
            )

            else -> DonePanel(
                done = state.done,
                thisWeek = state.doneThisWeek,
                onOpenTask = onOpenTask,
                onReopen = toggle,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * The board as one page. The heading, the ring, the box with the most work in it and the words it
 * wears are the first item of the same list the rows live in, so the whole page slides under the
 * top bar instead of a fixed shelf of header sitting above a strip of scrolling rows.
 *
 * Reordering is the part that had to be paid for: the drag used to count rows in a list of rows,
 * and now the rows start one item down, so the handle counts from `BOARD_HEADER_ITEMS` and the
 * move is reported in row numbers again.
 */
@Composable
private fun BoardPage(
    view: TasksView,
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onOpenTask: (String) -> Unit,
    onViewChanged: (TasksView) -> Unit,
    onOpenManage: () -> Unit,
    onOpenPaste: () -> Unit,
) {
    val spacing = TiringTheme.spacing
    val listState = rememberLazyListState()
    val handle = TaskListHandle(
        state = state,
        tasks = state.visibleTasks,
        listState = listState,
        drag = rememberTaskDrag(),
        firstRowIndex = BOARD_HEADER_ITEMS,
        onIntent = onIntent,
        onOpenTask = onOpenTask,
    )

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(ROW_GAP),
        contentPadding = PaddingValues(
            top = spacing.md + LocalChromeTopInset.current,
            bottom = LIST_BOTTOM_PADDING,
        ),
    ) {
        item(key = HEADER_ITEM_KEY) {
            Column {
                PageHeader(
                    view = view,
                    state = state,
                    onIntent = onIntent,
                    onViewChanged = onViewChanged,
                )
                Spacer(modifier = Modifier.height(spacing.lg))
                BoardHeader(
                    state = state,
                    onIntent = onIntent,
                    onOpenManage = onOpenManage,
                    onOpenPaste = onOpenPaste,
                )
                // The list's own gap closes the rest of the air above the first row, so the page
                // sits where it always did before anything is scrolled.
                Spacer(modifier = Modifier.height(spacing.lg - ROW_GAP))
            }
        }

        boardContents(handle = handle, state = state, onIntent = onIntent)
    }
}

/** The rows, or the one card that stands in for them while they load or when there are none. */
private fun LazyListScope.boardContents(
    handle: TaskListHandle,
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
) {
    when {
        state.isLoading -> item(key = LOADING_ITEM_KEY) { TasksLoading() }
        state.isEmpty -> item(key = EMPTY_ITEM_KEY) {
            TasksEmpty(onAdd = { onIntent(TasksIntent.OpenEditor) })
        }

        else -> itemsIndexed(
            items = handle.tasks,
            key = { _, task -> task.id },
        ) { index, task ->
            TaskListItem(
                handle = handle,
                index = index,
                task = task,
                tags = handle.state.tagsOf(task),
                subtasks = handle.state.subtasksOf(task),
                onIntent = onIntent,
                modifier = Modifier.animateItem(),
            )
        }
    }
}

/** The board's own cards, in the order the mock sets them: what is finished, what is coming, where it is filed. */
@Composable
private fun BoardHeader(
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onOpenManage: () -> Unit,
    onOpenPaste: () -> Unit,
) {
    val spacing = TiringTheme.spacing

    Column(modifier = Modifier.fillMaxWidth()) {
        if (state.project == null) {
            BoardRing(open = state.tasks.size, doneToday = state.doneToday)
            Spacer(modifier = Modifier.height(spacing.lg))
        }

        state.project?.let { summary ->
            ProjectCard(summary = summary)
            Spacer(modifier = Modifier.height(spacing.md))
        }

        if (state.tags.isNotEmpty() || state.isTagFieldOpen) {
            Spacer(modifier = Modifier.height(spacing.md))
        }

        TagsRow(
            tags = state.tags,
            activeTagId = state.activeTagId,
            isFieldOpen = state.isTagFieldOpen,
            onSelect = { tagId -> onIntent(TasksIntent.SelectTag(tagId)) },
            onOpenField = { onIntent(TasksIntent.OpenTagField) },
            onCreate = { name -> onIntent(TasksIntent.CreateTag(name)) },
            onManage = onOpenManage,
        )

        BoardPills(state = state, onIntent = onIntent, onOpenPaste = onOpenPaste)

        state.nextAnniversary?.let { anniversary ->
            Spacer(modifier = Modifier.height(spacing.md))
            AnniversaryCard(
                title = anniversary.person.name,
                line = anniversaryLine(anniversary),
                years = anniversary.years,
            )
        }
    }
}

/** The sheet, whether the board asked for it or a day on the calendar did. */
@Composable
private fun TaskEditor(
    state: TasksUiState,
    day: LocalDate?,
    onIntent: (TasksIntent) -> Unit,
    onDayHandled: () -> Unit,
) {
    if (!state.isEditorVisible && day == null) return

    AddTaskSheet(
        initialDue = day,
        templates = state.templates,
        onSaveTemplate = { title, priority ->
            onIntent(TasksIntent.SaveTemplate(title = title, priority = priority))
        },
        onDeleteTemplate = { template ->
            onIntent(TasksIntent.DeleteTemplate(template.id))
        },
        onDismiss = {
            onDayHandled()
            onIntent(TasksIntent.DismissEditor)
        },
        onCreate = { draft ->
            onDayHandled()
            onIntent(TasksIntent.Create(draft))
        },
    )
}

/** "12 March · 34 years married" — the board's own words for the years. */
@Composable
private fun anniversaryLine(anniversary: UpcomingAnniversary): String {
    val date = anniversary.date.format(DateTimeFormatter.ofPattern("d MMMM"))
    val years = anniversary.years ?: return date

    val married = pluralStringResource(R.plurals.tasks_anniversary_years, years, years)
    return "$date · $married"
}

/** The one way to add a task, sitting where the thumb already is. */
@Composable
private fun BoxScope.AddTaskButton(onAdd: () -> Unit) {
    PillButton(
        onClick = onAdd,
        style = PillStyle.Accent,
        size = PillSize.Large,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(TiringTheme.spacing.screenGutter)
            .padding(bottom = Clearances.BAR),
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = TiringTheme.colors.onAccent,
        )
        Text(text = stringResource(R.string.tasks_add))
    }
}

/** The drawer behind Manage: only built while it is open, so nothing is measured behind it. */
@Composable
private fun ManageDrawer(
    state: TasksUiState,
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onManage: TasksManageHandler,
) {
    if (!isOpen) return

    BoardManageSheet(
        tags = state.tags,
        projects = state.projects,
        onRenameTag = onManage.renameTag,
        onDeleteTag = onManage.deleteTag,
        onCreateTag = onManage.createTag,
        onRenameProject = onManage.renameProject,
        onDeleteProject = onManage.deleteProject,
        onCreateProject = onManage.createProject,
        onDismiss = onDismiss,
    )
}

private object Clearances {
    val BAR = 76.dp
    val UNDO = 92.dp
}

/**
 * How much of today is finished. The number comes from the history rather than from the board,
 * which only ever holds open tasks: counting done rows on the board always came out zero, so the
 * ring used to praise nobody.
 */
@Composable
private fun BoardRing(open: Int, doneToday: Int) {
    val total = open + doneToday

    PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProgressRing(
                progress = if (total == 0) 0f else doneToday.toFloat() / total,
                size = 46.dp,
                stroke = 6.dp,
                color = TiringTheme.colors.accent,
            ) {
                Text(
                    text = doneToday.toString(),
                    style = TiringTheme.type.mono,
                    color = TiringTheme.colors.ink,
                )
            }
            Column(modifier = Modifier.weight(WEIGHT_FILL)) {
                Text(
                    text = stringResource(R.string.tasks_done_today, doneToday),
                    style = TiringTheme.type.subtitle,
                    color = TiringTheme.colors.ink,
                )
                Text(
                    text = if (open > 0) {
                        stringResource(R.string.tasks_still_on_board, open)
                    } else {
                        stringResource(R.string.tasks_board_clear)
                    },
                    style = TiringTheme.type.meta,
                    color = TiringTheme.colors.soft,
                )
            }
        }
    }
}

@Composable
private fun TaskListItem(
    handle: TaskListHandle,
    index: Int,
    task: Task,
    tags: List<Tag>,
    subtasks: List<Task>,
    onIntent: (TasksIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val isDragging = handle.drag.index == index

    StaggeredEntrance(
        index = index,
        modifier = modifier
            .zIndex(if (isDragging) DRAGGING_ELEVATION else FLOAT_ZERO)
            .graphicsLayer {
                translationY = if (isDragging) handle.drag.offset else FLOAT_ZERO
                val scale = if (isDragging) DRAGGING_SCALE else 1f
                scaleX = scale
                scaleY = scale
                alpha = if (isDragging) DRAGGING_ALPHA else 1f
            }
            .dragToReorder(
                index = index,
                itemCount = handle.tasks.size,
                onDragStart = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    handle.drag.start(index)
                },
                onDrag = handle.drag::addOffset,
                onDragEnd = { handle.finishDrag(index) },
                onDragCancel = handle.drag::clear,
            ),
    ) {
        TaskGroup(
            handle = handle,
            task = task,
            tags = tags,
            subtasks = subtasks,
            onIntent = onIntent,
        )
    }
}

/**
 * One task and everything that hangs off it, drawn as the mock's list does: a single surface with
 * a hairline between rows, not a card per row. A task with subtasks is one block, so the children
 * cannot drift away from their parent while the list scrolls.
 */
@Composable
private fun TaskGroup(
    handle: TaskListHandle,
    task: Task,
    tags: List<Tag>,
    subtasks: List<Task>,
    onIntent: (TasksIntent) -> Unit,
) {
    val colors = TiringTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RowShape)
            .background(if (task.isCompleted) colors.sunk else colors.card)
            .border(Edges.hairline, colors.line, RowShape),
    ) {
        SwipeableTaskRow(
            task = task,
            onComplete = { handle.onIntent(TasksIntent.ToggleCompletion(task.id)) },
            onDelete = { handle.onIntent(TasksIntent.Delete(task.id)) },
            onOpen = {
                if (handle.state.isSelecting) {
                    handle.onIntent(TasksIntent.ToggleSelected(task.id))
                } else {
                    handle.onOpenTask(task.id)
                }
            },
            tags = tags,
            grouped = true,
            selected = task.id in handle.state.selection,
        )

        subtasks.forEach { subtask ->
            DashedRule()
            SubtaskRow(
                task = subtask,
                onToggle = { onIntent(TasksIntent.ToggleCompletion(subtask.id)) },
            )
        }
    }
}

private val DASH = 5.dp
private val GAP = 4.dp

/** The line the mock puts between a parent and its subtasks: hairline, and dashed. */
@Composable
private fun DashedRule() {
    val color = TiringTheme.colors.line

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(Edges.hairline),
    ) {
        val dash = DASH.toPx()
        val gap = GAP.toPx()

        drawLine(
            color = color,
            start = Offset(x = 0f, y = size.height / 2f),
            end = Offset(x = size.width, y = size.height / 2f),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap)),
        )
    }
}

@Composable
private fun TasksEmpty(onAdd: () -> Unit) {
    val colors = TiringTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(Edges.hairline, colors.line, TiringTheme.shapes.large)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Checklist,
            contentDescription = null,
            tint = colors.soft,
        )
        Text(
            text = stringResource(R.string.tasks_empty_title),
            style = TiringTheme.type.title,
            color = colors.ink,
        )
        Text(
            text = stringResource(R.string.tasks_empty_body),
            style = TiringTheme.type.meta,
            color = colors.soft,
        )
        Spacer(modifier = Modifier.height(6.dp))
        PillButton(onClick = onAdd, style = PillStyle.Primary) {
            Text(text = stringResource(R.string.tasks_add))
        }
    }
}

@Composable
private fun TasksLoading() {
    val colors = TiringTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.tasks_loading),
            style = TiringTheme.type.meta,
            color = colors.faint,
        )
        repeat(SHIMMER_ROWS) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(colors.card, TiringTheme.shapes.medium),
            )
        }
    }
}

/**
 * The bar, when rows are being picked, wired to the same intents a single row already uses: marking
 * a handful done is marking them done one by one, and deleting a handful walks the delete path that
 * leaves the undo bar holding every one of them.
 */
@Composable
private fun SelectionPanel(state: TasksUiState, onIntent: (TasksIntent) -> Unit) {
    if (!state.isSelecting) return

    Spacer(modifier = Modifier.height(TiringTheme.spacing.md))

    SelectionBar(
        count = state.selection.size,
        onComplete = { onIntent(TasksIntent.CompleteMany(state.selection)) },
        onDelete = { onIntent(TasksIntent.DeleteMany(state.selection)) },
        onCancel = { onIntent(TasksIntent.ClearSelection) },
    )
}

/**
 * How picking several rows starts. Long-press on a row already means "reorder", so it cannot also
 * mean "pick this one", and a hidden gesture nobody finds is not a feature.
 */
/**
 * The two quiet actions the board owns: pick rows, or read a routine somebody pasted.
 *
 * Pasting is offered even when the board is empty — that is exactly when a term's worth of papers is
 * worth adding in one go — while picking rows needs rows to pick.
 */
@Composable
private fun BoardPills(
    state: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onOpenPaste: () -> Unit,
) {
    if (state.visibleTasks.isEmpty() && !state.isSelecting) {
        Spacer(modifier = Modifier.height(8.dp))
        PillButton(onClick = onOpenPaste, style = PillStyle.Ghost, size = PillSize.Small) {
            Text(text = stringResource(R.string.paste_action), color = TiringTheme.colors.faint)
        }
        return
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillButton(
            onClick = {
                onIntent(
                    if (state.isSelecting) TasksIntent.ClearSelection else TasksIntent.StartSelection,
                )
            },
            style = PillStyle.Ghost,
            size = PillSize.Small,
        ) {
            Text(
                text = stringResource(
                    if (state.isSelecting) R.string.tasks_selection_stop else R.string.tasks_select,
                ),
                color = TiringTheme.colors.faint,
            )
        }
        PillButton(onClick = onOpenPaste, style = PillStyle.Ghost, size = PillSize.Small) {
            Text(text = stringResource(R.string.paste_action), color = TiringTheme.colors.faint)
        }
    }
}

/**
 * The bar that appears once a row is picked: how many, and the two things worth doing to a handful
 * at once. It sits under the view switch rather than over the list, so it can never cover the rows
 * it is about.
 */
@Composable
private fun SelectionBar(
    count: Int,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = TiringTheme.colors

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = pluralStringResource(R.plurals.tasks_selection_count, count, count),
                style = TiringTheme.type.subtitle,
                color = colors.ink,
                modifier = Modifier.weight(WEIGHT_FILL),
            )

            PillButton(onClick = onComplete, style = PillStyle.Outline, size = PillSize.Small) {
                Text(text = stringResource(R.string.tasks_selection_complete))
            }

            PillButton(onClick = onDelete, style = PillStyle.Ghost, size = PillSize.Small) {
                Text(
                    text = stringResource(R.string.tasks_selection_delete),
                    color = colors.danger,
                )
            }

            PillButton(onClick = onCancel, style = PillStyle.Ghost, size = PillSize.Small) {
                Text(text = stringResource(R.string.tasks_selection_cancel), color = colors.faint)
            }
        }
    }
}

/**
 * The offer to take a deleted task back. It leaves on its own once the window has run out, and
 * the cross lets you wave it away sooner — a bar that never goes away is furniture, not an offer.
 */
@Composable
private fun UndoBar(
    visible: Boolean,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(TiringTween.enter()) { height -> height } + fadeIn(TiringTween.enter()),
        exit = slideOutVertically(TiringTween.exit()) { height -> height } + fadeOut(TiringTween.exit()),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = TiringTheme.spacing.screenGutter)
                .fillMaxWidth()
                .background(colors.ink, TiringTheme.shapes.small)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.tasks_deleted_one),
                style = TiringTheme.type.meta,
                color = colors.paper,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PillButton(onClick = onUndo, style = PillStyle.Ghost, size = PillSize.Small) {
                    Text(text = stringResource(R.string.tasks_undo), color = colors.paper)
                }
                IconAction(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.tasks_undo_dismiss),
                    onClick = onDismiss,
                    tint = colors.paper,
                    size = 32.dp,
                )
            }
        }
    }
}

private class TaskListHandle(
    val state: TasksUiState,
    val tasks: List<Task>,
    val listState: LazyListState,
    val drag: TaskDrag,
    val firstRowIndex: Int,
    val onIntent: (TasksIntent) -> Unit,
    val onOpenTask: (String) -> Unit,
) {
    fun finishDrag(index: Int) {
        val target = dropTarget(
            listState = listState,
            fromRow = index,
            dragOffset = drag.offset,
            lastRow = tasks.lastIndex,
            rowStart = firstRowIndex,
        )
        drag.clear()
        if (target != null) {
            onIntent(TasksIntent.Move(fromIndex = index, toIndex = target))
        }
    }
}

private class TaskDrag {
    var index by mutableStateOf<Int?>(null)
    var offset by mutableFloatStateOf(FLOAT_ZERO)

    fun start(at: Int) {
        index = at
        offset = FLOAT_ZERO
    }

    fun addOffset(delta: Float) {
        offset += delta
    }

    fun clear() {
        index = null
        offset = FLOAT_ZERO
    }
}

@Composable
private fun rememberTaskDrag(): TaskDrag = remember { TaskDrag() }

private fun Modifier.dragToReorder(
    index: Int,
    itemCount: Int,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
): Modifier = pointerInput(index, itemCount) {
    detectDragGesturesAfterLongPress(
        onDragStart = { onDragStart() },
        onDrag = { change, dragAmount ->
            change.consume()
            onDrag(dragAmount.y)
        },
        onDragEnd = { onDragEnd() },
        onDragCancel = { onDragCancel() },
    )
}

/**
 * Where a dragged row would land, in row numbers. `rowStart` is how many items sit above the first
 * row — the board's header is one — because the list measures items and the board counts tasks.
 */
private fun dropTarget(
    listState: LazyListState,
    fromRow: Int,
    dragOffset: Float,
    lastRow: Int,
    rowStart: Int,
): Int? {
    val itemHeight = listState.layoutInfo.visibleItemsInfo
        .firstOrNull { info -> info.index == fromRow + rowStart }
        ?.size
        ?.toFloat()
        ?: return null
    if (itemHeight <= FLOAT_ZERO) return null

    val shift = (dragOffset / itemHeight).roundToInt()
    val target = (fromRow + shift).coerceIn(0, lastRow)
    return target.takeIf { it != fromRow }
}

private val LIST_BOTTOM_PADDING = 200.dp
private val ROW_GAP = 10.dp
private const val BOARD_HEADER_ITEMS = 1
private const val HEADER_ITEM_KEY = "board-header"
private const val LOADING_ITEM_KEY = "board-loading"
private const val EMPTY_ITEM_KEY = "board-empty"
private const val VIEW_SLIDE_DIVISOR = 14
private const val SHIMMER_ROWS = 4
private const val WEIGHT_FILL = 1f
private const val DRAGGING_ELEVATION = 4f
private const val DRAGGING_SCALE = 1.02f
private const val DRAGGING_ALPHA = 0.95f
private const val FLOAT_ZERO = 0f

@Preview(name = "Tasks", showBackground = true)
@Composable
private fun TasksScreenPreview() {
    TiringBiringTheme(themeMode = com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode.LIGHT) {
        TasksScreen(
            uiState = TasksUiState(
                isLoading = false,
                tasks = listOf(
                    Task(
                        id = "1",
                        title = "Call the dentist about the crown",
                        priority = Priority.P1,
                        dueAt = Instant.now(),
                        createdAt = Instant.now(),
                        updatedAt = Instant.now(),
                    ),
                    Task(
                        id = "2",
                        title = "Draft the Q1 plan",
                        priority = Priority.P2,
                        createdAt = Instant.now(),
                        updatedAt = Instant.now(),
                    ),
                ),
            ),
            onIntent = {},
            onOpenTask = {},
        )
    }
}
