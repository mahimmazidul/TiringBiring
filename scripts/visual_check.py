from __future__ import annotations

import hashlib
import json
import random
import struct
import sys
from datetime import datetime, timedelta, timezone
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parent.parent
MANIFEST = ROOT / "visual_check.yml"
REPORT = ROOT / "visual_check.md"
DATA = ROOT / "visual_check/data/sample_data.json"
IMAGES = ROOT / "screenshots/src/test/snapshots/images"
# Settings, Licences and onboarding live in the application module, which no feature module can
# depend on — so their pictures are recorded from there.
APP_IMAGES = ROOT / "app/src/test/snapshots/images"
STAGED = ROOT / "visual_check/screenshots"
DOCS = ROOT / "docs/screenshots"
SEED = 20261225
REFERENCE_NOW = datetime(2026, 12, 25, 9, 0, tzinfo=timezone.utc)

STATES: list[tuple[str, str, str]] = [
    ("dashboard", "loading", "DashboardUiState.Loading shimmer"),
    ("dashboard", "ready_populated", "Ready: tasks, quote, habits, birthday, focus total"),
    ("dashboard", "ready_empty", "Ready with no tasks, habits, birthdays or reminders"),
    ("dashboard", "birthday_and_anniversary", "Ready with a birthday today and a coming anniversary"),
    ("dashboard", "quick_add_speed_dial", "QuickAddSpeedDial expanded"),
    ("tasks_board", "populated", "BOARD with projects, tags, priorities, repeats and spent time"),
    ("tasks_board", "empty", "BOARD with the dashed empty state"),
    ("tasks_board", "tag_filtered", "BOARD narrowed to one tag"),
    ("tasks_board", "bulk_selecting", "Picking mode with a selection and the bulk action bar"),
    ("tasks_board", "pending_undo", "Delete undo bar above the list"),
    ("tasks_board", "repeat_picker", "RepeatPicker: daily, every N days, weekdays, cycle"),
    ("tasks_calendar", "populated", "CALENDAR with a dotted month and the next two weeks"),
    ("tasks_calendar", "empty", "CALENDAR with no dated tasks"),
    ("tasks_week", "populated", "WEEK with repeating rows and empty days"),
    ("tasks_week", "empty", "WEEK with nothing on any day"),
    ("tasks_done", "populated", "DONE grouped under Today / Yesterday / date, weekly count"),
    ("tasks_done", "empty", "DONE with no history"),
    ("task_detail", "ready_with_media", "Ready with description, attachments and voice notes"),
    ("task_detail", "minimal", "Ready: title only"),
    ("task_detail", "loading", "TaskDetailUiState.Loading"),
    ("timers", "pomodoro_focus_running", "POMODORO / FOCUS running, mini timer in the shell"),
    ("timers", "pomodoro_idle", "POMODORO idle, 25/5 profile"),
    ("timers", "pomodoro_short_break", "SHORT_BREAK with 50/10 profile"),
    ("timers", "pomodoro_long_break", "LONG_BREAK with 90/20 profile"),
    ("timers", "flow_mode", "FLOW counting up with a break budget"),
    ("timers", "flow_break_available", "FLOW with a payable break ready"),
    ("timers", "history_populated", "Session history and a chosen focus task"),
    ("people", "populated", "Grid with monograms, photos and cadence"),
    ("people", "empty", "No people yet"),
    ("people", "reach_out_overdue", "Reach-out row years late, no cadence / never contacted"),
    ("people", "archived_section", "Put away section with a Put back action"),
    ("person_detail", "with_moments", "Timeline of moments, birthday and reminder scheduled"),
    ("person_detail", "no_moments", "Empty timeline"),
    ("person_detail", "moment_composer", "MomentComposer open"),
    ("quotes", "daily_and_library", "Daily card, library and category filter"),
    ("quotes", "spotlight", "Quote spotlight from Surprise me"),
    ("quotes", "search_and_favourites", "Search query with Favourites only on"),
    ("quotes", "empty", "No quotes match / empty library"),
    ("quotes", "share_image", "QuoteShareImage rendered for sharing"),
    ("reminders", "populated_with_preview", "Smart input preview, upcoming and missed sweep"),
    ("reminders", "empty", "Dashed empty state"),
    ("reminders", "missed_sweep", "Missed tasks list without an input preview"),
    ("settings", "populated", "Name, theme, dynamic colour, mono, quote hour, cadence, backup"),
    ("settings", "message_banner", "Export/import/seed result message shown"),
    ("notes", "populated", "Today's lines, with the days before them underneath"),
    ("notes", "empty", "Nothing written yet, and the field waiting for the first line"),
    ("paste", "preview", "A routine pasted, parsed into rows of subject, day and time"),
    ("paste", "added", "What the importer reports after writing the tasks"),
    ("licences", "default", "Bundled font and library licences"),
    ("onboarding", "welcome", "Page 1 — name"),
    ("onboarding", "permission_allowed", "Page 2 — notifications already on"),
    ("onboarding", "permission_undecided", "Page 2 — Allow notifications (never asked)"),
    ("onboarding", "permission_denied", "Page 2 — Open notification settings (refused twice)"),
    ("onboarding", "purpose", "Page 3 — purpose"),
    ("shell", "compact_mini_timer", "Compact bottom bar + MiniTimer mid-session"),
]

assert len(STATES) == 55
assert len({(s, t) for s, t, _ in STATES}) == len(STATES)

DESCRIPTIONS = {f"{s}.{t}": d for s, t, d in STATES}
SURFACE_ORDER = [s for s, _, _ in STATES]
SURFACE_LABELS = {
    "dashboard": "Dashboard",
    "tasks_board": "Tasks Board",
    "tasks_calendar": "Tasks Calendar",
    "tasks_week": "Tasks Week",
    "tasks_done": "Tasks Done",
    "task_detail": "Task Detail",
    "timers": "Focus Timers",
    "people": "People",
    "person_detail": "Person Detail",
    "quotes": "Quotes",
    "reminders": "Reminders",
    "notes": "Notes",
    "paste": "Paste a routine",
    "settings": "Settings",
    "licences": "Licences",
    "onboarding": "Onboarding",
    "shell": "Shell and Adaptive Navigation",
    "hostile_tasks": "Edge Hostile Tasks",
    "hostile_people": "Edge Hostile People",
    "hostile_task_detail_voice": "Edge Task Detail with Voice Notes",
    "hostile_empty_states": "Edge Empty States",
}

