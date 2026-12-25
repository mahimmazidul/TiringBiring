package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.model.TaskSummary
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import com.mahimmazidul.tiringbiring.feature.dashboard.R

@Composable
fun TaskDonut(
    summary: TaskSummary,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val progress by animateFloatAsState(
        targetValue = summary.completionFraction,
        animationSpec = TiringTween.emphasized(),
        label = "donutProgress",
    )
    val description = pluralStringResource(R.plurals.dashboard_donut_description, summary.total, summary.remaining)

    Box(
        modifier = modifier
            .size(DonutSize)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        DonutArcs(progress = progress)

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = summary.remaining.toString(),
                style = TiringTheme.typography.headlineMedium,
                color = colors.ink,
            )

            Text(
                text = pluralStringResource(R.plurals.dashboard_donut_total, summary.total, summary.total),
                style = TiringTheme.typography.labelSmall,
                color = colors.mist,
            )
        }
    }
}

@Composable
private fun DonutArcs(progress: Float) {
    val colors = TiringTheme.colors

    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = StrokeWidth.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset(
            x = (size.width - diameter) / HALF_DIVISOR,
            y = (size.height - diameter) / HALF_DIVISOR,
        )
        val arcSize = Size(diameter, diameter)

        drawArc(
            color = colors.outline.copy(alpha = TRACK_ALPHA),
            startAngle = START_ANGLE,
            sweepAngle = FULL_SWEEP,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )

        if (progress > 0f) {
            drawArc(
                color = colors.accent,
                startAngle = START_ANGLE,
                sweepAngle = FULL_SWEEP * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
    }
}

private val DonutSize = 104.dp
private val StrokeWidth = 9.dp
private const val START_ANGLE = -90f
private const val FULL_SWEEP = 360f
private const val TRACK_ALPHA = 0.35f
private const val HALF_DIVISOR = 2f

@Preview(name = "Task donut — partly done", showBackground = true)
@Composable
private fun TaskDonutPreview() {
    TiringBiringTheme {
        TaskDonut(summary = TaskSummary(total = 5, completed = 2))
    }
}

@Preview(name = "Task donut — empty", showBackground = true)
@Composable
private fun TaskDonutEmptyPreview() {
    TiringBiringTheme {
        TaskDonut(summary = TaskSummary.Empty)
    }
}
