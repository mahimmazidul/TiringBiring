package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ParticleBurst(
    trigger: Int,
    modifier: Modifier = Modifier,
    particleCount: Int = DEFAULT_PARTICLE_COUNT,
    color: Color? = null,
) {
    val accent = color ?: TiringTheme.colors.accent
    val progress = remember(trigger) { Animatable(MIN_PROGRESS) }

    LaunchedEffect(trigger) {
        progress.snapTo(MIN_PROGRESS)
        progress.animateTo(
            targetValue = MAX_PROGRESS,
            animationSpec = tween(durationMillis = BURST_DURATION_MILLIS, easing = TiringEasing.decelerate),
        )
    }

    Canvas(modifier = modifier) {
        val fraction = progress.value
        if (fraction <= MIN_PROGRESS || fraction >= MAX_PROGRESS) return@Canvas

        val center = Offset(size.width / HALF_DIVISOR, size.height / HALF_DIVISOR)
        val travel = size.minDimension * TRAVEL_RATIO * fraction
        val alpha = MAX_PROGRESS - fraction
        val particleRadius = size.minDimension * PARTICLE_RADIUS_RATIO * (MAX_PROGRESS - fraction * FADE_FACTOR)

        repeat(particleCount) { index ->
            val angle = (FULL_CIRCLE * index / particleCount) * PI.toFloat()
            val offset = Offset(
                x = center.x + cos(angle) * travel,
                y = center.y + sin(angle) * travel,
            )
            drawCircle(
                color = accent.copy(alpha = alpha),
                radius = particleRadius,
                center = offset,
            )
        }
    }
}

private val DEFAULT_BURST_SIZE = 96.dp
private const val DEFAULT_PARTICLE_COUNT = 14
private const val BURST_DURATION_MILLIS = 620
private const val MIN_PROGRESS = 0f
private const val MAX_PROGRESS = 1f
private const val FULL_CIRCLE = 2f
private const val HALF_DIVISOR = 2f
private const val TRAVEL_RATIO = 0.5f
private const val PARTICLE_RADIUS_RATIO = 0.06f
private const val FADE_FACTOR = 0.6f

@Preview(name = "Particle burst", showBackground = true)
@Composable
private fun ParticleBurstPreview() {
    TiringBiringTheme {
        ParticleBurst(
            trigger = 1,
            modifier = Modifier.size(DEFAULT_BURST_SIZE),
        )
    }
}
