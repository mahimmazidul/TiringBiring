package com.mahimmazidul.tiringbiring.core.ui.screenshot

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import org.junit.Rule
import org.junit.Test

/** The same page at 1.5× text, where a tight layout usually falls apart. */
class LargeTextScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(fontScale = LARGE_FONT_SCALE),
    )

    @Test
    fun darkLargeText() {
        paparazzi.snapshot {
            TiringBiringTheme(themeMode = ThemeMode.DARK) {
                ScreenshotSample()
            }
        }
    }

    private companion object {
        const val LARGE_FONT_SCALE = 1.5f
    }
}
