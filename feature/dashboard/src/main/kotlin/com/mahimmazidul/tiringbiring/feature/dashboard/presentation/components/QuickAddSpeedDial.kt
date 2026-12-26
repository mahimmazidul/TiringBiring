package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.components.pressScale
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSprings
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import com.mahimmazidul.tiringbiring.feature.dashboard.R

@Composable
fun QuickAddSpeedDial(
    actions: List<QuickAction>,
    modifier: Modifier = Modifier,
) {
    val spacing = TiringTheme.spacing
    var expanded by rememberSaveable { mutableStateOf(false) }

    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) ROTATED_DEGREES else 0f,
        animationSpec = TiringSprings.snappy(),
        label = "speedDialRotation",
    )
    val openLabel = stringResource(R.string.dashboard_quick_open)
    val closeLabel = stringResource(R.string.dashboard_quick_close)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        actions.forEach { action ->
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(TiringTween.enter()) +
                    scaleIn(initialScale = SCALE_FROM, animationSpec = TiringSprings.bouncy()),
                exit = fadeOut(TiringTween.exit()) + scaleOut(targetScale = SCALE_FROM),
            ) {
                ActionChip(
                    action = action,
                    onClick = {
                        expanded = false
                        action.onClick()
                    },
                )
            }
        }

        SpeedDialButton(
            iconRotation = iconRotation,
            label = if (expanded) closeLabel else openLabel,
            onClick = { expanded = !expanded },
        )
    }
}

@Composable
private fun SpeedDialButton(
    iconRotation: Float,
    label: String,
    onClick: () -> Unit,
) {
    val colors = TiringTheme.colors

    Box(
        modifier = Modifier.pressScale(interactionSource = remember { MutableInteractionSource() }),
    ) {
        // The hard edge sits under the button rather than blurring out of it.
        Box(
            modifier = Modifier
                .padding(start = HARD_SHADOW, top = HARD_SHADOW)
                .size(FAB_SIZE)
                .clip(CircleShape)
                .background(colors.ink),
        )
        Box(
            modifier = Modifier
                .size(FAB_SIZE)
                .clip(CircleShape)
                .background(colors.accent)
                .border(Edges.strong, colors.ink, CircleShape)
                .semantics { contentDescription = label }
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = colors.onAccent,
                modifier = Modifier.graphicsLayer { rotationZ = iconRotation },
            )
        }
    }
}

@Composable
private fun ActionChip(
    action: QuickAction,
    onClick: () -> Unit,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .pressScale(interactionSource)
            .clip(PillShape)
            .background(colors.card)
            .border(Edges.hairline, colors.ink, PillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = action.icon,
            contentDescription = null,
            tint = colors.accent,
            modifier = Modifier.size(ActionIconSize),
        )

        Text(
            text = action.label,
            style = TiringTheme.type.subtitle,
            color = colors.ink,
        )
    }
}

private val ActionIconSize = 18.dp
private val FAB_SIZE = 56.dp
private val HARD_SHADOW = 4.dp
private const val ROTATED_DEGREES = 45f
private const val SCALE_FROM = 0.8f

@Preview(name = "Quick add speed dial", showBackground = true)
@Composable
private fun QuickAddSpeedDialPreview() {
    TiringBiringTheme {
        QuickAddSpeedDial(
            actions = listOf(
                QuickAction(
                    label = "New task",
                    icon = Icons.Rounded.Add,
                    onClick = {},
                ),
            ),
        )
    }
}
