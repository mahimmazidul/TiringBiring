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
import androidx.compose.ui.tooling.preview.Preview
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

@Composable
fun PageIntro(
    eyebrow: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val colors = TiringTheme.colors
    val spacing = TiringTheme.spacing
    val typography = TiringTheme.typography

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(WEIGHT_FILL),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = eyebrow.uppercase(),
                style = typography.labelSmall,
                color = colors.mist,
            )

            Text(
                text = title,
                style = typography.displaySmall,
                color = colors.ink,
                modifier = Modifier.semantics { heading() },
            )

            Text(
                text = description,
                style = typography.bodyMedium,
                color = colors.mist,
            )
        }

        action?.invoke()
    }
}

private const val WEIGHT_FILL = 1f

@Preview(name = "Page intro", showBackground = true)
@Composable
private fun PageIntroPreview() {
    TiringBiringTheme {
        PageIntro(
            eyebrow = "My people",
            title = "The ones you keep close",
            description = "Birthdays, small facts, and the last time you actually talked.",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
