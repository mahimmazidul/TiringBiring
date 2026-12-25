package com.mahimmazidul.tiringbiring.feature.dashboard.presentation.components

import androidx.compose.ui.graphics.vector.ImageVector

data class QuickAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)
