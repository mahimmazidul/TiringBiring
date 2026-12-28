package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import com.mahimmazidul.tiringbiring.core.domain.model.UpcomingAnniversary
import com.mahimmazidul.tiringbiring.core.ui.components.AnniversaryCard as SharedAnniversaryCard
import com.mahimmazidul.tiringbiring.feature.dashboard.R
import java.time.format.DateTimeFormatter

/** The anniversary card, with Today's own words for the years. */
@Composable
fun AnniversaryCard(anniversary: UpcomingAnniversary, modifier: Modifier = Modifier) {
    SharedAnniversaryCard(
        title = anniversary.person.name,
        line = anniversaryLine(anniversary),
        years = anniversary.years,
        modifier = modifier,
    )
}

/** "12 March · 34 years married", in the phone's own words for the month. */
@Composable
fun anniversaryLine(anniversary: UpcomingAnniversary): String {
    val date = anniversary.date.format(monthDay)
    val years = anniversary.years ?: return date

    val married = pluralStringResource(R.plurals.dashboard_anniversary_years, years, years)
    return "$date · $married"
}

private val monthDay: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM")
