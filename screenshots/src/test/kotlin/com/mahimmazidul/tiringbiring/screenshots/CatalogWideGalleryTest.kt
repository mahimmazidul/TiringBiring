@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * 840dp, the expanded window a tablet or a folded-out phone reports: the rail with the most room
 * beside it, and the width where a two-column grid either earns its columns or looks empty.
 */
class CatalogWideGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidth = 2_310, screenHeight = 3_256))

    @Test
    fun w840_dashboard_ready_populated() = paparazzi.snapshot {
        CatalogScene.RenderInShell("dashboard.ready_populated", light = false)
    }
    @Test
    fun w840_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.RenderInShell("tasks_board.populated", light = false)
    }
    @Test
    fun w840_timers_pomodoro_focus_running() = paparazzi.snapshot {
        CatalogScene.RenderInShell("timers.pomodoro_focus_running", light = false)
    }
    @Test
    fun w840_people_populated() = paparazzi.snapshot {
        CatalogScene.RenderInShell("people.populated", light = false)
    }
    @Test
    fun w840_quotes_daily_and_library() = paparazzi.snapshot {
        CatalogScene.RenderInShell("quotes.daily_and_library", light = false)
    }
    @Test
    fun w840_reminders_populated_with_preview() = paparazzi.snapshot {
        CatalogScene.RenderInShell("reminders.populated_with_preview", light = false)
    }
}
