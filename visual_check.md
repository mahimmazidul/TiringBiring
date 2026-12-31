# visual_check.md — manual visual inspection

**172 screenshots** cover **63 distinct screen/state combinations** in 11 capture groups. **39** are ready to inspect below; **0** more have Paparazzi `@Test` methods and appear after running the workflow; **133** still need new tests. **12** system/widget states need a real device and are listed at the end.

Generated from [`visual_check.yml`](visual_check.yml) by [`scripts/visual_check.py`](scripts/visual_check.py). Images are organized as `visual_check/screenshots/<group>/<surface>_<state>/<condition>.png`. Tick a box as you inspect it.

Every capture names a `fixture` from [`visual_check/data/sample_data.json`](visual_check/data/sample_data.json): `populated` (24 tasks, 9 people, 8 moments, 10 quotes, 8 reminders, 5 habits, 10 focus sessions, voice notes, attachments, templates), `empty`, `loading` or `hostile`. An optional `overlay` sets the UI state (undo bar, selection, sheet, preview, sheet composer, break phase) on top of that fixture. The data is generated with a fixed seed (20261225) so screenshots stay reproducible: Paparazzi renders the real composables with these in-memory models, not with live or random device data.

## Contents

- [Dashboard](#dashboard) — 4/18 rendered
- [Tasks Board](#tasks-board) — 9/30 rendered
- [Tasks Calendar](#tasks-calendar) — 2/4 rendered
- [Tasks Week](#tasks-week) — 0/4 rendered
- [Tasks Done](#tasks-done) — 2/4 rendered
- [Task Detail](#task-detail) — 3/12 rendered
- [Focus Timers](#focus-timers) — 4/18 rendered
- [People](#people) — 8/22 rendered
- [Person Detail](#person-detail) — 0/8 rendered
- [Quotes](#quotes) — 1/14 rendered
- [Reminders](#reminders) — 1/10 rendered
- [Settings](#settings) — 0/6 rendered
- [Licences](#licences) — 0/2 rendered
- [Onboarding](#onboarding) — 0/8 rendered
- [Shell and Adaptive Navigation](#shell-and-adaptive-navigation) — 1/8 rendered
- [Edge Empty States](#edge-empty-states) — 1/1 rendered
- [Edge Hostile People](#edge-hostile-people) — 1/1 rendered
- [Edge Task Detail with Voice Notes](#edge-task-detail-with-voice-notes) — 1/1 rendered
- [Edge Hostile Tasks](#edge-hostile-tasks) — 1/1 rendered

## Palette comparison (rendered)

| Surface | Dark | Light | Mono dark | Mono light |
|---|---|---|---|---|
| `Dashboard · ready_populated` | [![core_dark/dashboard_ready_populated/dark](visual_check/screenshots/core_dark/dashboard_ready_populated/dark.png)](visual_check/screenshots/core_dark/dashboard_ready_populated/dark.png) | [![core_light/dashboard_ready_populated/light](visual_check/screenshots/core_light/dashboard_ready_populated/light.png)](visual_check/screenshots/core_light/dashboard_ready_populated/light.png) | [![monochrome/dashboard_ready_populated/dark-mono](visual_check/screenshots/monochrome/dashboard_ready_populated/dark-mono.png)](visual_check/screenshots/monochrome/dashboard_ready_populated/dark-mono.png) | [![monochrome/dashboard_ready_populated/light-mono](visual_check/screenshots/monochrome/dashboard_ready_populated/light-mono.png)](visual_check/screenshots/monochrome/dashboard_ready_populated/light-mono.png) |
| `Tasks Board · populated` | [![core_dark/tasks_board_populated/dark](visual_check/screenshots/core_dark/tasks_board_populated/dark.png)](visual_check/screenshots/core_dark/tasks_board_populated/dark.png) | [![core_light/tasks_board_populated/light](visual_check/screenshots/core_light/tasks_board_populated/light.png)](visual_check/screenshots/core_light/tasks_board_populated/light.png) | [![monochrome/tasks_board_populated/dark-mono](visual_check/screenshots/monochrome/tasks_board_populated/dark-mono.png)](visual_check/screenshots/monochrome/tasks_board_populated/dark-mono.png) | [![monochrome/tasks_board_populated/light-mono](visual_check/screenshots/monochrome/tasks_board_populated/light-mono.png)](visual_check/screenshots/monochrome/tasks_board_populated/light-mono.png) |
| `Tasks Calendar · populated` | [![core_dark/tasks_calendar_populated/dark](visual_check/screenshots/core_dark/tasks_calendar_populated/dark.png)](visual_check/screenshots/core_dark/tasks_calendar_populated/dark.png) | [![core_light/tasks_calendar_populated/light](visual_check/screenshots/core_light/tasks_calendar_populated/light.png)](visual_check/screenshots/core_light/tasks_calendar_populated/light.png) | — | — |
| `Tasks Done · populated` | [![core_dark/tasks_done_populated/dark](visual_check/screenshots/core_dark/tasks_done_populated/dark.png)](visual_check/screenshots/core_dark/tasks_done_populated/dark.png) | [![core_light/tasks_done_populated/light](visual_check/screenshots/core_light/tasks_done_populated/light.png)](visual_check/screenshots/core_light/tasks_done_populated/light.png) | — | — |
| `Focus Timers · pomodoro_focus_running` | [![core_dark/timers_pomodoro_focus_running/dark](visual_check/screenshots/core_dark/timers_pomodoro_focus_running/dark.png)](visual_check/screenshots/core_dark/timers_pomodoro_focus_running/dark.png) | [![core_light/timers_pomodoro_focus_running/light](visual_check/screenshots/core_light/timers_pomodoro_focus_running/light.png)](visual_check/screenshots/core_light/timers_pomodoro_focus_running/light.png) | [![monochrome/timers_pomodoro_focus_running/dark-mono](visual_check/screenshots/monochrome/timers_pomodoro_focus_running/dark-mono.png)](visual_check/screenshots/monochrome/timers_pomodoro_focus_running/dark-mono.png) | [![monochrome/timers_pomodoro_focus_running/light-mono](visual_check/screenshots/monochrome/timers_pomodoro_focus_running/light-mono.png)](visual_check/screenshots/monochrome/timers_pomodoro_focus_running/light-mono.png) |
| `People · populated` | [![core_dark/people_populated/dark](visual_check/screenshots/core_dark/people_populated/dark.png)](visual_check/screenshots/core_dark/people_populated/dark.png) | [![core_light/people_populated/light](visual_check/screenshots/core_light/people_populated/light.png)](visual_check/screenshots/core_light/people_populated/light.png) | [![monochrome/people_populated/dark-mono](visual_check/screenshots/monochrome/people_populated/dark-mono.png)](visual_check/screenshots/monochrome/people_populated/dark-mono.png) | [![monochrome/people_populated/light-mono](visual_check/screenshots/monochrome/people_populated/light-mono.png)](visual_check/screenshots/monochrome/people_populated/light-mono.png) |
| `Quotes · daily_and_library` | [![core_dark/quotes_daily_and_library/dark](visual_check/screenshots/core_dark/quotes_daily_and_library/dark.png)](visual_check/screenshots/core_dark/quotes_daily_and_library/dark.png) | — | — | — |
| `Reminders · populated_with_preview` | [![core_dark/reminders_populated_with_preview/dark](visual_check/screenshots/core_dark/reminders_populated_with_preview/dark.png)](visual_check/screenshots/core_dark/reminders_populated_with_preview/dark.png) | — | — | — |
| `Shell and Adaptive Navigation · compact_mini_timer` | [![core_dark/shell_compact_mini_timer/dark](visual_check/screenshots/core_dark/shell_compact_mini_timer/dark.png)](visual_check/screenshots/core_dark/shell_compact_mini_timer/dark.png) | — | — | — |

## Full checklist by screen

### Dashboard

4/18 rendered

- [ ] **`core_dark/dashboard_loading/dark`** — DashboardUiState.Loading shimmer (dark; data `loading`) — *not rendered yet*
- [ ] **`core_light/dashboard_loading/light`** — DashboardUiState.Loading shimmer (light; data `loading`) — *not rendered yet*
- [ ] **`core_dark/dashboard_ready_populated/dark`** — Ready: tasks, quote, habits, birthday, focus total (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/dashboard_ready_populated/dark.png" width="200" alt="core_dark/dashboard_ready_populated/dark"> [full size](visual_check/screenshots/core_dark/dashboard_ready_populated/dark.png)
- [ ] **`core_light/dashboard_ready_populated/light`** — Ready: tasks, quote, habits, birthday, focus total (light; data `populated`) — <img src="visual_check/screenshots/core_light/dashboard_ready_populated/light.png" width="200" alt="core_light/dashboard_ready_populated/light"> [full size](visual_check/screenshots/core_light/dashboard_ready_populated/light.png)
- [ ] **`core_dark/dashboard_ready_empty/dark`** — Ready with no tasks, habits, birthdays or reminders (dark; data `empty`) — *not rendered yet*
- [ ] **`core_light/dashboard_ready_empty/light`** — Ready with no tasks, habits, birthdays or reminders (light; data `empty`) — *not rendered yet*
- [ ] **`core_dark/dashboard_birthday_and_anniversary/dark`** — Ready with a birthday today and a coming anniversary (dark; data `populated` + `birthday_anniversary`) — *not rendered yet*
- [ ] **`core_light/dashboard_birthday_and_anniversary/light`** — Ready with a birthday today and a coming anniversary (light; data `populated` + `birthday_anniversary`) — *not rendered yet*
- [ ] **`core_dark/dashboard_habits_sheet/dark`** — HabitSheet open over the dashboard (dark; data `populated` + `habits_sheet`) — *not rendered yet*
- [ ] **`core_light/dashboard_habits_sheet/light`** — HabitSheet open over the dashboard (light; data `populated` + `habits_sheet`) — *not rendered yet*
- [ ] **`core_dark/dashboard_quick_add_speed_dial/dark`** — QuickAddSpeedDial expanded (dark; data `populated` + `quick_add_speed_dial`) — *not rendered yet*
- [ ] **`core_light/dashboard_quick_add_speed_dial/light`** — QuickAddSpeedDial expanded (light; data `populated` + `quick_add_speed_dial`) — *not rendered yet*
- [ ] **`monochrome/dashboard_ready_populated/dark-mono`** — Ready: tasks, quote, habits, birthday, focus total (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/dashboard_ready_populated/dark-mono.png" width="200" alt="monochrome/dashboard_ready_populated/dark-mono"> [full size](visual_check/screenshots/monochrome/dashboard_ready_populated/dark-mono.png)
- [ ] **`monochrome/dashboard_ready_populated/light-mono`** — Ready: tasks, quote, habits, birthday, focus total (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/dashboard_ready_populated/light-mono.png" width="200" alt="monochrome/dashboard_ready_populated/light-mono"> [full size](visual_check/screenshots/monochrome/dashboard_ready_populated/light-mono.png)
- [ ] **`dynamic_color/dashboard_ready_populated/dark-dynamic`** — Ready: tasks, quote, habits, birthday, focus total (dark, dynamic colour; data `populated`) — *not rendered yet*
- [ ] **`dynamic_color/dashboard_ready_populated/light-dynamic`** — Ready: tasks, quote, habits, birthday, focus total (light, dynamic colour; data `populated`) — *not rendered yet*
- [ ] **`tablet_600dp/dashboard_ready_populated/dark-w600`** — Ready: tasks, quote, habits, birthday, focus total (dark, 600dp; data `populated`) — *not rendered yet*
- [ ] **`tablet_840dp/dashboard_ready_populated/dark-w840`** — Ready: tasks, quote, habits, birthday, focus total (dark, 840dp; data `populated`) — *not rendered yet*

### Tasks Board

9/30 rendered

- [ ] **`core_dark/tasks_board_populated/dark`** — BOARD with projects, tags, priorities, repeats and spent time (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/tasks_board_populated/dark.png" width="200" alt="core_dark/tasks_board_populated/dark"> [full size](visual_check/screenshots/core_dark/tasks_board_populated/dark.png)
- [ ] **`core_light/tasks_board_populated/light`** — BOARD with projects, tags, priorities, repeats and spent time (light; data `populated`) — <img src="visual_check/screenshots/core_light/tasks_board_populated/light.png" width="200" alt="core_light/tasks_board_populated/light"> [full size](visual_check/screenshots/core_light/tasks_board_populated/light.png)
- [ ] **`core_dark/tasks_board_empty/dark`** — BOARD with the dashed empty state (dark; data `empty`) — *not rendered yet*
- [ ] **`core_light/tasks_board_empty/light`** — BOARD with the dashed empty state (light; data `empty`) — *not rendered yet*
- [ ] **`core_dark/tasks_board_tag_filtered/dark`** — BOARD narrowed to one tag (dark; data `populated` + `tag_filter`) — *not rendered yet*
- [ ] **`core_light/tasks_board_tag_filtered/light`** — BOARD narrowed to one tag (light; data `populated` + `tag_filter`) — *not rendered yet*
- [ ] **`core_dark/tasks_board_bulk_selecting/dark`** — Picking mode with a selection and the bulk action bar (dark; data `populated` + `selecting`) — *not rendered yet*
- [ ] **`core_light/tasks_board_bulk_selecting/light`** — Picking mode with a selection and the bulk action bar (light; data `populated` + `selecting`) — *not rendered yet*
- [ ] **`core_dark/tasks_board_pending_undo/dark`** — Delete undo bar above the list (dark; data `populated` + `undo`) — *not rendered yet*
- [ ] **`core_light/tasks_board_pending_undo/light`** — Delete undo bar above the list (light; data `populated` + `undo`) — *not rendered yet*
- [ ] **`core_dark/tasks_board_add_task_sheet/dark`** — AddTaskSheet open (dark; data `populated` + `add_task_sheet`) — *not rendered yet*
- [ ] **`core_light/tasks_board_add_task_sheet/light`** — AddTaskSheet open (light; data `populated` + `add_task_sheet`) — *not rendered yet*
- [ ] **`core_dark/tasks_board_edit_task_sheet/dark`** — TaskEditSheet / template pills open (dark; data `populated` + `edit_task_sheet`) — *not rendered yet*
- [ ] **`core_light/tasks_board_edit_task_sheet/light`** — TaskEditSheet / template pills open (light; data `populated` + `edit_task_sheet`) — *not rendered yet*
- [ ] **`core_dark/tasks_board_repeat_picker/dark`** — RepeatPicker: daily, every N days, weekdays, cycle (dark; data `populated` + `repeat_picker`) — *not rendered yet*
- [ ] **`core_light/tasks_board_repeat_picker/light`** — RepeatPicker: daily, every N days, weekdays, cycle (light; data `populated` + `repeat_picker`) — *not rendered yet*
- [ ] **`core_dark/tasks_board_calendar_picker_sheet/dark`** — CalendarPickerSheet open (dark; data `populated` + `calendar_picker_sheet`) — *not rendered yet*
- [ ] **`core_light/tasks_board_calendar_picker_sheet/light`** — CalendarPickerSheet open (light; data `populated` + `calendar_picker_sheet`) — *not rendered yet*
- [ ] **`core_dark/tasks_board_board_manage_sheet/dark`** — BoardManageSheet (projects, tags, templates) (dark; data `populated` + `board_manage_sheet`) — *not rendered yet*
- [ ] **`core_light/tasks_board_board_manage_sheet/light`** — BoardManageSheet (projects, tags, templates) (light; data `populated` + `board_manage_sheet`) — *not rendered yet*
- [ ] **`monochrome/tasks_board_populated/dark-mono`** — BOARD with projects, tags, priorities, repeats and spent time (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/tasks_board_populated/dark-mono.png" width="200" alt="monochrome/tasks_board_populated/dark-mono"> [full size](visual_check/screenshots/monochrome/tasks_board_populated/dark-mono.png)
- [ ] **`monochrome/tasks_board_populated/light-mono`** — BOARD with projects, tags, priorities, repeats and spent time (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/tasks_board_populated/light-mono.png" width="200" alt="monochrome/tasks_board_populated/light-mono"> [full size](visual_check/screenshots/monochrome/tasks_board_populated/light-mono.png)
- [ ] **`dynamic_color/tasks_board_populated/dark-dynamic`** — BOARD with projects, tags, priorities, repeats and spent time (dark, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/tasks_board_populated/dark-dynamic.png" width="200" alt="dynamic_color/tasks_board_populated/dark-dynamic"> [full size](visual_check/screenshots/dynamic_color/tasks_board_populated/dark-dynamic.png)
- [ ] **`dynamic_color/tasks_board_populated/light-dynamic`** — BOARD with projects, tags, priorities, repeats and spent time (light, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/tasks_board_populated/light-dynamic.png" width="200" alt="dynamic_color/tasks_board_populated/light-dynamic"> [full size](visual_check/screenshots/dynamic_color/tasks_board_populated/light-dynamic.png)
- [ ] **`font_150/tasks_board_populated/dark-f1.5`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 1.5x text; data `populated`) — *not rendered yet*
- [ ] **`font_200/tasks_board_populated/dark-f2`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 2x text; data `populated`) — <img src="visual_check/screenshots/font_200/tasks_board_populated/dark-f2.png" width="200" alt="font_200/tasks_board_populated/dark-f2"> [full size](visual_check/screenshots/font_200/tasks_board_populated/dark-f2.png)
- [ ] **`narrow_320dp/tasks_board_populated/dark-w320`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 320dp; data `populated`) — <img src="visual_check/screenshots/narrow_320dp/tasks_board_populated/dark-w320.png" width="200" alt="narrow_320dp/tasks_board_populated/dark-w320"> [full size](visual_check/screenshots/narrow_320dp/tasks_board_populated/dark-w320.png)
- [ ] **`rtl/tasks_board_populated/dark-rtl`** — BOARD with projects, tags, priorities, repeats and spent time (dark, RTL; data `populated`) — <img src="visual_check/screenshots/rtl/tasks_board_populated/dark-rtl.png" width="200" alt="rtl/tasks_board_populated/dark-rtl"> [full size](visual_check/screenshots/rtl/tasks_board_populated/dark-rtl.png)
- [ ] **`tablet_600dp/tasks_board_populated/dark-w600`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 600dp; data `populated`) — *not rendered yet*
- [ ] **`tablet_840dp/tasks_board_populated/dark-w840`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 840dp; data `populated`) — *not rendered yet*

### Tasks Calendar

2/4 rendered

- [ ] **`core_dark/tasks_calendar_populated/dark`** — CALENDAR with a dotted month and the next two weeks (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/tasks_calendar_populated/dark.png" width="200" alt="core_dark/tasks_calendar_populated/dark"> [full size](visual_check/screenshots/core_dark/tasks_calendar_populated/dark.png)
- [ ] **`core_light/tasks_calendar_populated/light`** — CALENDAR with a dotted month and the next two weeks (light; data `populated`) — <img src="visual_check/screenshots/core_light/tasks_calendar_populated/light.png" width="200" alt="core_light/tasks_calendar_populated/light"> [full size](visual_check/screenshots/core_light/tasks_calendar_populated/light.png)
- [ ] **`core_dark/tasks_calendar_empty/dark`** — CALENDAR with no dated tasks (dark; data `empty`) — *not rendered yet*
- [ ] **`core_light/tasks_calendar_empty/light`** — CALENDAR with no dated tasks (light; data `empty`) — *not rendered yet*

### Tasks Week

0/4 rendered

- [ ] **`core_dark/tasks_week_populated/dark`** — WEEK with repeating rows and empty days (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/tasks_week_populated/light`** — WEEK with repeating rows and empty days (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/tasks_week_empty/dark`** — WEEK with nothing on any day (dark; data `empty`) — *not rendered yet*
- [ ] **`core_light/tasks_week_empty/light`** — WEEK with nothing on any day (light; data `empty`) — *not rendered yet*

### Tasks Done

2/4 rendered

- [ ] **`core_dark/tasks_done_populated/dark`** — DONE grouped under Today / Yesterday / date, weekly count (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/tasks_done_populated/dark.png" width="200" alt="core_dark/tasks_done_populated/dark"> [full size](visual_check/screenshots/core_dark/tasks_done_populated/dark.png)
- [ ] **`core_light/tasks_done_populated/light`** — DONE grouped under Today / Yesterday / date, weekly count (light; data `populated`) — <img src="visual_check/screenshots/core_light/tasks_done_populated/light.png" width="200" alt="core_light/tasks_done_populated/light"> [full size](visual_check/screenshots/core_light/tasks_done_populated/light.png)
- [ ] **`core_dark/tasks_done_empty/dark`** — DONE with no history (dark; data `empty`) — *not rendered yet*
- [ ] **`core_light/tasks_done_empty/light`** — DONE with no history (light; data `empty`) — *not rendered yet*

### Task Detail

3/12 rendered

- [ ] **`core_dark/task_detail_ready_with_media/dark`** — Ready with description, attachments and voice notes (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/task_detail_ready_with_media/light`** — Ready with description, attachments and voice notes (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/task_detail_minimal/dark`** — Ready: title only (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/task_detail_minimal/light`** — Ready: title only (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/task_detail_loading/dark`** — TaskDetailUiState.Loading (dark; data `loading`) — *not rendered yet*
- [ ] **`core_light/task_detail_loading/light`** — TaskDetailUiState.Loading (light; data `loading`) — *not rendered yet*
- [ ] **`core_dark/task_detail_edit_sheet/dark`** — TaskEditDraft / TaskFactsEditor open (dark; data `populated` + `edit_sheet`) — *not rendered yet*
- [ ] **`core_light/task_detail_edit_sheet/light`** — TaskEditDraft / TaskFactsEditor open (light; data `populated` + `edit_sheet`) — *not rendered yet*
- [ ] **`font_150/task_detail_ready_with_media/dark-f1.5`** — Ready with description, attachments and voice notes (dark, 1.5x text; data `populated`) — *not rendered yet*
- [ ] **`font_200/task_detail_ready_with_media/dark-f2`** — Ready with description, attachments and voice notes (dark, 2x text; data `populated`) — <img src="visual_check/screenshots/font_200/task_detail_ready_with_media/dark-f2.png" width="200" alt="font_200/task_detail_ready_with_media/dark-f2"> [full size](visual_check/screenshots/font_200/task_detail_ready_with_media/dark-f2.png)
- [ ] **`narrow_320dp/task_detail_ready_with_media/dark-w320`** — Ready with description, attachments and voice notes (dark, 320dp; data `populated`) — <img src="visual_check/screenshots/narrow_320dp/task_detail_ready_with_media/dark-w320.png" width="200" alt="narrow_320dp/task_detail_ready_with_media/dark-w320"> [full size](visual_check/screenshots/narrow_320dp/task_detail_ready_with_media/dark-w320.png)
- [ ] **`rtl/task_detail_ready_with_media/dark-rtl`** — Ready with description, attachments and voice notes (dark, RTL; data `populated`) — <img src="visual_check/screenshots/rtl/task_detail_ready_with_media/dark-rtl.png" width="200" alt="rtl/task_detail_ready_with_media/dark-rtl"> [full size](visual_check/screenshots/rtl/task_detail_ready_with_media/dark-rtl.png)

### Focus Timers

4/18 rendered

- [ ] **`core_dark/timers_pomodoro_focus_running/dark`** — POMODORO / FOCUS running, mini timer in the shell (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/timers_pomodoro_focus_running/dark.png" width="200" alt="core_dark/timers_pomodoro_focus_running/dark"> [full size](visual_check/screenshots/core_dark/timers_pomodoro_focus_running/dark.png)
- [ ] **`core_light/timers_pomodoro_focus_running/light`** — POMODORO / FOCUS running, mini timer in the shell (light; data `populated`) — <img src="visual_check/screenshots/core_light/timers_pomodoro_focus_running/light.png" width="200" alt="core_light/timers_pomodoro_focus_running/light"> [full size](visual_check/screenshots/core_light/timers_pomodoro_focus_running/light.png)
- [ ] **`core_dark/timers_pomodoro_idle/dark`** — POMODORO idle, 25/5 profile (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/timers_pomodoro_idle/light`** — POMODORO idle, 25/5 profile (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/timers_pomodoro_short_break/dark`** — SHORT_BREAK with 50/10 profile (dark; data `populated` + `short_break`) — *not rendered yet*
- [ ] **`core_light/timers_pomodoro_short_break/light`** — SHORT_BREAK with 50/10 profile (light; data `populated` + `short_break`) — *not rendered yet*
- [ ] **`core_dark/timers_pomodoro_long_break/dark`** — LONG_BREAK with 90/20 profile (dark; data `populated` + `long_break`) — *not rendered yet*
- [ ] **`core_light/timers_pomodoro_long_break/light`** — LONG_BREAK with 90/20 profile (light; data `populated` + `long_break`) — *not rendered yet*
- [ ] **`core_dark/timers_flow_mode/dark`** — FLOW counting up with a break budget (dark; data `populated` + `flow`) — *not rendered yet*
- [ ] **`core_light/timers_flow_mode/light`** — FLOW counting up with a break budget (light; data `populated` + `flow`) — *not rendered yet*
- [ ] **`core_dark/timers_flow_break_available/dark`** — FLOW with a payable break ready (dark; data `populated` + `flow_break`) — *not rendered yet*
- [ ] **`core_light/timers_flow_break_available/light`** — FLOW with a payable break ready (light; data `populated` + `flow_break`) — *not rendered yet*
- [ ] **`core_dark/timers_history_populated/dark`** — Session history and a chosen focus task (dark; data `populated` + `history`) — *not rendered yet*
- [ ] **`core_light/timers_history_populated/light`** — Session history and a chosen focus task (light; data `populated` + `history`) — *not rendered yet*
- [ ] **`monochrome/timers_pomodoro_focus_running/dark-mono`** — POMODORO / FOCUS running, mini timer in the shell (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/timers_pomodoro_focus_running/dark-mono.png" width="200" alt="monochrome/timers_pomodoro_focus_running/dark-mono"> [full size](visual_check/screenshots/monochrome/timers_pomodoro_focus_running/dark-mono.png)
- [ ] **`monochrome/timers_pomodoro_focus_running/light-mono`** — POMODORO / FOCUS running, mini timer in the shell (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/timers_pomodoro_focus_running/light-mono.png" width="200" alt="monochrome/timers_pomodoro_focus_running/light-mono"> [full size](visual_check/screenshots/monochrome/timers_pomodoro_focus_running/light-mono.png)
- [ ] **`tablet_600dp/timers_pomodoro_focus_running/dark-w600`** — POMODORO / FOCUS running, mini timer in the shell (dark, 600dp; data `populated`) — *not rendered yet*
- [ ] **`tablet_840dp/timers_pomodoro_focus_running/dark-w840`** — POMODORO / FOCUS running, mini timer in the shell (dark, 840dp; data `populated`) — *not rendered yet*

### People

8/22 rendered

- [ ] **`core_dark/people_populated/dark`** — Grid with monograms, photos and cadence (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/people_populated/dark.png" width="200" alt="core_dark/people_populated/dark"> [full size](visual_check/screenshots/core_dark/people_populated/dark.png)
- [ ] **`core_light/people_populated/light`** — Grid with monograms, photos and cadence (light; data `populated`) — <img src="visual_check/screenshots/core_light/people_populated/light.png" width="200" alt="core_light/people_populated/light"> [full size](visual_check/screenshots/core_light/people_populated/light.png)
- [ ] **`core_dark/people_empty/dark`** — No people yet (dark; data `empty`) — *not rendered yet*
- [ ] **`core_light/people_empty/light`** — No people yet (light; data `empty`) — *not rendered yet*
- [ ] **`core_dark/people_reach_out_overdue/dark`** — Reach-out row years late, no cadence / never contacted (dark; data `populated` + `overdue`) — *not rendered yet*
- [ ] **`core_light/people_reach_out_overdue/light`** — Reach-out row years late, no cadence / never contacted (light; data `populated` + `overdue`) — *not rendered yet*
- [ ] **`core_dark/people_archived_section/dark`** — Put away section with a Put back action (dark; data `populated` + `archived`) — *not rendered yet*
- [ ] **`core_light/people_archived_section/light`** — Put away section with a Put back action (light; data `populated` + `archived`) — *not rendered yet*
- [ ] **`core_dark/people_editor_add_sheet/dark`** — PersonEditorSheet adding a person (dark; data `populated` + `editor_add`) — *not rendered yet*
- [ ] **`core_light/people_editor_add_sheet/light`** — PersonEditorSheet adding a person (light; data `populated` + `editor_add`) — *not rendered yet*
- [ ] **`core_dark/people_editor_edit_sheet/dark`** — PersonEditorSheet editing a person (dark; data `populated` + `editor_edit`) — *not rendered yet*
- [ ] **`core_light/people_editor_edit_sheet/light`** — PersonEditorSheet editing a person (light; data `populated` + `editor_edit`) — *not rendered yet*
- [ ] **`monochrome/people_populated/dark-mono`** — Grid with monograms, photos and cadence (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/people_populated/dark-mono.png" width="200" alt="monochrome/people_populated/dark-mono"> [full size](visual_check/screenshots/monochrome/people_populated/dark-mono.png)
- [ ] **`monochrome/people_populated/light-mono`** — Grid with monograms, photos and cadence (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/people_populated/light-mono.png" width="200" alt="monochrome/people_populated/light-mono"> [full size](visual_check/screenshots/monochrome/people_populated/light-mono.png)
- [ ] **`dynamic_color/people_populated/dark-dynamic`** — Grid with monograms, photos and cadence (dark, dynamic colour; data `populated`) — *not rendered yet*
- [ ] **`dynamic_color/people_populated/light-dynamic`** — Grid with monograms, photos and cadence (light, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/people_populated/light-dynamic.png" width="200" alt="dynamic_color/people_populated/light-dynamic"> [full size](visual_check/screenshots/dynamic_color/people_populated/light-dynamic.png)
- [ ] **`font_150/people_populated/dark-f1.5`** — Grid with monograms, photos and cadence (dark, 1.5x text; data `populated`) — *not rendered yet*
- [ ] **`font_200/people_populated/dark-f2`** — Grid with monograms, photos and cadence (dark, 2x text; data `populated`) — <img src="visual_check/screenshots/font_200/people_populated/dark-f2.png" width="200" alt="font_200/people_populated/dark-f2"> [full size](visual_check/screenshots/font_200/people_populated/dark-f2.png)
- [ ] **`narrow_320dp/people_populated/dark-w320`** — Grid with monograms, photos and cadence (dark, 320dp; data `populated`) — <img src="visual_check/screenshots/narrow_320dp/people_populated/dark-w320.png" width="200" alt="narrow_320dp/people_populated/dark-w320"> [full size](visual_check/screenshots/narrow_320dp/people_populated/dark-w320.png)
- [ ] **`rtl/people_populated/dark-rtl`** — Grid with monograms, photos and cadence (dark, RTL; data `populated`) — <img src="visual_check/screenshots/rtl/people_populated/dark-rtl.png" width="200" alt="rtl/people_populated/dark-rtl"> [full size](visual_check/screenshots/rtl/people_populated/dark-rtl.png)
- [ ] **`tablet_600dp/people_populated/dark-w600`** — Grid with monograms, photos and cadence (dark, 600dp; data `populated`) — *not rendered yet*
- [ ] **`tablet_840dp/people_populated/dark-w840`** — Grid with monograms, photos and cadence (dark, 840dp; data `populated`) — *not rendered yet*

### Person Detail

0/8 rendered

- [ ] **`core_dark/person_detail_with_moments/dark`** — Timeline of moments, birthday and reminder scheduled (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/person_detail_with_moments/light`** — Timeline of moments, birthday and reminder scheduled (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/person_detail_no_moments/dark`** — Empty timeline (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/person_detail_no_moments/light`** — Empty timeline (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/person_detail_moment_composer/dark`** — MomentComposer open (dark; data `populated` + `moment_composer`) — *not rendered yet*
- [ ] **`core_light/person_detail_moment_composer/light`** — MomentComposer open (light; data `populated` + `moment_composer`) — *not rendered yet*
- [ ] **`core_dark/person_detail_edit_sheet/dark`** — PersonDetailEditor open (dark; data `populated` + `edit_sheet`) — *not rendered yet*
- [ ] **`core_light/person_detail_edit_sheet/light`** — PersonDetailEditor open (light; data `populated` + `edit_sheet`) — *not rendered yet*

### Quotes

1/14 rendered

- [ ] **`core_dark/quotes_daily_and_library/dark`** — Daily card, library and category filter (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/quotes_daily_and_library/dark.png" width="200" alt="core_dark/quotes_daily_and_library/dark"> [full size](visual_check/screenshots/core_dark/quotes_daily_and_library/dark.png)
- [ ] **`core_light/quotes_daily_and_library/light`** — Daily card, library and category filter (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/quotes_spotlight/dark`** — Quote spotlight from Surprise me (dark; data `populated` + `spotlight`) — *not rendered yet*
- [ ] **`core_light/quotes_spotlight/light`** — Quote spotlight from Surprise me (light; data `populated` + `spotlight`) — *not rendered yet*
- [ ] **`core_dark/quotes_search_and_favourites/dark`** — Search query with Favourites only on (dark; data `populated` + `search_favourites`) — *not rendered yet*
- [ ] **`core_light/quotes_search_and_favourites/light`** — Search query with Favourites only on (light; data `populated` + `search_favourites`) — *not rendered yet*
- [ ] **`core_dark/quotes_empty/dark`** — No quotes match / empty library (dark; data `empty`) — *not rendered yet*
- [ ] **`core_light/quotes_empty/light`** — No quotes match / empty library (light; data `empty`) — *not rendered yet*
- [ ] **`core_dark/quotes_share_image/dark`** — QuoteShareImage rendered for sharing (dark; data `populated` + `share_image`) — *not rendered yet*
- [ ] **`core_light/quotes_share_image/light`** — QuoteShareImage rendered for sharing (light; data `populated` + `share_image`) — *not rendered yet*
- [ ] **`monochrome/quotes_daily_and_library/dark-mono`** — Daily card, library and category filter (dark, mono; data `populated`) — *not rendered yet*
- [ ] **`monochrome/quotes_daily_and_library/light-mono`** — Daily card, library and category filter (light, mono; data `populated`) — *not rendered yet*
- [ ] **`tablet_600dp/quotes_daily_and_library/dark-w600`** — Daily card, library and category filter (dark, 600dp; data `populated`) — *not rendered yet*
- [ ] **`tablet_840dp/quotes_daily_and_library/dark-w840`** — Daily card, library and category filter (dark, 840dp; data `populated`) — *not rendered yet*

### Reminders

1/10 rendered

- [ ] **`core_dark/reminders_populated_with_preview/dark`** — Smart input preview, upcoming and missed sweep (dark; data `populated` + `input_preview`) — <img src="visual_check/screenshots/core_dark/reminders_populated_with_preview/dark.png" width="200" alt="core_dark/reminders_populated_with_preview/dark"> [full size](visual_check/screenshots/core_dark/reminders_populated_with_preview/dark.png)
- [ ] **`core_light/reminders_populated_with_preview/light`** — Smart input preview, upcoming and missed sweep (light; data `populated` + `input_preview`) — *not rendered yet*
- [ ] **`core_dark/reminders_empty/dark`** — Dashed empty state (dark; data `empty`) — *not rendered yet*
- [ ] **`core_light/reminders_empty/light`** — Dashed empty state (light; data `empty`) — *not rendered yet*
- [ ] **`core_dark/reminders_missed_sweep/dark`** — Missed tasks list without an input preview (dark; data `populated` + `missed`) — *not rendered yet*
- [ ] **`core_light/reminders_missed_sweep/light`** — Missed tasks list without an input preview (light; data `populated` + `missed`) — *not rendered yet*
- [ ] **`monochrome/reminders_populated_with_preview/dark-mono`** — Smart input preview, upcoming and missed sweep (dark, mono; data `populated` + `input_preview`) — *not rendered yet*
- [ ] **`monochrome/reminders_populated_with_preview/light-mono`** — Smart input preview, upcoming and missed sweep (light, mono; data `populated` + `input_preview`) — *not rendered yet*
- [ ] **`tablet_600dp/reminders_populated_with_preview/dark-w600`** — Smart input preview, upcoming and missed sweep (dark, 600dp; data `populated` + `input_preview`) — *not rendered yet*
- [ ] **`tablet_840dp/reminders_populated_with_preview/dark-w840`** — Smart input preview, upcoming and missed sweep (dark, 840dp; data `populated` + `input_preview`) — *not rendered yet*

### Settings

0/6 rendered

- [ ] **`core_dark/settings_populated/dark`** — Name, theme, dynamic colour, mono, quote hour, cadence, backup (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/settings_populated/light`** — Name, theme, dynamic colour, mono, quote hour, cadence, backup (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/settings_loading/dark`** — SettingsUiState.isLoading = true (dark; data `loading`) — *not rendered yet*
- [ ] **`core_light/settings_loading/light`** — SettingsUiState.isLoading = true (light; data `loading`) — *not rendered yet*
- [ ] **`core_dark/settings_message_banner/dark`** — Export/import/seed result message shown (dark; data `populated` + `message`) — *not rendered yet*
- [ ] **`core_light/settings_message_banner/light`** — Export/import/seed result message shown (light; data `populated` + `message`) — *not rendered yet*

### Licences

0/2 rendered

- [ ] **`core_dark/licences_default/dark`** — Bundled font and library licences (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/licences_default/light`** — Bundled font and library licences (light; data `populated`) — *not rendered yet*

### Onboarding

0/8 rendered

- [ ] **`core_dark/onboarding_welcome/dark`** — Page 1 — name (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/onboarding_welcome/light`** — Page 1 — name (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/onboarding_permission_undecided/dark`** — Page 2 — Allow notifications (never asked) (dark; data `populated` + `permission_undecided`) — *not rendered yet*
- [ ] **`core_light/onboarding_permission_undecided/light`** — Page 2 — Allow notifications (never asked) (light; data `populated` + `permission_undecided`) — *not rendered yet*
- [ ] **`core_dark/onboarding_permission_denied/dark`** — Page 2 — Open notification settings (refused twice) (dark; data `populated` + `permission_denied`) — *not rendered yet*
- [ ] **`core_light/onboarding_permission_denied/light`** — Page 2 — Open notification settings (refused twice) (light; data `populated` + `permission_denied`) — *not rendered yet*
- [ ] **`core_dark/onboarding_purpose/dark`** — Page 3 — purpose (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/onboarding_purpose/light`** — Page 3 — purpose (light; data `populated`) — *not rendered yet*

### Shell and Adaptive Navigation

1/8 rendered

- [ ] **`core_dark/shell_compact_mini_timer/dark`** — Compact bottom bar + MiniTimer mid-session (dark; data `populated` + `mini_timer`) — <img src="visual_check/screenshots/core_dark/shell_compact_mini_timer/dark.png" width="200" alt="core_dark/shell_compact_mini_timer/dark"> [full size](visual_check/screenshots/core_dark/shell_compact_mini_timer/dark.png)
- [ ] **`core_light/shell_compact_mini_timer/light`** — Compact bottom bar + MiniTimer mid-session (light; data `populated` + `mini_timer`) — *not rendered yet*
- [ ] **`core_dark/shell_medium_rail/dark`** — 600dp navigation rail (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/shell_medium_rail/light`** — 600dp navigation rail (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/shell_expanded_rail/dark`** — 840dp navigation rail (dark; data `populated`) — *not rendered yet*
- [ ] **`core_light/shell_expanded_rail/light`** — 840dp navigation rail (light; data `populated`) — *not rendered yet*
- [ ] **`core_dark/shell_splash_loading/dark`** — RootUiState.isReady = false (dark; data `loading` + `splash`) — *not rendered yet*
- [ ] **`core_light/shell_splash_loading/light`** — RootUiState.isReady = false (light; data `loading` + `splash`) — *not rendered yet*

### Edge Empty States

1/1 rendered

- [ ] **`hostile_data/hostile_empty_states/light-f1.5`** — light theme, empty reminders (light, 1.5x text; data `hostile`) — <img src="visual_check/screenshots/hostile_data/hostile_empty_states/light-f1.5.png" width="200" alt="hostile_data/hostile_empty_states/light-f1.5"> [full size](visual_check/screenshots/hostile_data/hostile_empty_states/light-f1.5.png)

### Edge Hostile People

1/1 rendered

- [ ] **`hostile_data/hostile_people/dark-f1.5`** — 1.5x text, long name, 3,988 days late (dark, 1.5x text; data `hostile`) — <img src="visual_check/screenshots/hostile_data/hostile_people/dark-f1.5.png" width="200" alt="hostile_data/hostile_people/dark-f1.5"> [full size](visual_check/screenshots/hostile_data/hostile_people/dark-f1.5.png)

### Edge Task Detail with Voice Notes

1/1 rendered

- [ ] **`hostile_data/hostile_task_detail_voice/dark-f1.5`** — 1.5x text, two voice notes (dark, 1.5x text; data `hostile`) — <img src="visual_check/screenshots/hostile_data/hostile_task_detail_voice/dark-f1.5.png" width="200" alt="hostile_data/hostile_task_detail_voice/dark-f1.5"> [full size](visual_check/screenshots/hostile_data/hostile_task_detail_voice/dark-f1.5.png)

### Edge Hostile Tasks

1/1 rendered

- [ ] **`hostile_data/hostile_tasks/dark-f1.5`** — 1.5x text, 130-char title, due 2022 (dark, 1.5x text; data `hostile`) — <img src="visual_check/screenshots/hostile_data/hostile_tasks/dark-f1.5.png" width="200" alt="hostile_data/hostile_tasks/dark-f1.5"> [full size](visual_check/screenshots/hostile_data/hostile_tasks/dark-f1.5.png)

## Conditions and capture groups

| Group | Captures | Ready | Condition |
|---|---:|---:|---|
| `core_dark` | 63 | 9 | baseline (dark, 1.0×, 393dp, LTR) |
| `core_light` | 63 | 6 | theme=light |
| `monochrome` | 12 | 8 | monochrome=True, theme=dark + light |
| `dynamic_color` | 6 | 3 | dynamic_color=True, theme=dark + light |
| `font_150` | 3 | 0 | font_scale=1.5 |
| `font_200` | 3 | 3 | font_scale=2.0 |
| `narrow_320dp` | 3 | 3 | width_dp=320, height_dp=445 |
| `rtl` | 3 | 3 | direction=rtl |
| `hostile_data` | 4 | 4 | font_scale=1.5, theme=dark (+ 1 light empty state) |
| `tablet_600dp` | 6 | 0 | width_dp=600, height_dp=960 |
| `tablet_840dp` | 6 | 0 | width_dp=840, height_dp=1184 |
| **Total** | **172** | **39** | |

A literal Cartesian product of 63 states × 4 palettes × 7 condition classes, plus dynamic colour on every screen, would be **2,646 PNGs**. This manifest is exhaustive over *states* and covers every palette / condition class where the design can break, at a reviewable size.

## How to capture the rest

```bash
./scripts/visual_check_rebase.sh
./gradlew :screenshots:recordPaparazziDebug -Ppaparazzi.test.record=true --rerun-tasks
python3 scripts/visual_check.py validate
python3 scripts/visual_check.py report
```

`visual_check_rebase.sh` fetches and rebases onto the current branch, then regenerates and validates the manifest before anything is pushed. The manual workflow does the same rebase before recording and again before committing, so the upload always sits on top of the latest `dev`.

Paparazzi writes PNGs to `screenshots/src/test/snapshots/images/`; `report` sorts them into `visual_check/screenshots/<group>/<surface>_<state>/<condition>.png` and rebuilds this checklist. `.github/workflows/visual-check.yml` does the same in CI, uploads the `visual-check` artifact, and commits `visual_check.md` plus the staged PNGs back to the branch when run manually with `commit_report` enabled.

Each *not rendered yet* row needs a `paparazzi.snapshot { ... }` JUnit `@Test` in `screenshots/src/test/kotlin/com/mahimmazidul/tiringbiring/screenshots/` calling the real composable, the fixture described in the row, and the condition from its group.

## Manual device pass (not renderable on the JVM)

- [ ] **`widget.tall_with_tasks`** — TodayTasksWidget 250x180dp, up to 4 open tasks (Glance RemoteViews)
- [ ] **`widget.tall_empty`** — TodayTasksWidget 250x180dp, empty copy
- [ ] **`widget.short_with_tasks`** — TodayTasksWidget 180x110dp, up to 4 open tasks
- [ ] **`widget.short_empty`** — TodayTasksWidget 180x110dp, empty copy
- [ ] **`system.notification_permission_dialog`** — Android 13+ runtime notification dialog
- [ ] **`system.notification_shade`** — Timer / reminder / grouped missed-task notification
- [ ] **`system.snooze_from_notification`** — Snooze action straight from the shade
- [ ] **`system.keyboard_sheets`** — Sheets with the IME open (AddTaskSheet, PersonEditorSheet)
- [ ] **`system.exact_alarm`** — Exact alarm firing + reboot / timezone reschedule
- [ ] **`system.microphone_permission`** — RECORD_AUDIO grant and refusal, dictation, voice note
- [ ] **`system.photo_picker`** — Avatar / attachment picker and decode failure
- [ ] **`system.undo_after_delete`** — Timed undo bar expiry on a real device
