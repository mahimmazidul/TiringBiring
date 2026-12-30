package com.mahimmazidul.tiringbiring.feature.people.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.ui.adaptive.LocalChromeTopInset
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
import com.mahimmazidul.tiringbiring.core.ui.components.BlobAvatar
import com.mahimmazidul.tiringbiring.core.ui.components.ChoicePill
import com.mahimmazidul.tiringbiring.core.ui.components.IconAction
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PaperTextField
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.feature.people.presentation.PeopleIntent
import com.mahimmazidul.tiringbiring.feature.people.presentation.components.PersonEditorSheet
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.transition.sharedElementBounds
import com.mahimmazidul.tiringbiring.feature.people.R
import com.mahimmazidul.tiringbiring.feature.people.presentation.SinceContact
import com.mahimmazidul.tiringbiring.feature.people.presentation.components.toColor
import com.mahimmazidul.tiringbiring.feature.people.presentation.personNameKey
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun PersonDetailScreen(
    uiState: PersonDetailUiState,
    onBack: () -> Unit,
    onMarkContacted: () -> Unit,
    onRemindMe: () -> Unit,
    onOpenComposer: () -> Unit,
    onCloseComposer: () -> Unit,
    onKindChanged: (MomentKind) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSaveMoment: () -> Unit,
    onDeleteMoment: (String) -> Unit,
    onArchive: () -> Unit,
    onEdit: () -> Unit,
    onEditorIntent: (PeopleIntent) -> Unit,
    onForget: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val person = uiState.person

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paper)
            .padding(horizontal = spacing.screenGutter),
    ) {
        DetailTopBar(
            showActions = person != null,
            onBack = onBack,
            onArchive = onArchive,
            onEdit = onEdit,
        )

        when {
            person != null -> DetailBody(
                uiState = uiState,
                person = person,
                onMarkContacted = onMarkContacted,
                onRemindMe = onRemindMe,
                onOpenComposer = onOpenComposer,
                onCloseComposer = onCloseComposer,
                onKindChanged = onKindChanged,
                onNoteChanged = onNoteChanged,
                onSaveMoment = onSaveMoment,
                onDeleteMoment = onDeleteMoment,
            )

            uiState.isLoading -> Spacer(modifier = Modifier.height(spacing.xl))

            else -> AnimatedEmptyState(
                title = stringResource(R.string.people_detail_missing_title),
                body = stringResource(R.string.people_detail_missing_body),
                action = {
                    PillButton(onClick = onBack, style = PillStyle.Outline, size = PillSize.Medium) {
                        Text(text = stringResource(R.string.people_detail_back))
                    }
                },
            )
        }
    }

    uiState.editor?.let { open ->
        PersonEditorSheet(
            editor = open,
            onIntent = onEditorIntent,
            onForget = if (open.isEditing) onForget else null,
        )
    }
}

@Composable
private fun DetailTopBar(
    showActions: Boolean,
    onBack: () -> Unit,
    onArchive: () -> Unit,
    onEdit: () -> Unit,
) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IconAction(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.people_detail_back),
            onClick = onBack,
            tint = colors.ink,
            background = colors.card,
        )

        Kicker(text = stringResource(R.string.people_detail_kicker))

        Spacer(modifier = Modifier.weight(FILL_WEIGHT))

        if (showActions) {
            // Somebody you cannot edit on the screen they live on is a dead end, and the grid's
            // long-press was the only way in.
            PillButton(onClick = onEdit, style = PillStyle.Outline, size = PillSize.Small) {
                Text(text = stringResource(R.string.people_edit))
            }
            PillButton(onClick = onArchive, style = PillStyle.Ghost, size = PillSize.Small) {
                Text(text = stringResource(R.string.people_archive), color = colors.faint)
            }
        }
    }
}

