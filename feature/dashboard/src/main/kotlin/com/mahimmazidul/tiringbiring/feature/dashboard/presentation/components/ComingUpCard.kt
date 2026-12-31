package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingMoment
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import java.time.format.DateTimeFormatter

/**
 * What is coming up for the people you keep: the moments somebody wrote down with a date ahead of
 * them — a trip, an exam, a wedding. It exists because a moment dated next Friday is only useful if
 * the app says so on a day that is not next Friday.
 *
 * Three at most, which is what fits on the screen a person actually reads; the rest wait in the
 * person's own timeline.
 */
@Composable
fun ComingUpCard(
    moments: List<UpcomingMoment>,
    onOpenPeople: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors

    PaperCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Kicker(text = stringResource(R.string.dashboard_coming_up))
            PillButton(onClick = onOpenPeople, style = PillStyle.Ghost, size = PillSize.Small) {
                Text(text = stringResource(R.string.dashboard_coming_up_open), color = colors.faint)
            }
        }

        moments.forEach { moment ->
            Spacer(modifier = Modifier.height(10.dp))
            ComingUpRow(moment = moment)
        }
    }
}

@Composable
private fun ComingUpRow(moment: UpcomingMoment) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(ROW_WEIGHT)) {
            Text(
                text = moment.person.name,
                style = type.subtitle,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = moment.moment.note ?: stringResource(R.string.dashboard_coming_up_untitled),
                style = type.meta,
                color = colors.soft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // The date is the point of the row, so it keeps its own column rather than being pushed
        // around by however long the note is.
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = moment.date.format(dateFormat),
                style = type.mono,
                color = colors.ink,
            )
            Text(
                text = when {
                    moment.daysAway == 0L -> stringResource(R.string.dashboard_coming_up_today)
                    else -> pluralStringResource(
                        R.plurals.dashboard_coming_up_in_days,
                        moment.daysAway.toInt(),
                        moment.daysAway,
                    )
                },
                style = type.mono,
                color = colors.faint,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

private val dateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM")
private const val ROW_WEIGHT = 1f
