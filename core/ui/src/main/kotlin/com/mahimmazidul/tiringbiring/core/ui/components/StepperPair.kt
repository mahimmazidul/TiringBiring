package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * A labelled value with a minus and a plus either side. The two controls are the same pill size
 * everywhere they appear, so a settings screen never turns into a row of mismatched boxes.
 */
@Composable
fun StepperPair(
    title: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    decreaseLabel: String,
    increaseLabel: String,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(WEIGHT_FILL)) {
            Text(text = title, style = type.subtitle, color = colors.ink)
            if (hint != null) {
                Text(text = hint, style = type.meta, color = colors.soft)
            }
        }

        PillButton(onClick = onDecrease, style = PillStyle.Outline, size = PillSize.Small) {
            Text(text = decreaseLabel)
        }

        PillButton(onClick = onIncrease, style = PillStyle.Outline, size = PillSize.Small) {
            Text(text = increaseLabel)
        }
    }
}

private const val WEIGHT_FILL = 1f