CORE_DARK_EXISTING = {
    "dashboard.loading": "CatalogPhoneGalleryTest.dark_dashboard_loading",
    "dashboard.ready_populated": "CatalogPhoneGalleryTest.dark_dashboard_ready_populated",
    "dashboard.ready_empty": "CatalogPhoneGalleryTest.dark_dashboard_ready_empty",
    "dashboard.habits_sheet": "CatalogOverlayGalleryTest.dark_dashboard_habits_sheet",
    "dashboard.quick_add_speed_dial": "CatalogPhoneGalleryTest.dark_dashboard_quick_add_speed_dial",
    "tasks_board.populated": "CatalogPhoneGalleryTest.dark_tasks_board_populated",
    "tasks_board.empty": "CatalogPhoneGalleryTest.dark_tasks_board_empty",
    "tasks_board.tag_filtered": "CatalogPhoneGalleryTest.dark_tasks_board_tag_filtered",
    "tasks_board.bulk_selecting": "CatalogPhoneGalleryTest.dark_tasks_board_bulk_selecting",
    "tasks_board.pending_undo": "CatalogPhoneGalleryTest.dark_tasks_board_pending_undo",
    "tasks_board.add_task_sheet": "CatalogOverlayGalleryTest.dark_tasks_board_add_task_sheet",
    "tasks_board.edit_task_sheet": "CatalogOverlayGalleryTest.dark_tasks_board_edit_task_sheet",
    "tasks_board.repeat_picker": "CatalogPhoneGalleryTest.dark_tasks_board_repeat_picker",
    "tasks_board.calendar_picker_sheet": "CatalogOverlayGalleryTest.dark_tasks_board_calendar_picker_sheet",
    "tasks_board.board_manage_sheet": "CatalogOverlayGalleryTest.dark_tasks_board_board_manage_sheet",
    "tasks_calendar.populated": "CatalogPhoneGalleryTest.dark_tasks_calendar_populated",
    "tasks_calendar.empty": "CatalogPhoneGalleryTest.dark_tasks_calendar_empty",
    "tasks_week.populated": "CatalogPhoneGalleryTest.dark_tasks_week_populated",
    "tasks_week.empty": "CatalogPhoneGalleryTest.dark_tasks_week_empty",
    "tasks_done.populated": "CatalogPhoneGalleryTest.dark_tasks_done_populated",
    "tasks_done.empty": "CatalogPhoneGalleryTest.dark_tasks_done_empty",
    "task_detail.ready_with_media": "CatalogPhoneGalleryTest.dark_task_detail_ready_with_media",
    "task_detail.minimal": "CatalogPhoneGalleryTest.dark_task_detail_minimal",
    "task_detail.loading": "CatalogPhoneGalleryTest.dark_task_detail_loading",
    "task_detail.edit_sheet": "CatalogOverlayGalleryTest.dark_task_detail_edit_sheet",
    "timers.pomodoro_focus_running": "CatalogPhoneGalleryTest.dark_timers_pomodoro_focus_running",
    "timers.pomodoro_idle": "CatalogPhoneGalleryTest.dark_timers_pomodoro_idle",
    "timers.pomodoro_short_break": "CatalogPhoneGalleryTest.dark_timers_pomodoro_short_break",
    "timers.pomodoro_long_break": "CatalogPhoneGalleryTest.dark_timers_pomodoro_long_break",
    "timers.flow_mode": "CatalogPhoneGalleryTest.dark_timers_flow_mode",
    "timers.flow_break_available": "CatalogPhoneGalleryTest.dark_timers_flow_break_available",
    "timers.history_populated": "CatalogPhoneGalleryTest.dark_timers_history_populated",
    "people.populated": "CatalogPhoneGalleryTest.dark_people_populated",
    "people.empty": "CatalogPhoneGalleryTest.dark_people_empty",
    "people.reach_out_overdue": "CatalogPhoneGalleryTest.dark_people_reach_out_overdue",
    "people.archived_section": "CatalogPhoneGalleryTest.dark_people_archived_section",
    "people.editor_add_sheet": "CatalogOverlayGalleryTest.dark_people_editor_add_sheet",
    "people.editor_edit_sheet": "CatalogOverlayGalleryTest.dark_people_editor_edit_sheet",
    "person_detail.with_moments": "CatalogPhoneGalleryTest.dark_person_detail_with_moments",
    "person_detail.no_moments": "CatalogPhoneGalleryTest.dark_person_detail_no_moments",
    "person_detail.moment_composer": "CatalogPhoneGalleryTest.dark_person_detail_moment_composer",
    "person_detail.edit_sheet": "CatalogOverlayGalleryTest.dark_person_detail_edit_sheet",
    "quotes.daily_and_library": "CatalogPhoneGalleryTest.dark_quotes_daily_and_library",
    "quotes.spotlight": "CatalogPhoneGalleryTest.dark_quotes_spotlight",
    "quotes.search_and_favourites": "CatalogPhoneGalleryTest.dark_quotes_search_and_favourites",
    "quotes.empty": "CatalogPhoneGalleryTest.dark_quotes_empty",
    "quotes.share_image": "CatalogPhoneGalleryTest.dark_quotes_share_image",
    "settings.populated": "AppCatalogGalleryTest.dark_settings_populated",
    "settings.message_banner": "AppCatalogGalleryTest.dark_settings_message_banner",
    "notes.populated": "CatalogPhoneGalleryTest.dark_notes_populated",
    "notes.empty": "CatalogPhoneGalleryTest.dark_notes_empty",
    "paste.preview": "CatalogPhoneGalleryTest.dark_paste_preview",
    "paste.added": "CatalogPhoneGalleryTest.dark_paste_added",
    "licences.default": "AppCatalogGalleryTest.dark_licences_default",
    "onboarding.welcome": "AppCatalogGalleryTest.dark_onboarding_welcome",
    "onboarding.permission_allowed": "AppCatalogGalleryTest.dark_onboarding_permission_allowed",
    "onboarding.permission_undecided": "AppCatalogGalleryTest.dark_onboarding_permission_undecided",
    "onboarding.permission_denied": "AppCatalogGalleryTest.dark_onboarding_permission_denied",
    "onboarding.purpose": "AppCatalogGalleryTest.dark_onboarding_purpose",
    "reminders.populated_with_preview": "CatalogPhoneGalleryTest.dark_reminders_populated_with_preview",
    "reminders.empty": "CatalogPhoneGalleryTest.dark_reminders_empty",
    "reminders.missed_sweep": "CatalogPhoneGalleryTest.dark_reminders_missed_sweep",
    "shell.compact_mini_timer": "CatalogPhoneGalleryTest.dark_shell_compact_mini_timer",
    "shell.medium_rail": "CatalogPhoneGalleryTest.dark_shell_medium_rail",
    "shell.expanded_rail": "CatalogPhoneGalleryTest.dark_shell_expanded_rail",
}
CORE_LIGHT_EXISTING = {
    "dashboard.loading": "CatalogPhoneGalleryTest.light_dashboard_loading",
    "dashboard.ready_populated": "CatalogPhoneGalleryTest.light_dashboard_ready_populated",
    "dashboard.ready_empty": "CatalogPhoneGalleryTest.light_dashboard_ready_empty",
    "dashboard.habits_sheet": "CatalogOverlayGalleryTest.light_dashboard_habits_sheet",
    "dashboard.quick_add_speed_dial": "CatalogPhoneGalleryTest.light_dashboard_quick_add_speed_dial",
    "tasks_board.populated": "CatalogPhoneGalleryTest.light_tasks_board_populated",
    "tasks_board.empty": "CatalogPhoneGalleryTest.light_tasks_board_empty",
    "tasks_board.tag_filtered": "CatalogPhoneGalleryTest.light_tasks_board_tag_filtered",
    "tasks_board.bulk_selecting": "CatalogPhoneGalleryTest.light_tasks_board_bulk_selecting",
    "tasks_board.pending_undo": "CatalogPhoneGalleryTest.light_tasks_board_pending_undo",
    "tasks_board.add_task_sheet": "CatalogOverlayGalleryTest.light_tasks_board_add_task_sheet",
    "tasks_board.edit_task_sheet": "CatalogOverlayGalleryTest.light_tasks_board_edit_task_sheet",
    "tasks_board.repeat_picker": "CatalogPhoneGalleryTest.light_tasks_board_repeat_picker",
    "tasks_board.calendar_picker_sheet": "CatalogOverlayGalleryTest.light_tasks_board_calendar_picker_sheet",
    "tasks_board.board_manage_sheet": "CatalogOverlayGalleryTest.light_tasks_board_board_manage_sheet",
    "tasks_calendar.populated": "CatalogPhoneGalleryTest.light_tasks_calendar_populated",
    "tasks_calendar.empty": "CatalogPhoneGalleryTest.light_tasks_calendar_empty",
    "tasks_week.populated": "CatalogPhoneGalleryTest.light_tasks_week_populated",
    "tasks_week.empty": "CatalogPhoneGalleryTest.light_tasks_week_empty",
    "tasks_done.populated": "CatalogPhoneGalleryTest.light_tasks_done_populated",
    "tasks_done.empty": "CatalogPhoneGalleryTest.light_tasks_done_empty",
    "task_detail.ready_with_media": "CatalogPhoneGalleryTest.light_task_detail_ready_with_media",
    "task_detail.minimal": "CatalogPhoneGalleryTest.light_task_detail_minimal",
    "task_detail.loading": "CatalogPhoneGalleryTest.light_task_detail_loading",
    "task_detail.edit_sheet": "CatalogOverlayGalleryTest.light_task_detail_edit_sheet",
    "timers.pomodoro_focus_running": "CatalogPhoneGalleryTest.light_timers_pomodoro_focus_running",
    "timers.pomodoro_idle": "CatalogPhoneGalleryTest.light_timers_pomodoro_idle",
    "timers.pomodoro_short_break": "CatalogPhoneGalleryTest.light_timers_pomodoro_short_break",
    "timers.pomodoro_long_break": "CatalogPhoneGalleryTest.light_timers_pomodoro_long_break",
    "timers.flow_mode": "CatalogPhoneGalleryTest.light_timers_flow_mode",
    "timers.flow_break_available": "CatalogPhoneGalleryTest.light_timers_flow_break_available",
    "timers.history_populated": "CatalogPhoneGalleryTest.light_timers_history_populated",
    "people.populated": "CatalogPhoneGalleryTest.light_people_populated",
    "people.empty": "CatalogPhoneGalleryTest.light_people_empty",
    "people.reach_out_overdue": "CatalogPhoneGalleryTest.light_people_reach_out_overdue",
    "people.archived_section": "CatalogPhoneGalleryTest.light_people_archived_section",
    "people.editor_add_sheet": "CatalogOverlayGalleryTest.light_people_editor_add_sheet",
    "people.editor_edit_sheet": "CatalogOverlayGalleryTest.light_people_editor_edit_sheet",
    "person_detail.with_moments": "CatalogPhoneGalleryTest.light_person_detail_with_moments",
    "person_detail.no_moments": "CatalogPhoneGalleryTest.light_person_detail_no_moments",
    "person_detail.moment_composer": "CatalogPhoneGalleryTest.light_person_detail_moment_composer",
    "person_detail.edit_sheet": "CatalogOverlayGalleryTest.light_person_detail_edit_sheet",
    "quotes.daily_and_library": "CatalogPhoneGalleryTest.light_quotes_daily_and_library",
    "quotes.spotlight": "CatalogPhoneGalleryTest.light_quotes_spotlight",
    "quotes.search_and_favourites": "CatalogPhoneGalleryTest.light_quotes_search_and_favourites",
    "quotes.empty": "CatalogPhoneGalleryTest.light_quotes_empty",
    "quotes.share_image": "CatalogPhoneGalleryTest.light_quotes_share_image",
    "settings.populated": "AppCatalogGalleryTest.light_settings_populated",
    "settings.message_banner": "AppCatalogGalleryTest.light_settings_message_banner",
    "notes.populated": "CatalogPhoneGalleryTest.light_notes_populated",
    "notes.empty": "CatalogPhoneGalleryTest.light_notes_empty",
    "paste.preview": "CatalogPhoneGalleryTest.light_paste_preview",
    "paste.added": "CatalogPhoneGalleryTest.light_paste_added",
    "licences.default": "AppCatalogGalleryTest.light_licences_default",
    "onboarding.welcome": "AppCatalogGalleryTest.light_onboarding_welcome",
    "onboarding.permission_allowed": "AppCatalogGalleryTest.light_onboarding_permission_allowed",
    "onboarding.permission_undecided": "AppCatalogGalleryTest.light_onboarding_permission_undecided",
    "onboarding.permission_denied": "AppCatalogGalleryTest.light_onboarding_permission_denied",
    "onboarding.purpose": "AppCatalogGalleryTest.light_onboarding_purpose",
    "reminders.populated_with_preview": "CatalogPhoneGalleryTest.light_reminders_populated_with_preview",
    "reminders.empty": "CatalogPhoneGalleryTest.light_reminders_empty",
    "reminders.missed_sweep": "CatalogPhoneGalleryTest.light_reminders_missed_sweep",
    "shell.compact_mini_timer": "CatalogPhoneGalleryTest.light_shell_compact_mini_timer",
    "shell.medium_rail": "CatalogPhoneGalleryTest.light_shell_medium_rail",
    "shell.expanded_rail": "CatalogPhoneGalleryTest.light_shell_expanded_rail",
}
MONO_SURFACES = [
    "dashboard.ready_populated",
    "tasks_board.populated",
    "timers.pomodoro_focus_running",
    "people.populated",
    "quotes.daily_and_library",
    "reminders.populated_with_preview",
]
MONO_EXISTING = {
    ("dashboard.ready_populated", "dark"): "CatalogPhoneGalleryTest.monoDark_dashboard_ready_populated",
    ("dashboard.ready_populated", "light"): "CatalogPhoneGalleryTest.monoLight_dashboard_ready_populated",
    ("tasks_board.populated", "dark"): "CatalogPhoneGalleryTest.monoDark_tasks_board_populated",
    ("tasks_board.populated", "light"): "CatalogPhoneGalleryTest.monoLight_tasks_board_populated",
    ("timers.pomodoro_focus_running", "dark"): "CatalogPhoneGalleryTest.monoDark_timers_pomodoro_focus_running",
    ("timers.pomodoro_focus_running", "light"): "CatalogPhoneGalleryTest.monoLight_timers_pomodoro_focus_running",
    ("people.populated", "dark"): "CatalogPhoneGalleryTest.monoDark_people_populated",
    ("people.populated", "light"): "CatalogPhoneGalleryTest.monoLight_people_populated",
    ("quotes.daily_and_library", "dark"): "CatalogPhoneGalleryTest.monoDark_quotes_daily_and_library",
    ("quotes.daily_and_library", "light"): "CatalogPhoneGalleryTest.monoLight_quotes_daily_and_library",
    ("reminders.populated_with_preview", "dark"): "CatalogPhoneGalleryTest.monoDark_reminders_populated_with_preview",
    ("reminders.populated_with_preview", "light"): "CatalogPhoneGalleryTest.monoLight_reminders_populated_with_preview",
}
DYNAMIC_SURFACES = [
    "tasks_board.populated",
    "people.populated",
    "dashboard.ready_populated",
]
DYNAMIC_EXISTING = {
    ("tasks_board.populated", "dark"): "CatalogPhoneGalleryTest.dynamicDark_tasks_board_populated",
    ("tasks_board.populated", "light"): "CatalogPhoneGalleryTest.dynamicLight_tasks_board_populated",
    ("people.populated", "dark"): "CatalogPhoneGalleryTest.dynamicDark_people_populated",
    ("people.populated", "light"): "CatalogPhoneGalleryTest.dynamicLight_people_populated",
    ("dashboard.ready_populated", "dark"): "CatalogPhoneGalleryTest.dynamicDark_dashboard_ready_populated",
    ("dashboard.ready_populated", "light"): "CatalogPhoneGalleryTest.dynamicLight_dashboard_ready_populated",
}
DENSE_SURFACES = [
    "tasks_board.populated",
    "people.populated",
    "task_detail.ready_with_media",
]
FONT_150_EXISTING = {
    "tasks_board.populated": "CatalogFontGalleryTest.f15_tasks_board_populated",
    "people.populated": "CatalogFontGalleryTest.f15_people_populated",
    "task_detail.ready_with_media": "CatalogFontGalleryTest.f15_task_detail_ready_with_media",
}

