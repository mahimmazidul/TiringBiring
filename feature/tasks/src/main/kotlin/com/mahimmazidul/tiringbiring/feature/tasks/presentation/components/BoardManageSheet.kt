package com.mahimmazidul.tiringbiring.feature.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R

/**
 * The drawer behind "Manage": every word the board can put on a task, every box a task can live in,
 * and a line to add another of either. Renaming is a keystroke — the row is a field, not a dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoardManageSheet(
    tags: List<Tag>,
    projects: List<Project>,
    onRenameTag: (Tag, String) -> Unit,
    onDeleteTag: (String) -> Unit,
    onCreateTag: (String) -> Unit,
    onRenameProject: (Project, String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onCreateProject: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Kicker(text = stringResource(R.string.tasks_manage_tags), dotColor = colors.accent)

            tags.forEach { tag ->
                NamedRow(
                    name = tag.name,
                    hint = stringResource(R.string.tasks_manage_rename),
                    onRename = { name -> onRenameTag(tag, name) },
                    onRemove = { onDeleteTag(tag.id) },
                    removeLabel = stringResource(R.string.tasks_manage_remove_tag, tag.name),
                )
            }

            AddField(hint = stringResource(R.string.tasks_manage_new_tag), onAdd = onCreateTag)

            Row(modifier = Modifier.fillMaxWidth()) {
                Kicker(text = stringResource(R.string.tasks_manage_projects), dotColor = colors.accent)
            }

            projects.forEach { project ->
                NamedRow(
                    name = project.name,
                    hint = stringResource(R.string.tasks_manage_rename),
                    onRename = { name -> onRenameProject(project, name) },
                    onRemove = { onDeleteProject(project.id) },
                    removeLabel = stringResource(R.string.tasks_manage_remove_project, project.name),
                )
            }

            AddField(
                hint = stringResource(R.string.tasks_manage_new_project),
                onAdd = onCreateProject,
            )
        }
    }
}

/** A name you can change where it stands, with one way out beside it. */
@Composable
private fun NamedRow(
    name: String,
    hint: String,
    onRename: (String) -> Unit,
    onRemove: () -> Unit,
    removeLabel: String,
) {
    val colors = TiringTheme.colors
    var draft by remember(name) { mutableStateOf(name) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PaperTextField(
            value = draft,
            onValueChange = { value ->
                draft = value
                onRename(value)
            },
            placeholder = hint,
            modifier = Modifier.weight(1f),
        )
        IconAction(
            icon = Icons.Rounded.Close,
            contentDescription = removeLabel,
            onClick = onRemove,
            tint = colors.faint,
            size = 34.dp,
        )
    }
}

/** One line to add the next one; it empties itself when it has been taken. */
@Composable
private fun AddField(hint: String, onAdd: (String) -> Unit) {
    val colors = TiringTheme.colors
    var draft by remember { mutableStateOf("") }

    PaperTextField(
        value = draft,
        onValueChange = { draft = it },
        placeholder = hint,
        trailing = {
            IconAction(
                icon = Icons.Rounded.Add,
                contentDescription = hint,
                onClick = {
                    onAdd(draft)
                    draft = ""
                },
                tint = if (draft.isBlank()) colors.faint else colors.accent,
                size = 30.dp,
            )
        },
    )
}