@Composable
private fun DetailBody(
    uiState: PersonDetailUiState,
    person: Person,
    onMarkContacted: () -> Unit,
    onRemindMe: () -> Unit,
    onOpenComposer: () -> Unit,
    onCloseComposer: () -> Unit,
    onKindChanged: (MomentKind) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSaveMoment: () -> Unit,
    onDeleteMoment: (String) -> Unit,
) {
    val spacing = TiringTheme.spacing
    val accent = person.accent.toColor()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(
            top = spacing.sm + LocalChromeTopInset.current,
            bottom = spacing.xxl + spacing.xl,
        ),
    ) {
        headerItem(
            person = person,
            sinceContact = uiState.sinceContact,
            overdueDays = uiState.overdueDays,
            accent = accent,
        )
        actionsItem(
            onMarkContacted = onMarkContacted,
            onRemindMe = onRemindMe,
            reminderScheduled = uiState.reminderScheduled,
            onOpenComposer = onOpenComposer,
        )
        birthdayItem(uiState.nextBirthday)
        composerItem(
            composer = uiState.composer.takeIf(MomentComposer::isOpen),
            onKindChanged = onKindChanged,
            onNoteChanged = onNoteChanged,
            onSave = onSaveMoment,
            onClose = onCloseComposer,
        )
        timelineItem(momentCount = uiState.moments.size)
        momentsItems(moments = uiState.moments, onDeleteMoment = onDeleteMoment)
    }
}

private fun LazyListScope.headerItem(
    person: Person,
    sinceContact: SinceContact,
    overdueDays: Long,
    accent: Color,
) {
    item {
        PersonHeader(
            person = person,
            sinceContact = sinceContact,
            overdueDays = overdueDays,
            accent = accent,
        )
    }
}

private fun LazyListScope.actionsItem(
    onMarkContacted: () -> Unit,
    onRemindMe: () -> Unit,
    reminderScheduled: Boolean,
    onOpenComposer: () -> Unit,
) {
    item {
        ActionRow(
            onMarkContacted = onMarkContacted,
            onRemindMe = onRemindMe,
            reminderScheduled = reminderScheduled,
            onOpenComposer = onOpenComposer,
        )
    }
}

private fun LazyListScope.birthdayItem(birthday: UpcomingBirthday?) {
    if (birthday == null) return

    item {
        val colors = TiringTheme.colors
        val type = TiringTheme.type

        PaperCard(modifier = Modifier.fillMaxWidth(), fill = colors.rose.copy(alpha = BIRTHDAY_FILL)) {
            Kicker(text = stringResource(R.string.people_detail_birthday))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = birthday.date.format(birthdayFormat),
                style = type.serif,
                color = colors.ink,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (birthday.daysAway == TODAY_DAYS) {
                    stringResource(R.string.people_birthday_today)
                } else {
                    stringResource(R.string.people_birthday_in_days, birthday.daysAway)
                },
                style = type.kicker,
                color = colors.ink,
            )
        }
    }
}

private fun LazyListScope.composerItem(
    composer: MomentComposer?,
    onKindChanged: (MomentKind) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    if (composer == null) return

    item {
        MomentComposerPanel(
            composer = composer,
            onKindChanged = onKindChanged,
            onNoteChanged = onNoteChanged,
            onSave = onSave,
            onClose = onClose,
        )
    }
}

private fun LazyListScope.timelineItem(momentCount: Int) {
    item {
        Kicker(
            text = stringResource(R.string.people_detail_timeline),
            modifier = Modifier.padding(top = 6.dp),
        )

        if (momentCount == 0) {
            Spacer(modifier = Modifier.height(10.dp))
            AnimatedEmptyState(
                title = stringResource(R.string.people_detail_timeline_empty_title),
                body = stringResource(R.string.people_detail_timeline_empty_body),
            )
        }
    }
}

private fun LazyListScope.momentsItems(
    moments: List<PersonMoment>,
    onDeleteMoment: (String) -> Unit,
) {
    items(items = moments, key = PersonMoment::id) { moment ->
        MomentRow(moment = moment, onDelete = { onDeleteMoment(moment.id) })
    }
}

@Composable
private fun PersonHeader(
    person: Person,
    sinceContact: SinceContact,
    overdueDays: Long,
    accent: Color,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BlobAvatar(
            name = person.name,
            size = AVATAR_SIZE,
            fill = accent,
            photoPath = person.photoPath,
        )

        Text(
            text = person.name,
            style = type.display,
            color = colors.ink,
            modifier = Modifier.sharedElementBounds(personNameKey(person.id)),
        )

        person.relationship?.takeIf(String::isNotBlank)?.let { relationship ->
            Text(text = relationship, style = type.body, color = colors.soft)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PillChip(
                text = sinceContactLabel(sinceContact),
                fill = accent.copy(alpha = CHIP_ALPHA),
                textColor = colors.ink,
            )

            PillChip(
                text = if (overdueDays > 0) {
                    pluralStringResource(
                        R.plurals.people_overdue_days,
                        overdueDays.toInt(),
                        overdueDays,
                    )
                } else {
                    stringResource(R.string.people_on_time)
                },
                fill = (if (overdueDays > 0) colors.tomato else colors.leaf).copy(alpha = CHIP_ALPHA),
                textColor = colors.ink,
            )
        }
    }
}

