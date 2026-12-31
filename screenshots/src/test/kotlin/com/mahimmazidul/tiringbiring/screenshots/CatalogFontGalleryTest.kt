@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * The accessibility setting at 150%: the size where a row either wraps or clips, and short of the
 * double-size renders that already exist, so the pair brackets the damage.
 */
class CatalogFontGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(fontScale = 1.5f))

    @Test
    fun f15_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.populated", light = false)
    }
    @Test
    fun f15_people_populated() = paparazzi.snapshot {
        CatalogScene.Render("people.populated", light = false)
    }
    @Test
    fun f15_task_detail_ready_with_media() = paparazzi.snapshot {
        CatalogScene.Render("task_detail.ready_with_media", light = false)
    }
}
