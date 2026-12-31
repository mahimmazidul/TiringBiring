package com.mahimmazidul.tiringbiring.feature.people.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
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
import com.mahimmazidul.tiringbiring.core.ui.components.MonthGrid
import com.mahimmazidul.tiringbiring.core.ui.components.MonthStepper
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
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit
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
    onDateChanged: (LocalDate) -> Unit,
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
            // The back bar is this screen's own; the status bar is the only chrome left above it.
            .padding(top = LocalChromeTopInset.current)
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
                onDateChanged = onDateChanged,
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

        // The kicker is the flexible part of this row: with a fixed kicker and a weighted spacer,
        // the two pills to its right were measured into what was left and "Archive" came out one
        // letter per line on a 393dp phone.
        Kicker(
            text = stringResource(R.string.people_detail_kicker),
            modifier = Modifier.weight(FILL_WEIGHT),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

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
    onDateChanged: (LocalDate) -> Unit,
    onSaveMoment: () -> Unit,
    onDeleteMoment: (String) -> Unit,
) {
    val spacing = TiringTheme.spacing
    val accent = person.accent.toColor()

    // Back closes the composer it opened, rather than walking out of the person and losing the
    // words the composer was holding. It sits outside the list because a lazy scope is not a
    // composable scope and cannot host a handler.
    BackHandler(enabled = uiState.composer.isOpen) { onCloseComposer() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(
            top = spacing.sm,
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
            today = uiState.today,
            onKindChanged = onKindChanged,
            onNoteChanged = onNoteChanged,
            onDateChanged = onDateChanged,
            onSave = onSaveMoment,
            onClose = onCloseComposer,
        )
        timelineItem(momentCount = uiState.moments.size)
        momentsItems(
            moments = uiState.moments,
            today = uiState.today,
            onDeleteMoment = onDeleteMoment,
        )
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
    today: LocalDate,
    onKindChanged: (MomentKind) -> Unit,
    onNoteChanged: (String) -> Unit,
    onDateChanged: (LocalDate) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    if (composer == null) return

    item {
        MomentComposerPanel(
            composer = composer,
            today = today,
            onKindChanged = onKindChanged,
            onNoteChanged = onNoteChanged,
            onDateChanged = onDateChanged,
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
    today: LocalDate,
    onDeleteMoment: (String) -> Unit,
) {
    items(items = moments, key = PersonMoment::id) { moment ->
        MomentRow(moment = moment, today = today, onDelete = { onDeleteMoment(moment.id) })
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
    today: LocalDate,
    onKindChanged: (MomentKind) -> Unit,
    onNoteChanged: (String) -> Unit,
    onDateChanged: (LocalDate) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = TiringTheme.colors
    val chosen = composer.date ?: today
    var pickingDay by remember(composer.isOpen) { mutableStateOf(false) }

    PaperCard(modifier = Modifier.fillMaxWidth()) {
        Kicker(text = stringResource(R.string.people_detail_new_moment))

        Spacer(modifier = Modifier.height(10.dp))

        MomentKindRow(selected = composer.kind, onKindChanged = onKindChanged)

        Spacer(modifier = Modifier.height(10.dp))

        MomentDayRow(
            chosen = chosen,
            today = today,
            picking = pickingDay,
            onTogglePicking = { pickingDay = !pickingDay },
            onBackToToday = { onDateChanged(today); pickingDay = false },
        )

        if (pickingDay) {
            MomentCalendar(
                chosen = chosen,
                today = today,
                onMoveMonth = onDateChanged,
                onPick = { day -> onDateChanged(day); pickingDay = false },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        PaperTextField(
            value = composer.note,
            onValueChange = onNoteChanged,
            label = stringResource(
                if (chosen.isAfter(today)) {
                    R.string.people_detail_moment_note_future
                } else {
                    R.string.people_detail_moment_note
                },
            ),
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

/** Six kinds wrap on a narrow phone; one row of them did not fit once "Event" joined. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MomentKindRow(selected: MomentKind, onKindChanged: (MomentKind) -> Unit) {
    val colors = TiringTheme.colors

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MomentKind.entries.forEach { kind ->
            ChoicePill(
                text = stringResource(kind.labelRes()),
                active = kind == selected,
                fill = colors.rose,
                onClick = { onKindChanged(kind) },
            )
        }
    }
}

/**
 * The day of the moment, as a pill that opens the calendar under it. Today is what the pill says
 * before anybody touches it, because most moments happen today; yesterday is spelled out because a
 * call last night is still today's news. Any other day is the date itself.
 */
@Composable
private fun MomentDayRow(
    chosen: LocalDate,
    today: LocalDate,
    picking: Boolean,
    onTogglePicking: () -> Unit,
    onBackToToday: () -> Unit,
) {
    val colors = TiringTheme.colors

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ChoicePill(
            text = when {
                chosen == today -> stringResource(R.string.people_detail_moment_today)
                chosen == today.minusDays(1) -> stringResource(R.string.people_detail_moment_yesterday)
                else -> chosen.format(dayFormat)
            },
            active = picking || chosen != today,
            fill = colors.sageSoft,
            onClick = onTogglePicking,
        )
        if (chosen != today) {
            PillButton(
                onClick = onBackToToday,
                style = PillStyle.Ghost,
                size = PillSize.Small,
            ) {
                Text(text = stringResource(R.string.people_detail_moment_back_today), color = colors.faint)
            }
        }
    }
}

/** A month at a time, in both directions: a moment can be behind today as easily as ahead of it. */
@Composable
private fun MomentCalendar(
    chosen: LocalDate,
    today: LocalDate,
    onMoveMonth: (LocalDate) -> Unit,
    onPick: (LocalDate) -> Unit,
) {
    Spacer(modifier = Modifier.height(8.dp))
    MonthStepper(
        month = YearMonth.from(chosen),
        previousLabel = stringResource(R.string.people_detail_moment_previous_month),
        nextLabel = stringResource(R.string.people_detail_moment_next_month),
        onPrevious = { onMoveMonth(chosen.minusMonths(1)) },
        onNext = { onMoveMonth(chosen.plusMonths(1)) },
    )
    MonthGrid(
        month = YearMonth.from(chosen),
        today = today,
        selected = chosen,
        marks = emptyMap(),
        onPick = onPick,
    )
}

@Composable
private fun MomentRow(moment: PersonMoment, today: LocalDate, onDelete: () -> Unit) {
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
                    text = momentLine(moment = moment, today = today),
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
    MomentKind.EVENT -> R.string.people_moment_event
}

private val AVATAR_SIZE = 68.dp
private const val FILL_WEIGHT = 1f
private const val TODAY_DAYS = 0L
private const val CHIP_ALPHA = 0.28f
private const val BIRTHDAY_FILL = 0.22f
private val birthdayFormat = DateTimeFormatter.ofPattern("d MMMM")
private val dayFormat = DateTimeFormatter.ofPattern("d MMM yyyy")
private val clockFormat = DateTimeFormatter.ofPattern("HH:mm")

/**
 * A moment's day, in the words the app already uses elsewhere: today keeps its clock, because the
 * time of a call is a fact; anything else is a day. A date ahead says how far ahead it is, because
 * that is the number a reader is actually after.
 */
@Composable
private fun momentLine(moment: PersonMoment, today: LocalDate): String {
    val local = moment.occurredAt.atZone(ZoneId.systemDefault())
    val days = ChronoUnit.DAYS.between(today, local.toLocalDate())

    return when {
        days == 0L -> stringResource(R.string.people_moment_today, local.format(clockFormat))
        days > 0L -> {
            val date = local.format(dayFormat)
            val away = pluralStringResource(R.plurals.people_moment_in_days, days.toInt(), days)
            "$date · $away"
        }
        else -> local.format(dayFormat)
    }
}
