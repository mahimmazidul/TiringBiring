package com.mahimmazidul.tiringbiring.feature.tasks.presentation.paste

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedCheckbox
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
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Paste a routine, read it back, add it as tasks.
 *
 * The middle step is the point of the screen: the parser shows what it understood, row by row, with
 * a box to leave a row out. Nothing is written until the button is pressed, and the text stays on
 * screen while it is — so a wrong line is fixed by editing the text, not by undoing six tasks.
 */
@Composable
fun PasteScreen(
    uiState: PasteUiState,
    actions: PasteActions = PasteActions(),
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .padding(horizontal = spacing.screenGutter)
            .padding(top = LocalChromeTopInset.current),
    ) {
        PasteHeader(onBack = actions.onBack)

        Spacer(modifier = Modifier.height(spacing.sm))

        PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(spacing.md)) {
            PaperTextField(
                value = uiState.text,
                onValueChange = actions.onTextChange,
                label = stringResource(R.string.paste_field_label),
                placeholder = stringResource(R.string.paste_field_placeholder),
                helper = stringResource(R.string.paste_field_helper),
                singleLine = false,
            )
        }

        Spacer(modifier = Modifier.height(spacing.md))

        PasteBody(state = uiState, actions = actions)
    }
}

/** What the screen can ask for: the pasted text, the rows, the button, and the way back. */
data class PasteActions(
    val onBack: () -> Unit = {},
    val onTextChange: (String) -> Unit = {},
    val onToggleRow: (Int) -> Unit = {},
    val onAdd: () -> Unit = {},
)

@Composable
private fun PasteHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IconAction(
            icon = Icons.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.paste_back),
            onClick = onBack,
        )
        Kicker(
            text = stringResource(R.string.paste_kicker),
            color = TiringTheme.colors.faint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(WEIGHT_FILL),
        )
    }
}

/**
 * The four things the screen can be showing at once: nothing pasted, a paste with no dates in it,
 * rows to review, or the receipt after writing them.
 */
@Composable
private fun PasteBody(state: PasteUiState, actions: PasteActions) {
    val added = state.addedTasks
    when {
        added != null -> Added(tasks = added, reminders = state.addedReminders, onDone = actions.onBack)

        state.isEmptyText -> AnimatedEmptyState(
            title = stringResource(R.string.paste_empty_title),
            body = stringResource(R.string.paste_empty_body),
            modifier = Modifier.fillMaxWidth(),
        )

        state.foundNothing -> AnimatedEmptyState(
            title = stringResource(R.string.paste_nothing_title),
            body = stringResource(R.string.paste_nothing_body),
            modifier = Modifier.fillMaxWidth(),
        )

        else -> Preview(state = state, onToggleRow = actions.onToggleRow, onAdd = actions.onAdd)
    }
}

@Composable
private fun Preview(state: PasteUiState, onToggleRow: (Int) -> Unit, onAdd: () -> Unit) {
    val spacing = TiringTheme.spacing

    // The rows scroll; the button does not. Four papers already fill the phone, and a term's worth
    // would put the only thing that writes anything below the fold.
    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(WEIGHT_FILL),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
            contentPadding = PaddingValues(bottom = spacing.sm),
        ) {
            item(key = "count") {
                Kicker(
                    text = stringResource(R.string.paste_found, state.rows.size),
                    color = TiringTheme.colors.faint,
                )
            }
            items(state.rows, key = { row -> row.id }) { row ->
                PasteRowCard(row = row, onToggle = { onToggleRow(row.id) })
            }
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PillButton(
                onClick = onAdd,
                enabled = state.canAdd,
                style = PillStyle.Accent,
                size = PillSize.Medium,
            ) {
                Text(
                    text = pluralStringResource(
                        R.plurals.paste_add,
                        state.included.size,
                        state.included.size,
                    ),
                    color = TiringTheme.colors.onAccent,
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.md))
    }
}

@Composable
private fun PasteRowCard(row: PasteRow, onToggle: () -> Unit) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    PaperCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(spacing.md)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            AnimatedCheckbox(
                checked = row.isIncluded,
                onCheckedChange = { onToggle() },
                contentDescription = stringResource(R.string.paste_row_toggle, row.subject),
            )
            Column(modifier = Modifier.weight(WEIGHT_FILL)) {
                Text(text = row.subject, style = TiringTheme.type.body, color = colors.ink)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = whenLabel(row = row),
                    style = TiringTheme.type.mono,
                    color = if (row.hasTime) colors.faint else colors.leaf,
                )
            }
        }
    }
}

@Composable
private fun Added(tasks: Int, reminders: Int, onDone: () -> Unit) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(modifier = Modifier.fillMaxWidth()) {
        AnimatedEmptyState(
            title = stringResource(R.string.paste_added_title, tasks),
            body = if (reminders > 0) {
                stringResource(R.string.paste_added_body_reminders, reminders)
            } else {
                stringResource(R.string.paste_added_body)
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(spacing.md))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            PillButton(onClick = onDone, style = PillStyle.Primary, size = PillSize.Medium) {
                Text(text = stringResource(R.string.paste_done), color = colors.onAccent)
            }
        }
    }
}

private fun whenLabel(row: PasteRow): String {
    val day = row.day.format(DAY_FORMAT)
    val time = row.time
    return when {
        time != null -> "$day · ${time.format(TIME_FORMAT)}"
        else -> "$day · no time on the line, so 09:00"
    }
}

private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DAY_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
private const val WEIGHT_FILL = 1f
