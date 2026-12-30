package com.mahimmazidul.tiringbiring.screenshots

import androidx.compose.ui.unit.LayoutDirection
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * The app is written in English but read by people whose phones are not, so every screen has to
 * survive being mirrored: the leading edge becomes the right edge, the swipe reveals from the other
 * side, and the undo bar's button swaps places with its text. Three screens, one reading direction
 * they were not drawn in.
 */
class RtlGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun taskListMirrors() = paparazzi.snapshot {
        UglyScenarios.WithDirection(LayoutDirection.Rtl) { UglyScenarios.Tasks() }
    }

    @Test
    fun peopleMirror() = paparazzi.snapshot {
        UglyScenarios.WithDirection(LayoutDirection.Rtl) { UglyScenarios.People() }
    }

    @Test
    fun detailMirrors() = paparazzi.snapshot {
        UglyScenarios.WithDirection(LayoutDirection.Rtl) { UglyScenarios.Detail() }
    }
}