FONT_200_EXISTING = {
    "tasks_board.populated": "LargeFontGalleryTest.taskListAtDoubleText",
    "people.populated": "LargeFontGalleryTest.peopleAtDoubleText",
    "task_detail.ready_with_media": "LargeFontGalleryTest.detailAtDoubleText",
}
NARROW_EXISTING = {
    "tasks_board.populated": "NarrowGalleryTest.taskListAt320dp",
    "people.populated": "NarrowGalleryTest.peopleAt320dp",
    "task_detail.ready_with_media": "NarrowGalleryTest.detailAt320dp",
}
RTL_EXISTING = {
    "tasks_board.populated": "RtlGalleryTest.taskListMirrors",
    "people.populated": "RtlGalleryTest.peopleMirror",
    "task_detail.ready_with_media": "RtlGalleryTest.detailMirrors",
}
HOSTILE_EXISTING = [
    ("hostile_tasks", "EdgeCaseGalleryTest.edgeTasks", "1.5x text, 130-char title, due 2022"),
    ("hostile_people", "EdgeCaseGalleryTest.edgePeople", "1.5x text, long name, 3,988 days late"),
    ("hostile_task_detail_voice", "EdgeCaseGalleryTest.edgeTaskDetailWithVoiceNotes", "1.5x text, two voice notes"),
    ("hostile_empty_states", "EdgeCaseGalleryTest.edgeEmptyStates", "light theme, empty reminders"),
]
TABLET_SURFACES = [
    "dashboard.ready_populated",
    "tasks_board.populated",
    "timers.pomodoro_focus_running",
    "people.populated",
    "quotes.daily_and_library",
    "reminders.populated_with_preview",
]
SHEET_DEVICE_STATES = [
    ("dashboard.habits_sheet", "HabitSheet"),
    ("tasks_board.add_task_sheet", "AddTaskSheet"),
    ("tasks_board.edit_task_sheet", "TaskEditSheet"),
    ("tasks_board.calendar_picker_sheet", "CalendarPickerSheet"),
    ("tasks_board.board_manage_sheet", "BoardManageSheet"),
    ("people.editor_add_sheet", "PersonEditorSheet (adding)"),
    ("people.editor_edit_sheet", "PersonEditorSheet (editing)"),
    ("person_detail.edit_sheet", "PersonEditorSheet over a person"),
    ("task_detail.edit_sheet", "TaskEditSheet over a task"),
]
DEVICE_ONLY = [
    ("widget.tall_with_tasks", "TodayTasksWidget 250x180dp, up to 4 open tasks (Glance RemoteViews)"),
    ("widget.tall_empty", "TodayTasksWidget 250x180dp, empty copy"),
    ("widget.short_with_tasks", "TodayTasksWidget 180x110dp, up to 4 open tasks"),
    ("widget.short_empty", "TodayTasksWidget 180x110dp, empty copy"),
    ("system.notification_permission_dialog", "Android 13+ runtime notification dialog"),
    ("system.notification_shade", "Timer / reminder / grouped missed-task notification"),
    ("system.snooze_from_notification", "Snooze action straight from the shade"),
    ("system.keyboard_sheets", "Sheets with the IME open (AddTaskSheet, PersonEditorSheet)"),
    ("system.exact_alarm", "Exact alarm firing + reboot / timezone reschedule"),
    ("system.microphone_permission", "RECORD_AUDIO grant and refusal, dictation, voice note"),
    ("system.photo_picker", "Avatar / attachment picker and decode failure"),
    ("system.undo_after_delete", "Timed undo bar expiry on a real device"),
    (
        "shell.splash_loading",
        "The first frame is the platform splash, held by setKeepOnScreenCondition until DataStore "
        "answers — there is no composable to render",
    ),
] + [
    # A ModalBottomSheet is a dialog window. Paparazzi composes the screen behind it and not the
    # sheet, so a "sheet open" render would be a picture of the ordinary screen wearing the name of
    # a state it does not show. They are listed here instead of being counted as rendered.
    (state, f"{sheet} open — a dialog window Paparazzi does not compose")
    for state, sheet in SHEET_DEVICE_STATES
]
LOCAL_IMAGES = {
    "core_dark/dashboard_ready_populated/dark": "dashboard.png",
    "core_light/dashboard_ready_populated/light": "dashboardLight.png",
    "monochrome/dashboard_ready_populated/dark-mono": "dashboardMono.png",
    "monochrome/dashboard_ready_populated/light-mono": "dashboardMonoLight.png",
    "core_dark/tasks_board_populated/dark": "tasks.png",
    "core_light/tasks_board_populated/light": "tasksLight.png",
    "monochrome/tasks_board_populated/dark-mono": "tasksMono.png",
    "monochrome/tasks_board_populated/light-mono": "tasksMonoLight.png",
    "core_dark/tasks_calendar_populated/dark": "tasksCalendar.png",
    "core_light/tasks_calendar_populated/light": "tasksCalendarLight.png",
    "core_dark/tasks_done_populated/dark": "tasksDone.png",
    "core_light/tasks_done_populated/light": "tasksDoneLight.png",
    "core_dark/timers_pomodoro_focus_running/dark": "timers.png",
    "core_light/timers_pomodoro_focus_running/light": "timersLight.png",
    "monochrome/timers_pomodoro_focus_running/dark-mono": "timersMono.png",
    "monochrome/timers_pomodoro_focus_running/light-mono": "timersMonoLight.png",
    "core_dark/people_populated/dark": "people.png",
    "core_light/people_populated/light": "peopleLight.png",
    "monochrome/people_populated/dark-mono": "peopleMono.png",
    "monochrome/people_populated/light-mono": "peopleMonoLight.png",
    "core_dark/quotes_daily_and_library/dark": "quotes.png",
    "core_dark/reminders_populated_with_preview/dark": "reminders.png",
    "core_dark/shell_compact_mini_timer/dark": "shell.png",
}
CONDITION_DEFAULTS = {
    "theme": "dark",
    "font_scale": 1.0,
    "width_dp": 393,
    "height_dp": 851,
    "direction": "ltr",
    "monochrome": False,
    "dynamic_color": False,
    "device": "Pixel 5",
}
GROUP_DESCRIPTIONS = {
    "core_dark": "Every catalogued screen/state in the dark paper palette, 1.0x text, 393dp phone",
    "core_light": "The same catalog in the light paper palette",
    "monochrome": "Six section-themed surfaces in monochrome, dark and light",
    "dynamic_color": "Platform accent in light and dark, contrast check",
    "font_150": "Accessibility 1.5x text on the three furniture-heavy screens",
    "font_200": "Accessibility 2.0x text on the same three screens",
    "narrow_320dp": "320dp (880px at 440dpi) phone width",
    "tall_phone": "393x1400dp — a phone taller than any real one, for the part of a page below the fold",
    "rtl": "Forced RTL layout direction on the same three screens",
    "hostile_data": "1.5x text with unbreakable URLs, German compounds, Arabic, long names, years-late dates, empty lists",
    "tablet_600dp": "600x960dp medium window — AdaptiveScaffold navigation rail",
    "tablet_840dp": "840x1184dp expanded window — AdaptiveScaffold navigation rail",
}


