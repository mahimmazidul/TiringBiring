package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(Radii.lg),
    contentPadding: PaddingValues? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val padding = contentPadding ?: PaddingValues(spacing.lg)

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.glassTint)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(SHEEN_TOP_ARGB), Color.Transparent),
                ),
            )
            .border(width = BorderWidth, color = colors.outline.copy(alpha = BORDER_ALPHA), shape = shape),
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

private val BorderWidth = 1.dp
private const val SHEEN_TOP_ARGB = 0x14FFFFFF
private const val BORDER_ALPHA = 0.4f

@Preview(name = "Glass card", showBackground = true)
@Composable
private fun GlassCardPreview() {
    TiringBiringTheme {
        GlassCard {
            Text(text = "Frosted surface")
        }
    }
}
