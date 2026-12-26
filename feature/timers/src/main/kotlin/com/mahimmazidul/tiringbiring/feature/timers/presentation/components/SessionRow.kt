package com.mahimmazidul.tiringbiring.feature.timers.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.timers.R
import androidx.compose.ui.res.stringResource

@Composable
fun SessionRow(
    session: TimerSession,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(DOT_SIZE)
                    .background(if (session.wasCompleted) colors.sun else colors.faint, CircleShape),
            )

            Column(modifier = Modifier.weight(WEIGHT_FILL)) {
                Text(
                    text = phaseLabel(session),
                    style = type.subtitle,
                    color = colors.ink,
                )
                Text(
                    text = stringResource(R.string.timers_session_length, session.actual.toMinutes()),
                    style = type.kicker,
                    color = colors.faint,
                )
            }

            Text(
                text = "${session.actual.toMinutes()}m",
                style = type.mono,
                color = colors.soft,
            )
        }

        if (showDivider) {
            HorizontalDivider(thickness = Edges.hairline, color = colors.line)
        }
    }
}

@Composable
private fun phaseLabel(session: TimerSession): String = stringResource(
    if (session.phase == PomodoroPhase.FOCUS) {
        R.string.timers_phase_focus
    } else {
        R.string.timers_phase_break
    },
)

private val DOT_SIZE = 9.dp
private const val WEIGHT_FILL = 1f
