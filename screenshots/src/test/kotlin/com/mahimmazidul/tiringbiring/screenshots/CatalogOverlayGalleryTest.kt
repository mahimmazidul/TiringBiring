@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * The states that put something over the screen: the habit sheet, the composer, the repeat picker,
 * the calendar, the board's drawers, the person editor and the task editor.
 *
 * They are separated from the rest of the catalogue because a sheet is a dialog window, and one
 * dialog that refuses to compose should cost nine pictures rather than ninety. Everything here is
 * the shipping sheet over the shipping screen, which is the only way to see whether the sheet's own
 * padding and the screen's content agree.
 */
class CatalogOverlayGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun dark_dashboard_habits_sheet() = paparazzi.snapshot { CatalogScene.Render("dashboard.habits_sheet", light = false) }
    @Test
    fun dark_tasks_board_add_task_sheet() = paparazzi.snapshot { CatalogScene.Render("tasks_board.add_task_sheet", light = false) }
    @Test
    fun dark_tasks_board_edit_task_sheet() = paparazzi.snapshot { CatalogScene.Render("tasks_board.edit_task_sheet", light = false) }
    @Test
    fun dark_tasks_board_calendar_picker_sheet() = paparazzi.snapshot { CatalogScene.Render("tasks_board.calendar_picker_sheet", light = false) }
    @Test
    fun dark_tasks_board_board_manage_sheet() = paparazzi.snapshot { CatalogScene.Render("tasks_board.board_manage_sheet", light = false) }
    @Test
    fun dark_people_editor_add_sheet() = paparazzi.snapshot { CatalogScene.Render("people.editor_add_sheet", light = false) }
    @Test
    fun dark_people_editor_edit_sheet() = paparazzi.snapshot { CatalogScene.Render("people.editor_edit_sheet", light = false) }
    @Test
    fun dark_person_detail_edit_sheet() = paparazzi.snapshot { CatalogScene.Render("person_detail.edit_sheet", light = false) }
    @Test
    fun dark_task_detail_edit_sheet() = paparazzi.snapshot { CatalogScene.Render("task_detail.edit_sheet", light = false) }

    @Test
    fun light_dashboard_habits_sheet() = paparazzi.snapshot { CatalogScene.Render("dashboard.habits_sheet", light = true) }
    @Test
    fun light_tasks_board_add_task_sheet() = paparazzi.snapshot { CatalogScene.Render("tasks_board.add_task_sheet", light = true) }
    @Test
    fun light_tasks_board_edit_task_sheet() = paparazzi.snapshot { CatalogScene.Render("tasks_board.edit_task_sheet", light = true) }
    @Test
    fun light_tasks_board_calendar_picker_sheet() = paparazzi.snapshot { CatalogScene.Render("tasks_board.calendar_picker_sheet", light = true) }
    @Test
    fun light_tasks_board_board_manage_sheet() = paparazzi.snapshot { CatalogScene.Render("tasks_board.board_manage_sheet", light = true) }
    @Test
    fun light_people_editor_add_sheet() = paparazzi.snapshot { CatalogScene.Render("people.editor_add_sheet", light = true) }
    @Test
    fun light_people_editor_edit_sheet() = paparazzi.snapshot { CatalogScene.Render("people.editor_edit_sheet", light = true) }
    @Test
    fun light_person_detail_edit_sheet() = paparazzi.snapshot { CatalogScene.Render("person_detail.edit_sheet", light = true) }
    @Test
    fun light_task_detail_edit_sheet() = paparazzi.snapshot { CatalogScene.Render("task_detail.edit_sheet", light = true) }
}
