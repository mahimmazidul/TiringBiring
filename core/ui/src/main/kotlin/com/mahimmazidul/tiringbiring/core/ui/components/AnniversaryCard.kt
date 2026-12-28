package com.mahimmazidul.tiringbiring.core.ui.components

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
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * A marriage, counted. The year is the number that matters, so it is set as one — upright
 * Newsreader in sage, the same size as a card's hero — and the date and the count sit under it.
 *
 * The words come from the caller, because two rooms both want this card and each keeps its own
 * strings.
 */
@Composable
fun AnniversaryCard(
    title: String,
    line: String,
    modifier: Modifier = Modifier,
    years: Int? = null,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    PaperCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(15.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            years?.let { count ->
                Text(
                    text = count.toString(),
                    style = type.number,
                    color = colors.sage,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = type.subtitle, color = colors.ink)
                Text(
                    text = line,
                    style = type.meta,
                    color = colors.faint,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
        }
    }
}
