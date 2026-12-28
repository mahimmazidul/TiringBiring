package com.mahimmazidul.tiringbiring.feature.timers.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.theme.LocalReduceMotion
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween

/**
 * The clock: a hairline ring with a sage halo breathing behind it, and the remaining time set in
 * the serif, because a clock that changes width as it counts is a clock you cannot stop reading.
 */
@Composable
fun TimerDial(
    clock: String,
    phaseLabel: String,
    stateLabel: String,
    progress: Float,
    isRunning: Boolean,
    modifier: Modifier = Modifier,
    isBreak: Boolean = false,
) {
    Box(modifier = modifier.size(DIAL_SIZE), contentAlignment = Alignment.Center) {
        DialHalo()
        DialRing(progress = progress)
        DialTime(
            clock = clock,
            phaseLabel = phaseLabel,
            stateLabel = stateLabel,
            isRunning = isRunning,
            isBreak = isBreak,
        )
    }
}

/** The two strokes: a 2dp track the whole way round, and the sage minutes on top of it. */
@Composable
private fun DialRing(progress: Float) {
    val colors = TiringTheme.colors
    val sweep by animateFloatAsState(
        targetValue = progress,
        animationSpec = TiringTween.standard(),
        label = "dialSweep",
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val track = TRACK_WIDTH.toPx()
        val arc = ARC_WIDTH.toPx()
        val diameter = size.minDimension - track
        val topLeft = Offset(
            x = (size.width - diameter) / HALF_DIVISOR,
            y = (size.height - diameter) / HALF_DIVISOR,
        )
        val arcSize = Size(diameter, diameter)

        drawArc(
            color = colors.line,
            startAngle = START_ANGLE,
            sweepAngle = FULL_SWEEP,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = track),
        )

        if (sweep > MIN_VISIBLE_SWEEP) {
            drawArc(
                color = colors.accent,
                startAngle = START_ANGLE,
                sweepAngle = FULL_SWEEP * sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = arc, cap = StrokeCap.Round),
            )
        }
    }
}

/** What the ring holds: the phase when it is a break, the clock, and one word for the state. */
@Composable
private fun DialTime(
    clock: String,
    phaseLabel: String,
    stateLabel: String,
    isRunning: Boolean,
    isBreak: Boolean,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SPACING_TIGHT),
    ) {
        if (isBreak) {
            Text(text = phaseLabel.uppercase(), style = type.kicker, color = colors.faint)
        }
        Text(
            text = clock,
            style = type.dial.copy(fontSize = DIAL_FONT_SIZE, letterSpacing = DIAL_TRACKING),
            color = colors.ink,
        )
        if (isRunning) {
            Kicker(text = RUNNING_LABEL, dotColor = colors.ember, color = colors.faint)
        } else {
            Text(text = stateLabel.uppercase(), style = type.kicker, color = colors.faint)
        }
    }
}

/**
 * The ring breathes even when the clock is stopped: sage-soft swells and fades on a 6.5s cycle,
 * which is slow enough to read as a pulse rather than as a spinner.
 */
@Composable
private fun DialHalo() {
    val colors = TiringTheme.colors
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "dialHalo")
    val swell by transition.animateFloat(
        initialValue = MIN_SWELL,
        targetValue = MAX_SWELL,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = BREATHE_MILLIS),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "swell",
    )
    val wave = if (reduceMotion) HELD_SWELL else swell

    Canvas(
        modifier = Modifier
            .padding(HALO_INSET)
            .fillMaxSize()
            .graphicsLayer {
                alpha = MIN_HALO_ALPHA + (MAX_HALO_ALPHA - MIN_HALO_ALPHA) * wave
                val scale = MIN_HALO_SCALE + (MAX_HALO_SCALE - MIN_HALO_SCALE) * wave
                scaleX = scale
                scaleY = scale
            },
    ) {
        val radius = size.minDimension / HALF_DIVISOR
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    HALO_CORE_STOP to colors.sageSoft,
                    HALO_FADE_STOP to colors.sageSoft.copy(alpha = 0f),
                ),
                center = center,
                radius = radius,
            ),
            radius = radius,
        )
    }
}

/** 236 of the mock's 362-wide phone is 65% of the width; 393dp × 0.65 lands here. */
private val DIAL_SIZE = 256.dp
private val TRACK_WIDTH = 2.dp
private val ARC_WIDTH = 2.8.dp
private val HALO_INSET = 22.dp
private val DIAL_FONT_SIZE = 56.sp
private val DIAL_TRACKING = TRACKING_EM.sp
private val SPACING_TIGHT = 6.dp
private const val TRACKING_EM = -1.7f
private const val START_ANGLE = -90f
private const val FULL_SWEEP = 360f
private const val HALF_DIVISOR = 2f
private const val MIN_VISIBLE_SWEEP = 0.001f
private const val BREATHE_MILLIS = 6500
private const val MIN_SWELL = 0f
private const val MAX_SWELL = 1f
private const val HELD_SWELL = 0.5f
private const val MIN_HALO_ALPHA = 0.55f
private const val MAX_HALO_ALPHA = 1f
private const val MIN_HALO_SCALE = 0.94f
private const val MAX_HALO_SCALE = 1.04f
private const val HALO_CORE_STOP = 0f
private const val HALO_FADE_STOP = 0.72f

/** The one word the dial says on its own; the screen supplies the phase above it. */
private const val RUNNING_LABEL = "running"
