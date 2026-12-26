package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.LocalReduceMotion
import com.mahimmazidul.tiringbiring.core.ui.theme.Radii
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringEasing
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * The design language has no illustrations, so an empty screen is a dashed outline with a small
 * breathing dot inside it: it reads as "a slot waiting for something" rather than as an error.
 */
@Composable
fun AnimatedEmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    val type = TiringTheme.type
    val reduceMotion = LocalReduceMotion.current
    val transition = rememberInfiniteTransition(label = "emptyState")

    val breath by transition.animateFloat(
        initialValue = MIN_BREATH,
        targetValue = MAX_BREATH,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = BREATH_DURATION_MILLIS, easing = TiringEasing.standard),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )
    val dotAlpha = if (reduceMotion) RING_ALPHA else breath

    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val stroke = Stroke(
                    width = Edges.hairline.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(DASH.toPx(), DASH.toPx()),
                    ),
                )
                drawRoundRect(
                    color = colors.line,
                    topLeft = Offset(stroke.width / HALF_DIVISOR, stroke.width / HALF_DIVISOR),
                    size = Size(size.width - stroke.width, size.height - stroke.width),
                    cornerRadius = CornerRadius(Radii.xl.toPx(), Radii.xl.toPx()),
                    style = stroke,
                )
            }
            .padding(horizontal = 24.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        EmptyStateDot(alpha = dotAlpha)

        Text(
            text = title,
            style = type.title,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )

        Text(
            text = body,
            style = type.meta,
            color = colors.soft,
            textAlign = TextAlign.Center,
        )

        action?.invoke()
    }
}

/** Three dots of the accent colour, the middle one breathing — the smallest possible animation. */
@Composable
private fun EmptyStateDot(alpha: Float) {
    val colors = TiringTheme.colors
    val alphas = listOf(DOT_SIDE_ALPHA, alpha, DOT_SIDE_ALPHA)
    val sides = listOf(SIDE_DOT, MIDDLE_DOT, SIDE_DOT)

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        alphas.forEachIndexed { index, dotAlpha ->
            Box(
                modifier = Modifier
                    .size(sides[index])
                    .background(colors.accent.copy(alpha = dotAlpha), CircleShape),
            )
        }
    }
}

private val DASH = 6.dp
private val SIDE_DOT = 3.dp
private val MIDDLE_DOT = 5.dp
private const val DOT_SIDE_ALPHA = 0.35f
private const val MIN_BREATH = 0.35f
private const val MAX_BREATH = 1f
private const val RING_ALPHA = 0.7f
private const val HALF_DIVISOR = 2f
private const val BREATH_DURATION_MILLIS = 2400

@Preview(name = "Empty state", showBackground = true)
@Composable
private fun AnimatedEmptyStatePreview() {
    TiringBiringTheme {
        AnimatedEmptyState(
            title = "A clean slate",
            body = "Add the first thing you want to move forward today.",
        )
    }
}
