package com.mahimmazidul.tiringbiring.feature.tasks.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Project
import com.mahimmazidul.tiringbiring.core.domain.model.Tag
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.tasks.R
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/**
 * The three facts a task can carry besides its title: which box it lives in, which words you would
 * look it up by, and which days it comes back. All three are chips, because all three are choices
 * you change on a whim rather than settings you configure.
 */
@Composable
fun TaskFactsCard(
    projects: List<Project>,
    tags: List<Tag>,
    projectId: String?,
    tagIds: Set<String>,
    repeatDays: Set<DayOfWeek>,
    onProject: (String) -> Unit,
    onTag: (String) -> Unit,
    onRepeatDay: (DayOfWeek) -> Unit,
    onCreateProject: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors

    PaperCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FactRow(label = stringResource(R.string.tasks_fact_project)) {
                ProjectChips(
                    projects = projects,
                    projectId = projectId,
                    onProject = onProject,
                    onCreateProject = onCreateProject,
                )
            }
            FactRow(label = stringResource(R.string.tasks_fact_tags)) {
                TagToggles(tags = tags, tagIds = tagIds, onTag = onTag)
            }
            FactRow(label = stringResource(R.string.tasks_fact_repeats)) {
                RepeatDayToggles(repeatDays = repeatDays, onRepeatDay = onRepeatDay)
            }
        }
        Text(
            text = stringResource(R.string.tasks_fact_hint),
            style = TiringTheme.type.meta,
            color = colors.faint,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FactRow(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Kicker(text = label)
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectChips(
    projects: List<Project>,
    projectId: String?,
    onProject: (String) -> Unit,
    onCreateProject: (String) -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    val colors = TiringTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(CHIP_GAP)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CHIP_GAP),
            verticalArrangement = Arrangement.spacedBy(CHIP_GAP),
        ) {
            projects.forEach { project ->
                val active = project.id == projectId
                PillChip(
                    text = project.name,
                    fill = if (active) colors.tintSage else colors.sunk,
                    textColor = if (active) colors.ink else colors.soft,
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
                    onClick = { onProject(project.id) },
                )
            }
        }

        PaperTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = stringResource(R.string.tasks_fact_new_project),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    onCreateProject(draft)
                    draft = ""
                },
            ),
            trailing = {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.tasks_fact_add_project),
                    tint = colors.soft,
                    modifier = Modifier.size(GLYPH),
                )
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagToggles(tags: List<Tag>, tagIds: Set<String>, onTag: (String) -> Unit) {
    val colors = TiringTheme.colors

    if (tags.isEmpty()) {
        Text(
            text = stringResource(R.string.tasks_fact_no_tags),
            style = TiringTheme.type.meta,
            color = colors.faint,
        )
        return
    }

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CHIP_GAP),
        verticalArrangement = Arrangement.spacedBy(CHIP_GAP),
    ) {
        tags.forEach { tag ->
            val active = tag.id in tagIds
            PillChip(
                text = tag.name,
                fill = if (active) colors.tintSage else colors.sunk,
                textColor = if (active) colors.ink else colors.soft,
                onClick = { onTag(tag.id) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepeatDayToggles(repeatDays: Set<DayOfWeek>, onRepeatDay: (DayOfWeek) -> Unit) {
    val colors = TiringTheme.colors

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CHIP_GAP),
        verticalArrangement = Arrangement.spacedBy(CHIP_GAP),
    ) {
        DayOfWeek.entries.forEach { day ->
            val active = day in repeatDays
            PillChip(
                text = shortDayName(day),
                fill = if (active) colors.tintSand else colors.sunk,
                textColor = if (active) colors.ink else colors.soft,
                onClick = { onRepeatDay(day) },
            )
        }
    }
}

/** The phone's own three letters for a weekday. Asked outside composition, so it can be read. */
private fun shortDayName(day: DayOfWeek): String =
    day.getDisplayName(TextStyle.SHORT, Locale.getDefault())

private val CHIP_GAP = 8.dp
private val GLYPH = 12.dp