def capture(**kwargs) -> dict:
    entry = dict(CONDITION_DEFAULTS)
    entry.update(kwargs)
    suffix = f"{entry['theme']}"
    if entry["monochrome"]:
        suffix += "-mono"
    if entry["dynamic_color"]:
        suffix += "-dynamic"
    if entry["font_scale"] != 1.0:
        suffix += f"-f{entry['font_scale']:g}"
    if entry["width_dp"] != 393:
        suffix += f"-w{entry['width_dp']}"
    if entry["direction"] == "rtl":
        suffix += "-rtl"
    entry["id"] = f"{entry['group']}/{entry['state'].replace('.', '_')}/{suffix}"
    return entry


# States whose difference is below a normal phone's fold: they are photographed in `tall_phone`
# instead of at 393x851, where the two conditions would be the same picture.
TALL_PHONE_ONLY = {"dashboard.birthday_and_anniversary"}

TALL_PHONE_EXISTING = {
    ("dashboard.birthday_and_anniversary", "dark"):
        "CatalogTallPhoneGalleryTest.tall_dark_dashboard_birthday_and_anniversary",
    ("dashboard.birthday_and_anniversary", "light"):
        "CatalogTallPhoneGalleryTest.tall_light_dashboard_birthday_and_anniversary",
}


def build_captures() -> list[dict]:
    out: list[dict] = []
    for surface, state, _ in STATES:
        state_id = f"{surface}.{state}"
        if state_id in TALL_PHONE_ONLY:
            continue
        for theme, existing in (("dark", CORE_DARK_EXISTING), ("light", CORE_LIGHT_EXISTING)):
            test = existing.get(state_id)
            out.append(capture(
                group=f"core_{theme}",
                state=state_id,
                theme=theme,
                status="existing" if test else "needed",
                test=test,
            ))
    for (state_id, theme), test in TALL_PHONE_EXISTING.items():
        out.append(capture(
            group="tall_phone",
            state=state_id,
            theme=theme,
            width_dp=393,
            height_dp=1400,
            status="existing",
            test=test,
        ))
    for state_id in MONO_SURFACES:
        for theme in ("dark", "light"):
            test = MONO_EXISTING.get((state_id, theme))
            out.append(capture(
                group="monochrome",
                state=state_id,
                theme=theme,
                monochrome=True,
                status="existing" if test else "needed",
                test=test,
            ))
    for state_id in DYNAMIC_SURFACES:
        for theme in ("dark", "light"):
            test = DYNAMIC_EXISTING.get((state_id, theme))
            out.append(capture(
                group="dynamic_color",
                state=state_id,
                theme=theme,
                dynamic_color=True,
                status="existing" if test else "needed",
                test=test,
            ))
    for scale, group, existing in ((1.5, "font_150", FONT_150_EXISTING), (2.0, "font_200", FONT_200_EXISTING)):
        for state_id in DENSE_SURFACES:
            test = existing.get(state_id)
            out.append(capture(
                group=group,
                state=state_id,
                font_scale=scale,
                status="existing" if test else "needed",
                test=test,
            ))
    for state_id in DENSE_SURFACES:
        out.append(capture(
            group="narrow_320dp",
            state=state_id,
            width_dp=320,
            height_dp=647,
            status="existing",
            test=NARROW_EXISTING[state_id],
        ))
    for state_id in DENSE_SURFACES:
        out.append(capture(
            group="rtl",
            state=state_id,
            direction="rtl",
            status="existing",
            test=RTL_EXISTING[state_id],
        ))
    for state_id, test, note in HOSTILE_EXISTING:
        out.append(capture(
            group="hostile_data",
            state=state_id,
            theme="light" if state_id == "hostile_empty_states" else "dark",
            font_scale=1.5,
            status="existing",
            test=test,
            note=note,
        ))
    for width, gallery in ((600, "CatalogRailGalleryTest"), (840, "CatalogWideGalleryTest")):
        for state_id in TABLET_SURFACES:
            out.append(capture(
                group=f"tablet_{width}dp",
                state=state_id,
                width_dp=width,
                height_dp=960 if width == 600 else 1184,
                status="existing",
                test=f"{gallery}.w{width}_{state_id.replace('.', '_')}",
            ))
    return out


