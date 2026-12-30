package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSprings
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/** A pill-shaped set of exclusive choices, with the selected one filled in the section accent. */
@Composable
fun <T> SegmentedPills(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    label: (T) -> String,
) {
    val colors = TiringTheme.colors
    val scroll = rememberScrollState()

    // The track is the fixed thing and the pills are what moves: a background applied inside the
    // scroll would be as wide as all four labels and pour off the edge of a 320dp screen.
    Box(
        modifier = modifier
            .clip(PillShape)
            .background(colors.card)
            .border(Edges.hairline, colors.line, PillShape),
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(scroll)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { option ->
                key(option.toString()) {
                    val active = option == selected
                    Box(
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(PillShape)
                            .then(
                                if (active) {
                                    Modifier
                                        .background(colors.accent, PillShape)
                                        .border(Edges.hairline, colors.ink, PillShape)
                                } else {
                                    Modifier
                                },
                            )
                            .clickable(role = Role.Tab, onClick = { onSelect(option) })
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label(option),
                            style = TiringTheme.typography.labelLarge,
                            color = if (active) colors.onAccent else colors.soft,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** Two or three choices that set a mode rather than filter a list. */
@Composable
fun ChoicePill(
    text: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fill: Color = TiringTheme.colors.sageSoft,
) {
    val colors = TiringTheme.colors
    Row(
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(PillShape)
            .then(
                if (active) {
                    Modifier.background(fill, PillShape).border(Edges.hairline, colors.sage, PillShape)
                } else {
                    Modifier.border(Edges.hairline, colors.line, PillShape)
                },
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = text,
            style = TiringTheme.typography.labelLarge,
            color = if (active) colors.sage else colors.soft,
            maxLines = 1,
        )
    }
}
