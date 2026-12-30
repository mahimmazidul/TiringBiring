package com.mahimmazidul.tiringbiring.feature.people.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.PersonAccent
import com.mahimmazidul.tiringbiring.core.ui.components.BlobAvatar
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillChip
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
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
    val type = TiringTheme.type
    val interactionSource = remember { MutableInteractionSource() }
    val late = card.overdueDays > 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.card, TiringTheme.shapes.large)
            .border(Edges.hairline, if (late) colors.ink else colors.line, TiringTheme.shapes.large)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CardHeader(card = card)

        Text(
            text = sinceContactLabel(card.sinceContact),
            style = type.serifSmall,
            color = colors.soft,
            maxLines = 2,
        )

        CadenceRow(card = card)

        CardFooter(card = card, late = late)
    }
}

@Composable
private fun CardHeader(card: PersonCardUi) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BlobAvatar(
            name = card.person.name,
            size = 38.dp,
            fill = card.person.accent.toColor(),
            photoPath = card.person.photoPath,
        )

        Column(modifier = Modifier.weight(WEIGHT_FILL)) {
            Text(
                text = card.person.name,
                style = type.title,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.sharedElementBounds(personNameKey(card.person.id)),
            )

            card.person.relationship?.takeIf(String::isNotBlank)?.let { relationship ->
                Text(
                    text = relationship,
                    style = type.kicker,
                    color = colors.faint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** The rhythm as a bar with its interval written beside it — never two things fighting for width. */
@Composable
private fun CadenceRow(card: PersonCardUi) {
    val colors = TiringTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.weight(WEIGHT_FILL)) {
            card.person.contactCadenceDays?.let { cadence ->
                CadenceBar(daysSince = daysSince(card.sinceContact), cadenceDays = cadence)
            } ?: CadenceTrack()
        }

        // Only a tracked rhythm gets a word here. An untracked one has an empty track and a chip
        // that already says "no rhythm", and two of them read like a stutter.
        card.person.contactCadenceDays?.let { cadence ->
            Text(
                text = stringResource(R.string.people_cadence_short, cadence),
                style = TiringTheme.type.kicker,
                color = colors.faint,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun CardFooter(card: PersonCardUi, late: Boolean) {
    val colors = TiringTheme.colors

    val untracked = card.person.contactCadenceDays == null
    val fill = when {
        untracked -> colors.ink.copy(alpha = BAR_TRACK_ALPHA)
        late -> colors.tomato
        else -> colors.leaf
    }
    PillChip(
        text = when {
            untracked -> stringResource(R.string.people_cadence_none)
            late -> pluralStringResource(
                R.plurals.people_overdue_days,
                card.overdueDays.toInt(),
                card.overdueDays,
            )
            else -> stringResource(R.string.people_on_time)
        },
        fill = fill.copy(alpha = LATE_ALPHA),
        textColor = colors.ink,
    )
}

/** An empty rhythm: the track with nothing in it, for a person nobody keeps a cadence for. */
@Composable
private fun CadenceTrack() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(BAR_HEIGHT)
            .background(TiringTheme.colors.ink.copy(alpha = BAR_TRACK_ALPHA), CircleShape),
    )
}

/** How much of the rhythm between two conversations has run out. */
@Composable
private fun CadenceBar(daysSince: Long, cadenceDays: Int) {
    val colors = TiringTheme.colors
    val fraction = if (cadenceDays <= 0) 1f else (daysSince.toFloat() / cadenceDays).coerceIn(0f, 1f)
    val fill = if (fraction >= 1f) colors.tomato else colors.leaf

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(BAR_HEIGHT)
            .background(colors.ink.copy(alpha = BAR_TRACK_ALPHA), CircleShape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(BAR_HEIGHT)
                .background(fill, CircleShape),
        )
    }
}

@Composable
fun ReachOutRow(
    card: PersonCardUi,
    onMarkContacted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val largeType = LocalDensity.current.fontScale >= LARGE_TYPE_SCALE
    val shell = modifier
        .fillMaxWidth()
        .background(colors.card, TiringTheme.shapes.medium)
        .border(Edges.hairline, colors.line, TiringTheme.shapes.medium)
        .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)

    // Side by side normally; once the text is large the button takes its own line rather than
    // squeezing the name and how-late into a sliver.
    if (largeType) {
        Column(modifier = shell, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ReachOutIdentity(card = card, modifier = Modifier.fillMaxWidth())
            PillButton(
                onClick = onMarkContacted,
                modifier = Modifier.fillMaxWidth(),
                style = PillStyle.Outline,
                size = PillSize.Small,
            ) {
                Text(text = stringResource(R.string.people_mark_contacted))
            }
        }
    } else {
        Row(
            modifier = shell,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ReachOutIdentity(card = card, modifier = Modifier.weight(WEIGHT_FILL))
            PillButton(onClick = onMarkContacted, style = PillStyle.Outline, size = PillSize.Small) {
                Text(text = stringResource(R.string.people_mark_contacted))
            }
        }
    }
}

@Composable
private fun ReachOutIdentity(card: PersonCardUi, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BlobAvatar(
            name = card.person.name,
            size = 38.dp,
            fill = card.person.accent.toColor(),
            photoPath = card.person.photoPath,
        )

        Column(modifier = Modifier.weight(WEIGHT_FILL)) {
            Text(
                text = card.person.name,
                style = type.subtitle,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.people_overdue_compact, card.overdueDays),
                style = type.kicker,
                color = colors.tomato,
                maxLines = 1,
                softWrap = false,
            )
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
    val type = TiringTheme.type

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BlobAvatar(name = name, size = 30.dp, fill = colors.rose)
        Text(
            text = name,
            style = type.subtitle,
            color = colors.ink,
            modifier = Modifier.weight(WEIGHT_FILL),
        )
        val age = ageTurning
        if (age != null) {
            PillChip(text = stringResource(R.string.people_birthday_turning, age))
        }
        PillChip(
            text = if (daysAway == TODAY) {
                stringResource(R.string.people_birthday_today)
            } else {
                stringResource(R.string.people_birthday_in_days, daysAway)
            },
            fill = colors.rose.copy(alpha = LATE_ALPHA),
            textColor = colors.ink,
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

private fun daysSince(since: SinceContact): Long = when (since) {
    SinceContact.Today -> 0L
    SinceContact.Yesterday -> 1L
    SinceContact.Never -> Long.MAX_VALUE / 2
    is SinceContact.DaysAgo -> since.days
}

/** Person accent colours map onto the five section accents so the palette stays closed. */
@Composable
fun PersonAccent.toColor(): Color = when (this) {
    PersonAccent.SAGE -> TiringTheme.colors.leaf
    PersonAccent.LAVENDER -> TiringTheme.colors.rose
    PersonAccent.AMBER -> TiringTheme.colors.sun
    PersonAccent.CLAY -> TiringTheme.colors.tomato
}

private val BAR_HEIGHT = 6.dp
private const val BAR_TRACK_ALPHA = 0.1f
private const val LATE_ALPHA = 0.28f
private const val WEIGHT_FILL = 1f
private const val TODAY = 0L
private const val LARGE_TYPE_SCALE = 1.3f
