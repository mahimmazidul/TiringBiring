package com.mahimmazidul.tiringbiring.feature.people.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.people.R
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleIntent
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonEditor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonEditorSheet(
    editor: PersonEditor,
    onIntent: (PeopleIntent) -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onIntent(PeopleIntent.CloseEditor) },
        sheetState = sheetState,
        containerColor = colors.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenGutter)
                .padding(bottom = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            Text(
                text = stringResource(
                    if (editor.isEditing) R.string.people_editor_edit else R.string.people_editor_new,
                ),
                style = TiringTheme.typography.titleMedium,
                color = colors.ink,
            )

            OutlinedTextField(
                value = editor.name,
                onValueChange = { onIntent(PeopleIntent.NameChanged(it)) },
                label = { Text(text = stringResource(R.string.people_field_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = editor.relationship,
                onValueChange = { onIntent(PeopleIntent.RelationshipChanged(it)) },
                label = { Text(text = stringResource(R.string.people_field_relationship)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = editor.birthdayText,
                onValueChange = { onIntent(PeopleIntent.BirthdayChanged(it)) },
                label = { Text(text = stringResource(R.string.people_field_birthday)) },
                supportingText = { Text(text = stringResource(R.string.people_field_birthday_hint)) },
                isError = editor.isBirthdayUnreadable(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = stringResource(R.string.people_field_cadence),
                style = TiringTheme.typography.labelMedium,
                color = colors.mist,
            )

            CadenceRow(selected = editor.cadenceDays, onIntent = onIntent)

            Text(
                text = stringResource(R.string.people_field_accent),
                style = TiringTheme.typography.labelMedium,
                color = colors.mist,
            )

            AccentRow(selected = editor.accent, onIntent = onIntent)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                TiringButton(
                    onClick = { onIntent(PeopleIntent.Save) },
                    enabled = editor.canSave,
                ) {
                    Text(text = stringResource(R.string.people_save))
                }

                TiringTextButton(onClick = { onIntent(PeopleIntent.CloseEditor) }) {
                    Text(text = stringResource(R.string.people_cancel))
                }
            }
        }
    }
}

@Composable
private fun CadenceRow(
    selected: Int?,
    onIntent: (PeopleIntent) -> Unit,
) {
    val spacing = TiringTheme.spacing
    val options = listOf(
        CADENCE_WEEKLY to R.string.people_cadence_weekly,
        CADENCE_FORTNIGHTLY to R.string.people_cadence_fortnightly,
        CADENCE_MONTHLY to R.string.people_cadence_monthly,
        CADENCE_QUARTERLY to R.string.people_cadence_quarterly,
        null to R.string.people_cadence_untracked,
    )

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        options.forEach { (days, label) ->
            FilterChip(
                selected = selected == days,
                onClick = { onIntent(PeopleIntent.CadenceChanged(days)) },
                label = { Text(text = stringResource(label)) },
            )
        }
    }
}

@Composable
private fun AccentRow(
    selected: PersonAccent,
    onIntent: (PeopleIntent) -> Unit,
) {
    val spacing = TiringTheme.spacing
    val colors = TiringTheme.colors

    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
        PersonAccent.entries.forEach { accent ->
            val color = accent.toColor()
            Box(
                modifier = Modifier
                    .size(swatchSize)
                    .clip(RoundedCornerShape(Radii.sm))
                    .background(color)
                    .clickable { onIntent(PeopleIntent.AccentChanged(accent)) }
                    .border(
                        width = if (accent == selected) swatchSelectedBorder else swatchBorder,
                        color = if (accent == selected) colors.ink else colors.outline,
                        shape = RoundedCornerShape(Radii.sm),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (accent == selected) {
                    Box(
                        modifier = Modifier
                            .size(swatchDotSize)
                            .clip(CircleShape)
                            .background(colors.background),
                    )
                }
            }
        }
    }
}

private val swatchSize = 36.dp
private val swatchDotSize = 12.dp
private val swatchBorder = 1.dp
private val swatchSelectedBorder = 2.dp

private const val CADENCE_WEEKLY = 7
private const val CADENCE_FORTNIGHTLY = 14
private const val CADENCE_MONTHLY = 30
private const val CADENCE_QUARTERLY = 90
