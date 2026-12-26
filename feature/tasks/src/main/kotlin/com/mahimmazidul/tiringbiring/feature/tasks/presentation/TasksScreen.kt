package com.mahimmazidul.tiringbiring.feature.tasks.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
import com.mahimmazidul.tiringbiring.core.ui.components.ShimmerBox
import com.mahimmazidul.tiringbiring.core.ui.components.StaggeredEntrance
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.AddTaskSheet
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.SwipeableTaskRow
import java.time.Instant
import kotlin.math.roundToInt

@Composable
fun TasksScreen(
    uiState: TasksUiState,
    onIntent: (TasksIntent) -> Unit,
    onOpenTask: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.gradientStart, colors.gradientEnd)))
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = spacing.screenGutter),
        ) {
            Spacer(modifier = Modifier.height(spacing.lg))
            TasksHeader(openCount = uiState.tasks.count { task -> !task.isCompleted })
            Spacer(modifier = Modifier.height(spacing.md))

            when {
                uiState.isLoading -> TasksLoading()
                uiState.isEmpty -> TasksEmpty(onAdd = { onIntent(TasksIntent.OpenEditor) })
                else -> TaskList(
                    tasks = uiState.tasks,
                    onIntent = onIntent,
                    onOpenTask = onOpenTask,
                )
            }
        }

        AddTaskFab(
            onClick = { onIntent(TasksIntent.OpenEditor) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(spacing.screenGutter),
        )

        UndoBar(
            visible = uiState.pendingUndo.isNotEmpty(),
            onUndo = { onIntent(TasksIntent.UndoDelete) },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (uiState.isEditorVisible) {
        AddTaskSheet(
            onDismiss = { onIntent(TasksIntent.DismissEditor) },
            onCreate = { title, priority ->
                onIntent(TasksIntent.Create(title = title, priority = priority, dueAt = null))
            },
        )
    }
}

@Composable
private fun TasksHeader(openCount: Int) {
    Column {
        Text(
            text = stringResource(R.string.tasks_title),
            style = TiringTheme.typography.displaySmall,
            color = TiringTheme.colors.ink,
        )

        Text(
            text = if (openCount == 0) {
                stringResource(R.string.tasks_subtitle_empty)
            } else {
                stringResource(R.string.tasks_subtitle, openCount)
            },
            style = TiringTheme.typography.bodyMedium,
            color = TiringTheme.colors.mist,
        )
    }
}

@Composable
private fun TaskList(
    tasks: List<Task>,
    onIntent: (TasksIntent) -> Unit,
    onOpenTask: (String) -> Unit,
) {
    val handle = TaskListHandle(
        tasks = tasks,
        listState = rememberLazyListState(),
        drag = rememberTaskDrag(),
        onIntent = onIntent,
        onOpenTask = onOpenTask,
    )

    LazyColumn(
        state = handle.listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm),
        contentPadding = PaddingValues(bottom = ListBottomPadding),
    ) {
        itemsIndexed(
            items = handle.tasks,
            key = { _, task -> task.id },
        ) { index, task ->
            TaskListItem(
                handle = handle,
                index = index,
                task = task,
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun TaskListItem(
    handle: TaskListHandle,
    index: Int,
    task: Task,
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
        SwipeableTaskRow(
            task = task,
            onComplete = { handle.onIntent(TasksIntent.ToggleCompletion(task.id)) },
            onDelete = { handle.onIntent(TasksIntent.Delete(task.id)) },
            onOpen = { handle.onOpenTask(task.id) },
        )
    }
}

private class TaskListHandle(
    val tasks: List<Task>,
    val listState: LazyListState,
    val drag: TaskDrag,
    val onIntent: (TasksIntent) -> Unit,
    val onOpenTask: (String) -> Unit,
) {
    fun finishDrag(index: Int) {
        val target = dropTarget(listState, index, drag.offset, tasks.lastIndex)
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

private fun dropTarget(
    listState: LazyListState,
    fromIndex: Int,
    dragOffset: Float,
    lastIndex: Int,
): Int? {
    val itemHeight = listState.layoutInfo.visibleItemsInfo
        .firstOrNull { info -> info.index == fromIndex }
        ?.size
        ?.toFloat()
        ?: return null
    if (itemHeight <= FLOAT_ZERO) return null

    val shift = (dragOffset / itemHeight).roundToInt()
    val target = (fromIndex + shift).coerceIn(0, lastIndex)
    return target.takeIf { it != fromIndex }
}

@Composable
private fun TasksEmpty(onAdd: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedEmptyState(
            title = stringResource(R.string.tasks_empty_title),
            body = stringResource(R.string.tasks_empty_body),
            action = {
                TiringButton(onClick = onAdd) {
                    Text(text = stringResource(R.string.tasks_add))
                }
            },
        )
    }
}

@Composable
private fun TasksLoading() {
    Column(verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm)) {
        Text(
            text = stringResource(R.string.tasks_loading),
            style = TiringTheme.typography.bodyMedium,
            color = TiringTheme.colors.mist,
        )

        repeat(LOADING_ROW_COUNT) {
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LoadingRowHeight),
            )
        }
    }
}

@Composable
private fun AddTaskFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = TiringTheme.colors.accent,
        contentColor = TiringTheme.colors.onAmber,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.tasks_add),
        )
    }
}

@Composable
private fun UndoBar(
    visible: Boolean,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    AnimatedVisibility(
        visible = visible,
        modifier = modifier.padding(spacing.md),
        enter = fadeIn(TiringTween.enter()) + slideInVertically(TiringTween.enter()) { height -> height },
        exit = fadeOut(TiringTween.exit()) + slideOutVertically(TiringTween.exit()) { height -> height },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radii.pill))
                .background(colors.surfaceElevated)
                .padding(horizontal = spacing.lg, vertical = spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.tasks_deleted_one),
                style = TiringTheme.typography.bodyMedium,
                color = colors.ink,
                modifier = Modifier.weight(WEIGHT_FILL),
            )

            TiringTextButton(onClick = onUndo) {
                Text(text = stringResource(R.string.tasks_undo))
            }
        }
    }
}

private val ListBottomPadding = 96.dp
private val LoadingRowHeight = 56.dp
private const val LOADING_ROW_COUNT = 4
private const val WEIGHT_FILL = 1f
private const val FLOAT_ZERO = 0f
private const val DRAGGING_SCALE = 1.02f
private const val DRAGGING_ALPHA = 0.92f
private const val DRAGGING_ELEVATION = 1f

@Preview(name = "Tasks — populated", showBackground = true)
@Composable
private fun TasksScreenPreview() {
    val now = Instant.now()
    TiringBiringTheme {
        TasksScreen(
            uiState = TasksUiState(
                isLoading = false,
                tasks = listOf(
                    Task(
                        id = "1",
                        title = "Call the dentist about the crown",
                        priority = Priority.P1,
                        dueAt = now,
                        createdAt = now,
                        updatedAt = now,
                    ),
                    Task(
                        id = "2",
                        title = "Draft the F-Droid listing copy",
                        priority = Priority.P3,
                        createdAt = now,
                        updatedAt = now,
                    ),
                ),
            ),
            onIntent = {},
            onOpenTask = {},
        )
    }
}

@Preview(name = "Tasks — empty", showBackground = true)
@Composable
private fun TasksScreenEmptyPreview() {
    TiringBiringTheme {
        TasksScreen(
            uiState = TasksUiState(isLoading = false),
            onIntent = {},
            onOpenTask = {},
        )
    }
}
