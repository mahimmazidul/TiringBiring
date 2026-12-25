package com.mahimmazidul.tiringbiring.core.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

enum class WindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

@Composable
fun rememberWindowWidthClass(): WindowWidthClass {
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp >= EXPANDED_MIN_WIDTH_DP -> WindowWidthClass.EXPANDED
        widthDp >= MEDIUM_MIN_WIDTH_DP -> WindowWidthClass.MEDIUM
        else -> WindowWidthClass.COMPACT
    }
}

private const val MEDIUM_MIN_WIDTH_DP = 600
private const val EXPANDED_MIN_WIDTH_DP = 840
