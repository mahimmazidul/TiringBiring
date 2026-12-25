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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

@Composable
fun AnimatedCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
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
        drawRing(color = colors.outline, progress = EMPTY_PROGRESS)
        drawRing(color = colors.accent, progress = progress)
        if (progress > EMPTY_PROGRESS) {
            drawProgressPath(
                path = tickPath(size.minDimension),
                color = colors.accent,
                style = Stroke(width = strokeWidth(), cap = StrokeCap.Round),
                alpha = progress,
                progress = progress,
            )
        }
    }
}

private fun DrawScope.strokeWidth(): Float = size.minDimension * STROKE_RATIO

private fun DrawScope.drawRing(color: Color, progress: Float) {
    drawPath(
        path = circlePath(size.minDimension),
        color = color,
        style = Stroke(width = strokeWidth()),
        alpha = if (progress > EMPTY_PROGRESS) progress else RING_IDLE_ALPHA,
    )
}

private fun DrawScope.drawProgressPath(
    path: Path,
    color: Color,
    style: Stroke,
    alpha: Float,
    progress: Float,
) {
    if (progress >= FULL_PROGRESS) {
        drawPath(path = path, color = color, alpha = alpha, style = style)
        return
    }

    val measure = PathMeasure()
    measure.setPath(path, false)
    val partial = Path()
    measure.getSegment(MIN_PROGRESS, measure.length * progress, partial, true)
    drawPath(path = partial, color = color, alpha = alpha, style = style)
}

private fun circlePath(diameter: Float): Path {
    val radius = diameter / HALF_DIVISOR * RING_INSET_RATIO
    val center = Offset(diameter / HALF_DIVISOR, diameter / HALF_DIVISOR)
    return Path().apply { addOval(Rect(center = center, radius = radius)) }
}

private fun tickPath(diameter: Float): Path {
    val unit = diameter / TICK_UNITS
    return Path().apply {
        moveTo(unit * TICK_START_X, unit * TICK_START_Y)
        lineTo(unit * TICK_MID_X, unit * TICK_MID_Y)
        lineTo(unit * TICK_END_X, unit * TICK_END_Y)
    }
}

private val CHECKBOX_SIZE = 28.dp
private const val STROKE_RATIO = 0.09f
private const val RING_INSET_RATIO = 0.86f
private const val RING_IDLE_ALPHA = 1f
private const val TICK_UNITS = 28f
private const val TICK_START_X = 7.6f
private const val TICK_START_Y = 14.2f
private const val TICK_MID_X = 12.4f
private const val TICK_MID_Y = 19.2f
private const val TICK_END_X = 20.6f
private const val TICK_END_Y = 9.4f
private const val CHECK_DURATION_MILLIS = 280
private const val MIN_PROGRESS = 0f
private const val EMPTY_PROGRESS = 0f
private const val FULL_PROGRESS = 1f
private const val HALF_DIVISOR = 2f

@Preview(name = "Animated checkbox", showBackground = true)
@Composable
private fun AnimatedCheckboxPreview() {
    TiringBiringTheme {
        AnimatedCheckbox(
            checked = true,
            onCheckedChange = {},
            contentDescription = "Mark task complete",
        )
    }
}
