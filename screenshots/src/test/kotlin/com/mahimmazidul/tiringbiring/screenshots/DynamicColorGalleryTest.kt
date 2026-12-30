package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * With the wallpaper switch on, the accent comes from the platform instead of the sage we chose —
 * so the only thing that can break is contrast: a borrowed accent that is nearly the paper colour,
 * or a tinted surface whose text disappears. Both light and dark are here because Android picks a
 * different accent for each.
 */
class DynamicColorGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun taskListWithTheSystemAccent() = paparazzi.snapshot { UglyScenarios.Tasks(dynamic = true) }

    @Test
    fun taskListWithTheSystemAccentInTheDark() =
        paparazzi.snapshot { UglyScenarios.Tasks(light = false, dynamic = true) }

    @Test
    fun peopleWithTheSystemAccent() = paparazzi.snapshot { UglyScenarios.People(dynamic = true) }
}
