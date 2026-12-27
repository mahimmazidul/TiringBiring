@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahimmazidul.tiringbiring.core.ui.theme.BricolageFamily
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * People get a hand-cut-looking blob rather than a circle, tinted by a hash of their name so the
 * same person keeps the same shape and colour everywhere.
 */
@Composable
fun BlobAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    fill: Color = hueFor(name),
) {
    val shape = blobFor(name)
    Box(
        modifier = modifier
            .size(size)
            .background(fill, shape)
            .border(Edges.strong, TiringTheme.colors.ink, shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials(name),
            color = TiringTheme.colors.onAccent,
            fontFamily = BricolageFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp,
        )
    }
}

private val Blobs = listOf(
    RoundedCornerShape(topStart = 62.dp, topEnd = 40.dp, bottomEnd = 58.dp, bottomStart = 44.dp),
    RoundedCornerShape(topStart = 40.dp, topEnd = 60.dp, bottomEnd = 42.dp, bottomStart = 58.dp),
    RoundedCornerShape(topStart = 52.dp, topEnd = 46.dp, bottomEnd = 60.dp, bottomStart = 38.dp),
    RoundedCornerShape(topStart = 38.dp, topEnd = 56.dp, bottomEnd = 46.dp, bottomStart = 62.dp),
    RoundedCornerShape(topStart = 58.dp, topEnd = 52.dp, bottomEnd = 40.dp, bottomStart = 50.dp),
)

/** The five accents, light and dark in one, so an avatar never introduces a sixth colour. */
private val Hues = listOf(
    Color(0xFFEE5B37),
    Color(0xFFF3B52F),
    Color(0xFFE9799C),
    Color(0xFF4A86BC),
    Color(0xFF4FA066),
)

internal fun blobFor(name: String) = Blobs[(name.hashCode().mod(Blobs.size))]

internal fun hueFor(name: String): Color = Hues[name.hashCode().mod(Hues.size)]

internal fun initials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts.first().take(1).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}
