package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(Radii.md),
) {
    val colors = TiringTheme.colors
    val transition = rememberInfiniteTransition(label = "shimmer")

    val progress by transition.animateFloat(
        initialValue = MIN_PROGRESS,
        targetValue = MAX_PROGRESS,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SWEEP_DURATION_MILLIS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerProgress",
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.surface)
            .drawWithContent {
                drawContent()

                val sweepWidth = size.width * SWEEP_WIDTH_RATIO
                val startX = -sweepWidth + (size.width + sweepWidth * DOUBLE_FACTOR) * progress

                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, colors.accent.copy(alpha = SHEEN_ALPHA), Color.Transparent),
                        start = Offset(startX, Offset.Zero.y),
                        end = Offset(startX + sweepWidth, size.height),
                    ),
                )
            },
    )
}

private const val MIN_PROGRESS = 0f
private const val MAX_PROGRESS = 1f
private const val SWEEP_DURATION_MILLIS = 1400
private const val SWEEP_WIDTH_RATIO = 0.45f
private const val DOUBLE_FACTOR = 2f
private const val SHEEN_ALPHA = 0.12f
