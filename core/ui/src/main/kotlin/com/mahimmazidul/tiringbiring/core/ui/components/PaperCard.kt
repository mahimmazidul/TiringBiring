package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.CardShape
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * The one surface in the app: card stock, a drawn edge, and — when it is the loud one on screen —
 * a solid offset shadow in ink rather than a blurred drop shadow.
 */
@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardShape,
    fill: Color = TiringTheme.colors.card,
    border: Color = TiringTheme.colors.line,
    borderWidth: Dp = Edges.hairline,
    hardShadow: Dp = 0.dp,
    shadowColor: Color = TiringTheme.colors.ink,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val cornerPx = 24.dp
    Box(
        modifier = modifier.drawBehind {
            if (hardShadow > 0.dp) {
                val offset = hardShadow.toPx()
                val radius = cornerPx.toPx()
                drawRoundRect(
                    color = shadowColor,
                    topLeft = Offset(offset, offset),
                    size = Size(size.width - offset, size.height - offset),
                    cornerRadius = CornerRadius(radius, radius),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .padding(end = hardShadow, bottom = hardShadow)
                .background(fill, shape)
                .border(width = borderWidth, color = border, shape = shape)
                .padding(contentPadding),
            content = content,
        )
    }
}