@Composable
private fun ActionRow(
    onMarkContacted: () -> Unit,
    onRemindMe: () -> Unit,
    reminderScheduled: Boolean,
    onOpenComposer: () -> Unit,
) {
    val colors = TiringTheme.colors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton(onClick = onMarkContacted, style = PillStyle.Accent, size = PillSize.Medium) {
                Text(text = stringResource(R.string.people_mark_contacted))
            }

            PillButton(onClick = onOpenComposer, style = PillStyle.Outline, size = PillSize.Medium) {
                Text(text = stringResource(R.string.people_detail_add_moment))
            }
        }

        PillButton(onClick = onRemindMe, style = PillStyle.Ghost, size = PillSize.Small) {
            Text(
                text = stringResource(
                    if (reminderScheduled) {
                        R.string.people_detail_reminder_set
                    } else {
                        R.string.people_detail_remind_me
                    },
                ),
                color = colors.soft,
            )
        }
    }
}

@Composable
private fun MomentComposerPanel(
    composer: MomentComposer,
    onKindChanged: (MomentKind) -> Unit,
    onNoteChanged: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = TiringTheme.colors

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.people_detail_new_moment))

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MomentKind.entries.forEach { kind ->
                ChoicePill(
                    text = stringResource(kind.labelRes()),
                    active = kind == composer.kind,
                    fill = colors.rose,
                    onClick = { onKindChanged(kind) },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        PaperTextField(
            value = composer.note,
            onValueChange = onNoteChanged,
            label = stringResource(R.string.people_detail_moment_note),
            singleLine = false,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillButton(
                onClick = onSave,
                style = PillStyle.Accent,
                size = PillSize.Medium,
                enabled = composer.canSave,
            ) {
                Text(text = stringResource(R.string.people_save))
            }

            PillButton(onClick = onClose, style = PillStyle.Ghost, size = PillSize.Medium) {
                Text(text = stringResource(R.string.people_cancel), color = colors.soft)
            }
        }
    }
}

@Composable
private fun MomentRow(moment: PersonMoment, onDelete: () -> Unit) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.card, TiringTheme.shapes.medium)
            .border(Edges.hairline, colors.line, TiringTheme.shapes.medium)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(FILL_WEIGHT)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PillChip(
                    text = stringResource(moment.kind.labelRes()).uppercase(),
                    fill = colors.rose.copy(alpha = CHIP_ALPHA),
                    textColor = colors.ink,
                )
                Text(
                    text = moment.occurredAt.atZone(ZoneId.systemDefault()).format(momentFormat),
                    style = type.mono,
                    color = colors.faint,
                )
            }

            moment.note?.let { note ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = note, style = type.body, color = colors.ink)
            }
        }

        PillButton(onClick = onDelete, style = PillStyle.Ghost, size = PillSize.Small) {
            Text(text = stringResource(R.string.people_detail_remove_moment), color = colors.faint)
        }
    }
}

@Composable
private fun sinceContactLabel(since: SinceContact): String = when (since) {
    SinceContact.Today -> stringResource(R.string.people_contacted_today)
    SinceContact.Yesterday -> stringResource(R.string.people_contacted_yesterday)
    SinceContact.Never -> stringResource(R.string.people_contacted_never)
    is SinceContact.DaysAgo -> stringResource(R.string.people_contacted_days, since.days)
}

private fun MomentKind.labelRes(): Int = when (this) {
    MomentKind.NOTE -> R.string.people_moment_note
    MomentKind.CALL -> R.string.people_moment_call
    MomentKind.MEET -> R.string.people_moment_meet
    MomentKind.GIFT -> R.string.people_moment_gift
    MomentKind.LETTER -> R.string.people_moment_letter
}

private val AVATAR_SIZE = 68.dp
private const val FILL_WEIGHT = 1f
private const val TODAY_DAYS = 0L
private const val CHIP_ALPHA = 0.28f
private const val BIRTHDAY_FILL = 0.22f
private val birthdayFormat = DateTimeFormatter.ofPattern("d MMMM")
private val momentFormat = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm")
