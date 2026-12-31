package com.mahimmazidul.tiringbiring.feature.notes.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.usecase.ClearScope
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.notes.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Notes: a field for today, and the days before it underneath.
 *
 * The habit the screen is built for is "write a line, read back yesterday". So today's field sits at
 * the top where the thumb arrives, the older days are history, and the only destructive thing on the
 * page is behind a menu that says how much it would take before it takes it.
 */
@Composable
fun NotesScreen(
    uiState: NotesUiState,
    actions: NotesActions = NotesActions(),
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    var menuOpen by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .padding(horizontal = spacing.screenGutter)
            .padding(top = LocalChromeTopInset.current),
    ) {
        NotesHeader(
            onBack = actions.onBack,
            menuOpen = menuOpen,
            onMenuOpen = { menuOpen = true },
            onMenuDismiss = { menuOpen = false },
            onClearPrevious = {
                menuOpen = false
                actions.onAskClear(ClearScope.BEFORE_TODAY)
            },
            onClearAll = {
                menuOpen = false
                actions.onAskClear(ClearScope.ALL)
            },
        )

        uiState.message?.let { message ->
            NotesMessage(message = message, onDismiss = actions.onDismissMessage)
        }

        Spacer(modifier = Modifier.height(spacing.md))

        Composer(
            draft = uiState.draft,
            canAdd = uiState.canAdd,
            onDraftChange = actions.onDraftChange,
            onAdd = actions.onAdd,
        )

        Spacer(modifier = Modifier.height(spacing.md))

        if (uiState.isEmpty) {
            NotesEmpty()
        } else {
            NotesList(uiState = uiState, actions = actions)
        }
    }

    uiState.confirmClear?.let { pending ->
        ClearDialog(pending = pending, onConfirm = actions.onConfirmClear, onDismiss = actions.onCancelClear)
    }
}

/**
 * Everything the screen can ask for, in one bag.
 *
 * Notes has nine things to report — a draft, an edit, a save, a cancel, a delete, two clear verbs and
 * a dismissal — and a screen whose signature is nine lambdas is a screen nobody reads. The bag also
 * means [NotesList] can be handed the same three words as the screen above it.
 */
data class NotesActions(
    val onBack: () -> Unit = {},
    val onDraftChange: (String) -> Unit = {},
    val onAdd: () -> Unit = {},
    val onStartEditing: (String, String) -> Unit = { _, _ -> },
    val onEditingChange: (String) -> Unit = {},
    val onSaveEditing: () -> Unit = {},
    val onCancelEditing: () -> Unit = {},
    val onDelete: (String) -> Unit = {},
    val onAskClear: (ClearScope) -> Unit = {},
    val onCancelClear: () -> Unit = {},
    val onConfirmClear: () -> Unit = {},
    val onDismissMessage: () -> Unit = {},
)

/** Nothing written yet, and the field above it already waiting. */
@Composable
private fun NotesEmpty() {
    AnimatedEmptyState(
        title = stringResource(R.string.notes_empty_title),
        body = stringResource(R.string.notes_empty_body),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** What the screen has to say after an add, an edit or a clear: one line, and a way to dismiss it. */
@Composable
private fun NotesMessage(message: String, onDismiss: () -> Unit) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = TiringTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = message,
            style = TiringTheme.type.meta,
            color = colors.leaf,
            modifier = Modifier.weight(WEIGHT_FILL),
        )
        IconAction(
            icon = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.notes_message_dismiss),
            onClick = onDismiss,
            size = 32.dp,
        )
    }
}

/** Every day with a line on it, today first: the header only appears above lines it belongs to. */
@Composable
private fun NotesList(uiState: NotesUiState, actions: NotesActions) {
    val spacing = TiringTheme.spacing

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
        contentPadding = PaddingValues(bottom = spacing.xxl + spacing.xl),
    ) {
        uiState.days.forEach { day ->
            item(key = "day-${day.day}") {
                DayHeader(day = day, today = uiState.today)
            }
            items(day.notes, key = { note -> note.id }) { note ->
                NoteRow(
                    note = note,
                    editing = uiState.editing?.takeIf { it.id == note.id },
                    actions = actions,
                )
            }
        }
    }
}

