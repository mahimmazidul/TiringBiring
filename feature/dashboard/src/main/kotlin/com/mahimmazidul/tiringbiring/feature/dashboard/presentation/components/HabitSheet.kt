package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.HabitWeek
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.dashboard.R

/**
 * Habits are made here and nowhere else: one line to name a new one, and the list to take one away.
 * The week's dots stay on the card behind this sheet — this is the drawer, not the report.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitSheet(
    habits: List<HabitWeek>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }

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
            Kicker(text = stringResource(R.string.dashboard_habit_sheet_title), dotColor = colors.accent)

            Text(
                text = stringResource(R.string.dashboard_habit_sheet_heading),
                style = TiringTheme.type.title,
                color = colors.ink,
            )

            PaperTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = stringResource(R.string.dashboard_habit_sheet_hint),
            )

            PillButton(
                onClick = {
                    onAdd(draft)
                    draft = ""
                },
                enabled = draft.isNotBlank(),
                size = PillSize.Medium,
            ) {
                Text(text = stringResource(R.string.dashboard_habit_add))
            }

            habits.forEach { week ->
                ExistingHabitRow(name = week.habit.name, onRemove = { onRemove(week.habit.id) })
            }
        }
    }
}

@Composable
private fun ExistingHabitRow(name: String, onRemove: () -> Unit) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = name, style = TiringTheme.type.body, color = colors.ink)
        IconAction(
            icon = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.dashboard_habit_remove, name),
            onClick = onRemove,
            tint = colors.faint,
            size = 34.dp,
        )
    }
}