def build_manifest() -> dict:
    captures = build_captures()
    groups: dict[str, dict] = {}
    for c in captures:
        g = groups.setdefault(c["group"], {
            "description": "",
            "condition": {},
            "total": 0,
            "existing": 0,
            "needed": 0,
        })
        g["total"] += 1
        g[c["status"]] += 1
    for name, g in groups.items():
        g["description"] = GROUP_DESCRIPTIONS[name]
        sample = next(c for c in captures if c["group"] == name)
        condition = {
            k: sample[k] for k in CONDITION_DEFAULTS
            if k != "device" and sample[k] != CONDITION_DEFAULTS[k]
        }
        if name in ("monochrome", "dynamic_color"):
            condition["theme"] = "dark + light"
        if name == "hostile_data":
            condition["theme"] = "dark (+ 1 light empty state)"
        g["condition"] = condition
    existing = sum(1 for c in captures if c["status"] == "existing")
    needed = sum(1 for c in captures if c["status"] == "needed")
    return {
        "version": 1,
        "name": "TiringBiring visual check",
        "generator": "Paparazzi (:screenshots) via scripts/visual_check.py",
        "command": "./gradlew :screenshots:recordPaparazziDebug -Ppaparazzi.test.record=true --rerun-tasks",
        "images_dir": "screenshots/src/test/snapshots/images/",
        "staged_dir": "visual_check/screenshots/",
        "report": "visual_check.md",
        "summary": {
            "catalogued_states": len({f"{surface}.{state}" for surface, state, _ in STATES}
                                     | {c["state"] for c in captures}),
            "total_captures": len(captures),
            "existing": existing,
            "needed": needed,
            "device_only": len(DEVICE_ONLY),
        },
        "groups": groups,
        "device_only": [
            {"id": i, "description": d, "method": "manual device / emulator"}
            for i, d in DEVICE_ONLY
        ],
        "captures": captures,
    }


def load_manifest() -> dict:
    with MANIFEST.open(encoding="utf-8") as f:
        return yaml.safe_load(f)


def staged_path(capture_id: str) -> Path:
    return STAGED / f"{capture_id}.png"


def stage_images(captures: list[dict]) -> int:
    rendered = sorted(
        list(IMAGES.glob("*.png")) + list(APP_IMAGES.glob("*.png"))
        if IMAGES.exists() or APP_IMAGES.exists()
        else []
    )
    count = 0
    for c in captures:
        target = staged_path(c["id"])
        source = None
        for file in rendered:
            if c.get("test") and file.name.endswith(f"_{c['test'].split('.')[-1]}.png"):
                source = file
                break
        if source is None and c["id"] in LOCAL_IMAGES:
            candidate = DOCS / LOCAL_IMAGES[c["id"]]
            if candidate.exists():
                source = candidate
        if source is not None:
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(source.read_bytes())
            count += 1
    return count


def condition_label(c: dict) -> str:
    parts = ["dark" if c["theme"] == "dark" else "light"]
    if c["monochrome"]:
        parts.append("mono")
    if c["dynamic_color"]:
        parts.append("dynamic colour")
    if c["font_scale"] != 1.0:
        parts.append(f"{c['font_scale']:g}x text")
    if c["width_dp"] != 393:
        parts.append(f"{c['width_dp']}dp")
    if c["direction"] == "rtl":
        parts.append("RTL")
    return ", ".join(parts)


OVERLAYS = {
    "birthday_and_anniversary": "birthday_anniversary",
    "habits_sheet": "habits_sheet",
    "quick_add_speed_dial": "quick_add_speed_dial",
    "tag_filtered": "tag_filter",
    "bulk_selecting": "selecting",
    "pending_undo": "undo",
    "add_task_sheet": "add_task_sheet",
    "edit_task_sheet": "edit_task_sheet",
    "repeat_picker": "repeat_picker",
    "calendar_picker_sheet": "calendar_picker_sheet",
    "board_manage_sheet": "board_manage_sheet",
    "edit_sheet": "edit_sheet",
    "editor_add_sheet": "editor_add",
    "editor_edit_sheet": "editor_edit",
    "moment_composer": "moment_composer",
    "archived_section": "archived",
    "reach_out_overdue": "overdue",
    "spotlight": "spotlight",
    "search_and_favourites": "search_favourites",
    "share_image": "share_image",
    "populated_with_preview": "input_preview",
    "missed_sweep": "missed",
    "message_banner": "message",
    "permission_undecided": "permission_undecided",
    "permission_denied": "permission_denied",
    "pomodoro_short_break": "short_break",
    "pomodoro_long_break": "long_break",
    "flow_mode": "flow",
    "flow_break_available": "flow_break",
    "history_populated": "history",
    "compact_mini_timer": "mini_timer",
    "splash_loading": "splash",
}


def fixture_for(state_id: str) -> str:
    if state_id.startswith("hostile_"):
        return "hostile"
    name = state_id.split(".")[-1]
    if name == "loading" or name == "splash_loading":
        return "loading"
    if name == "empty" or name.endswith("_empty"):
        return "empty"
    return "populated"


def overlay_for(state_id: str) -> str | None:
    return OVERLAYS.get(state_id.split(".")[-1])


def iso(days: int = 0, hour: int = 9, minute: int = 0) -> str:
    moment = REFERENCE_NOW + timedelta(days=days, hours=hour - 9, minutes=minute)
    return moment.strftime("%Y-%m-%dT%H:%M:%SZ")


