package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.CardShape
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * The one surface in the app: card stock, a drawn edge, and — when it is the loud one on screen —
 * a soft lift that lifts it off the paper without drawing a second card behind it.
 */
@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardShape,
    fill: Color = TiringTheme.colors.card,
    border: Color = TiringTheme.colors.line,
    borderWidth: Dp = Edges.hairline,
    lift: Dp = 0.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    stretch: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier.then(
            if (lift > 0.dp) {
                Modifier.shadow(elevation = lift, shape = shape, clip = false)
            } else {
                Modifier
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .then(if (stretch) Modifier.fillMaxHeight() else Modifier)
                .background(fill, shape)
                .border(width = borderWidth, color = border, shape = shape)
                .padding(contentPadding),
            content = content,
        )
    }
}
