package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/** Small tracked mono caps. Every section announces itself with one of these. */
@Composable
fun Kicker(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TiringTheme.colors.faint,
    dotColor: Color? = null,
    /** A kicker beside buttons has to give way rather than stack one letter per line. */
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (dotColor != null) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(dotColor, CircleShape),
            )
        }
        Text(
            text = text.uppercase(),
            style = TiringTheme.type.kicker,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
        )
    }
}
