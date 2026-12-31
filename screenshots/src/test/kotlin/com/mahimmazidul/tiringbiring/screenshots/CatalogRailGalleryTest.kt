@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * 600dp, where the floating bar gives way to a drawn rail — the width the app switches layout at,
 * which no screenshot had ever rendered. At 440dpi, 600dp is 1,732 pixels.
 */
class CatalogRailGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidth = 1_650, screenHeight = 2_640))

    @Test
    fun w600_dashboard_ready_populated() = paparazzi.snapshot {
        CatalogScene.RenderInShell("dashboard.ready_populated", light = false)
    }
    @Test
    fun w600_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.RenderInShell("tasks_board.populated", light = false)
    }
    @Test
    fun w600_timers_pomodoro_focus_running() = paparazzi.snapshot {
        CatalogScene.RenderInShell("timers.pomodoro_focus_running", light = false)
    }
    @Test
    fun w600_people_populated() = paparazzi.snapshot {
        CatalogScene.RenderInShell("people.populated", light = false)
    }
    @Test
    fun w600_quotes_daily_and_library() = paparazzi.snapshot {
        CatalogScene.RenderInShell("quotes.daily_and_library", light = false)
    }
    @Test
    fun w600_reminders_populated_with_preview() = paparazzi.snapshot {
        CatalogScene.RenderInShell("reminders.populated_with_preview", light = false)
    }
}
