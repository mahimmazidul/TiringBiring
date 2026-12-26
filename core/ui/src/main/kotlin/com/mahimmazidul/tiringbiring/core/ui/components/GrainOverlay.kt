package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import kotlin.random.Random

/**
 * The design prints on stock, not on glass, so every screen carries a very light grain. It is
 * drawn rather than loaded: a fixed pseudo-random sprinkle of dots that multiplies into the paper
 * in light mode and screens into it in dark mode, which is the same trick the web build uses.
 */
@Composable
fun BoxScope.GrainOverlay(strength: Float = DEFAULT_STRENGTH) {
    val colors = TiringTheme.colors
    val blend = if (colors.isDark) BlendMode.Screen else BlendMode.Multiply
    val dotColor = if (colors.isDark) Color.White else Color.Black

    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .matchParentSize()
            .drawWithCache {
                val step = STEP.toPx()
                val columns = (size.width / step).toInt().coerceAtLeast(1)
                val rows = (size.height / step).toInt().coerceAtLeast(1)
                val random = Random(SEED)
                val dots = List(columns * rows) {
                    Offset(
                        x = random.nextFloat() * size.width,
                        y = random.nextFloat() * size.height,
                    ) to random.nextFloat()
                }

                onDrawBehind {
                    dots.forEach { dot ->
                        drawRect(
                            color = dotColor.copy(alpha = strength * dot.second),
                            topLeft = dot.first,
                            size = Size(step / DOT_DIVISOR, step / DOT_DIVISOR),
                            blendMode = blend,
                        )
                    }
                }
            },
    )
}

private val STEP = 13.dp
private const val SEED = 20260101
private const val DOT_DIVISOR = 2f
private const val DEFAULT_STRENGTH = 0.06f
