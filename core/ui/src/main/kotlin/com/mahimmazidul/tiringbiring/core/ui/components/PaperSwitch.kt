package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSprings
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * The switch is a pill with a drawn edge and a knob that slides — no Material ripple, no thumb
 * shadow. The whole row is the target, which keeps the label readable and the hit box generous.
 */
@Composable
fun PaperSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = TiringTheme.colors.accent,
) {
    val colors = TiringTheme.colors
    val knobOffset by animateDpAsState(
        targetValue = if (checked) KNOB_TRAVEL else 0.dp,
        animationSpec = TiringSprings.snappy(),
        label = "switchKnob",
    )

    Box(
        modifier = modifier
            .size(width = TRACK_WIDTH, height = TRACK_HEIGHT)
            .background(if (checked) accent else colors.sunk, PillShape)
            .border(Edges.hairline, if (checked) colors.ink else colors.line, PillShape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(KNOB_PADDING),
    ) {
        Box(
            modifier = Modifier
                .offset(x = knobOffset)
                .size(KNOB_SIZE)
                .background(if (checked) colors.card else colors.faint, CircleShape)
                .border(Edges.hairline, if (checked) colors.ink else colors.line, CircleShape),
        )
    }
}

/** A labeled switch row: title on the left, the control on the right, both on one line. */
@Composable
fun PaperSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    accent: Color = TiringTheme.colors.accent,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(WEIGHT_FILL)) {
            Text(text = title, style = type.subtitle, color = colors.ink)
            if (description != null) {
                Text(text = description, style = type.meta, color = colors.soft)
            }
        }

        PaperSwitch(checked = checked, onCheckedChange = onCheckedChange, accent = accent)
    }
}

private val TRACK_WIDTH = 46.dp
private val TRACK_HEIGHT = 26.dp
private val KNOB_SIZE = 18.dp
private val KNOB_PADDING = 3.dp
private val KNOB_TRAVEL = TRACK_WIDTH - KNOB_SIZE - KNOB_PADDING * 2
private const val WEIGHT_FILL = 1f
