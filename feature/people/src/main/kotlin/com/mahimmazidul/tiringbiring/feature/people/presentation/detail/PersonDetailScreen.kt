package com.mahimmazidul.tiringbiring.feature.people.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.Person
import com.mahimmazidul.tiringbiring.core.domain.model.MomentKind
import com.mahimmazidul.tiringbiring.core.domain.model.PersonMoment
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingBirthday
import com.mahimmazidul.tiringbiring.core.ui.components.AnimatedEmptyState
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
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
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val person = uiState.person

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = spacing.screenGutter),
    ) {
        DetailTopBar(
            showArchive = person != null,
            onBack = onBack,
            onArchive = onArchive,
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
                    TiringButton(onClick = onBack) {
                        Text(text = stringResource(R.string.people_detail_back))
                    }
                },
            )
        }
    }
}

@Composable
private fun DetailTopBar(
    showArchive: Boolean,
    onBack: () -> Unit,
    onArchive: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.people_detail_back),
                tint = TiringTheme.colors.ink,
            )
        }

        Spacer(modifier = Modifier.weight(FILL_WEIGHT))

        if (showArchive) {
            TiringTextButton(onClick = onArchive) {
                Text(text = stringResource(R.string.people_archive))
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
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        contentPadding = PaddingValues(bottom = spacing.xxl),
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
        DetailPanel {
            Text(
                text = stringResource(R.string.people_detail_birthday),
                style = TiringTheme.typography.labelMedium,
                color = TiringTheme.colors.mist,
            )
            Text(
                text = birthday.date.format(birthdayFormat),
                style = TiringTheme.typography.titleSmall,
                color = TiringTheme.colors.ink,
            )
            Text(
                text = if (birthday.daysAway == TODAY_DAYS) {
                    stringResource(R.string.people_birthday_today)
                } else {
                    stringResource(R.string.people_birthday_in_days, birthday.daysAway)
                },
                style = TiringTheme.typography.labelSmall,
                color = TiringTheme.colors.sage,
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
        Text(
            text = stringResource(R.string.people_detail_timeline),
            style = TiringTheme.typography.labelMedium,
            color = TiringTheme.colors.mist,
        )

        if (momentCount == 0) {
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
    val spacing = TiringTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(accent.copy(alpha = AVATAR_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = person.name.firstOrNull()?.uppercase().orEmpty(),
                style = TiringTheme.typography.titleLarge,
                color = accent,
            )
        }

        Text(
            text = person.name,
            style = TiringTheme.typography.displayMedium,
            color = colors.ink,
            modifier = Modifier.sharedElementBounds(personNameKey(person.id)),
        )

        person.relationship?.takeIf(String::isNotBlank)?.let { relationship ->
            Text(
                text = relationship,
                style = TiringTheme.typography.bodyMedium,
                color = colors.mist,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Text(
                text = sinceContactLabel(sinceContact),
                style = TiringTheme.typography.labelMedium,
                color = accent,
            )

            Text(
                text = if (overdueDays > 0) {
                    stringResource(R.string.people_overdue, overdueDays)
                } else {
                    stringResource(R.string.people_on_time)
                },
                style = TiringTheme.typography.labelMedium,
                color = if (overdueDays > 0) colors.danger else colors.mist,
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
    val spacing = TiringTheme.spacing

    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            TiringButton(onClick = onMarkContacted) {
                Text(text = stringResource(R.string.people_mark_contacted))
            }

            TiringTextButton(onClick = onOpenComposer) {
                Text(text = stringResource(R.string.people_detail_add_moment))
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            TiringTextButton(onClick = onRemindMe) {
                Text(
                    text = stringResource(
                        if (reminderScheduled) {
                            R.string.people_detail_reminder_set
                        } else {
                            R.string.people_detail_remind_me
                        },
                    ),
                )
            }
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
    val spacing = TiringTheme.spacing

    DetailPanel {
        Text(
            text = stringResource(R.string.people_detail_new_moment),
            style = TiringTheme.typography.titleSmall,
            color = TiringTheme.colors.ink,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            MomentKind.entries.forEach { kind ->
                KindChip(
                    kind = kind,
                    selected = kind == composer.kind,
                    onClick = { onKindChanged(kind) },
                )
            }
        }

        OutlinedTextField(
            value = composer.note,
            onValueChange = onNoteChanged,
            label = { Text(text = stringResource(R.string.people_detail_moment_note)) },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            TiringButton(onClick = onSave, enabled = composer.canSave) {
                Text(text = stringResource(R.string.people_save))
            }

            TiringTextButton(onClick = onClose) {
                Text(text = stringResource(R.string.people_cancel))
            }
        }
    }
}

@Composable
private fun MomentRow(moment: PersonMoment, onDelete: () -> Unit) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Column(modifier = Modifier.weight(FILL_WEIGHT)) {
            Text(
                text = stringResource(moment.kind.labelRes()),
                style = TiringTheme.typography.labelSmall,
                color = colors.lavender,
            )

            moment.note?.let { note ->
                Text(
                    text = note,
                    style = TiringTheme.typography.bodyMedium,
                    color = colors.ink,
                )
            }

            Text(
                text = moment.occurredAt.atZone(ZoneId.systemDefault()).format(momentFormat),
                style = TiringTheme.typography.labelSmall,
                color = colors.mist,
            )
        }

        TiringTextButton(onClick = onDelete) {
            Text(text = stringResource(R.string.people_detail_remove_moment))
        }
    }
}

@Composable
private fun DetailPanel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.lg))
            .background(TiringTheme.colors.surface)
            .border(width = 1.dp, color = TiringTheme.colors.outline, shape = RoundedCornerShape(Radii.lg))
            .padding(TiringTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(TiringTheme.spacing.sm),
        content = content,
    )
}

@Composable
private fun KindChip(kind: MomentKind, selected: Boolean, onClick: () -> Unit) {
    val colors = TiringTheme.colors

    Text(
        text = stringResource(kind.labelRes()),
        style = TiringTheme.typography.labelSmall,
        color = if (selected) colors.background else colors.ink,
        modifier = Modifier
            .clip(RoundedCornerShape(Radii.pill))
            .background(if (selected) colors.accent else colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = TiringTheme.spacing.md, vertical = TiringTheme.spacing.xs),
    )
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

private val avatarSize = 72.dp
private const val AVATAR_ALPHA = 0.22f
private const val FILL_WEIGHT = 1f
private const val TODAY_DAYS = 0L
private val birthdayFormat = DateTimeFormatter.ofPattern("d MMMM")
private val momentFormat = DateTimeFormatter.ofPattern("d MMM yyyy · HH:mm")
