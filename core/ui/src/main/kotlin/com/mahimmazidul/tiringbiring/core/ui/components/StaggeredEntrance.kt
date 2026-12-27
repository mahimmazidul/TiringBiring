package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.mahimmazidul.tiringbiring.core.ui.theme.LocalReduceMotion
import com.mahimmazidul.tiringbiring.core.ui.theme.MotionDefaults
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringSprings
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTween
import kotlinx.coroutines.delay

@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
    enabled: Boolean = !LocalReduceMotion.current,
    staggerStepMillis: Long = MotionDefaults.STAGGER_STEP,
    content: @Composable () -> Unit,
) {
    var visible by remember(enabled) { mutableStateOf(!enabled) }

    LaunchedEffect(enabled) {
        if (!enabled) {
            visible = true
            return@LaunchedEffect
        }
        // Past a screenful the stagger stops being entrance and starts being lag.
        delay(index.coerceAtMost(MAX_STAGGER_INDEX) * staggerStepMillis)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(TiringTween.enter()) +
            slideInVertically(TiringSprings.gentle()) { fullHeight -> fullHeight / SLIDE_DIVISOR },
    ) {
        content()
    }
}

private const val SLIDE_DIVISOR = 3

private const val MAX_STAGGER_INDEX = 8
