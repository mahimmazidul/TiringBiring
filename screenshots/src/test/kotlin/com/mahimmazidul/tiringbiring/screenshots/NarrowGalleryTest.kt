@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * 320dp is the narrowest screen worth supporting and the width a lot of cheap phones still report.
 * At 440dpi that is 880 pixels, so the fixtures are drawn on a Pixel 5 the width of a hand-me-down.
 */
class NarrowGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidth = NARROW_WIDTH_PX, screenHeight = NARROW_HEIGHT_PX),
    )

    @Test
    fun taskListAt320dp() = paparazzi.snapshot { UglyScenarios.Tasks() }

    @Test
    fun peopleAt320dp() = paparazzi.snapshot { UglyScenarios.People() }

    @Test
    fun detailAt320dp() = paparazzi.snapshot { UglyScenarios.Detail() }

    private companion object {
        const val NARROW_WIDTH_PX = 880
        const val NARROW_HEIGHT_PX = 1_780
    }
}
