package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.GlassCard
import com.mahimmazidul.tiringbiring.core.ui.components.ShimmerBox
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.transition.sharedElementBounds
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.priorityColor
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.components.priorityLabel
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.taskTitleKey
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onBack: () -> Unit,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.gradientStart, colors.gradientEnd)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        DetailTopBar(onBack = onBack)

        when (uiState) {
            TaskDetailUiState.Loading -> DetailLoading()
            is TaskDetailUiState.Ready -> DetailContent(
                task = uiState.task,
                onToggleCompletion = onToggleCompletion,
                onDelete = onDelete,
            )
        }
    }
}

@Composable
private fun DetailTopBar(onBack: () -> Unit) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(spacing.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.task_detail_back),
                tint = colors.ink,
            )
        }
    }
}

@Composable
private fun DetailContent(
    task: Task,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val typography = TiringTheme.typography

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Text(
            text = task.title,
            style = typography.displaySmall,
            color = colors.ink,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier.sharedElementBounds(taskTitleKey(task.id)),
        )

        DetailMeta(task = task)

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = task.description?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.task_detail_no_description),
                style = typography.bodyLarge,
                color = if (task.description.isNullOrBlank()) colors.mist else colors.ink,
            )
        }

        TimestampRow(task = task)

        Spacer(modifier = Modifier.height(spacing.sm))

        DetailActions(
            task = task,
            onToggleCompletion = onToggleCompletion,
            onDelete = onDelete,
        )
    }
}

@Composable
private fun DetailMeta(task: Task) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(PriorityDotSize)
                .clip(CircleShape)
                .background(priorityColor(task.priority)),
        )

        Spacer(modifier = Modifier.width(spacing.xs))

        Text(
            text = priorityLabel(task.priority),
            style = TiringTheme.typography.labelMedium,
            color = colors.mist,
        )

        Spacer(modifier = Modifier.width(spacing.sm))

        Text(
            text = stringResource(
                if (task.isCompleted) R.string.task_detail_status_done else R.string.task_detail_status_open,
            ),
            style = TiringTheme.typography.labelMedium,
            color = if (task.isCompleted) colors.sage else colors.accent,
        )
    }
}

@Composable
private fun TimestampRow(task: Task) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Text(
            text = stringResource(R.string.task_detail_created, DetailDates.format(task.createdAt)),
            style = TiringTheme.typography.labelMedium,
            color = colors.mist,
        )

        task.dueAt?.let { dueAt ->
            Text(
                text = stringResource(R.string.task_detail_due, DetailDates.format(dueAt)),
                style = TiringTheme.typography.labelMedium,
                color = colors.mist,
            )
        }
    }
}

@Composable
private fun DetailActions(
    task: Task,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TiringButton(onClick = onToggleCompletion) {
            Text(
                text = stringResource(
                    if (task.isCompleted) R.string.task_detail_reopen else R.string.task_detail_complete,
                ),
            )
        }

        TiringTextButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.task_detail_delete),
                tint = colors.danger,
                modifier = Modifier.size(DeleteIconSize),
            )
        }
    }
}

@Composable
private fun DetailLoading() {
    Column(verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.md)) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(LoadingTitleHeight),
        )

        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(LoadingBodyHeight),
        )
    }
}

private object DetailDates {
    private val pattern = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", Locale.getDefault())

    fun format(instant: Instant): String = pattern.format(instant.atZone(ZoneId.systemDefault()))
}

private val PriorityDotSize = 8.dp
private val DeleteIconSize = 22.dp
private val LoadingTitleHeight = 64.dp
private val LoadingBodyHeight = 120.dp

@Preview(name = "Task detail", showBackground = true)
@Composable
private fun TaskDetailPreview() {
    val now = Instant.now()
    TiringBiringTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState.Ready(
                task = Task(
                    id = "1",
                    title = "Call the dentist about the crown",
                    description = "Ask whether the temporary crown can wait until the new year.",
                    priority = Priority.P1,
                    dueAt = now,
                    createdAt = now,
                    updatedAt = now,
                ),
            ),
            onBack = {},
            onToggleCompletion = {},
            onDelete = {},
        )
    }
}