def build_sample_data() -> dict:
    rng = random.Random(SEED)
    created = iso(-40)
    updated = iso(-1)

    titles = [
        "Call the dentist about the crown", "Draft the Q1 plan", "Water the plants",
        "Send the December invoice", "Book the tickets for Eid", "Take the tablets",
        "Reply to the landlord about the boiler", "Pick up rice and lentils",
        "Pay the internet bill", "Walk to the park before sunset",
        "Ask Ammu for the family recipe", "Back up the photos from the phone",
        "Finish the chapter on memory", "Clean the desk drawers",
        "Book a table for Friday", "Renew the library card",
        "Fix the leaking tap in the bathroom", "Write to the bank about the statement",
        "Call Nusrat about the wedding", "Sort the receipts from last month",
        "Prepare the Monday review notes", "Buy a new notebook",
        "Check the train timetable", "Reply to the message from Rafiq",
    ]
    priorities = ["P1", "P2", "P3", "P4"]
    repeats = [None, None, None, {"once": True}, {"every_days": 1},
               {"weekdays": ["MONDAY", "FRIDAY"]}, {"cycle_on": 3, "cycle_off": 2}]
    tasks = []
    for index, title in enumerate(titles):
        offset = rng.randint(-18, 21)
        completed = index in (2, 8, 14, 19) or (offset < -6 and rng.random() < 0.5)
        tasks.append({
            "id": f"t{index + 1:02d}",
            "title": title,
            "description": None if index % 3 else "Keep it short, and check the note on the back.",
            "dueAt": iso(offset, rng.choice([9, 11, 14, 16, 18, 20]), rng.choice([0, 15, 30])),
            "priority": rng.choice(priorities),
            "projectId": f"pr{index % 3 + 1}" if index % 4 == 0 else None,
            "parentTaskId": "t01" if index == 20 else None,
            "isCompleted": completed,
            "completedAt": iso(max(-4, min(0, offset)), 12) if completed else None,
            "sortIndex": float(index),
            "streakCount": rng.randint(0, 9) if index % 5 == 0 else 0,
            "repeat": repeats[index % len(repeats)],
            "spentMillis": rng.choice([0, 0, 1_500_000, 3_000_000, 4_800_000]),
            "createdAt": created,
            "updatedAt": updated,
        })

    people_rows = [
        ("p01", "Ammu", "Mother", "12-25", 1965, "03-12", 1993, "married", 7, -2),
        ("p02", "Ayesha", "Old friend", "04-09", 1991, None, None, None, 30, -41),
        ("p03", "Nusrat", "Cousin in Toronto", "01-17", 1994, None, None, None, 14, -9),
        ("p04", "Rafiq", "Brother", "08-03", 1988, None, None, None, 14, -1),
        ("p05", "Sadia Rahman", "College friend", "06-21", 1993, None, None, None, 30, -63),
        ("p06", "Mr Karim", "Neighbour", None, None, None, None, None, None, None),
        ("p07", "Dr Rahman", "Doctor", "11-02", 1976, None, None, None, 90, -120),
        ("p08", "Fatima", "Nurse on nights", "02-29", 1992, None, None, None, 21, -5),
        ("p09", "Amma & Abbu", None, None, None, "03-12", 1993, "married", 30, -12),
    ]
    people = [{
        "id": pid, "name": name, "relationship": rel,
        "birthday": birthday, "birthYear": byear,
        "anniversary": anniversary, "anniversaryYear": ayear,
        "anniversaryLabel": alabel,
        "lastContactedAt": iso(last) if last is not None else None,
        "contactCadenceDays": cadence,
        "accent": ["SAGE", "SAND", "CLAY", "SLATE", "MOSS"][i % 5],
        "photoPath": None,
        "notes": "Jasmine, and the radio on in the kitchen." if i == 0 else None,
        "isArchived": False,
        "createdAt": created, "updatedAt": updated,
    } for i, (pid, name, rel, birthday, byear, anniversary, ayear, alabel, cadence, last) in enumerate(people_rows)]

    moment_notes = [
        "Long call about the new job in Chattogram", "Sent photos from Cox's Bazar",
        "Tea on the balcony, talked for an hour", "Asked about the boiler",
        "Shared the old winter photos", "Met at the bookshop",
        "Called to check on the new baby", "Walked together after dinner",
    ]
    moments = [{
        "id": f"m{i + 1:02d}",
        "personId": people[i % len(people)]["id"],
        "kind": ["NOTE", "CALL", "MET", "MESSAGE"][i % 4],
        "occurredAt": iso(-rng.randint(1, 120), rng.randint(9, 21)),
        "note": moment_notes[i],
    } for i in range(len(moment_notes))]

    quote_rows = [
        ("What stands in the way becomes the way.", "Marcus Aurelius", "Stoicism", True, True),
        ("The days are long, but the years are short.", "Gretchen Rubin", "Time", True, False),
        ("You do not rise to the level of your goals. You fall to the level of your systems.", "James Clear", "Habits", True, True),
        ("A quiet life is not a small life.", "TiringBiring", "Notes", True, False),
        ("It is not enough to be busy; so are the ants.", "Henry David Thoreau", "Work", True, False),
        ("We are what we repeatedly do.", "Will Durant", "Habits", True, True),
        ("The secret of getting ahead is getting started.", "Mark Twain", "Work", False, False),
        ("Keep close the people who make the day lighter.", "TiringBiring", "People", False, True),
        ("Nothing can be done at once hastily and prudently.", "Publilius Syrus", "Time", False, False),
        ("Small paper, kept honestly, outlasts a loud plan.", "TiringBiring", "Notes", False, False),
    ]
    quotes = [{
        "id": i + 1, "text": text, "author": author, "category": category,
        "isDailyRotation": daily, "isFavourite": fav,
    } for i, (text, author, category, daily, fav) in enumerate(quote_rows)]

    reminders = [{
        "id": f"r{i + 1:02d}",
        "title": title,
        "remindAt": iso(offset, rng.choice([8, 12, 16, 18, 21]), rng.choice([0, 30])),
        "repeat": ["NONE", "NONE", "DAILY", "WEEKLY", "MONTHLY"][i % 5],
        "taskId": f"t{i + 1:02d}" if i % 3 == 0 else None,
        "isCompleted": i == 5,
        "createdAt": created, "updatedAt": updated,
    } for i, (title, offset) in enumerate([
        ("Stand up and walk", 0), ("Call mum", 1), ("Take the tablets", 2),
        ("Water the plants", 3), ("Pay the internet bill", 5),
        ("Check the oven", -1), ("Send the invoice", 7), ("Weekly review", 10),
    ])]

    habits = [{
        "id": f"h{i + 1}",
        "name": name,
        "sortIndex": float(i),
        "isArchived": False,
        "days": days,
        "createdAt": created, "updatedAt": updated,
    } for i, (name, days) in enumerate([
        ("Read ten pages", []), ("Walk outside", []),
        ("No screens after ten", ["MONDAY", "WEDNESDAY", "FRIDAY"]),
        ("Stretch", ["TUESDAY", "THURSDAY", "SATURDAY"]), ("Write three lines", []),
    ])]

    projects = [{
        "id": f"pr{i + 1}", "name": name, "tint": i,
        "sortIndex": float(i), "createdAt": created, "updatedAt": updated,
    } for i, name in enumerate(["Home", "Q1 planning", "Health"])]

    tags = [{
        "id": f"tg{i + 1}", "name": name, "tint": i,
        "sortIndex": float(i), "createdAt": created, "updatedAt": updated,
    } for i, name in enumerate(["Home", "Work", "Health", "Errand", "Family", "Money"])]

    sessions = [{
        "id": f"s{i + 1:02d}",
        "phase": ["FOCUS", "FOCUS", "SHORT_BREAK", "FOCUS", "LONG_BREAK"][i % 5],
        "startedAt": iso(-(i + 1), 10),
        "endedAt": iso(-(i + 1), 10, 25),
        "planned": "PT25M" if i % 5 != 2 else "PT5M",
        "actual": f"PT{rng.randint(14, 25)}M" if i % 5 != 2 else "PT5M",
        "wasCompleted": i % 4 != 0,
    } for i in range(10)]

    voice_notes = [{
        "id": f"v{i + 1}", "taskId": f"t{i + 1:02d}",
        "filePath": f"/nonexistent/visual-check-note-{i + 1}.m4a",
        "durationMillis": rng.choice([42_000, 3_600_000, 18_000, 275_000]),
        "createdAt": iso(-i, 11),
    } for i in range(4)]

    attachments = [{
        "id": f"a{i + 1}", "taskId": f"t{i + 1:02d}",
        "label": label, "path": f"/nonexistent/visual-check-{i + 1}.pdf",
        "sizeBytes": size, "createdAt": iso(-i, 12),
    } for i, (label, size) in enumerate([
        ("internet-bill-december.pdf", 248_192), ("receipt-boiler.png", 1_104_880),
        ("q1-outline.pdf", 84_210), ("photo-from-coxs-bazar.jpg", 2_884_112),
    ])]

    templates = [{
        "id": f"tp{i + 1}", "title": title, "notes": "Keep the same words.",
        "priority": priorities[i % 4], "createdAt": created,
    } for i, title in enumerate([
        "Sunday: bins, plants, laundry", "Weekly review", "Call Ammu",
        "Pay the bills", "Prepare the Monday notes",
    ])]

    settings = {
        "displayName": "Mahim", "themeMode": "DARK", "useDynamicColor": False,
        "monochrome": False, "quoteHour": 8, "quoteMinute": 0,
        "contactCadenceDays": 30, "focusMinutes": 25, "shortBreakMinutes": 5,
        "message": None, "isLoading": False,
    }
    empty = {
        "tasks": [], "people": [], "moments": [], "quotes": [],
        "reminders": [], "habits": [], "projects": [], "tags": [],
        "tagsByTask": {}, "subtasksByParent": {}, "sessions": [],
        "voiceNotes": [], "attachments": [], "templates": [],
        "settings": {**settings, "displayName": ""},
    }
    populated = {
        "tasks": tasks, "people": people, "moments": moments, "quotes": quotes,
        "reminders": reminders, "habits": habits, "projects": projects, "tags": tags,
        "tagsByTask": {t["id"]: [tags[i % len(tags)], tags[(i + 2) % len(tags)]] for i, t in enumerate(tasks) if i % 2 == 0},
        "subtasksByParent": {"t01": [t for t in tasks if t["parentTaskId"] == "t01"]},
        "sessions": sessions, "voiceNotes": voice_notes,
        "attachments": attachments, "templates": templates, "settings": settings,
    }
    hostile = {
        "tasks": [
            {**tasks[0], "id": "x1", "title": "reply to the landlord about the boiler and also ask whether the deposit covers the hallway paint before friday", "dueAt": "2022-01-04T09:00:00Z", "isCompleted": False, "completedAt": None},
            {**tasks[1], "id": "x2", "title": "Read https://example.com/a/very/long/path/that/never/ends/and/keeps/going/article", "dueAt": iso(1)},
            {**tasks[2], "id": "x3", "title": "Rindfleischetikettierungsüberwachungsaufgabenübertragungsgesetz", "dueAt": iso(1)},
            {**tasks[3], "id": "x4", "title": "اكتب ملاحظات الاجتماع قبل يوم الخميس", "dueAt": iso(2)},
            {**tasks[4], "id": "x5", "title": "m", "dueAt": None},
        ],
        "people": [
            {**people[0], "id": "e1", "name": "Mohammad Rafiqul Islam Chowdhury", "relationship": None, "contactCadenceDays": None, "lastContactedAt": iso(-4018)},
            {**people[1], "id": "e2", "name": "সাদিয়া রহমান", "relationship": "the cousin from Toronto who only answers on Fridays", "contactCadenceDays": None, "lastContactedAt": None},
            {**people[2], "id": "e3", "name": "A", "relationship": None, "contactCadenceDays": None, "lastContactedAt": None},
        ],
        "voiceNotes": voice_notes[:2],
        "attachments": [],
        "settings": settings,
    }
    return {
        "seed": SEED,
        "reference_now": REFERENCE_NOW.strftime("%Y-%m-%dT%H:%M:%SZ"),
        "purpose": "Deterministic fixture data for visual_check.yml; Paparazzi renders the real composables with these in-memory models, not the app's Room database.",
        "fixtures": {
            "populated": populated,
            "empty": empty,
            "loading": {**empty, "loading": True},
            "hostile": {**empty, **hostile},
        },
    }


