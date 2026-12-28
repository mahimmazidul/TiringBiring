package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Habit
import com.mahimmazidul.tiringbiring.core.domain.model.HabitWeek
import com.mahimmazidul.tiringbiring.core.ui.components.DayOfWeekChips
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import java.time.DayOfWeek

/**
 * Habits are made, renamed, reordered and put away here and nowhere else. The week's dots stay on
 * the card behind this sheet — this is the drawer, not the report.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitSheet(
    habits: List<HabitWeek>,
    onAdd: (String, Set<DayOfWeek>) -> Unit,
    onRename: (Habit, String) -> Unit,
    onArchive: (Habit) -> Unit,
    onRemove: (String) -> Unit,
    onMove: (Habit, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }
    var days by remember { mutableStateOf(emptySet<DayOfWeek>()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.card,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenGutter)
                .padding(bottom = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Kicker(text = stringResource(R.string.dashboard_habit_sheet_title))

            Text(
                text = stringResource(R.string.dashboard_habit_sheet_heading),
                style = TiringTheme.type.title,
                color = colors.ink,
            )

            NewHabitFields(
                draft = draft,
                onDraft = { typed -> draft = typed },
                days = days,
                onToggleDay = { day -> days = if (day in days) days - day else days + day },
                onAdd = {
                    onAdd(draft, days)
                    draft = ""
                    days = emptySet()
                },
            )

            habits.forEachIndexed { index, week ->
                ManagedHabitRow(
                    habit = week.habit,
                    isFirst = index == 0,
                    isLast = index == habits.lastIndex,
                    onRename = onRename,
                    onArchive = onArchive,
                    onRemove = onRemove,
                    onMove = onMove,
                )
            }
        }
    }
}

/** The line that makes a habit: what it is called, and which days it is asking for. */
@Composable
private fun NewHabitFields(
    draft: String,
    onDraft: (String) -> Unit,
    days: Set<DayOfWeek>,
    onToggleDay: (DayOfWeek) -> Unit,
    onAdd: () -> Unit,
) {
    val colors = TiringTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PaperTextField(
            value = draft,
            onValueChange = onDraft,
            placeholder = stringResource(R.string.dashboard_habit_sheet_hint),
        )

        DayOfWeekChips(selected = days, onToggle = onToggleDay)

        Text(
            text = stringResource(
                if (days.isEmpty()) {
                    R.string.dashboard_habit_every_day
                } else {
                    R.string.dashboard_habit_some_days
                },
            ),
            style = TiringTheme.type.meta,
            color = colors.faint,
        )

        PillButton(onClick = onAdd, enabled = draft.isNotBlank(), size = PillSize.Medium) {
            Text(text = stringResource(R.string.dashboard_habit_add))
        }
    }
}

/** One habit in the drawer: its word, or the field that changes it. */
@Composable
private fun ManagedHabitRow(
    habit: Habit,
    isFirst: Boolean,
    isLast: Boolean,
    onRename: (Habit, String) -> Unit,
    onArchive: (Habit) -> Unit,
    onRemove: (String) -> Unit,
    onMove: (Habit, Int) -> Unit,
) {
    var editing by remember(habit.id) { mutableStateOf(false) }
    var name by remember(habit.id, habit.name) { mutableStateOf(habit.name) }

    if (editing) {
        HabitEditRow(
            name = name,
            onName = { typed -> name = typed },
            onSave = {
                onRename(habit, name)
                editing = false
            },
            onCancel = {
                name = habit.name
                editing = false
            },
            onRemove = { onRemove(habit.id) },
        )
    } else {
        HabitDisplayRow(
            habit = habit,
            isFirst = isFirst,
            isLast = isLast,
            onEdit = { editing = true },
            onArchive = { onArchive(habit) },
            onMove = onMove,
        )
    }
}

@Composable
private fun HabitDisplayRow(
    habit: Habit,
    isFirst: Boolean,
    isLast: Boolean,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onMove: (Habit, Int) -> Unit,
) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GAP),
    ) {
        Text(
            text = habit.name,
            style = TiringTheme.type.body,
            color = colors.ink,
            modifier = Modifier.weight(WEIGHT_FILL),
        )

        if (!isFirst) {
            IconAction(
                icon = Icons.Rounded.ArrowUpward,
                contentDescription = stringResource(R.string.dashboard_habit_move_up, habit.name),
                onClick = { onMove(habit, MOVE_UP) },
                tint = colors.faint,
                size = ICON,
            )
        }
        if (!isLast) {
            IconAction(
                icon = Icons.Rounded.ArrowDownward,
                contentDescription = stringResource(R.string.dashboard_habit_move_down, habit.name),
                onClick = { onMove(habit, MOVE_DOWN) },
                tint = colors.faint,
                size = ICON,
            )
        }
        IconAction(
            icon = Icons.Rounded.Edit,
            contentDescription = stringResource(R.string.dashboard_habit_rename, habit.name),
            onClick = onEdit,
            tint = colors.faint,
            size = ICON,
        )
        IconAction(
            icon = Icons.Rounded.Archive,
            contentDescription = stringResource(R.string.dashboard_habit_archive, habit.name),
            onClick = onArchive,
            tint = colors.faint,
            size = ICON,
        )
    }
}

/** The same row, open: a field, a way to keep the change, and a way to forget the habit. */
@Composable
private fun HabitEditRow(
    name: String,
    onName: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onRemove: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PaperTextField(
            value = name,
            onValueChange = onName,
            placeholder = stringResource(R.string.dashboard_habit_sheet_hint),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSave() }),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
            PillButton(onClick = onSave, size = PillSize.Small) {
                Text(text = stringResource(R.string.dashboard_habit_save))
            }
            PillButton(onClick = onCancel, size = PillSize.Small, style = PillStyle.Ghost) {
                Text(text = stringResource(R.string.dashboard_habit_cancel))
            }
            PillButton(onClick = onRemove, size = PillSize.Small, style = PillStyle.Danger) {
                Text(text = stringResource(R.string.dashboard_habit_forget))
            }
        }
    }
}

private val GAP = 4.dp
private val ICON = 32.dp
private const val MOVE_UP = -1
private const val MOVE_DOWN = 1
private const val WEIGHT_FILL = 1f
