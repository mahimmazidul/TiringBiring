package com.mahimmazidul.tiringbiring.feature.people.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.ui.components.TiringTextButton
import com.mahimmazidul.tiringbiring.core.ui.components.pressScale
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.transition.sharedElementBounds
import com.mahimmazidul.tiringbiring.feature.people.R
import com.mahimmazidul.tiringbiring.feature.people.presentation.PersonCardUi
import com.mahimmazidul.tiringbiring.feature.people.presentation.SinceContact
import com.mahimmazidul.tiringbiring.feature.people.presentation.personNameKey

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun PersonCard(
    card: PersonCardUi,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val accent = card.person.accent.toColor()

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.lg))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .pressScale(interactionSource = interactionSource)
            .background(colors.surface)
            .border(
                width = 1.dp,
                color = if (card.overdueDays > 0) accent.copy(alpha = LATE_BORDER_ALPHA) else colors.outline,
                shape = RoundedCornerShape(Radii.lg),
            )
            .padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        PersonCardBody(card = card, accent = accent)
    }
}

@Composable
private fun PersonCardBody(card: PersonCardUi, accent: Color) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Monogram(name = card.person.name, accent = accent)
        Text(
            text = card.person.name,
            style = TiringTheme.typography.titleSmall,
            color = colors.ink,
            modifier = Modifier.sharedElementBounds(personNameKey(card.person.id)),
        )
    }

    card.person.relationship?.takeIf(String::isNotBlank)?.let { relationship ->
        Text(
            text = relationship,
            style = TiringTheme.typography.labelSmall,
            color = colors.mist,
        )
    }

    Text(
        text = sinceContactLabel(card.sinceContact),
        style = TiringTheme.typography.labelMedium,
        color = accent,
    )

    Text(
        text = if (card.overdueDays > 0) {
            stringResource(R.string.people_overdue, card.overdueDays)
        } else {
            stringResource(R.string.people_on_time)
        },
        style = TiringTheme.typography.labelSmall,
        color = if (card.overdueDays > 0) colors.danger else colors.mist,
    )
}

@Composable
fun ReachOutRow(
    card: PersonCardUi,
    onMarkContacted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.md))
            .background(colors.surfaceElevated)
            .padding(spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Monogram(name = card.person.name, accent = card.person.accent.toColor())

        Column(modifier = Modifier.weight(FILL_WEIGHT)) {
            Text(
                text = card.person.name,
                style = TiringTheme.typography.titleSmall,
                color = colors.ink,
            )
            Text(
                text = stringResource(R.string.people_overdue, card.overdueDays),
                style = TiringTheme.typography.labelSmall,
                color = colors.danger,
            )
        }

        TiringTextButton(onClick = onMarkContacted) {
            Text(text = stringResource(R.string.people_mark_contacted))
        }
    }
}

@Composable
fun BirthdayRow(
    name: String,
    daysAway: Long,
    ageTurning: Int?,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = name,
            style = TiringTheme.typography.bodyMedium,
            color = colors.ink,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            if (ageTurning != null) {
                Text(
                    text = stringResource(R.string.people_birthday_turning, ageTurning),
                    style = TiringTheme.typography.labelSmall,
                    color = colors.mist,
                )
            }

            Text(
                text = if (daysAway == TODAY) {
                    stringResource(R.string.people_birthday_today)
                } else {
                    stringResource(R.string.people_birthday_in_days, daysAway)
                },
                style = TiringTheme.typography.labelMedium,
                color = colors.sage,
            )
        }
    }
}

@Composable
private fun Monogram(name: String, accent: Color) {
    Box(
        modifier = Modifier
            .size(monogramSize)
            .clip(CircleShape)
            .background(accent.copy(alpha = MONOGRAM_ALPHA)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.firstOrNull()?.uppercase().orEmpty(),
            style = TiringTheme.typography.labelLarge,
            color = accent,
        )
    }
}

@Composable
private fun sinceContactLabel(since: SinceContact): String = when (since) {
    SinceContact.Today -> stringResource(R.string.people_contacted_today)
    SinceContact.Yesterday -> stringResource(R.string.people_contacted_yesterday)
    SinceContact.Never -> stringResource(R.string.people_contacted_never)
    is SinceContact.DaysAgo -> stringResource(R.string.people_contacted_days, since.days)
}

@Composable
fun PersonAccent.toColor(): Color = when (this) {
    PersonAccent.SAGE -> TiringTheme.colors.sage
    PersonAccent.LAVENDER -> TiringTheme.colors.lavender
    PersonAccent.AMBER -> TiringTheme.colors.accent
    PersonAccent.CLAY -> TiringTheme.colors.danger
}

private val monogramSize = 32.dp
private const val MONOGRAM_ALPHA = 0.22f
private const val LATE_BORDER_ALPHA = 0.55f
private const val FILL_WEIGHT = 1f
private const val TODAY = 0L