def cmd_data() -> int:
    data = build_sample_data()
    DATA.parent.mkdir(parents=True, exist_ok=True)
    DATA.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"Wrote {DATA.relative_to(ROOT)}: {list(data['fixtures'])}")
    return 0


def cmd_generate() -> int:
    manifest = build_manifest()
    for c in manifest["captures"]:
        c["fixture"] = fixture_for(c["state"])
        overlay = overlay_for(c["state"])
        if overlay:
            c["overlay"] = overlay
    MANIFEST.write_text(yaml.safe_dump(manifest, sort_keys=False, width=100), encoding="utf-8")
    cmd_data()
    print(f"Wrote {MANIFEST.relative_to(ROOT)}: {manifest['summary']}")
    return 0


def png_size(path: Path) -> tuple[int, int]:
    """Width and height straight out of the IHDR chunk — no Pillow in CI."""
    header = path.read_bytes()[:24]
    if header[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError("not a png")
    return struct.unpack(">II", header[16:24])


def png_mean_luminance(path: Path) -> float:
    """
    Average brightness of a png, using only the standard library.

    Enough for the one question worth asking of a themed pair: is the "dark" picture actually
    darker than the "light" one? Paparazzi writes plain non-interlaced 8-bit RGB/RGBA, so a few
    lines of unfiltering is all the decoder this needs.
    """
    import zlib

    data = path.read_bytes()
    pos, width, height, depth, colour, idat = 8, 0, 0, 0, 0, bytearray()
    while pos < len(data):
        length = struct.unpack(">I", data[pos:pos + 4])[0]
        kind = data[pos + 4:pos + 8]
        body = data[pos + 8:pos + 8 + length]
        if kind == b"IHDR":
            width, height, depth, colour = (*struct.unpack(">IIBB", body[:10]),)[0:4]
        elif kind == b"IDAT":
            idat += body
        elif kind == b"IEND":
            break
        pos += 12 + length
    if depth != 8 or colour not in (2, 6):
        raise ValueError("unsupported png")
    channels = 3 if colour == 2 else 4
    stride = width * channels
    raw = zlib.decompress(bytes(idat))
    previous = bytearray(stride)
    total = 0
    for row in range(height):
        start = row * (stride + 1)
        filter_type = raw[start]
        line = bytearray(raw[start + 1:start + 1 + stride])
        if filter_type == 1:
            for i in range(channels, stride):
                line[i] = (line[i] + line[i - channels]) & 0xFF
        elif filter_type == 2:
            for i in range(stride):
                line[i] = (line[i] + previous[i]) & 0xFF
        elif filter_type == 3:
            for i in range(stride):
                left = line[i - channels] if i >= channels else 0
                line[i] = (line[i] + ((left + previous[i]) >> 1)) & 0xFF
        elif filter_type == 4:
            for i in range(stride):
                a = line[i - channels] if i >= channels else 0
                b = previous[i]
                c = previous[i - channels] if i >= channels else 0
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                guess = a if pa <= pb and pa <= pc else (b if pb <= pc else c)
                line[i] = (line[i] + guess) & 0xFF
        for i in range(0, stride, channels):
            total += line[i] + line[i + 1] + line[i + 2]
        previous = line
    return total / (width * height * 3)


def swap_problems(captures: list[dict]) -> list[str]:
    """A themed pair whose "dark" picture is the lighter one is labelled backwards."""
    problems: list[str] = []
    pairs: dict[tuple[str, str], dict[str, str]] = {}
    for c in captures:
        theme = c.get("theme")
        if theme not in ("dark", "light"):
            continue
        path = STAGED / f"{c['id']}.png"
        if not path.exists():
            continue
        key = (c["state"], bool(c.get("monochrome")), bool(c.get("dynamic_color")))
        pairs.setdefault(key, {})[theme] = str(path)
    for (state, _mono, _dynamic), sides in pairs.items():
        if set(sides) != {"dark", "light"}:
            continue
        if Path(sides["dark"]).read_bytes() == Path(sides["light"]).read_bytes():
            # The surface is opaque or theme-independent — the share card is a bitmap. Equal bytes
            # are the identity check's business, not this one's.
            continue
        try:
            dark = png_mean_luminance(Path(sides["dark"]))
            light = png_mean_luminance(Path(sides["light"]))
        except (ValueError, OSError) as error:
            print(f"luminance check skipped for {state}: {error}")
            continue
        if dark >= light:
            problems.append(
                f"{state}: the dark picture is brighter than the light one "
                f"({dark:.1f} vs {light:.1f}) — the two are labelled backwards"
            )
    return problems


def staged_problems(captures: list[dict]) -> list[str]:
    """
    The three ways a picture can lie without the manifest noticing.

    1. A render whose shape disagrees with the window the row asks for was taken on some other
       device. Paparazzi writes every snapshot at the device's aspect ratio, so a 840dp capture that
       is really a phone picture is a phone-shaped file claiming a tablet row.
    2. Two rows showing the same bytes: one picture wearing several names, which is what a state the
       gallery never actually sets looks like.
    3. A staged file that is not a png at all.
    """
    problems: list[str] = []
    by_digest: dict[str, list[str]] = {}
    for c in captures:
        path = STAGED / f"{c['id']}.png"
        if not path.exists():
            continue
        try:
            width, height = png_size(path)
        except ValueError:
            problems.append(f"{c['id']}: staged file is not a png")
            continue
        want = c["width_dp"] / c["height_dp"]
        got = width / height
        if abs(got - want) / want > 0.03:
            problems.append(
                f"{c['id']}: {width}x{height} is {got:.3f}, but the row asks for "
                f"{c['width_dp']}x{c['height_dp']}dp ({want:.3f})"
            )
        by_digest.setdefault(hashlib.md5(path.read_bytes()).hexdigest(), []).append(c["id"])
    for ids in by_digest.values():
        states = {i.split("/")[1] for i in ids}
        if len(ids) > 1 and len(states) > 1:
            problems.append(f"one picture, several states: {', '.join(sorted(ids))}")
    return problems


def prune_staged(captures: list[dict]) -> int:
    """Drop staged pictures whose catalogue row is gone, so the folder and the manifest agree."""
    keep = {staged_path(c["id"]) for c in captures}
    removed = 0
    for path in sorted(STAGED.rglob("*.png")):
        if path not in keep:
            path.unlink()
            removed += 1
    for folder in sorted((p for p in STAGED.rglob("*") if p.is_dir()), reverse=True):
        if not any(folder.iterdir()):
            folder.rmdir()
    return removed


def cmd_validate(check_images: bool = False) -> int:
    manifest = load_manifest()
    s = manifest["summary"]
    captures = manifest["captures"]
    errors: list[str] = []
    if len(captures) != s["total_captures"]:
        errors.append(f"capture count {len(captures)} != summary {s['total_captures']}")
    if sum(1 for c in captures if c["status"] == "existing") != s["existing"]:
        errors.append("existing count mismatch")
    if sum(1 for c in captures if c["status"] == "needed") != s["needed"]:
        errors.append("needed count mismatch")
    for name, g in manifest["groups"].items():
        actual = sum(1 for c in captures if c["group"] == name)
        if actual != g["total"]:
            errors.append(f"group {name}: {actual} != {g['total']}")
    ids = [c["id"] for c in captures]
    if len(ids) != len(set(ids)):
        errors.append("duplicate capture ids")
    for c in captures:
        if c["status"] == "existing" and not c.get("test"):
            errors.append(f"{c['id']}: existing without test")
        if c["status"] == "needed" and c.get("test"):
            errors.append(f"{c['id']}: needed with test")
        tail = (c.get("test") or "").split(".")[-1]
        if c.get("theme") == "dark" and tail.startswith("light_"):
            errors.append(f"{c['id']}: a dark row pointed at the light test ({tail})")
        if c.get("theme") == "light" and tail.startswith("dark_"):
            errors.append(f"{c['id']}: a light row pointed at the dark test ({tail})")
        known = {f"{surface}.{state}" for surface, state, _ in STATES}
        known |= {state for state, _test, _desc in HOSTILE_EXISTING}
        if c["state"] not in known:
            errors.append(f"{c['id']}: state {c['state']} is not in the catalogue")
    if check_images:
        stage_images(captures)
        errors.extend(staged_problems(captures))
        errors.extend(swap_problems(captures))
    print(f"Manifest valid: {s['total_captures']} captures ({s['existing']} existing, {s['needed']} needed)")
    if errors:
        for e in errors:
            print(f"ERROR: {e}", file=sys.stderr)
        return 1
    return 0


def cmd_report() -> int:
    manifest = load_manifest()
    s = manifest["summary"]
    captures = manifest["captures"]
    staged = stage_images(captures)
    pruned = prune_staged(captures)
    ready = [c for c in captures if staged_path(c["id"]).exists()]
    missing = [c for c in captures if not staged_path(c["id"]).exists()]

    lines = [
        "# visual_check.md — manual visual inspection",
        "",
        f"**{s['total_captures']} screenshots** cover **{s['catalogued_states']} distinct"
        f" screen/state combinations** in {len(manifest['groups'])} capture groups."
        f" **{len(ready)}** are ready to inspect below; **{s['existing'] - len(ready)}** more have"
        f" Paparazzi `@Test` methods and appear after running the workflow; **{s['needed']}** still"
        f" need new tests. **{s['device_only']}** system/widget states need a real device and are"
        " listed at the end.",
        "",
        "Generated from [`visual_check.yml`](visual_check.yml) by"
        " [`scripts/visual_check.py`](scripts/visual_check.py). Images are organized as"
        " `visual_check/screenshots/<group>/<surface>_<state>/<condition>.png`."
        " Tick a box as you inspect it.",
        "",
        "Every capture names a `fixture` from"
        " [`visual_check/data/sample_data.json`](visual_check/data/sample_data.json):"
        " `populated` (24 tasks, 9 people, 8 moments, 10 quotes, 8 reminders, 5 habits,"
        " 10 focus sessions, voice notes, attachments, templates), `empty`, `loading` or `hostile`."
        " An optional `overlay` sets the UI state (undo bar, selection, sheet, preview, sheet"
        " composer, break phase) on top of that fixture. The data is generated with a fixed seed"
        f" ({SEED}) so screenshots stay reproducible: Paparazzi renders the real composables with"
        " these in-memory models, not with live or random device data.",
        "",
        "## Contents",
        "",
    ]
    surfaces = list(dict.fromkeys(
        c["state"].split(".")[0] for c in captures
    ))
    surfaces.sort(key=lambda x: (SURFACE_ORDER.index(x) if x in SURFACE_ORDER else 99, x))
    for surface in surfaces:
        label = SURFACE_LABELS.get(surface, surface)
        anchor = label.lower().replace(" ", "-")
        total = sum(1 for c in captures if c["state"].split(".")[0] == surface)
        done = sum(1 for c in ready if c["state"].split(".")[0] == surface)
        lines.append(f"- [{label}](#{anchor}) — {done}/{total} rendered")

    lines += [
        "",
        "## Palette comparison (rendered)",
        "",
        "| Surface | Dark | Light | Mono dark | Mono light |",
        "|---|---|---|---|---|",
    ]
    comparison_states = [
        "dashboard.ready_populated",
        "tasks_board.populated",
        "tasks_calendar.populated",
        "tasks_done.populated",
        "timers.pomodoro_focus_running",
        "people.populated",
        "quotes.daily_and_library",
        "reminders.populated_with_preview",
        "shell.compact_mini_timer",
    ]
    for state_id in comparison_states:
        surface, state = state_id.split(".")
        cells = [f"`{SURFACE_LABELS.get(surface, surface)} · {state}`"]
        for group, theme, mono in (
            ("core_dark", "dark", False),
            ("core_light", "light", False),
            ("monochrome", "dark", True),
            ("monochrome", "light", True),
        ):
            match = next((
                c for c in ready
                if c["state"] == state_id and c["group"] == group
                and c["theme"] == theme and c["monochrome"] == mono
            ), None)
            if match:
                rel = f"visual_check/screenshots/{match['id']}.png"
                cells.append(f"[![{match['id']}]({rel})]({rel})")
            else:
                cells.append("—")
        lines.append("| " + " | ".join(cells) + " |")

    lines += [
        "",
        "## Full checklist by screen",
        "",
    ]
    for surface in surfaces:
        label = SURFACE_LABELS.get(surface, surface)
        group_captures = [c for c in captures if c["state"].split(".")[0] == surface]
        done = sum(1 for c in group_captures if staged_path(c["id"]).exists())
        lines += [
            f"### {label}",
            "",
            f"{done}/{len(group_captures)} rendered",
            "",
        ]
        for c in group_captures:
            state = c["state"].split(".")[-1]
            desc = c.get("note") or DESCRIPTIONS.get(c["state"], state)
            cond = condition_label(c)
            data_tag = f"`{c.get('fixture', 'populated')}`" + (
                f" + `{c['overlay']}`" if c.get("overlay") else ""
            )
            path = staged_path(c["id"])
            if path.exists():
                rel = f"visual_check/screenshots/{c['id']}.png"
                lines.append(
                    f"- [ ] **`{c['id']}`** — {desc} ({cond}; data {data_tag})"
                    f" — <img src=\"{rel}\" width=\"200\" alt=\"{c['id']}\">"
                    f" [full size]({rel})"
                )
            else:
                lines.append(
                    f"- [ ] **`{c['id']}`** — {desc} ({cond}; data {data_tag})"
                    " — *not rendered yet*"
                )

        lines.append("")

    lines += [
        "## Conditions and capture groups",
        "",
        "| Group | Captures | Ready | Condition |",
        "|---|---:|---:|---|",
    ]
    for name, g in manifest["groups"].items():
        cond = ", ".join(f"{k}={v}" for k, v in g["condition"].items()) or "baseline (dark, 1.0×, 393dp, LTR)"
        ready_count = sum(1 for c in ready if c["group"] == name)
        lines.append(f"| `{name}` | {g['total']} | {ready_count} | {cond} |")
    lines += [
        f"| **Total** | **{s['total_captures']}** | **{len(ready)}** | |",
        "",
        "A literal Cartesian product of 63 states × 4 palettes × 7 condition classes,"
        " plus dynamic colour on every screen, would be **2,646 PNGs**. This manifest is"
        " exhaustive over *states* and covers every palette / condition class where the design"
        " can break, at a reviewable size.",
        "",
        "## How to capture the rest",
        "",
        "```bash",
        "./scripts/visual_check_rebase.sh",
        manifest["command"],
        "python3 scripts/visual_check.py validate",
        "python3 scripts/visual_check.py report",
        "```",
        "",
        "`visual_check_rebase.sh` fetches and rebases onto the current branch, then regenerates"
        " and validates the manifest before anything is pushed. The manual workflow does the same"
        " rebase before recording and again before committing, so the upload always sits on top"
        " of the latest `dev`.",
        "",
        "Paparazzi writes PNGs to `screenshots/src/test/snapshots/images/`;"
        " `report` sorts them into `visual_check/screenshots/<group>/<surface>_<state>/<condition>.png`"
        " and rebuilds this checklist. `.github/workflows/visual-check.yml` does the same in CI,"
        " uploads the `visual-check` artifact, and commits `visual_check.md` plus the staged PNGs"
        " back to the branch when run manually with `commit_report` enabled.",
        "",
        (f"Every row above has a `paparazzi.snapshot {{ ... }}` JUnit `@Test` behind it. A new row"
         f" needs one too, in `screenshots/src/test/kotlin/com/mahimmazidul/tiringbiring/screenshots/`"
         f" (or `app/src/test/kotlin/com/mahimmazidul/tiringbiring/gallery/` for the screens that"
         f" live in the application module), calling the real composable, the fixture named in the"
         f" row, and the condition from its group."
         if s["needed"] == 0 else
         f"{s['needed']} rows are marked *not rendered yet*: each needs a `paparazzi.snapshot"
         f" {{ ... }}` JUnit `@Test` calling the real composable, the fixture named in the row, and"
         f" the condition from its group."),
        "",
        "## Manual device pass (not renderable on the JVM)",
        "",
    ]
    for item in manifest["device_only"]:
        lines.append(f"- [ ] **`{item['id']}`** — {item['description']}")
    lines.append("")
    REPORT.write_text("\n".join(lines), encoding="utf-8")
    if pruned:
        print(f"Removed {pruned} staged pictures with no row left")
    print(f"Wrote {REPORT.relative_to(ROOT)}: {len(ready)} ready, {len(missing)} pending, {staged} staged")
    return 0


COMMANDS = {
    "generate": cmd_generate,
    "data": cmd_data,
    "validate": cmd_validate,
    "report": cmd_report,
}

if __name__ == "__main__":
    if len(sys.argv) < 2 or sys.argv[1] not in COMMANDS:
        raise SystemExit(2)
    # `validate` checks the manifest; `validate --images` also inspects the staged pictures, which
    # only makes sense once a gallery has just recorded them.
    if sys.argv[1] == "validate":
        raise SystemExit(cmd_validate(check_images="--images" in sys.argv[2:]))
    if len(sys.argv) != 2:
        raise SystemExit(2)
    raise SystemExit(COMMANDS[sys.argv[1]]())