@Composable
private fun NotesHeader(
    onBack: () -> Unit,
    menuOpen: Boolean,
    onMenuOpen: () -> Unit,
    onMenuDismiss: () -> Unit,
    onClearPrevious: () -> Unit,
    onClearAll: () -> Unit,
) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IconAction(
            icon = Icons.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.notes_back),
            onClick = onBack,
        )
        Kicker(
            text = stringResource(R.string.notes_kicker),
            color = colors.faint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(WEIGHT_FILL),
        )
        Box {
            IconAction(
                icon = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.notes_menu),
                onClick = onMenuOpen,
            )
            DropdownMenu(expanded = menuOpen, onDismissRequest = onMenuDismiss) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.notes_clear_previous)) },
                    onClick = onClearPrevious,
                )
                DropdownMenuItem(
                    text = { Text(text = stringResource(R.string.notes_clear_all)) },
                    onClick = onClearAll,
                )
            }
        }
    }
}

@Composable
private fun Composer(
    draft: String,
    canAdd: Boolean,
    onDraftChange: (String) -> Unit,
    onAdd: () -> Unit,
) {
    val spacing = TiringTheme.spacing

    PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(spacing.md)) {
        PaperTextField(
            value = draft,
            onValueChange = onDraftChange,
            label = stringResource(R.string.notes_today_label),
            placeholder = stringResource(R.string.notes_today_placeholder),
            singleLine = false,
        )
        Spacer(modifier = Modifier.height(spacing.sm))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            PillButton(
                onClick = onAdd,
                enabled = canAdd,
                style = PillStyle.Accent,
                size = PillSize.Small,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = TiringTheme.colors.onAccent,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.notes_add), color = TiringTheme.colors.onAccent)
            }
        }
    }
}

@Composable
private fun DayHeader(day: NoteDay, today: LocalDate) {
    val colors = TiringTheme.colors

    Spacer(modifier = Modifier.height(4.dp))
    Kicker(
        text = dayLabel(day = day.day, today = today, isToday = day.isToday),
        color = if (day.isToday) colors.accent else colors.faint,
        dotColor = if (day.isToday) colors.accent else null,
    )
}

@Composable
private fun NoteRow(note: NoteLine, editing: EditingNote?, actions: NotesActions) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(spacing.md)) {
        if (editing != null) {
            EditingRow(
                editing = editing,
                onEditingChange = actions.onEditingChange,
                onSave = actions.onSaveEditing,
                onCancel = actions.onCancelEditing,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Column(
                    modifier = Modifier
                        .weight(WEIGHT_FILL)
                        .clickable { actions.onStartEditing(note.id, note.text) },
                ) {
                    Text(
                        text = note.time.format(TIME_FORMAT),
                        style = TiringTheme.type.mono,
                        color = colors.faint,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = note.text, style = TiringTheme.type.body, color = colors.ink)
                }
                IconAction(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.notes_delete),
                    onClick = { actions.onDelete(note.id) },
                    size = 32.dp,
                )
            }
        }
    }
}

/** A line being rewritten where it sits: the words in a field, a tick and a way out. */
@Composable
private fun EditingRow(
    editing: EditingNote,
    onEditingChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    PaperTextField(
        value = editing.text,
        onValueChange = onEditingChange,
        singleLine = false,
    )
    Spacer(modifier = Modifier.height(spacing.sm))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PillButton(onClick = onCancel, style = PillStyle.Ghost, size = PillSize.Small) {
            Text(text = stringResource(R.string.notes_cancel), color = colors.faint)
        }
        Spacer(modifier = Modifier.width(8.dp))
        PillButton(onClick = onSave, style = PillStyle.Accent, size = PillSize.Small) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = colors.onAccent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.notes_save), color = colors.onAccent)
        }
    }
}

@Composable
private fun ClearDialog(pending: PendingClear, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val title = when (pending.scope) {
        ClearScope.BEFORE_TODAY -> stringResource(R.string.notes_clear_previous_title)
        ClearScope.ALL -> stringResource(R.string.notes_clear_all_title)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = { Text(text = pluralStringResource(R.plurals.notes_clear_body, pending.count, pending.count)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.notes_clear_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.notes_cancel))
            }
        },
    )
}

private fun dayLabel(day: LocalDate, today: LocalDate, isToday: Boolean): String = when {
    isToday -> "Today"
    day == today.minusDays(1) -> "Yesterday"
    else -> day.format(DAY_FORMAT)
}

private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DAY_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.getDefault())
private const val WEIGHT_FILL = 1f
