package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import com.mahimmazidul.tiringbiring.core.ui.theme.LocalReduceMotion
import kotlinx.coroutines.delay

@Composable
fun TypewriterText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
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

    val visibleText = remember(text, visibleCharacters) { text.take(visibleCharacters) }

    Text(
        text = visibleText,
        style = style,
        modifier = modifier.clearAndSetSemantics { contentDescription = text },
    )
}

private const val DEFAULT_CHAR_DELAY_MILLIS = 45L
