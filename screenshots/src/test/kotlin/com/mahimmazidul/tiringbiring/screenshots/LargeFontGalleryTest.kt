@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * The accessibility font setting goes to 200% on Android, which is twice the size every layout in
 * this app was drawn for. A row that only just fits at 1× will either wrap, clip, or push a button
 * off the screen here — and the third one is the failure worth finding.
 */
class LargeFontGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(fontScale = LARGEST_FONT_SCALE))

    @Test
    fun taskListAtDoubleText() = paparazzi.snapshot { UglyScenarios.Tasks() }

    @Test
    fun peopleAtDoubleText() = paparazzi.snapshot { UglyScenarios.People() }

    @Test
    fun detailAtDoubleText() = paparazzi.snapshot { UglyScenarios.Detail() }

    private companion object {
        const val LARGEST_FONT_SCALE = 2f
    }
}
