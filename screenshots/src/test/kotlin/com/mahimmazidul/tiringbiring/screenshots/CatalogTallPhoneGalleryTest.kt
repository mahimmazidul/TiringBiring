@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * A phone taller than any phone, so the part of a page below the fold is in the picture.
 *
 * The celebration card — today's birthday, the anniversary that is coming — sits under the tasks on
 * a 393x851 window, which means a normal capture of "the birthday state" and a normal capture of
 * "an ordinary day" were the same file: both showed only the tasks. Nothing was wrong with either
 * state; the window was just too short to see the difference.
 */
class CatalogTallPhoneGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidth = 1_080, screenHeight = 3_850),
    )

    @Test
    fun tall_dark_dashboard_birthday_and_anniversary() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.birthday_and_anniversary", light = false)
    }

    @Test
    fun tall_light_dashboard_birthday_and_anniversary() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.birthday_and_anniversary", light = true)
    }
}
