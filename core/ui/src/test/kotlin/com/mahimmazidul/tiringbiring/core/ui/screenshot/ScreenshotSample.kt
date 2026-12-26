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
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.Kicker
import com.mahimmazidul.tiringbiring.core.ui.components.PaperCard
import com.mahimmazidul.tiringbiring.core.ui.components.PillButton
import com.mahimmazidul.tiringbiring.core.ui.components.PillSize
import com.mahimmazidul.tiringbiring.core.ui.components.PillStyle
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
            kicker = "Today · systems over goals",
            title = "A quieter day,",
            accent = "kept together.",
            description = "Tasks, focus blocks and the people you keep close.",
        )

        PaperCard {
            Kicker(text = "Paper, not glass", dotColor = TiringTheme.colors.accent)
            Text(text = "A card with a drawn edge.", color = TiringTheme.colors.ink)
        }

        PillButton(onClick = {}, style = PillStyle.Accent, size = PillSize.Medium) {
            Text(text = "Start focus session")
        }

        Text(
            text = "A line of body copy that has to survive a large font scale without clipping.",
            modifier = Modifier.width(BodyWidth),
            color = TiringTheme.colors.soft,
            style = TiringTheme.type.body,
        )
    }
}

private val BodyWidth = 300.dp
