package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import java.time.format.DateTimeFormatter

/**
 * A marriage, counted. The year is the number that matters, so it is set as one — upright
 * Newsreader in sage, the same size as a card's hero — and the date and the count sit under it.
 */
@Composable
fun AnniversaryCard(anniversary: UpcomingAnniversary, modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    PaperCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(15.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            anniversary.years?.let { years ->
                Text(
                    text = years.toString(),
                    style = type.number,
                    color = colors.sage,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = anniversary.person.name,
                    style = type.subtitle,
                    color = colors.ink,
                )
                Text(
                    text = anniversaryLine(anniversary),
                    style = type.meta,
                    color = colors.faint,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
        }
    }
}

/** "12 March · 34 years married", in the phone's own words for the month. */
@Composable
private fun anniversaryLine(anniversary: UpcomingAnniversary): String {
    val date = anniversary.date.format(monthDay)
    val years = anniversary.years
    if (years == null) return date

    val married = pluralStringResource(R.plurals.dashboard_anniversary_years, years, years)
    return "$date · $married"
}

private val monthDay: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM")
