package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.CardShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * Kept under its old name because half the app calls it: a paper card with a drawn edge.
 * New code should reach for [PaperCard] directly when it needs a hard shadow.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardShape,
    contentPadding: PaddingValues? = null,
    hardShadow: Dp = 0.dp,
    fill: Color = TiringTheme.colors.card,
    content: @Composable ColumnScope.() -> Unit,
) {
    PaperCard(
        modifier = modifier,
        shape = shape,
        fill = fill,
        hardShadow = hardShadow,
        contentPadding = contentPadding ?: PaddingValues(20.dp),
        content = content,
    )
}
