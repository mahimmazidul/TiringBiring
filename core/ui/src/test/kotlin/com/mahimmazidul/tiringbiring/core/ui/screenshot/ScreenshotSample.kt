package com.mahimmazidul.tiringbiring.core.ui.screenshot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.components.GlassCard
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme

/** One page that touches the palette, the type scale and the glass surface at once. */
@Composable
internal fun ScreenshotSample() {
    val spacing = TiringTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(spacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        PageIntro(
            eyebrow = "Today",
            title = "A quieter day, kept together",
            description = "Tasks, focus blocks and the people you keep close.",
        )

        GlassCard {
            Text(text = "Frosted surface", color = TiringTheme.colors.ink)
        }

        TiringButton(onClick = {}) {
            Text(text = "Start focus session")
        }

        Text(
            text = "A line of body copy that has to survive a large font scale without clipping.",
            modifier = Modifier.width(BodyWidth),
            color = TiringTheme.colors.mist,
            style = TiringTheme.typography.bodyMedium,
        )
    }
}

private val BodyWidth = 300.dp
