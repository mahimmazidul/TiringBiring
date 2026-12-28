package com.mahimmazidul.tiringbiring.feature.timers.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween

/**
 * The clock: a drawn ring with the remaining time set in the mono face, because a clock that
 * changes width as it counts is a clock you cannot stop reading.
 */
@Composable
fun TimerDial(
    clock: String,
    phaseLabel: String,
    progress: Float,
    isRunning: Boolean,
    modifier: Modifier = Modifier,
    roundsDone: Int = 0,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val sweep by animateFloatAsState(
        targetValue = progress,
        animationSpec = TiringTween.standard(),
        label = "dialSweep",
    )

    Box(modifier = modifier.size(DIAL_SIZE), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = STROKE.toPx()
            val diameter = size.minDimension - strokeWidth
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
                style = Stroke(width = strokeWidth),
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

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!isRunning) {
                Text(text = phaseLabel.uppercase(), style = type.kicker, color = colors.faint)
            }
            Text(text = clock, style = type.dial, color = colors.ink)
            when {
                isRunning -> Kicker(text = RUNNING_LABEL, dotColor = colors.ember, color = colors.ember)
                roundsDone > 0 -> RoundDots(done = roundsDone)
            }
        }
    }
}

@Composable
private fun RoundDots(done: Int) {
    val colors = TiringTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(MAX_ROUNDS) { index ->
            val filled = index < done
            Box(
                modifier = Modifier
                    .size(DOT_SIZE)
                    .then(
                        if (filled) {
                            Modifier
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = if (filled) colors.sun else colors.line,
                        radius = size.minDimension / HALF_DIVISOR,
                    )
                }
            }
        }
    }
}

private val DIAL_SIZE = 306.dp
private val STROKE = 4.dp
private val DOT_SIZE = 9.dp
private const val MAX_ROUNDS = 4
private const val START_ANGLE = -90f
private const val FULL_SWEEP = 360f
private const val HALF_DIVISOR = 2f
private const val MIN_VISIBLE_SWEEP = 0.001f

/** The one word the dial says on its own; the screen supplies the phase above it. */
private const val RUNNING_LABEL = "running"
