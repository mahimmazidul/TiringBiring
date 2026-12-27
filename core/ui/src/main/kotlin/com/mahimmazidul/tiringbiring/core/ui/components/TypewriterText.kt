package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.LocalReduceMotion
import com.mahimmazidul.tiringbiring.core.ui.theme.LocalTiringType
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import kotlinx.coroutines.delay

/**
 * Types a line out one character at a time. If [accentSuffix] is given, that tail is drawn in the
 * serif italic — the trick the headlines use to make one word sound different from the rest.
 */
@Composable
fun TypewriterText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = TiringTheme.colors.ink,
    accentSuffix: String? = null,
    charDelayMillis: Long = DEFAULT_CHAR_DELAY_MILLIS,
    onFinished: () -> Unit = {},
) {
    val reduceMotion = LocalReduceMotion.current
    var visibleCharacters by remember(text, reduceMotion) {
        mutableIntStateOf(if (reduceMotion) text.length else 0)
    }

    LaunchedEffect(text, reduceMotion) {
        if (reduceMotion) {
            visibleCharacters = text.length
            return@LaunchedEffect
        }
        visibleCharacters = 0
        while (visibleCharacters < text.length) {
            delay(charDelayMillis)
            visibleCharacters += 1
        }
        onFinished()
    }

    val type = LocalTiringType.current
    val visible = text.take(visibleCharacters)
    val suffixStart = if (accentSuffix != null) text.length - accentSuffix.length else text.length

    val rendered = buildAnnotatedString {
        if (accentSuffix == null) {
            append(visible)
            return@buildAnnotatedString
        }
        val plain = visible.take(suffixStart.coerceAtLeast(0))
        append(plain)
        val tail = visible.drop(plain.length)
        withStyle(SpanStyle(fontFamily = type.serif.fontFamily, fontStyle = type.serif.fontStyle)) {
            append(tail)
        }
    }

    Text(
        text = rendered,
        style = style,
        color = color,
        modifier = modifier.clearAndSetSemantics { contentDescription = text },
    )
}

private const val DEFAULT_CHAR_DELAY_MILLIS = 45L
