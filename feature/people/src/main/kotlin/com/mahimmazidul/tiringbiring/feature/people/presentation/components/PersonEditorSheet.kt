package com.mahimmazidul.tiringbiring.feature.people.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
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
        containerColor = colors.card,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenGutter)
                .padding(bottom = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Kicker(
                text = stringResource(
                    if (editor.isEditing) R.string.people_editor_edit else R.string.people_editor_new,
                ),
                dotColor = colors.accent,
            )

            Text(
                text = stringResource(R.string.people_editor_heading),
                style = TiringTheme.type.title,
                color = colors.ink,
            )

            EditorFields(editor = editor, onIntent = onIntent)

            Kicker(text = stringResource(R.string.people_field_cadence))

            CadenceRow(selected = editor.cadenceDays, onIntent = onIntent)

            Kicker(text = stringResource(R.string.people_field_accent))

            AccentRow(selected = editor.accent, onIntent = onIntent)

            EditorActions(canSave = editor.canSave, onIntent = onIntent)
        }
    }
}

@Composable
private fun EditorFields(
    editor: PersonEditor,
    onIntent: (PeopleIntent) -> Unit,
) {
    PaperTextField(
        value = editor.name,
        onValueChange = { onIntent(PeopleIntent.NameChanged(it)) },
        label = stringResource(R.string.people_field_name),
        placeholder = stringResource(R.string.people_field_name_hint),
    )

    PaperTextField(
        value = editor.relationship,
        onValueChange = { onIntent(PeopleIntent.RelationshipChanged(it)) },
        label = stringResource(R.string.people_field_relationship),
    )

    PaperTextField(
        value = editor.birthdayText,
        onValueChange = { onIntent(PeopleIntent.BirthdayChanged(it)) },
        label = stringResource(R.string.people_field_birthday),
        helper = stringResource(R.string.people_field_birthday_hint),
        isError = editor.isBirthdayUnreadable(),
    )
}

@Composable
private fun EditorActions(
    canSave: Boolean,
    onIntent: (PeopleIntent) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PillButton(
            onClick = { onIntent(PeopleIntent.Save) },
            style = PillStyle.Accent,
            size = PillSize.Medium,
            enabled = canSave,
        ) {
            Text(text = stringResource(R.string.people_save))
        }

        PillButton(
            onClick = { onIntent(PeopleIntent.CloseEditor) },
            style = PillStyle.Ghost,
            size = PillSize.Medium,
        ) {
            Text(text = stringResource(R.string.people_cancel), color = TiringTheme.colors.soft)
        }
    }
}

@Composable
private fun CadenceRow(
    selected: Int?,
    onIntent: (PeopleIntent) -> Unit,
) {
    val options = listOf(
        CADENCE_WEEKLY to R.string.people_cadence_weekly,
        CADENCE_FORTNIGHTLY to R.string.people_cadence_fortnightly,
        CADENCE_MONTHLY to R.string.people_cadence_monthly,
        CADENCE_QUARTERLY to R.string.people_cadence_quarterly,
        null to R.string.people_cadence_untracked,
    )

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { (days, label) ->
            ChoicePill(
                text = stringResource(label),
                active = selected == days,
                fill = TiringTheme.colors.rose,
                onClick = { onIntent(PeopleIntent.CadenceChanged(days)) },
            )
        }
    }
}

@Composable
private fun AccentRow(
    selected: PersonAccent,
    onIntent: (PeopleIntent) -> Unit,
) {
    val colors = TiringTheme.colors

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PersonAccent.entries.forEach { accent ->
            val color = accent.toColor()
            Box(
                modifier = Modifier
                    .size(SWATCH_SIZE)
                    .background(color, TiringTheme.shapes.small)
                    .border(
                        width = if (accent == selected) Edges.strong else Edges.hairline,
                        color = if (accent == selected) colors.ink else colors.line,
                        shape = TiringTheme.shapes.small,
                    )
                    .clickable { onIntent(PeopleIntent.AccentChanged(accent)) },
                contentAlignment = Alignment.Center,
            ) {
                if (accent == selected) {
                    Box(
                        modifier = Modifier
                            .size(SWATCH_DOT)
                            .background(colors.onAccent, CircleShape),
                    )
                }
            }
        }
    }
}

private val SWATCH_SIZE = 34.dp
private val SWATCH_DOT = 10.dp

private const val CADENCE_WEEKLY = 7
private const val CADENCE_FORTNIGHTLY = 14
private const val CADENCE_MONTHLY = 30
private const val CADENCE_QUARTERLY = 90
