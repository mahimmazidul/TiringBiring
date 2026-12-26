package com.mahimmazidul.tiringbiring.core.ui.screenshot

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.components.GlassCard
import com.mahimmazidul.tiringbiring.core.ui.components.PageIntro
import com.mahimmazidul.tiringbiring.core.ui.components.TiringButton
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import org.junit.Rule
import org.junit.Test

/**
 * The theme is the product here, so it gets pixels rather than assertions: every snapshot is a
 * recorded decision about how the moss palette, the type scale and the glass surfaces behave.
 */
class ThemeScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun glassCardLight() {
        paparazzi.snapshot {
            TiringBiringTheme(themeMode = ThemeMode.LIGHT) {
                Sample()
            }
        }
    }

    @Test
    fun glassCardDark() {
        paparazzi.snapshot {
            TiringBiringTheme(themeMode = ThemeMode.DARK) {
                Sample()
            }
        }
    }

    @Test
    fun glassCardLargeFontScale() {
        paparazzi.snapshot(fontScale = LARGE_FONT_SCALE) {
            TiringBiringTheme(themeMode = ThemeMode.DARK) {
                Sample()
            }
        }
    }

    private companion object {
        const val LARGE_FONT_SCALE = 1.5f
    }
}

@androidx.compose.runtime.Composable
private fun Sample() {
    val spacing = TiringTheme.spacing

    Column(modifier = Modifier.padding(spacing.screenGutter)) {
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
    }
}
