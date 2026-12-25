package com.mahimmazidul.tiringbiring.feature.timers.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.Duration
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween

@Composable
fun TimerDial(
    clock: String,
    phaseLabel: String,
    progress: Float,
    isRunning: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val sweep by animateFloatAsState(
        targetValue = progress,
        animationSpec = TiringTween.standard(),
        label = "dialSweep",
    )

    Box(modifier = modifier.size(DialSize), contentAlignment = Alignment.Center) {
        DialGlow(isRunning = isRunning)

        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = StrokeWidth.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(
                x = (size.width - diameter) / HALF_DIVISOR,
                y = (size.height - diameter) / HALF_DIVISOR,
            )
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = colors.outline.copy(alpha = TRACK_ALPHA),
                startAngle = START_ANGLE,
                sweepAngle = FULL_SWEEP,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            if (sweep > MIN_VISIBLE_SWEEP) {
                drawArc(
                    color = colors.accent,
                    startAngle = START_ANGLE,
                    sweepAngle = FULL_SWEEP * sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = phaseLabel,
                style = TiringTheme.typography.labelMedium,
                color = colors.mist,
            )

            Text(
                text = clock,
                style = TiringTheme.typography.displayLarge,
                color = colors.ink,
            )
        }
    }
}

@Composable
private fun DialGlow(isRunning: Boolean) {
    if (!isRunning) return

    val colors = TiringTheme.colors
    val transition = rememberInfiniteTransition(label = "dialGlow")

    val breath by transition.animateFloat(
        initialValue = MIN_GLOW,
        targetValue = MAX_GLOW,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = GLOW_DURATION_MILLIS, easing = TiringEasing.standard),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dialBreath",
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / HALF_DIVISOR, size.height / HALF_DIVISOR)
        drawCircle(
            color = colors.accent.copy(alpha = GLOW_ALPHA * breath),
            radius = size.minDimension / HALF_DIVISOR * GLOW_RADIUS_RATIO,
            center = center,
        )
    }
}

private val DialSize = 248.dp
private val StrokeWidth = 12.dp
private const val START_ANGLE = -90f
private const val FULL_SWEEP = 360f
private const val TRACK_ALPHA = 0.28f
private const val MIN_VISIBLE_SWEEP = 0.001f
private const val MIN_GLOW = 0.35f
private const val MAX_GLOW = 1f
private const val GLOW_ALPHA = 0.14f
private const val GLOW_RADIUS_RATIO = 0.92f
private const val HALF_DIVISOR = 2f
private const val GLOW_DURATION_MILLIS = 2800

@Preview(name = "Timer dial", showBackground = true)
@Composable
private fun TimerDialPreview() {
    TiringBiringTheme {
        TimerDial(
            clock = "18:42",
            phaseLabel = "Focus",
            progress = 0.35f,
            isRunning = true,
        )
    }
}
