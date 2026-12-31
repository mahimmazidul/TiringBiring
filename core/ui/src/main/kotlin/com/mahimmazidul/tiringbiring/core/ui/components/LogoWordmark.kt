@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.ui.theme.BrandInk
import com.mahimmazidul.tiringbiring.core.ui.theme.BrandSage
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * The mark: a sage squircle with two sleeping eyes and a small mouth.
 *
 * The eyes are dots and the mouth is a shallow curve rather than the thin strokes of the web
 * mockup, because the mark has to survive a 24dp launcher preview and a 22dp top bar, where
 * strokes grey out and a filled oval turns into a blob. While a timer runs the eyes open, which
 * is the only place the logo does anything.
 */
@Composable
fun LogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    awake: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val unit = this.size.minDimension / 40f
        val edge = 2.5f * unit
        drawRoundRect(
            color = BrandSage,
            topLeft = Offset(2 * unit, 2 * unit),
            size = Size(36 * unit, 36 * unit),
            cornerRadius = CornerRadius(12 * unit, 12 * unit),
        )
        drawRoundRect(
            color = BrandInk,
            topLeft = Offset(2 * unit, 2 * unit),
            size = Size(36 * unit, 36 * unit),
            cornerRadius = CornerRadius(12 * unit, 12 * unit),
            style = Stroke(width = edge),
        )
        if (awake) {
            drawCircle(BrandInk, radius = 2.6f * unit, center = Offset(13.8f * unit, 17.2f * unit))
            drawCircle(BrandInk, radius = 2.6f * unit, center = Offset(26.2f * unit, 17.2f * unit))
        } else {
            drawOval(
                color = BrandInk,
                topLeft = Offset(11.1f * unit, 15f * unit),
                size = Size(5.4f * unit, 4.4f * unit),
            )
            drawOval(
                color = BrandInk,
                topLeft = Offset(23.5f * unit, 15f * unit),
                size = Size(5.4f * unit, 4.4f * unit),
            )
        }
        drawPath(mouthPath(unit), BrandInk, style = Stroke(width = 2.5f * unit, cap = StrokeCap.Round))
    }
}

/**
 * The web mockup's mark, kept as the backup: thin sleeping strokes and a filled oval mouth. It is
 * sharper on a 512px canvas and mush below 32dp, which is why it is not the mark any more. Swap
 * [LogoMark]'s body for this one to go back.
 */
@Composable
fun WebLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    awake: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val unit = this.size.minDimension / 40f
        drawRoundRect(
            color = BrandSage,
            topLeft = Offset(2 * unit, 2 * unit),
            size = Size(36 * unit, 36 * unit),
            cornerRadius = CornerRadius(12 * unit, 12 * unit),
        )
        drawRoundRect(
            color = BrandInk,
            topLeft = Offset(2 * unit, 2 * unit),
            size = Size(36 * unit, 36 * unit),
            cornerRadius = CornerRadius(12 * unit, 12 * unit),
            style = Stroke(width = 2.5f * unit),
        )
        if (awake) {
            drawCircle(BrandInk, radius = 2.6f * unit, center = Offset(13.5f * unit, 17f * unit))
            drawCircle(BrandInk, radius = 2.6f * unit, center = Offset(26.5f * unit, 17f * unit))
        } else {
            drawPath(eyePath(unit, 9.5f), BrandInk, style = Stroke(width = 2.6f * unit, cap = StrokeCap.Round))
            drawPath(eyePath(unit, 22.5f), BrandInk, style = Stroke(width = 2.6f * unit, cap = StrokeCap.Round))
        }
        drawOval(
            color = BrandInk,
            topLeft = Offset(17f * unit, 25.5f * unit),
            size = Size(6f * unit, if (awake) 4.4f * unit else 7.2f * unit),
        )
    }
}

/** The mouth: a shallow smile, from the left cheek to the right. */
private fun mouthPath(unit: Float): Path = Path().apply {
    moveTo(15.4f * unit, 25.6f * unit)
    quadraticTo(20f * unit, 29.8f * unit, 24.6f * unit, 25.6f * unit)
}

private fun eyePath(unit: Float, startX: Float): Path = Path().apply {
    moveTo(startX * unit, 17.5f * unit)
    quadraticTo(13.5f * unit, 21.1f * unit, 17.5f * unit, 17.5f * unit)
}

/** "Tiring" in Roboto, "Biring" in the display face — the wordmark is always both, never slanted. */
@Composable
fun Wordmark(
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 21.sp,
) {
    val type = TiringTheme.type
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontFamily = type.hero.fontFamily, fontWeight = type.hero.fontWeight)) {
                append("Tiring")
            }
            withStyle(
                SpanStyle(
                    fontFamily = type.serif.fontFamily,
                    fontStyle = type.serif.fontStyle,
                ),
            ) {
                append("Biring")
            }
        },
        modifier = modifier,
        // The palette's ink, not the mark's fixed ink: the wordmark sits on paper, and on the dark
        // paper a fixed near-black drew "Tiring" in the colour of the page behind it.
        color = TiringTheme.colors.ink,
        fontSize = fontSize,
        letterSpacing = (-0.6).sp,
    )
}

@Composable
fun LogoWordmark(
    modifier: Modifier = Modifier,
    markSize: Dp = 34.dp,
    awake: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LogoMark(size = markSize, awake = awake)
        Wordmark()
    }
}
