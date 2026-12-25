package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

@Composable
fun AnimatedEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        BreathingRings()

        Text(
            text = title,
            style = TiringTheme.typography.headlineSmall,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )

        Text(
            text = body,
            style = TiringTheme.typography.bodyMedium,
            color = colors.mist,
            textAlign = TextAlign.Center,
        )

        action?.invoke()
    }
}

@Composable
private fun BreathingRings(modifier: Modifier = Modifier) {
    val colors = TiringTheme.colors
    val transition = rememberInfiniteTransition(label = "emptyState")

    val breath by transition.animateFloat(
        initialValue = MIN_BREATH,
        targetValue = MAX_BREATH,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = BREATH_DURATION_MILLIS, easing = TiringEasing.standard),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    Canvas(modifier = modifier.size(RingsSize)) {
        val center = Offset(size.width / HALF_DIVISOR, size.height / HALF_DIVISOR)
        val maxRadius = size.minDimension / HALF_DIVISOR

        drawCircle(
            color = colors.accent.copy(alpha = HALO_ALPHA * breath),
            radius = maxRadius,
            center = center,
        )

        drawCircle(
            color = colors.accent.copy(alpha = RING_ALPHA),
            radius = maxRadius * RING_RADIUS_RATIO,
            center = center,
            style = Stroke(width = RingStrokeWidth.toPx()),
        )

        drawCircle(
            color = colors.accent,
            radius = maxRadius * CORE_RADIUS_RATIO * breath,
            center = center,
        )
    }
}

private val RingsSize = 96.dp
private val RingStrokeWidth = 2.dp
private const val MIN_BREATH = 0.6f
private const val MAX_BREATH = 1f
private const val HALO_ALPHA = 0.16f
private const val RING_ALPHA = 0.45f
private const val RING_RADIUS_RATIO = 0.78f
private const val CORE_RADIUS_RATIO = 0.22f
private const val HALF_DIVISOR = 2f
private const val BREATH_DURATION_MILLIS = 3200

@Preview(name = "Animated empty state", showBackground = true)
@Composable
private fun AnimatedEmptyStatePreview() {
    TiringBiringTheme {
        AnimatedEmptyState(
            title = "A clean slate",
            body = "Add the first thing you want to move forward today.",
        )
    }
}
