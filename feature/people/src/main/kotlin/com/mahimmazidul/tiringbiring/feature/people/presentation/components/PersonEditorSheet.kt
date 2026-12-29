package com.mahimmazidul.tiringbiring.feature.people.presentation.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.ui.components.BlobAvatar
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.media.importAvatarPhoto
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.people.R
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleIntent
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonEditor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonEditorSheet(
    editor: PersonEditor,
    onIntent: (PeopleIntent) -> Unit,
    onForget: (() -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onIntent(PeopleIntent.CloseEditor) },
        sheetState = sheetState,
        containerColor = colors.card,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // The fields scroll and the actions stay put. The sheet is taller than a phone, and the
            // Save button used to scroll off the bottom with the rest of it.
            Column(
                modifier = Modifier
                    .weight(WEIGHT_FILL, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screenGutter),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Kicker(
                    text = stringResource(
                        if (editor.isEditing) R.string.people_editor_edit else R.string.people_editor_new,
                    ),
                )

                Text(
                    text = stringResource(R.string.people_editor_heading),
                    style = TiringTheme.type.title,
                    color = colors.ink,
                )

                PhotoRow(editor = editor, onIntent = onIntent)

                EditorFields(editor = editor, onIntent = onIntent)

                Kicker(text = stringResource(R.string.people_field_cadence))

                CadenceRow(selected = editor.cadenceDays, onIntent = onIntent)

                Kicker(text = stringResource(R.string.people_field_accent))

                AccentRow(selected = editor.accent, onIntent = onIntent)

                Spacer(modifier = Modifier.height(spacing.xs))
            }

            EditorActions(
                canSave = editor.canSave,
                onIntent = onIntent,
                onForget = onForget,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.card)
                    .padding(horizontal = spacing.screenGutter)
                    .padding(top = spacing.md, bottom = spacing.xl),
            )
        }
    }
}

/**
 * A face for the card. The photo picker needs no storage permission, and the chosen image is
 * copied into the app's own directory at 256px — see `importAvatarPhoto`. Removing it simply
 * clears the path, so the monogram comes back.
 */
@Composable
private fun PhotoRow(editor: PersonEditor, onIntent: (PeopleIntent) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val monogramName = editor.name.ifBlank {
        stringResource(R.string.people_field_name_hint)
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                importAvatarPhoto(context, uri)?.let { path ->
                    onIntent(PeopleIntent.PhotoChanged(path))
                }
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BlobAvatar(
            name = monogramName,
            size = 64.dp,
            fill = editor.accent.toColor(),
            photoPath = editor.photoPath,
        )

        PhotoActions(
            hasPhoto = editor.photoPath != null,
            onPick = {
                picker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onRemove = { onIntent(PeopleIntent.PhotoChanged(null)) },
        )
    }
}

@Composable
private fun PhotoActions(hasPhoto: Boolean, onPick: () -> Unit, onRemove: () -> Unit) {
    val colors = TiringTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PillButton(onClick = onPick, style = PillStyle.Outline, size = PillSize.Small) {
            Text(
                text = stringResource(
                    if (hasPhoto) R.string.people_photo_change else R.string.people_photo_add,
                ),
            )
        }

        if (hasPhoto) {
            PillButton(onClick = onRemove, style = PillStyle.Ghost, size = PillSize.Small) {
                Text(
                    text = stringResource(R.string.people_photo_remove),
                    color = colors.soft,
                )
            }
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

    PaperTextField(
        value = editor.birthYearText,
        onValueChange = { onIntent(PeopleIntent.BirthYearChanged(it)) },
        label = stringResource(R.string.people_field_birth_year),
        helper = stringResource(R.string.people_field_birth_year_hint),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )

    PaperTextField(
        value = editor.notes,
        onValueChange = { onIntent(PeopleIntent.NotesChanged(it)) },
        label = stringResource(R.string.people_field_notes),
        placeholder = stringResource(R.string.people_field_notes_hint),
        singleLine = false,
    )

    PaperTextField(
        value = editor.anniversaryText,
        onValueChange = { onIntent(PeopleIntent.AnniversaryChanged(it)) },
        label = stringResource(R.string.people_field_anniversary),
        helper = stringResource(R.string.people_field_anniversary_hint),
        isError = editor.isAnniversaryUnreadable(),
    )

    PaperTextField(
        value = editor.anniversaryYearText,
        onValueChange = { onIntent(PeopleIntent.AnniversaryYearChanged(it)) },
        label = stringResource(R.string.people_field_anniversary_year),
    )
}

@Composable
private fun EditorActions(
    canSave: Boolean,
    onIntent: (PeopleIntent) -> Unit,
    modifier: Modifier = Modifier,
    onForget: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PillButton(
            onClick = { onIntent(PeopleIntent.Save) },
            style = PillStyle.Accent,
            size = PillSize.Medium,
            enabled = canSave,
            modifier = Modifier.weight(WEIGHT_FILL),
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

    if (onForget != null) {
        ForgetAction(onForget = onForget)
    }
}

/**
 * Forgetting somebody removes their timeline too, so the pill asks once before it means it: the
 * first tap turns it into the question, the second answers.
 */
@Composable
private fun ForgetAction(onForget: () -> Unit) {
    var asking by remember { mutableStateOf(false) }

    PillButton(
        onClick = { if (asking) onForget() else asking = true },
        style = PillStyle.Ghost,
        size = PillSize.Small,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(
                if (asking) R.string.people_forget_confirm else R.string.people_forget,
            ),
            color = if (asking) TiringTheme.colors.danger else TiringTheme.colors.faint,
        )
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

private const val WEIGHT_FILL = 1f
