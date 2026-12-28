package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * A drawn circle: accent ring that fills and a tick that draws itself. Hand-drawn on a Canvas
 * rather than assembled from Material parts so the 2dp edge stays exactly 2dp at every size.
 */
@Composable
fun AnimatedCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = TiringTheme.colors.accent,
) {
    val colors = TiringTheme.colors
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    val progress by animateFloatAsState(
        targetValue = if (checked) FULL_PROGRESS else EMPTY_PROGRESS,
        animationSpec = tween(durationMillis = CHECK_DURATION_MILLIS, easing = TiringEasing.emphasized),
        label = "checkboxProgress",
    )

    Canvas(
        modifier = modifier
            .requiredSize(CHECKBOX_SIZE)
            .semantics { this.contentDescription = contentDescription }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { newValue ->
                    haptics.performHapticFeedback(HapticFeedbackType.ToggleOn)
                    onCheckedChange(newValue)
                },
            ),
    ) {
        drawCircle(
            color = if (checked) color else colors.faint,
            radius = size.minDimension / 2f - edgePx(),
            style = Stroke(width = edgePx()),
        )
        if (checked) {
            drawCircle(color = color, radius = size.minDimension / 2f - edgePx())
        }
        if (progress > EMPTY_PROGRESS) {
            drawTick(
                path = tickPath(size.minDimension),
                color = colors.onAccent,
                width = size.minDimension * TICK_STROKE_RATIO,
                progress = progress,
            )
        }
    }
}

private fun DrawScope.edgePx(): Float = size.minDimension * EDGE_RATIO

private fun DrawScope.drawTick(path: Path, color: Color, width: Float, progress: Float) {
    val style = Stroke(width = width, cap = StrokeCap.Round)
    if (progress >= FULL_PROGRESS) {
        drawPath(path = path, color = color, style = style)
        return
    }
    val measure = PathMeasure()
    measure.setPath(path, false)
    val partial = Path()
    measure.getSegment(0f, measure.length * progress, partial, true)
    drawPath(path = partial, color = color, style = style)
}

private fun tickPath(diameter: Float): Path {
    val unit = diameter / TICK_UNITS
    return Path().apply {
        moveTo(unit * TICK_START_X, unit * TICK_START_Y)
        lineTo(unit * TICK_MID_X, unit * TICK_MID_Y)
        lineTo(unit * TICK_END_X, unit * TICK_END_Y)
    }
}

private val CHECKBOX_SIZE = 26.dp
private const val EDGE_RATIO = 0.077f
private const val TICK_STROKE_RATIO = 0.1f
private const val TICK_UNITS = 26f
private const val TICK_START_X = 7.0f
private const val TICK_START_Y = 13.5f
private const val TICK_MID_X = 11.4f
private const val TICK_MID_Y = 18.0f
private const val TICK_END_X = 19.4f
private const val TICK_END_Y = 8.6f
private const val CHECK_DURATION_MILLIS = 260
private const val EMPTY_PROGRESS = 0f
private const val FULL_PROGRESS = 1f
