@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.screenshots

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Rule
import org.junit.Test

/**
 * The whole catalogue on a phone: every screen and every state it can be in, in the paper palette
 * both ways round.
 *
 * These are not assertions — a rendered pixel is for a person to look at, and the two mistakes this
 * release were found by looking at them: a chrome bar holding nothing above every screen, and a
 * moment composer asking "what happened?" about a day that has not happened yet. What the class
 * buys is that `visual_check.yml` can stop saying "needed": every capture it counts has a test
 * behind it, so the report cannot promise more than it renders.
 *
 * The states that open a bottom sheet live in [CatalogOverlayGalleryTest], because a sheet is a
 * dialog window and a crash there would have taken the other eighty pictures with it.
 */
class CatalogPhoneGalleryTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun dark_dashboard_loading() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.loading", light = false)
    }
    @Test
    fun dark_dashboard_ready_populated() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.ready_populated", light = false)
    }
    @Test
    fun dark_dashboard_ready_empty() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.ready_empty", light = false)
    }
    @Test
    fun dark_dashboard_birthday_and_anniversary() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.birthday_and_anniversary", light = false)
    }
    @Test
    fun dark_dashboard_quick_add_speed_dial() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.quick_add_speed_dial", light = false)
    }
    @Test
    fun dark_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.populated", light = false)
    }
    @Test
    fun dark_tasks_board_empty() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.empty", light = false)
    }
    @Test
    fun dark_tasks_board_tag_filtered() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.tag_filtered", light = false)
    }
    @Test
    fun dark_tasks_board_bulk_selecting() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.bulk_selecting", light = false)
    }
    @Test
    fun dark_tasks_board_pending_undo() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.pending_undo", light = false)
    }
    @Test
    fun dark_tasks_board_repeat_picker() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.repeat_picker", light = false)
    }
    @Test
    fun dark_tasks_calendar_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_calendar.populated", light = false)
    }
    @Test
    fun dark_tasks_calendar_empty() = paparazzi.snapshot {
        CatalogScene.Render("tasks_calendar.empty", light = false)
    }
    @Test
    fun dark_tasks_week_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_week.populated", light = false)
    }
    @Test
    fun dark_tasks_week_empty() = paparazzi.snapshot {
        CatalogScene.Render("tasks_week.empty", light = false)
    }
    @Test
    fun dark_tasks_done_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_done.populated", light = false)
    }
    @Test
    fun dark_tasks_done_empty() = paparazzi.snapshot {
        CatalogScene.Render("tasks_done.empty", light = false)
    }
    @Test
    fun dark_task_detail_ready_with_media() = paparazzi.snapshot {
        CatalogScene.Render("task_detail.ready_with_media", light = false)
    }
    @Test
    fun dark_task_detail_minimal() = paparazzi.snapshot {
        CatalogScene.Render("task_detail.minimal", light = false)
    }
    @Test
    fun dark_task_detail_loading() = paparazzi.snapshot {
        CatalogScene.Render("task_detail.loading", light = false)
    }
    @Test
    fun dark_timers_pomodoro_focus_running() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_focus_running", light = false)
    }
    @Test
    fun dark_timers_pomodoro_idle() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_idle", light = false)
    }
    @Test
    fun dark_timers_pomodoro_short_break() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_short_break", light = false)
    }
    @Test
    fun dark_timers_pomodoro_long_break() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_long_break", light = false)
    }
    @Test
    fun dark_timers_flow_mode() = paparazzi.snapshot {
        CatalogScene.Render("timers.flow_mode", light = false)
    }
    @Test
    fun dark_timers_flow_break_available() = paparazzi.snapshot {
        CatalogScene.Render("timers.flow_break_available", light = false)
    }
    @Test
    fun dark_timers_history_populated() = paparazzi.snapshot {
        CatalogScene.Render("timers.history_populated", light = false)
    }
    @Test
    fun dark_people_populated() = paparazzi.snapshot {
        CatalogScene.Render("people.populated", light = false)
    }
    @Test
    fun dark_people_empty() = paparazzi.snapshot {
        CatalogScene.Render("people.empty", light = false)
    }
    @Test
    fun dark_people_reach_out_overdue() = paparazzi.snapshot {
        CatalogScene.Render("people.reach_out_overdue", light = false)
    }
    @Test
    fun dark_people_archived_section() = paparazzi.snapshot {
        CatalogScene.Render("people.archived_section", light = false)
    }
    @Test
    fun dark_person_detail_with_moments() = paparazzi.snapshot {
        CatalogScene.Render("person_detail.with_moments", light = false)
    }
    @Test
    fun dark_person_detail_no_moments() = paparazzi.snapshot {
        CatalogScene.Render("person_detail.no_moments", light = false)
    }
    @Test
    fun dark_person_detail_moment_composer() = paparazzi.snapshot {
        CatalogScene.Render("person_detail.moment_composer", light = false)
    }
    @Test
    fun dark_quotes_daily_and_library() = paparazzi.snapshot {
        CatalogScene.Render("quotes.daily_and_library", light = false)
    }
    @Test
    fun dark_quotes_spotlight() = paparazzi.snapshot {
        CatalogScene.Render("quotes.spotlight", light = false)
    }
    @Test
    fun dark_quotes_search_and_favourites() = paparazzi.snapshot {
        CatalogScene.Render("quotes.search_and_favourites", light = false)
    }
    @Test
    fun dark_quotes_empty() = paparazzi.snapshot {
        CatalogScene.Render("quotes.empty", light = false)
    }
    @Test
    fun dark_quotes_share_image() = paparazzi.snapshot {
        CatalogScene.Render("quotes.share_image", light = false)
    }
    @Test
    fun light_quotes_share_image() = paparazzi.snapshot {
        CatalogScene.Render("quotes.share_image", light = true)
    }
    @Test
    fun dark_notes_populated() = paparazzi.snapshot {
        CatalogScene.Render("notes.populated", light = false)
    }
    @Test
    fun dark_notes_empty() = paparazzi.snapshot {
        CatalogScene.Render("notes.empty", light = false)
    }
    @Test
    fun dark_paste_preview() = paparazzi.snapshot {
        CatalogScene.Render("paste.preview", light = false)
    }
    @Test
    fun dark_paste_added() = paparazzi.snapshot {
        CatalogScene.Render("paste.added", light = false)
    }
    @Test
    fun dark_reminders_populated_with_preview() = paparazzi.snapshot {
        CatalogScene.Render("reminders.populated_with_preview", light = false)
    }
    @Test
    fun dark_reminders_empty() = paparazzi.snapshot {
        CatalogScene.Render("reminders.empty", light = false)
    }
    @Test
    fun dark_reminders_missed_sweep() = paparazzi.snapshot {
        CatalogScene.Render("reminders.missed_sweep", light = false)
    }
    @Test
    fun dark_shell_compact_mini_timer() = paparazzi.snapshot {
        CatalogScene.Render("shell.compact_mini_timer", light = false)
    }

    @Test
    fun light_dashboard_loading() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.loading", light = true)
    }
    @Test
    fun light_dashboard_ready_populated() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.ready_populated", light = true)
    }
    @Test
    fun light_dashboard_ready_empty() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.ready_empty", light = true)
    }
    @Test
    fun light_dashboard_birthday_and_anniversary() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.birthday_and_anniversary", light = true)
    }
    @Test
    fun light_dashboard_quick_add_speed_dial() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.quick_add_speed_dial", light = true)
    }
    @Test
    fun light_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.populated", light = true)
    }
    @Test
    fun light_tasks_board_empty() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.empty", light = true)
    }
    @Test
    fun light_tasks_board_tag_filtered() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.tag_filtered", light = true)
    }
    @Test
    fun light_tasks_board_bulk_selecting() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.bulk_selecting", light = true)
    }
    @Test
    fun light_tasks_board_pending_undo() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.pending_undo", light = true)
    }
    @Test
    fun light_tasks_board_repeat_picker() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.repeat_picker", light = true)
    }
    @Test
    fun light_tasks_calendar_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_calendar.populated", light = true)
    }
    @Test
    fun light_tasks_calendar_empty() = paparazzi.snapshot {
        CatalogScene.Render("tasks_calendar.empty", light = true)
    }
    @Test
    fun light_tasks_week_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_week.populated", light = true)
    }
    @Test
    fun light_tasks_week_empty() = paparazzi.snapshot {
        CatalogScene.Render("tasks_week.empty", light = true)
    }
    @Test
    fun light_tasks_done_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_done.populated", light = true)
    }
    @Test
    fun light_tasks_done_empty() = paparazzi.snapshot {
        CatalogScene.Render("tasks_done.empty", light = true)
    }
    @Test
    fun light_task_detail_ready_with_media() = paparazzi.snapshot {
        CatalogScene.Render("task_detail.ready_with_media", light = true)
    }
    @Test
    fun light_task_detail_minimal() = paparazzi.snapshot {
        CatalogScene.Render("task_detail.minimal", light = true)
    }
    @Test
    fun light_task_detail_loading() = paparazzi.snapshot {
        CatalogScene.Render("task_detail.loading", light = true)
    }
    @Test
    fun light_timers_pomodoro_focus_running() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_focus_running", light = true)
    }
    @Test
    fun light_timers_pomodoro_idle() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_idle", light = true)
    }
    @Test
    fun light_timers_pomodoro_short_break() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_short_break", light = true)
    }
    @Test
    fun light_timers_pomodoro_long_break() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_long_break", light = true)
    }
    @Test
    fun light_timers_flow_mode() = paparazzi.snapshot {
        CatalogScene.Render("timers.flow_mode", light = true)
    }
    @Test
    fun light_timers_flow_break_available() = paparazzi.snapshot {
        CatalogScene.Render("timers.flow_break_available", light = true)
    }
    @Test
    fun light_timers_history_populated() = paparazzi.snapshot {
        CatalogScene.Render("timers.history_populated", light = true)
    }
    @Test
    fun light_people_populated() = paparazzi.snapshot {
        CatalogScene.Render("people.populated", light = true)
    }
    @Test
    fun light_people_empty() = paparazzi.snapshot {
        CatalogScene.Render("people.empty", light = true)
    }
    @Test
    fun light_people_reach_out_overdue() = paparazzi.snapshot {
        CatalogScene.Render("people.reach_out_overdue", light = true)
    }
    @Test
    fun light_people_archived_section() = paparazzi.snapshot {
        CatalogScene.Render("people.archived_section", light = true)
    }
    @Test
    fun light_person_detail_with_moments() = paparazzi.snapshot {
        CatalogScene.Render("person_detail.with_moments", light = true)
    }
    @Test
    fun light_person_detail_no_moments() = paparazzi.snapshot {
        CatalogScene.Render("person_detail.no_moments", light = true)
    }
    @Test
    fun light_person_detail_moment_composer() = paparazzi.snapshot {
        CatalogScene.Render("person_detail.moment_composer", light = true)
    }
    @Test
    fun light_quotes_daily_and_library() = paparazzi.snapshot {
        CatalogScene.Render("quotes.daily_and_library", light = true)
    }
    @Test
    fun light_quotes_spotlight() = paparazzi.snapshot {
        CatalogScene.Render("quotes.spotlight", light = true)
    }
    @Test
    fun light_quotes_search_and_favourites() = paparazzi.snapshot {
        CatalogScene.Render("quotes.search_and_favourites", light = true)
    }
    @Test
    fun light_quotes_empty() = paparazzi.snapshot {
        CatalogScene.Render("quotes.empty", light = true)
    }
    @Test
    fun light_notes_populated() = paparazzi.snapshot {
        CatalogScene.Render("notes.populated", light = true)
    }
    @Test
    fun light_notes_empty() = paparazzi.snapshot {
        CatalogScene.Render("notes.empty", light = true)
    }
    @Test
    fun light_paste_preview() = paparazzi.snapshot {
        CatalogScene.Render("paste.preview", light = true)
    }
    @Test
    fun light_paste_added() = paparazzi.snapshot {
        CatalogScene.Render("paste.added", light = true)
    }
    @Test
    fun light_reminders_populated_with_preview() = paparazzi.snapshot {
        CatalogScene.Render("reminders.populated_with_preview", light = true)
    }
    @Test
    fun light_reminders_empty() = paparazzi.snapshot {
        CatalogScene.Render("reminders.empty", light = true)
    }
    @Test
    fun light_reminders_missed_sweep() = paparazzi.snapshot {
        CatalogScene.Render("reminders.missed_sweep", light = true)
    }
    @Test
    fun light_shell_compact_mini_timer() = paparazzi.snapshot {
        CatalogScene.Render("shell.compact_mini_timer", light = true)
    }

    @Test
    fun monoDark_dashboard_ready_populated() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.ready_populated", light = false, monochrome = true)
    }
    @Test
    fun monoDark_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.populated", light = false, monochrome = true)
    }
    @Test
    fun monoDark_timers_pomodoro_focus_running() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_focus_running", light = false, monochrome = true)
    }
    @Test
    fun monoDark_people_populated() = paparazzi.snapshot {
        CatalogScene.Render("people.populated", light = false, monochrome = true)
    }
    @Test
    fun monoDark_quotes_daily_and_library() = paparazzi.snapshot {
        CatalogScene.Render("quotes.daily_and_library", light = false, monochrome = true)
    }
    @Test
    fun monoDark_reminders_populated_with_preview() = paparazzi.snapshot {
        CatalogScene.Render("reminders.populated_with_preview", light = false, monochrome = true)
    }
    @Test
    fun monoLight_dashboard_ready_populated() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.ready_populated", light = true, monochrome = true)
    }
    @Test
    fun monoLight_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.populated", light = true, monochrome = true)
    }
    @Test
    fun monoLight_timers_pomodoro_focus_running() = paparazzi.snapshot {
        CatalogScene.Render("timers.pomodoro_focus_running", light = true, monochrome = true)
    }
    @Test
    fun monoLight_people_populated() = paparazzi.snapshot {
        CatalogScene.Render("people.populated", light = true, monochrome = true)
    }
    @Test
    fun monoLight_quotes_daily_and_library() = paparazzi.snapshot {
        CatalogScene.Render("quotes.daily_and_library", light = true, monochrome = true)
    }
    @Test
    fun monoLight_reminders_populated_with_preview() = paparazzi.snapshot {
        CatalogScene.Render("reminders.populated_with_preview", light = true, monochrome = true)
    }

    @Test
    fun dynamicDark_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.populated", light = false, dynamic = true)
    }
    @Test
    fun dynamicDark_people_populated() = paparazzi.snapshot {
        CatalogScene.Render("people.populated", light = false, dynamic = true)
    }
    @Test
    fun dynamicDark_dashboard_ready_populated() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.ready_populated", light = false, dynamic = true)
    }
    @Test
    fun dynamicLight_tasks_board_populated() = paparazzi.snapshot {
        CatalogScene.Render("tasks_board.populated", light = true, dynamic = true)
    }
    @Test
    fun dynamicLight_people_populated() = paparazzi.snapshot {
        CatalogScene.Render("people.populated", light = true, dynamic = true)
    }
    @Test
    fun dynamicLight_dashboard_ready_populated() = paparazzi.snapshot {
        CatalogScene.Render("dashboard.ready_populated", light = true, dynamic = true)
    }
}
