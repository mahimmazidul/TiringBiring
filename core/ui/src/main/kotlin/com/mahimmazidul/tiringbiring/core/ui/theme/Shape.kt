package com.mahimmazidul.tiringbiring.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Rounded, but never fully soft: cards are 20dp with a drawn edge, rows 16dp, controls pills.
 * The 20 is deliberate — 24 started to look like a bubble next to the serif headlines.
 */
object Radii {
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 18.dp
    val xl = 20.dp
    val xxl = 28.dp
    val pill = 999.dp
}

/** How thick a drawn edge is. The design uses a hair over one pixel on every card and control. */
object Edges {
    val hairline = 1.5.dp
    val strong = 2.dp
}

object Shadows {
    val button = 3.dp
    val card = 4.dp
    val hero = 6.dp
}

val CardShape = RoundedCornerShape(Radii.xl)
val RowShape = RoundedCornerShape(Radii.md)
val PillShape = RoundedCornerShape(Radii.pill)

val TiringShapes = Shapes(
    extraSmall = RoundedCornerShape(Radii.xs),
    small = RoundedCornerShape(Radii.sm),
    medium = RoundedCornerShape(Radii.md),
    large = RoundedCornerShape(Radii.xl),
    extraLarge = RoundedCornerShape(Radii.xxl),
)
