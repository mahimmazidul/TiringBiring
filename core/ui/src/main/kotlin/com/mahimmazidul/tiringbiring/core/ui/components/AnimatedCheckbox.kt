package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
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
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = CHECK_DURATION_MILLIS,
            easing = TiringEasing.emphasized,
        ),
        label = "checkboxProgress",
    )

    val fillAlpha by animateFloatAsState(
        targetValue = if (checked) FULL_PROGRESS else EMPTY_PROGRESS,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = CHECK_DURATION_MILLIS,
            easing = TiringEasing.standard,
        ),
        label = "checkboxFill",
    )

    Canvas(
        modifier = modifier
            .requiredSize(CHECKBOX_SIZE)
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
        val strokeWidth = size.minDimension * STROKE_RATIO
        val outline = colors.outline
        val accent = colors.amber

        drawPath(
            path = circlePath(size.minDimension),
            color = outline,
            style = Stroke(width = strokeWidth),
            alpha = 1f - fillAlpha,
        )

        drawPath(
            path = circlePath(size.minDimension),
            color = accent,
            style = Stroke(width = strokeWidth),
            alpha = fillAlpha,
        )

        if (progress > EMPTY_PROGRESS) {
            drawProgressPath(
                path = tickPath(size.minDimension),
                color = accent,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                alpha = fillAlpha,
                progress = progress,
            )
        }
    }
}

private fun circlePath(diameter: Float): Path {
    val radius = diameter / 2f * RING_INSET_RATIO
    val center = Offset(diameter / 2f, diameter / 2f)
    return Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                center = center,
                radius = radius,
            ),
        )
    }
}

private fun tickPath(diameter: Float): Path {
    val unit = diameter / TICK_UNITS
    return Path().apply {
        moveTo(unit * TICK_START_X, unit * TICK_START_Y)
        lineTo(unit * TICK_MID_X, unit * TICK_MID_Y)
        lineTo(unit * TICK_END_X, unit * TICK_END_Y)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawProgressPath(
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
    measure.getSegment(0f, measure.length * progress, partial, true)
    drawPath(path = partial, color = color, alpha = alpha, style = style)
}

private val CHECKBOX_SIZE = 28.dp
private const val STROKE_RATIO = 0.09f
private const val RING_INSET_RATIO = 0.86f
private const val TICK_UNITS = 28f
private const val TICK_START_X = 7.6f
private const val TICK_START_Y = 14.2f
private const val TICK_MID_X = 12.4f
private const val TICK_MID_Y = 19.2f
private const val TICK_END_X = 20.6f
private const val TICK_END_Y = 9.4f
private const val CHECK_DURATION_MILLIS = 280
private const val EMPTY_PROGRESS = 0f
private const val FULL_PROGRESS = 1f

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
