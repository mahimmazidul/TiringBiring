package com.mahimmazidul.tiringbiring.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/**
 * The top of every screen: a tracked kicker with the section's colour dot, a headline in the
 * grotesque with one serif-italic word, and a line of plain speech underneath.
 */
@Composable
fun PageIntro(
    kicker: String,
    title: String,
    modifier: Modifier = Modifier,
    accent: String? = null,
    breakBeforeAccent: Boolean = false,
    description: String? = null,
    bar: String? = null,
    onBar: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val type = TiringTheme.type

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Column(
            modifier = Modifier.weight(WEIGHT_FILL),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Kicker(text = kicker, dotColor = colors.accent)

            Text(
                text = buildAnnotatedString {
                    append(title)
                    if (accent != null) {
                        append(if (breakBeforeAccent) "\n" else " ")
                        withStyle(SpanStyle(fontFamily = type.serif.fontFamily, fontStyle = type.serif.fontStyle)) {
                            append(accent)
                        }
                    }
                },
                style = type.hero,
                color = colors.ink,
                modifier = Modifier.semantics { heading() },
            )

            if (description != null) {
                Text(text = description, style = type.body, color = colors.soft)
            }

            if (bar != null && onBar != null) {
                PillButton(onClick = onBar, style = PillStyle.Accent) {
                    Text(text = bar)
                }
            }
        }

        action?.invoke()
    }
}

private const val WEIGHT_FILL = 1f
