package com.mahimmazidul.tiringbiring.core.ui.screenshot

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.mahimmazidul.tiringbiring.core.domain.preferences.ThemeMode
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringBiringTheme
import org.junit.Rule
import org.junit.Test

/**
 * The theme is the product here, so it gets pixels rather than assertions: each snapshot is a
 * recorded decision about the moss palette, the type scale and the glass surfaces.
 */
class ThemeScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun light() {
        paparazzi.snapshot {
            TiringBiringTheme(themeMode = ThemeMode.LIGHT) {
                ScreenshotSample()
            }
        }
    }

    @Test
    fun dark() {
        paparazzi.snapshot {
            TiringBiringTheme(themeMode = ThemeMode.DARK) {
                ScreenshotSample()
            }
        }
    }
}
