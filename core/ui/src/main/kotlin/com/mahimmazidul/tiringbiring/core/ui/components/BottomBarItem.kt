package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class BottomBarItem(
    val label: String,
    val icon: ImageVector,
    /** The pill that slides under this item when it is selected. */
    val color: Color = Color.Unspecified,
)
