package com.mahimmazidul.tiringbiring.feature.timers.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.TimerSession
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.feature.timers.R

@Composable
fun SessionRow(
    session: TimerSession,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val accent = if (session.wasCompleted) colors.sage else colors.mist

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.md))
            .background(colors.surface)
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (session.wasCompleted) Icons.Rounded.Check else Icons.Rounded.SkipNext,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(StatusIconSize),
        )

        Spacer(modifier = Modifier.size(spacing.sm))

        Column(
            modifier = Modifier.weight(WEIGHT_FILL),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = phaseLabel(session),
                style = TiringTheme.typography.titleSmall,
                color = colors.ink,
            )

            Text(
                text = stringResource(R.string.timers_session_length, session.actual.toMinutes()),
                style = TiringTheme.typography.labelSmall,
                color = colors.mist,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(
                modifier = Modifier
                    .size(StatusDotSize)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
    }
}

@Composable
private fun phaseLabel(session: TimerSession): String = stringResource(
    if (session.phase == com.mahimmazidul.tiringbiring.core.domain.model.PomodoroPhase.FOCUS) {
        R.string.timers_phase_focus
    } else {
        R.string.timers_phase_break
    },
)

private val StatusIconSize = 18.dp
private val StatusDotSize = 6.dp
private const val WEIGHT_FILL = 1f
