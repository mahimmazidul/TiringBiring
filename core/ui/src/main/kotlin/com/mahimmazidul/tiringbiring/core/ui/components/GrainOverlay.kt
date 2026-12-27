package com.mahimmazidul.tiringbiring.core.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import kotlin.random.Random

/**
 * The design prints on stock, not on glass, so every screen carries a very light grain. It is
 * drawn rather than loaded: a tile of pseudo-random dots, tiled across the screen and blended
 * into the paper — multiplied in light mode, screened in dark mode, which is the trick the web
 * build uses.
 *
 * The tile is built once and drawn as a single shader-filled rectangle. The obvious version —
 * a few thousand `drawRect` calls with a blend mode each — cost more than everything else on
 * the screen put together, which is exactly the sort of thing that reads as "a little laggy"
 * while scrolling.
 */
@Composable
fun BoxScope.GrainOverlay(strength: Float = DEFAULT_STRENGTH) {
    val colors = TiringTheme.colors
    val blend = if (colors.isDark) BlendMode.Screen else BlendMode.Multiply
    val dotColor = if (colors.isDark) Color.White else Color.Black
    val tile = rememberGrainTile(dotColor)

    Box(
        modifier = Modifier
            .matchParentSize()
            .drawWithCache {
                val brush = ShaderBrush(
                    ImageShader(tile, TileMode.Repeated, TileMode.Repeated),
                )
                onDrawBehind {
                    drawRect(brush = brush, alpha = strength, blendMode = blend)
                }
            },
    )
}

/** One 64dp square of dots, built on the CPU once and handed to the GPU as a texture. */
@Composable
private fun rememberGrainTile(dotColor: Color): ImageBitmap = remember(dotColor) {
    val random = Random(SEED)
    val bitmap = Bitmap.createBitmap(TILE_PIXELS, TILE_PIXELS, Bitmap.Config.ARGB_8888)
    val argb = android.graphics.Color.argb(
        (1f * Byte.MAX_VALUE).toInt(),
        (dotColor.red * 255).toInt(),
        (dotColor.green * 255).toInt(),
        (dotColor.blue * 255).toInt(),
    )
    val dots = TILE_PIXELS / DOT_PITCH
    for (row in 0 until dots) {
        for (column in 0 until dots) {
            if (random.nextFloat() > DOT_DENSITY) continue
            val left = column * DOT_PITCH + random.nextInt(DOT_PITCH)
            val top = row * DOT_PITCH + random.nextInt(DOT_PITCH)
            for (x in 0 until DOT_SIZE) {
                for (y in 0 until DOT_SIZE) {
                    if (left + x < TILE_PIXELS && top + y < TILE_PIXELS) {
                        bitmap.setPixel(left + x, top + y, argb)
                    }
                }
            }
        }
    }
    bitmap.asImageBitmap()
}

private const val TILE_PIXELS = 96
private const val DOT_PITCH = 6
private const val DOT_SIZE = 2
private const val DOT_DENSITY = 0.5f
private const val SEED = 20260101
private const val DEFAULT_STRENGTH = 0.03f
