package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSprings

private const val PRESSED_SCALE = 0.95f

@Composable
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = PRESSED_SCALE,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else RESTING_SCALE,
        animationSpec = TiringSprings.snappy(),
        label = "pressScale",
    )

    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private const val RESTING_SCALE = 1f
