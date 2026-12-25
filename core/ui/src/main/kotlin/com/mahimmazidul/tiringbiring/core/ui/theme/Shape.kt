package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object Radii {
    val xs = 6.dp
    val sm = 7.dp
    val md = 11.dp
    val lg = 13.dp
    val xl = 16.dp
    val pill = 999.dp
}

val TiringShapes = Shapes(
    extraSmall = RoundedCornerShape(Radii.xs),
    small = RoundedCornerShape(Radii.sm),
    medium = RoundedCornerShape(Radii.md),
    large = RoundedCornerShape(Radii.lg),
    extraLarge = RoundedCornerShape(Radii.xl),
)
