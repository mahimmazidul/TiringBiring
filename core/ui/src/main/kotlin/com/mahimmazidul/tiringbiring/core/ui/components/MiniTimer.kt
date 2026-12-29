package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import java.time.Duration
import java.util.Locale

/**
 * A session that is still running is never more than a glance away: the shell keeps a small pill
 * with the countdown and a dot that pulses while the clock moves.
 */
@Composable
fun MiniTimer(
    remaining: Duration,
    isRunning: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val transition = rememberInfiniteTransition(label = "miniTimer")
    val pulse by transition.animateFloat(
        initialValue = PULSE_MIN,
        targetValue = PULSE_MAX,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = PULSE_MILLIS),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "miniTimerPulse",
    )

    Row(
        modifier = modifier
            .clip(PillShape)
            .background(colors.chrome)
            .border(Edges.hairline, colors.ink, PillShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(DOT_SIZE)
                .alpha(if (isRunning) pulse else DOT_IDLE_ALPHA)
                .background(colors.accent, CircleShape),
        )

        Text(text = format(remaining), style = type.mono, color = colors.ink)

        Text(text = label.uppercase(Locale.UK), style = type.kicker, color = colors.faint)
    }
}

private fun format(remaining: Duration): String {
    val totalSeconds = remaining.seconds.coerceAtLeast(0)
    val minutes = totalSeconds / SECONDS_PER_MINUTE
    val seconds = totalSeconds % SECONDS_PER_MINUTE
    return String.format(Locale.UK, "%02d:%02d", minutes, seconds)
}

private val DOT_SIZE = 8.dp
private const val DOT_IDLE_ALPHA = 0.35f
private const val PULSE_MIN = 0.35f
private const val PULSE_MAX = 1f
private const val PULSE_MILLIS = 900
private const val SECONDS_PER_MINUTE = 60
