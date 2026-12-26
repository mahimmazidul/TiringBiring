package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Priority
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.components.ShimmerBox
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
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
            .background(colors.paper)
            .statusBarsPadding()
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IconAction(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.task_detail_back),
            onClick = onBack,
            tint = colors.ink,
            background = colors.card,
        )
        Kicker(text = stringResource(R.string.task_detail_kicker), dotColor = colors.accent)
    }
}

@Composable
private fun DetailContent(
    task: Task,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val spacing = TiringTheme.spacing

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = task.title,
            style = type.display,
            color = colors.ink,
            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier.sharedElementBounds(taskTitleKey(task.id)),
        )

        DetailMeta(task = task)

        PaperCard(modifier = Modifier.fillMaxWidth()) {
            Kicker(text = stringResource(R.string.task_detail_notes))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = task.description?.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.task_detail_no_description),
                style = type.body,
                color = if (task.description.isNullOrBlank()) colors.faint else colors.ink,
            )
        }

        TimestampRow(task = task)

        Spacer(modifier = Modifier.weight(WEIGHT_FILL))

        DetailActions(
            task = task,
            onToggleCompletion = onToggleCompletion,
            onDelete = onDelete,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DetailMeta(task: Task) {
    val colors = TiringTheme.colors

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PillChip(
            text = priorityLabel(task.priority),
            fill = priorityColor(task.priority).copy(alpha = CHIP_ALPHA),
            textColor = colors.ink,
            leading = {
                Box(
                    modifier = Modifier
                        .size(PRIORITY_DOT)
                        .background(priorityColor(task.priority), CircleShape),
                )
            },
        )

        PillChip(
            text = stringResource(
                if (task.isCompleted) R.string.task_detail_status_done else R.string.task_detail_status_open,
            ),
            fill = (if (task.isCompleted) colors.leaf else colors.accent).copy(alpha = CHIP_ALPHA),
            textColor = colors.ink,
        )
    }
}

@Composable
private fun TimestampRow(task: Task) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(Edges.hairline, colors.line, TiringTheme.shapes.medium)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.task_detail_created, DetailDates.format(task.createdAt)),
            style = type.mono,
            color = colors.soft,
        )

        task.dueAt?.let { dueAt ->
            Text(
                text = stringResource(R.string.task_detail_due, DetailDates.format(dueAt)),
                style = type.mono,
                color = colors.soft,
            )
        }
    }
}

private object DetailDates {
    private val pattern = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm", Locale.getDefault())

    fun format(instant: Instant): String = pattern.format(instant.atZone(ZoneId.systemDefault()))
}

@Composable
private fun DetailActions(
    task: Task,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillButton(onClick = onToggleCompletion, style = PillStyle.Accent, size = PillSize.Medium) {
            Text(
                text = stringResource(
                    if (task.isCompleted) R.string.task_detail_reopen else R.string.task_detail_complete,
                ),
            )
        }

        Spacer(modifier = Modifier.weight(WEIGHT_FILL))

        IconAction(
            icon = Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(R.string.task_detail_delete),
            onClick = onDelete,
            tint = colors.danger,
            background = colors.tomato.copy(alpha = CHIP_ALPHA),
        )
    }
}

@Composable
private fun DetailLoading() {
    Column(verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.md)) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(LOADING_TITLE_HEIGHT),
        )

        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(LOADING_BODY_HEIGHT),
        )
    }
}

private val PRIORITY_DOT = 8.dp
private val LOADING_TITLE_HEIGHT = 64.dp
private val LOADING_BODY_HEIGHT = 120.dp
private const val CHIP_ALPHA = 0.28f
private const val WEIGHT_FILL = 1f

@Preview(name = "Task detail", showBackground = true)
@Composable
private fun TaskDetailPreview() {
    val now = Instant.parse("2026-12-25T09:00:00Z")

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
