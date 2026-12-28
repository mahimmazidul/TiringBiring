package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.domain.model.Task
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedCheckbox
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import com.mahimmazidul.tiringbiring.feature.tasks.presentation.ProjectSummary
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/**
 * The box the tasks live in: what it is called, how much of it is done, and how many small pieces
 * of it are still open. It is the same arithmetic the ring makes on Today, written as a sentence
 * because a project is a thing you finish, not a day you get through.
 */
@Composable
fun ProjectCard(summary: ProjectSummary, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    PaperCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(15.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Kicker(text = stringResource(R.string.tasks_project_kicker))
            val label = summary.label
            if (label != null) {
                PillChip(text = label.name, fill = tintFill(label.tint), textColor = colors.ink)
            }
        }

        Text(
            text = summary.project.name,
            style = type.display.copy(fontSize = 21.sp, lineHeight = 25.sp),
            color = colors.ink,
            modifier = Modifier.padding(top = 6.dp),
        )

        ProgressBar(progress = summary.progress, modifier = Modifier.padding(top = 11.dp))

        Text(
            text = projectLine(summary),
            style = type.meta,
            color = colors.faint,
            modifier = Modifier.padding(top = 7.dp),
        )
    }
}

/** The five-pixel rule under the project's name. It fills with sage, never with the project tint. */
@Composable
private fun ProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val safe = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(BAR_HEIGHT)
            .clip(PillShape)
            .background(colors.sunk),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(safe)
                .height(BAR_HEIGHT)
                .clip(PillShape)
                .background(colors.accent),
        )
    }
}

@Composable
private fun projectLine(summary: ProjectSummary): String {
    val done = stringResource(R.string.tasks_project_progress, summary.done, summary.total)
    val subtasks = summary.subtasksLeft
    return if (subtasks > 0) {
        "$done · ${stringResource(R.string.tasks_project_subtasks, subtasks)}"
    } else {
        done
    }
}

/** Every tag you have, plus the one you do not have yet. Selecting one filters the list. */
@Composable
fun TagsRow(
    tags: List<Tag>,
    activeTagId: String?,
    isFieldOpen: Boolean,
    onSelect: (String?) -> Unit,
    onOpenField: () -> Unit,
    onCreate: (String) -> Unit,
    onManage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GAP)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Kicker(text = stringResource(R.string.tasks_tags_kicker))
            Text(
                text = stringResource(R.string.tasks_manage),
                style = TiringTheme.type.meta,
                color = TiringTheme.colors.faint,
                modifier = Modifier
                    .clickable(role = Role.Button, onClick = onManage)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
        TagChips(
            tags = tags,
            activeTagId = activeTagId,
            isFieldOpen = isFieldOpen,
            onSelect = onSelect,
            onOpenField = onOpenField,
        )
        if (isFieldOpen) {
            NewTagField(onCreate = onCreate)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagChips(
    tags: List<Tag>,
    activeTagId: String?,
    isFieldOpen: Boolean,
    onSelect: (String?) -> Unit,
    onOpenField: () -> Unit,
) {
    val colors = TiringTheme.colors

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GAP),
        verticalArrangement = Arrangement.spacedBy(GAP),
    ) {
        tags.forEach { tag ->
            val active = tag.id == activeTagId
            PillChip(
                text = tag.name,
                fill = tintFill(tag.tint),
                textColor = colors.ink,
                leading = if (active) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = colors.ink,
                            modifier = Modifier.size(GLYPH),
                        )
                    }
                } else {
                    null
                },
                onClick = { onSelect(if (active) null else tag.id) },
            )
        }

        if (!isFieldOpen) {
            PillChip(
                text = stringResource(R.string.tasks_tag_add),
                fill = colors.card,
                textColor = colors.faint,
                leading = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = colors.faint,
                        modifier = Modifier.size(GLYPH),
                    )
                },
                onClick = onOpenField,
            )
        }
    }
}

/** The one field a new tag needs. It closes itself once the tag exists. */
@Composable
private fun NewTagField(onCreate: (String) -> Unit) {
    var draft by remember { mutableStateOf("") }

    fun submit() {
        onCreate(draft)
        draft = ""
    }

    Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
        PaperTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = stringResource(R.string.tasks_tag_hint),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
            PillButton(onClick = { submit() }, style = PillStyle.Accent, size = PillSize.Small) {
                Text(text = stringResource(R.string.tasks_tag_create))
            }
        }
    }
}

/**
 * One task that hangs off another. It is not swipeable and it cannot be dragged: it belongs to the
 * row above it, and the only thing you can do to it is the only thing it is for.
 */
@Composable
fun SubtaskRow(task: Task, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = SUBTASK_INDENT, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(modifier = Modifier.width(HAIRLINE).height(ROW_RULE).background(colors.line))
        AnimatedCheckbox(
            checked = task.isCompleted,
            onCheckedChange = { onToggle() },
            contentDescription = stringResource(R.string.tasks_complete_description, task.title),
        )
        Text(
            text = task.title,
            style = TiringTheme.type.body,
            color = if (task.isCompleted) colors.faint else colors.soft,
            modifier = Modifier
                .weight(WEIGHT_FILL)
                .clickable(onClick = onToggle),
        )
    }
}

/**
 * The one place a subtask can be born: a quiet line at the foot of a parent's subtasks that turns
 * into a field. It belongs to the row above it, so it never floats to the top of the list.
 */
@Composable
fun AddSubtaskRow(onAdd: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    var open by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }

    fun submit() {
        if (draft.isNotBlank()) onAdd(draft)
        draft = ""
        open = false
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = SUBTASK_INDENT, top = 4.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(GAP),
    ) {
        if (open) {
            PaperTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = stringResource(R.string.tasks_subtask_hint),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
            )
            PillButton(onClick = { submit() }, style = PillStyle.Accent, size = PillSize.Small) {
                Text(text = stringResource(R.string.tasks_subtask_add))
            }
        } else {
            Row(
                modifier = Modifier
                    .clip(PillShape)
                    .clickable { open = true }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = colors.faint,
                    modifier = Modifier.size(GLYPH),
                )
                Kicker(text = stringResource(R.string.tasks_subtask_add))
            }
        }
    }
}

/** "Mon, Fri" — the days are the phone's own words, not the app's. */
fun repeatLabel(days: Set<DayOfWeek>): String = days
    .sortedBy { day -> day.value }
    .joinToString(separator = ", ") { day ->
        day.getDisplayName(TextStyle.SHORT, Locale.getDefault())
    }

/** The glyph that says a task comes back, so a repeated row is visible without reading it. */
@Composable
fun RepeatGlyph(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Rounded.Repeat,
        contentDescription = null,
        tint = TiringTheme.colors.faint,
        modifier = modifier.size(GLYPH),
    )
}

@Composable
private fun tintFill(tint: Int) = when (tint) {
    1 -> TiringTheme.colors.tintSand
    2 -> TiringTheme.colors.tintClay
    3 -> TiringTheme.colors.tintSlate
    4 -> TiringTheme.colors.tintMoss
    else -> TiringTheme.colors.tintSage
}

private val GAP = 8.dp
private val GLYPH = 11.dp
private val HAIRLINE = 1.dp
private val BAR_HEIGHT = 5.dp
private val ROW_RULE = 14.dp
private val SUBTASK_INDENT = 26.dp
private const val WEIGHT_FILL = 1f
