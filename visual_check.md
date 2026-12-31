# visual_check.md — manual visual inspection

**156 screenshots** cover **59 distinct screen/state combinations** in 12 capture groups. **156** are ready to inspect below; **0** more have Paparazzi `@Test` methods and appear after running the workflow; **0** still need new tests. **22** system/widget states need a real device and are listed at the end.

Generated from [`visual_check.yml`](visual_check.yml) by [`scripts/visual_check.py`](scripts/visual_check.py). Images are organized as `visual_check/screenshots/<group>/<surface>_<state>/<condition>.png`. Tick a box as you inspect it.

Every capture names a `fixture` from [`visual_check/data/sample_data.json`](visual_check/data/sample_data.json): `populated` (24 tasks, 9 people, 8 moments, 10 quotes, 8 reminders, 5 habits, 10 focus sessions, voice notes, attachments, templates), `empty`, `loading` or `hostile`. An optional `overlay` sets the UI state (undo bar, selection, sheet, preview, sheet composer, break phase) on top of that fixture. The data is generated with a fixed seed (20261225) so screenshots stay reproducible: Paparazzi renders the real composables with these in-memory models, not with live or random device data.

## Contents

- [Dashboard](#dashboard) — 16/16 rendered
- [Tasks Board](#tasks-board) — 22/22 rendered
- [Tasks Calendar](#tasks-calendar) — 4/4 rendered
- [Tasks Week](#tasks-week) — 4/4 rendered
- [Tasks Done](#tasks-done) — 4/4 rendered
- [Task Detail](#task-detail) — 10/10 rendered
- [Focus Timers](#focus-timers) — 18/18 rendered
- [People](#people) — 18/18 rendered
- [Person Detail](#person-detail) — 6/6 rendered
- [Quotes](#quotes) — 14/14 rendered
- [Reminders](#reminders) — 10/10 rendered
- [Settings](#settings) — 4/4 rendered
- [Notes](#notes) — 4/4 rendered
- [Paste a routine](#paste-a-routine) — 4/4 rendered
- [Licences](#licences) — 2/2 rendered
- [Onboarding](#onboarding) — 10/10 rendered
- [Shell and Adaptive Navigation](#shell-and-adaptive-navigation) — 2/2 rendered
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
| `Quotes · daily_and_library` | [![core_dark/quotes_daily_and_library/dark](visual_check/screenshots/core_dark/quotes_daily_and_library/dark.png)](visual_check/screenshots/core_dark/quotes_daily_and_library/dark.png) | [![core_light/quotes_daily_and_library/light](visual_check/screenshots/core_light/quotes_daily_and_library/light.png)](visual_check/screenshots/core_light/quotes_daily_and_library/light.png) | [![monochrome/quotes_daily_and_library/dark-mono](visual_check/screenshots/monochrome/quotes_daily_and_library/dark-mono.png)](visual_check/screenshots/monochrome/quotes_daily_and_library/dark-mono.png) | [![monochrome/quotes_daily_and_library/light-mono](visual_check/screenshots/monochrome/quotes_daily_and_library/light-mono.png)](visual_check/screenshots/monochrome/quotes_daily_and_library/light-mono.png) |
| `Reminders · populated_with_preview` | [![core_dark/reminders_populated_with_preview/dark](visual_check/screenshots/core_dark/reminders_populated_with_preview/dark.png)](visual_check/screenshots/core_dark/reminders_populated_with_preview/dark.png) | [![core_light/reminders_populated_with_preview/light](visual_check/screenshots/core_light/reminders_populated_with_preview/light.png)](visual_check/screenshots/core_light/reminders_populated_with_preview/light.png) | [![monochrome/reminders_populated_with_preview/dark-mono](visual_check/screenshots/monochrome/reminders_populated_with_preview/dark-mono.png)](visual_check/screenshots/monochrome/reminders_populated_with_preview/dark-mono.png) | [![monochrome/reminders_populated_with_preview/light-mono](visual_check/screenshots/monochrome/reminders_populated_with_preview/light-mono.png)](visual_check/screenshots/monochrome/reminders_populated_with_preview/light-mono.png) |
| `Shell and Adaptive Navigation · compact_mini_timer` | [![core_dark/shell_compact_mini_timer/dark](visual_check/screenshots/core_dark/shell_compact_mini_timer/dark.png)](visual_check/screenshots/core_dark/shell_compact_mini_timer/dark.png) | [![core_light/shell_compact_mini_timer/light](visual_check/screenshots/core_light/shell_compact_mini_timer/light.png)](visual_check/screenshots/core_light/shell_compact_mini_timer/light.png) | — | — |

## Full checklist by screen

### Dashboard

16/16 rendered

- [ ] **`core_dark/dashboard_loading/dark`** — DashboardUiState.Loading shimmer (dark; data `loading`) — <img src="visual_check/screenshots/core_dark/dashboard_loading/dark.png" width="200" alt="core_dark/dashboard_loading/dark"> [full size](visual_check/screenshots/core_dark/dashboard_loading/dark.png)
- [ ] **`core_light/dashboard_loading/light`** — DashboardUiState.Loading shimmer (light; data `loading`) — <img src="visual_check/screenshots/core_light/dashboard_loading/light.png" width="200" alt="core_light/dashboard_loading/light"> [full size](visual_check/screenshots/core_light/dashboard_loading/light.png)
- [ ] **`core_dark/dashboard_ready_populated/dark`** — Ready: tasks, quote, habits, birthday, focus total (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/dashboard_ready_populated/dark.png" width="200" alt="core_dark/dashboard_ready_populated/dark"> [full size](visual_check/screenshots/core_dark/dashboard_ready_populated/dark.png)
- [ ] **`core_light/dashboard_ready_populated/light`** — Ready: tasks, quote, habits, birthday, focus total (light; data `populated`) — <img src="visual_check/screenshots/core_light/dashboard_ready_populated/light.png" width="200" alt="core_light/dashboard_ready_populated/light"> [full size](visual_check/screenshots/core_light/dashboard_ready_populated/light.png)
- [ ] **`core_dark/dashboard_ready_empty/dark`** — Ready with no tasks, habits, birthdays or reminders (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/dashboard_ready_empty/dark.png" width="200" alt="core_dark/dashboard_ready_empty/dark"> [full size](visual_check/screenshots/core_dark/dashboard_ready_empty/dark.png)
- [ ] **`core_light/dashboard_ready_empty/light`** — Ready with no tasks, habits, birthdays or reminders (light; data `empty`) — <img src="visual_check/screenshots/core_light/dashboard_ready_empty/light.png" width="200" alt="core_light/dashboard_ready_empty/light"> [full size](visual_check/screenshots/core_light/dashboard_ready_empty/light.png)
- [ ] **`core_dark/dashboard_quick_add_speed_dial/dark`** — QuickAddSpeedDial expanded (dark; data `populated` + `quick_add_speed_dial`) — <img src="visual_check/screenshots/core_dark/dashboard_quick_add_speed_dial/dark.png" width="200" alt="core_dark/dashboard_quick_add_speed_dial/dark"> [full size](visual_check/screenshots/core_dark/dashboard_quick_add_speed_dial/dark.png)
- [ ] **`core_light/dashboard_quick_add_speed_dial/light`** — QuickAddSpeedDial expanded (light; data `populated` + `quick_add_speed_dial`) — <img src="visual_check/screenshots/core_light/dashboard_quick_add_speed_dial/light.png" width="200" alt="core_light/dashboard_quick_add_speed_dial/light"> [full size](visual_check/screenshots/core_light/dashboard_quick_add_speed_dial/light.png)
- [ ] **`tall_phone/dashboard_birthday_and_anniversary/dark`** — Ready with a birthday today and a coming anniversary (dark; data `populated` + `birthday_anniversary`) — <img src="visual_check/screenshots/tall_phone/dashboard_birthday_and_anniversary/dark.png" width="200" alt="tall_phone/dashboard_birthday_and_anniversary/dark"> [full size](visual_check/screenshots/tall_phone/dashboard_birthday_and_anniversary/dark.png)
- [ ] **`tall_phone/dashboard_birthday_and_anniversary/light`** — Ready with a birthday today and a coming anniversary (light; data `populated` + `birthday_anniversary`) — <img src="visual_check/screenshots/tall_phone/dashboard_birthday_and_anniversary/light.png" width="200" alt="tall_phone/dashboard_birthday_and_anniversary/light"> [full size](visual_check/screenshots/tall_phone/dashboard_birthday_and_anniversary/light.png)
- [ ] **`monochrome/dashboard_ready_populated/dark-mono`** — Ready: tasks, quote, habits, birthday, focus total (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/dashboard_ready_populated/dark-mono.png" width="200" alt="monochrome/dashboard_ready_populated/dark-mono"> [full size](visual_check/screenshots/monochrome/dashboard_ready_populated/dark-mono.png)
- [ ] **`monochrome/dashboard_ready_populated/light-mono`** — Ready: tasks, quote, habits, birthday, focus total (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/dashboard_ready_populated/light-mono.png" width="200" alt="monochrome/dashboard_ready_populated/light-mono"> [full size](visual_check/screenshots/monochrome/dashboard_ready_populated/light-mono.png)
- [ ] **`dynamic_color/dashboard_ready_populated/dark-dynamic`** — Ready: tasks, quote, habits, birthday, focus total (dark, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/dashboard_ready_populated/dark-dynamic.png" width="200" alt="dynamic_color/dashboard_ready_populated/dark-dynamic"> [full size](visual_check/screenshots/dynamic_color/dashboard_ready_populated/dark-dynamic.png)
- [ ] **`dynamic_color/dashboard_ready_populated/light-dynamic`** — Ready: tasks, quote, habits, birthday, focus total (light, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/dashboard_ready_populated/light-dynamic.png" width="200" alt="dynamic_color/dashboard_ready_populated/light-dynamic"> [full size](visual_check/screenshots/dynamic_color/dashboard_ready_populated/light-dynamic.png)
- [ ] **`tablet_600dp/dashboard_ready_populated/dark-w600`** — Ready: tasks, quote, habits, birthday, focus total (dark, 600dp; data `populated`) — <img src="visual_check/screenshots/tablet_600dp/dashboard_ready_populated/dark-w600.png" width="200" alt="tablet_600dp/dashboard_ready_populated/dark-w600"> [full size](visual_check/screenshots/tablet_600dp/dashboard_ready_populated/dark-w600.png)
- [ ] **`tablet_840dp/dashboard_ready_populated/dark-w840`** — Ready: tasks, quote, habits, birthday, focus total (dark, 840dp; data `populated`) — <img src="visual_check/screenshots/tablet_840dp/dashboard_ready_populated/dark-w840.png" width="200" alt="tablet_840dp/dashboard_ready_populated/dark-w840"> [full size](visual_check/screenshots/tablet_840dp/dashboard_ready_populated/dark-w840.png)

### Tasks Board

22/22 rendered

- [ ] **`core_dark/tasks_board_populated/dark`** — BOARD with projects, tags, priorities, repeats and spent time (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/tasks_board_populated/dark.png" width="200" alt="core_dark/tasks_board_populated/dark"> [full size](visual_check/screenshots/core_dark/tasks_board_populated/dark.png)
- [ ] **`core_light/tasks_board_populated/light`** — BOARD with projects, tags, priorities, repeats and spent time (light; data `populated`) — <img src="visual_check/screenshots/core_light/tasks_board_populated/light.png" width="200" alt="core_light/tasks_board_populated/light"> [full size](visual_check/screenshots/core_light/tasks_board_populated/light.png)
- [ ] **`core_dark/tasks_board_empty/dark`** — BOARD with the dashed empty state (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/tasks_board_empty/dark.png" width="200" alt="core_dark/tasks_board_empty/dark"> [full size](visual_check/screenshots/core_dark/tasks_board_empty/dark.png)
- [ ] **`core_light/tasks_board_empty/light`** — BOARD with the dashed empty state (light; data `empty`) — <img src="visual_check/screenshots/core_light/tasks_board_empty/light.png" width="200" alt="core_light/tasks_board_empty/light"> [full size](visual_check/screenshots/core_light/tasks_board_empty/light.png)
- [ ] **`core_dark/tasks_board_tag_filtered/dark`** — BOARD narrowed to one tag (dark; data `populated` + `tag_filter`) — <img src="visual_check/screenshots/core_dark/tasks_board_tag_filtered/dark.png" width="200" alt="core_dark/tasks_board_tag_filtered/dark"> [full size](visual_check/screenshots/core_dark/tasks_board_tag_filtered/dark.png)
- [ ] **`core_light/tasks_board_tag_filtered/light`** — BOARD narrowed to one tag (light; data `populated` + `tag_filter`) — <img src="visual_check/screenshots/core_light/tasks_board_tag_filtered/light.png" width="200" alt="core_light/tasks_board_tag_filtered/light"> [full size](visual_check/screenshots/core_light/tasks_board_tag_filtered/light.png)
- [ ] **`core_dark/tasks_board_bulk_selecting/dark`** — Picking mode with a selection and the bulk action bar (dark; data `populated` + `selecting`) — <img src="visual_check/screenshots/core_dark/tasks_board_bulk_selecting/dark.png" width="200" alt="core_dark/tasks_board_bulk_selecting/dark"> [full size](visual_check/screenshots/core_dark/tasks_board_bulk_selecting/dark.png)
- [ ] **`core_light/tasks_board_bulk_selecting/light`** — Picking mode with a selection and the bulk action bar (light; data `populated` + `selecting`) — <img src="visual_check/screenshots/core_light/tasks_board_bulk_selecting/light.png" width="200" alt="core_light/tasks_board_bulk_selecting/light"> [full size](visual_check/screenshots/core_light/tasks_board_bulk_selecting/light.png)
- [ ] **`core_dark/tasks_board_pending_undo/dark`** — Delete undo bar above the list (dark; data `populated` + `undo`) — <img src="visual_check/screenshots/core_dark/tasks_board_pending_undo/dark.png" width="200" alt="core_dark/tasks_board_pending_undo/dark"> [full size](visual_check/screenshots/core_dark/tasks_board_pending_undo/dark.png)
- [ ] **`core_light/tasks_board_pending_undo/light`** — Delete undo bar above the list (light; data `populated` + `undo`) — <img src="visual_check/screenshots/core_light/tasks_board_pending_undo/light.png" width="200" alt="core_light/tasks_board_pending_undo/light"> [full size](visual_check/screenshots/core_light/tasks_board_pending_undo/light.png)
- [ ] **`core_dark/tasks_board_repeat_picker/dark`** — RepeatPicker: daily, every N days, weekdays, cycle (dark; data `populated` + `repeat_picker`) — <img src="visual_check/screenshots/core_dark/tasks_board_repeat_picker/dark.png" width="200" alt="core_dark/tasks_board_repeat_picker/dark"> [full size](visual_check/screenshots/core_dark/tasks_board_repeat_picker/dark.png)
- [ ] **`core_light/tasks_board_repeat_picker/light`** — RepeatPicker: daily, every N days, weekdays, cycle (light; data `populated` + `repeat_picker`) — <img src="visual_check/screenshots/core_light/tasks_board_repeat_picker/light.png" width="200" alt="core_light/tasks_board_repeat_picker/light"> [full size](visual_check/screenshots/core_light/tasks_board_repeat_picker/light.png)
- [ ] **`monochrome/tasks_board_populated/dark-mono`** — BOARD with projects, tags, priorities, repeats and spent time (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/tasks_board_populated/dark-mono.png" width="200" alt="monochrome/tasks_board_populated/dark-mono"> [full size](visual_check/screenshots/monochrome/tasks_board_populated/dark-mono.png)
- [ ] **`monochrome/tasks_board_populated/light-mono`** — BOARD with projects, tags, priorities, repeats and spent time (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/tasks_board_populated/light-mono.png" width="200" alt="monochrome/tasks_board_populated/light-mono"> [full size](visual_check/screenshots/monochrome/tasks_board_populated/light-mono.png)
- [ ] **`dynamic_color/tasks_board_populated/dark-dynamic`** — BOARD with projects, tags, priorities, repeats and spent time (dark, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/tasks_board_populated/dark-dynamic.png" width="200" alt="dynamic_color/tasks_board_populated/dark-dynamic"> [full size](visual_check/screenshots/dynamic_color/tasks_board_populated/dark-dynamic.png)
- [ ] **`dynamic_color/tasks_board_populated/light-dynamic`** — BOARD with projects, tags, priorities, repeats and spent time (light, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/tasks_board_populated/light-dynamic.png" width="200" alt="dynamic_color/tasks_board_populated/light-dynamic"> [full size](visual_check/screenshots/dynamic_color/tasks_board_populated/light-dynamic.png)
- [ ] **`font_150/tasks_board_populated/dark-f1.5`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 1.5x text; data `populated`) — <img src="visual_check/screenshots/font_150/tasks_board_populated/dark-f1.5.png" width="200" alt="font_150/tasks_board_populated/dark-f1.5"> [full size](visual_check/screenshots/font_150/tasks_board_populated/dark-f1.5.png)
- [ ] **`font_200/tasks_board_populated/dark-f2`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 2x text; data `populated`) — <img src="visual_check/screenshots/font_200/tasks_board_populated/dark-f2.png" width="200" alt="font_200/tasks_board_populated/dark-f2"> [full size](visual_check/screenshots/font_200/tasks_board_populated/dark-f2.png)
- [ ] **`narrow_320dp/tasks_board_populated/dark-w320`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 320dp; data `populated`) — <img src="visual_check/screenshots/narrow_320dp/tasks_board_populated/dark-w320.png" width="200" alt="narrow_320dp/tasks_board_populated/dark-w320"> [full size](visual_check/screenshots/narrow_320dp/tasks_board_populated/dark-w320.png)
- [ ] **`rtl/tasks_board_populated/dark-rtl`** — BOARD with projects, tags, priorities, repeats and spent time (dark, RTL; data `populated`) — <img src="visual_check/screenshots/rtl/tasks_board_populated/dark-rtl.png" width="200" alt="rtl/tasks_board_populated/dark-rtl"> [full size](visual_check/screenshots/rtl/tasks_board_populated/dark-rtl.png)
- [ ] **`tablet_600dp/tasks_board_populated/dark-w600`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 600dp; data `populated`) — <img src="visual_check/screenshots/tablet_600dp/tasks_board_populated/dark-w600.png" width="200" alt="tablet_600dp/tasks_board_populated/dark-w600"> [full size](visual_check/screenshots/tablet_600dp/tasks_board_populated/dark-w600.png)
- [ ] **`tablet_840dp/tasks_board_populated/dark-w840`** — BOARD with projects, tags, priorities, repeats and spent time (dark, 840dp; data `populated`) — <img src="visual_check/screenshots/tablet_840dp/tasks_board_populated/dark-w840.png" width="200" alt="tablet_840dp/tasks_board_populated/dark-w840"> [full size](visual_check/screenshots/tablet_840dp/tasks_board_populated/dark-w840.png)

### Tasks Calendar

4/4 rendered

- [ ] **`core_dark/tasks_calendar_populated/dark`** — CALENDAR with a dotted month and the next two weeks (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/tasks_calendar_populated/dark.png" width="200" alt="core_dark/tasks_calendar_populated/dark"> [full size](visual_check/screenshots/core_dark/tasks_calendar_populated/dark.png)
- [ ] **`core_light/tasks_calendar_populated/light`** — CALENDAR with a dotted month and the next two weeks (light; data `populated`) — <img src="visual_check/screenshots/core_light/tasks_calendar_populated/light.png" width="200" alt="core_light/tasks_calendar_populated/light"> [full size](visual_check/screenshots/core_light/tasks_calendar_populated/light.png)
- [ ] **`core_dark/tasks_calendar_empty/dark`** — CALENDAR with no dated tasks (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/tasks_calendar_empty/dark.png" width="200" alt="core_dark/tasks_calendar_empty/dark"> [full size](visual_check/screenshots/core_dark/tasks_calendar_empty/dark.png)
- [ ] **`core_light/tasks_calendar_empty/light`** — CALENDAR with no dated tasks (light; data `empty`) — <img src="visual_check/screenshots/core_light/tasks_calendar_empty/light.png" width="200" alt="core_light/tasks_calendar_empty/light"> [full size](visual_check/screenshots/core_light/tasks_calendar_empty/light.png)

### Tasks Week

4/4 rendered

- [ ] **`core_dark/tasks_week_populated/dark`** — WEEK with repeating rows and empty days (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/tasks_week_populated/dark.png" width="200" alt="core_dark/tasks_week_populated/dark"> [full size](visual_check/screenshots/core_dark/tasks_week_populated/dark.png)
- [ ] **`core_light/tasks_week_populated/light`** — WEEK with repeating rows and empty days (light; data `populated`) — <img src="visual_check/screenshots/core_light/tasks_week_populated/light.png" width="200" alt="core_light/tasks_week_populated/light"> [full size](visual_check/screenshots/core_light/tasks_week_populated/light.png)
- [ ] **`core_dark/tasks_week_empty/dark`** — WEEK with nothing on any day (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/tasks_week_empty/dark.png" width="200" alt="core_dark/tasks_week_empty/dark"> [full size](visual_check/screenshots/core_dark/tasks_week_empty/dark.png)
- [ ] **`core_light/tasks_week_empty/light`** — WEEK with nothing on any day (light; data `empty`) — <img src="visual_check/screenshots/core_light/tasks_week_empty/light.png" width="200" alt="core_light/tasks_week_empty/light"> [full size](visual_check/screenshots/core_light/tasks_week_empty/light.png)

### Tasks Done

4/4 rendered

- [ ] **`core_dark/tasks_done_populated/dark`** — DONE grouped under Today / Yesterday / date, weekly count (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/tasks_done_populated/dark.png" width="200" alt="core_dark/tasks_done_populated/dark"> [full size](visual_check/screenshots/core_dark/tasks_done_populated/dark.png)
- [ ] **`core_light/tasks_done_populated/light`** — DONE grouped under Today / Yesterday / date, weekly count (light; data `populated`) — <img src="visual_check/screenshots/core_light/tasks_done_populated/light.png" width="200" alt="core_light/tasks_done_populated/light"> [full size](visual_check/screenshots/core_light/tasks_done_populated/light.png)
- [ ] **`core_dark/tasks_done_empty/dark`** — DONE with no history (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/tasks_done_empty/dark.png" width="200" alt="core_dark/tasks_done_empty/dark"> [full size](visual_check/screenshots/core_dark/tasks_done_empty/dark.png)
- [ ] **`core_light/tasks_done_empty/light`** — DONE with no history (light; data `empty`) — <img src="visual_check/screenshots/core_light/tasks_done_empty/light.png" width="200" alt="core_light/tasks_done_empty/light"> [full size](visual_check/screenshots/core_light/tasks_done_empty/light.png)

### Task Detail

10/10 rendered

- [ ] **`core_dark/task_detail_ready_with_media/dark`** — Ready with description, attachments and voice notes (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/task_detail_ready_with_media/dark.png" width="200" alt="core_dark/task_detail_ready_with_media/dark"> [full size](visual_check/screenshots/core_dark/task_detail_ready_with_media/dark.png)
- [ ] **`core_light/task_detail_ready_with_media/light`** — Ready with description, attachments and voice notes (light; data `populated`) — <img src="visual_check/screenshots/core_light/task_detail_ready_with_media/light.png" width="200" alt="core_light/task_detail_ready_with_media/light"> [full size](visual_check/screenshots/core_light/task_detail_ready_with_media/light.png)
- [ ] **`core_dark/task_detail_minimal/dark`** — Ready: title only (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/task_detail_minimal/dark.png" width="200" alt="core_dark/task_detail_minimal/dark"> [full size](visual_check/screenshots/core_dark/task_detail_minimal/dark.png)
- [ ] **`core_light/task_detail_minimal/light`** — Ready: title only (light; data `populated`) — <img src="visual_check/screenshots/core_light/task_detail_minimal/light.png" width="200" alt="core_light/task_detail_minimal/light"> [full size](visual_check/screenshots/core_light/task_detail_minimal/light.png)
- [ ] **`core_dark/task_detail_loading/dark`** — TaskDetailUiState.Loading (dark; data `loading`) — <img src="visual_check/screenshots/core_dark/task_detail_loading/dark.png" width="200" alt="core_dark/task_detail_loading/dark"> [full size](visual_check/screenshots/core_dark/task_detail_loading/dark.png)
- [ ] **`core_light/task_detail_loading/light`** — TaskDetailUiState.Loading (light; data `loading`) — <img src="visual_check/screenshots/core_light/task_detail_loading/light.png" width="200" alt="core_light/task_detail_loading/light"> [full size](visual_check/screenshots/core_light/task_detail_loading/light.png)
- [ ] **`font_150/task_detail_ready_with_media/dark-f1.5`** — Ready with description, attachments and voice notes (dark, 1.5x text; data `populated`) — <img src="visual_check/screenshots/font_150/task_detail_ready_with_media/dark-f1.5.png" width="200" alt="font_150/task_detail_ready_with_media/dark-f1.5"> [full size](visual_check/screenshots/font_150/task_detail_ready_with_media/dark-f1.5.png)
- [ ] **`font_200/task_detail_ready_with_media/dark-f2`** — Ready with description, attachments and voice notes (dark, 2x text; data `populated`) — <img src="visual_check/screenshots/font_200/task_detail_ready_with_media/dark-f2.png" width="200" alt="font_200/task_detail_ready_with_media/dark-f2"> [full size](visual_check/screenshots/font_200/task_detail_ready_with_media/dark-f2.png)
- [ ] **`narrow_320dp/task_detail_ready_with_media/dark-w320`** — Ready with description, attachments and voice notes (dark, 320dp; data `populated`) — <img src="visual_check/screenshots/narrow_320dp/task_detail_ready_with_media/dark-w320.png" width="200" alt="narrow_320dp/task_detail_ready_with_media/dark-w320"> [full size](visual_check/screenshots/narrow_320dp/task_detail_ready_with_media/dark-w320.png)
- [ ] **`rtl/task_detail_ready_with_media/dark-rtl`** — Ready with description, attachments and voice notes (dark, RTL; data `populated`) — <img src="visual_check/screenshots/rtl/task_detail_ready_with_media/dark-rtl.png" width="200" alt="rtl/task_detail_ready_with_media/dark-rtl"> [full size](visual_check/screenshots/rtl/task_detail_ready_with_media/dark-rtl.png)

### Focus Timers

18/18 rendered

- [ ] **`core_dark/timers_pomodoro_focus_running/dark`** — POMODORO / FOCUS running, mini timer in the shell (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/timers_pomodoro_focus_running/dark.png" width="200" alt="core_dark/timers_pomodoro_focus_running/dark"> [full size](visual_check/screenshots/core_dark/timers_pomodoro_focus_running/dark.png)
- [ ] **`core_light/timers_pomodoro_focus_running/light`** — POMODORO / FOCUS running, mini timer in the shell (light; data `populated`) — <img src="visual_check/screenshots/core_light/timers_pomodoro_focus_running/light.png" width="200" alt="core_light/timers_pomodoro_focus_running/light"> [full size](visual_check/screenshots/core_light/timers_pomodoro_focus_running/light.png)
- [ ] **`core_dark/timers_pomodoro_idle/dark`** — POMODORO idle, 25/5 profile (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/timers_pomodoro_idle/dark.png" width="200" alt="core_dark/timers_pomodoro_idle/dark"> [full size](visual_check/screenshots/core_dark/timers_pomodoro_idle/dark.png)
- [ ] **`core_light/timers_pomodoro_idle/light`** — POMODORO idle, 25/5 profile (light; data `populated`) — <img src="visual_check/screenshots/core_light/timers_pomodoro_idle/light.png" width="200" alt="core_light/timers_pomodoro_idle/light"> [full size](visual_check/screenshots/core_light/timers_pomodoro_idle/light.png)
- [ ] **`core_dark/timers_pomodoro_short_break/dark`** — SHORT_BREAK with 50/10 profile (dark; data `populated` + `short_break`) — <img src="visual_check/screenshots/core_dark/timers_pomodoro_short_break/dark.png" width="200" alt="core_dark/timers_pomodoro_short_break/dark"> [full size](visual_check/screenshots/core_dark/timers_pomodoro_short_break/dark.png)
- [ ] **`core_light/timers_pomodoro_short_break/light`** — SHORT_BREAK with 50/10 profile (light; data `populated` + `short_break`) — <img src="visual_check/screenshots/core_light/timers_pomodoro_short_break/light.png" width="200" alt="core_light/timers_pomodoro_short_break/light"> [full size](visual_check/screenshots/core_light/timers_pomodoro_short_break/light.png)
- [ ] **`core_dark/timers_pomodoro_long_break/dark`** — LONG_BREAK with 90/20 profile (dark; data `populated` + `long_break`) — <img src="visual_check/screenshots/core_dark/timers_pomodoro_long_break/dark.png" width="200" alt="core_dark/timers_pomodoro_long_break/dark"> [full size](visual_check/screenshots/core_dark/timers_pomodoro_long_break/dark.png)
- [ ] **`core_light/timers_pomodoro_long_break/light`** — LONG_BREAK with 90/20 profile (light; data `populated` + `long_break`) — <img src="visual_check/screenshots/core_light/timers_pomodoro_long_break/light.png" width="200" alt="core_light/timers_pomodoro_long_break/light"> [full size](visual_check/screenshots/core_light/timers_pomodoro_long_break/light.png)
- [ ] **`core_dark/timers_flow_mode/dark`** — FLOW counting up with a break budget (dark; data `populated` + `flow`) — <img src="visual_check/screenshots/core_dark/timers_flow_mode/dark.png" width="200" alt="core_dark/timers_flow_mode/dark"> [full size](visual_check/screenshots/core_dark/timers_flow_mode/dark.png)
- [ ] **`core_light/timers_flow_mode/light`** — FLOW counting up with a break budget (light; data `populated` + `flow`) — <img src="visual_check/screenshots/core_light/timers_flow_mode/light.png" width="200" alt="core_light/timers_flow_mode/light"> [full size](visual_check/screenshots/core_light/timers_flow_mode/light.png)
- [ ] **`core_dark/timers_flow_break_available/dark`** — FLOW with a payable break ready (dark; data `populated` + `flow_break`) — <img src="visual_check/screenshots/core_dark/timers_flow_break_available/dark.png" width="200" alt="core_dark/timers_flow_break_available/dark"> [full size](visual_check/screenshots/core_dark/timers_flow_break_available/dark.png)
- [ ] **`core_light/timers_flow_break_available/light`** — FLOW with a payable break ready (light; data `populated` + `flow_break`) — <img src="visual_check/screenshots/core_light/timers_flow_break_available/light.png" width="200" alt="core_light/timers_flow_break_available/light"> [full size](visual_check/screenshots/core_light/timers_flow_break_available/light.png)
- [ ] **`core_dark/timers_history_populated/dark`** — Session history and a chosen focus task (dark; data `populated` + `history`) — <img src="visual_check/screenshots/core_dark/timers_history_populated/dark.png" width="200" alt="core_dark/timers_history_populated/dark"> [full size](visual_check/screenshots/core_dark/timers_history_populated/dark.png)
- [ ] **`core_light/timers_history_populated/light`** — Session history and a chosen focus task (light; data `populated` + `history`) — <img src="visual_check/screenshots/core_light/timers_history_populated/light.png" width="200" alt="core_light/timers_history_populated/light"> [full size](visual_check/screenshots/core_light/timers_history_populated/light.png)
- [ ] **`monochrome/timers_pomodoro_focus_running/dark-mono`** — POMODORO / FOCUS running, mini timer in the shell (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/timers_pomodoro_focus_running/dark-mono.png" width="200" alt="monochrome/timers_pomodoro_focus_running/dark-mono"> [full size](visual_check/screenshots/monochrome/timers_pomodoro_focus_running/dark-mono.png)
- [ ] **`monochrome/timers_pomodoro_focus_running/light-mono`** — POMODORO / FOCUS running, mini timer in the shell (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/timers_pomodoro_focus_running/light-mono.png" width="200" alt="monochrome/timers_pomodoro_focus_running/light-mono"> [full size](visual_check/screenshots/monochrome/timers_pomodoro_focus_running/light-mono.png)
- [ ] **`tablet_600dp/timers_pomodoro_focus_running/dark-w600`** — POMODORO / FOCUS running, mini timer in the shell (dark, 600dp; data `populated`) — <img src="visual_check/screenshots/tablet_600dp/timers_pomodoro_focus_running/dark-w600.png" width="200" alt="tablet_600dp/timers_pomodoro_focus_running/dark-w600"> [full size](visual_check/screenshots/tablet_600dp/timers_pomodoro_focus_running/dark-w600.png)
- [ ] **`tablet_840dp/timers_pomodoro_focus_running/dark-w840`** — POMODORO / FOCUS running, mini timer in the shell (dark, 840dp; data `populated`) — <img src="visual_check/screenshots/tablet_840dp/timers_pomodoro_focus_running/dark-w840.png" width="200" alt="tablet_840dp/timers_pomodoro_focus_running/dark-w840"> [full size](visual_check/screenshots/tablet_840dp/timers_pomodoro_focus_running/dark-w840.png)

### People

18/18 rendered

- [ ] **`core_dark/people_populated/dark`** — Grid with monograms, photos and cadence (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/people_populated/dark.png" width="200" alt="core_dark/people_populated/dark"> [full size](visual_check/screenshots/core_dark/people_populated/dark.png)
- [ ] **`core_light/people_populated/light`** — Grid with monograms, photos and cadence (light; data `populated`) — <img src="visual_check/screenshots/core_light/people_populated/light.png" width="200" alt="core_light/people_populated/light"> [full size](visual_check/screenshots/core_light/people_populated/light.png)
- [ ] **`core_dark/people_empty/dark`** — No people yet (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/people_empty/dark.png" width="200" alt="core_dark/people_empty/dark"> [full size](visual_check/screenshots/core_dark/people_empty/dark.png)
- [ ] **`core_light/people_empty/light`** — No people yet (light; data `empty`) — <img src="visual_check/screenshots/core_light/people_empty/light.png" width="200" alt="core_light/people_empty/light"> [full size](visual_check/screenshots/core_light/people_empty/light.png)
- [ ] **`core_dark/people_reach_out_overdue/dark`** — Reach-out row years late, no cadence / never contacted (dark; data `populated` + `overdue`) — <img src="visual_check/screenshots/core_dark/people_reach_out_overdue/dark.png" width="200" alt="core_dark/people_reach_out_overdue/dark"> [full size](visual_check/screenshots/core_dark/people_reach_out_overdue/dark.png)
- [ ] **`core_light/people_reach_out_overdue/light`** — Reach-out row years late, no cadence / never contacted (light; data `populated` + `overdue`) — <img src="visual_check/screenshots/core_light/people_reach_out_overdue/light.png" width="200" alt="core_light/people_reach_out_overdue/light"> [full size](visual_check/screenshots/core_light/people_reach_out_overdue/light.png)
- [ ] **`core_dark/people_archived_section/dark`** — Put away section with a Put back action (dark; data `populated` + `archived`) — <img src="visual_check/screenshots/core_dark/people_archived_section/dark.png" width="200" alt="core_dark/people_archived_section/dark"> [full size](visual_check/screenshots/core_dark/people_archived_section/dark.png)
- [ ] **`core_light/people_archived_section/light`** — Put away section with a Put back action (light; data `populated` + `archived`) — <img src="visual_check/screenshots/core_light/people_archived_section/light.png" width="200" alt="core_light/people_archived_section/light"> [full size](visual_check/screenshots/core_light/people_archived_section/light.png)
- [ ] **`monochrome/people_populated/dark-mono`** — Grid with monograms, photos and cadence (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/people_populated/dark-mono.png" width="200" alt="monochrome/people_populated/dark-mono"> [full size](visual_check/screenshots/monochrome/people_populated/dark-mono.png)
- [ ] **`monochrome/people_populated/light-mono`** — Grid with monograms, photos and cadence (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/people_populated/light-mono.png" width="200" alt="monochrome/people_populated/light-mono"> [full size](visual_check/screenshots/monochrome/people_populated/light-mono.png)
- [ ] **`dynamic_color/people_populated/dark-dynamic`** — Grid with monograms, photos and cadence (dark, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/people_populated/dark-dynamic.png" width="200" alt="dynamic_color/people_populated/dark-dynamic"> [full size](visual_check/screenshots/dynamic_color/people_populated/dark-dynamic.png)
- [ ] **`dynamic_color/people_populated/light-dynamic`** — Grid with monograms, photos and cadence (light, dynamic colour; data `populated`) — <img src="visual_check/screenshots/dynamic_color/people_populated/light-dynamic.png" width="200" alt="dynamic_color/people_populated/light-dynamic"> [full size](visual_check/screenshots/dynamic_color/people_populated/light-dynamic.png)
- [ ] **`font_150/people_populated/dark-f1.5`** — Grid with monograms, photos and cadence (dark, 1.5x text; data `populated`) — <img src="visual_check/screenshots/font_150/people_populated/dark-f1.5.png" width="200" alt="font_150/people_populated/dark-f1.5"> [full size](visual_check/screenshots/font_150/people_populated/dark-f1.5.png)
- [ ] **`font_200/people_populated/dark-f2`** — Grid with monograms, photos and cadence (dark, 2x text; data `populated`) — <img src="visual_check/screenshots/font_200/people_populated/dark-f2.png" width="200" alt="font_200/people_populated/dark-f2"> [full size](visual_check/screenshots/font_200/people_populated/dark-f2.png)
- [ ] **`narrow_320dp/people_populated/dark-w320`** — Grid with monograms, photos and cadence (dark, 320dp; data `populated`) — <img src="visual_check/screenshots/narrow_320dp/people_populated/dark-w320.png" width="200" alt="narrow_320dp/people_populated/dark-w320"> [full size](visual_check/screenshots/narrow_320dp/people_populated/dark-w320.png)
- [ ] **`rtl/people_populated/dark-rtl`** — Grid with monograms, photos and cadence (dark, RTL; data `populated`) — <img src="visual_check/screenshots/rtl/people_populated/dark-rtl.png" width="200" alt="rtl/people_populated/dark-rtl"> [full size](visual_check/screenshots/rtl/people_populated/dark-rtl.png)
- [ ] **`tablet_600dp/people_populated/dark-w600`** — Grid with monograms, photos and cadence (dark, 600dp; data `populated`) — <img src="visual_check/screenshots/tablet_600dp/people_populated/dark-w600.png" width="200" alt="tablet_600dp/people_populated/dark-w600"> [full size](visual_check/screenshots/tablet_600dp/people_populated/dark-w600.png)
- [ ] **`tablet_840dp/people_populated/dark-w840`** — Grid with monograms, photos and cadence (dark, 840dp; data `populated`) — <img src="visual_check/screenshots/tablet_840dp/people_populated/dark-w840.png" width="200" alt="tablet_840dp/people_populated/dark-w840"> [full size](visual_check/screenshots/tablet_840dp/people_populated/dark-w840.png)

### Person Detail

6/6 rendered

- [ ] **`core_dark/person_detail_with_moments/dark`** — Timeline of moments, birthday and reminder scheduled (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/person_detail_with_moments/dark.png" width="200" alt="core_dark/person_detail_with_moments/dark"> [full size](visual_check/screenshots/core_dark/person_detail_with_moments/dark.png)
- [ ] **`core_light/person_detail_with_moments/light`** — Timeline of moments, birthday and reminder scheduled (light; data `populated`) — <img src="visual_check/screenshots/core_light/person_detail_with_moments/light.png" width="200" alt="core_light/person_detail_with_moments/light"> [full size](visual_check/screenshots/core_light/person_detail_with_moments/light.png)
- [ ] **`core_dark/person_detail_no_moments/dark`** — Empty timeline (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/person_detail_no_moments/dark.png" width="200" alt="core_dark/person_detail_no_moments/dark"> [full size](visual_check/screenshots/core_dark/person_detail_no_moments/dark.png)
- [ ] **`core_light/person_detail_no_moments/light`** — Empty timeline (light; data `populated`) — <img src="visual_check/screenshots/core_light/person_detail_no_moments/light.png" width="200" alt="core_light/person_detail_no_moments/light"> [full size](visual_check/screenshots/core_light/person_detail_no_moments/light.png)
- [ ] **`core_dark/person_detail_moment_composer/dark`** — MomentComposer open (dark; data `populated` + `moment_composer`) — <img src="visual_check/screenshots/core_dark/person_detail_moment_composer/dark.png" width="200" alt="core_dark/person_detail_moment_composer/dark"> [full size](visual_check/screenshots/core_dark/person_detail_moment_composer/dark.png)
- [ ] **`core_light/person_detail_moment_composer/light`** — MomentComposer open (light; data `populated` + `moment_composer`) — <img src="visual_check/screenshots/core_light/person_detail_moment_composer/light.png" width="200" alt="core_light/person_detail_moment_composer/light"> [full size](visual_check/screenshots/core_light/person_detail_moment_composer/light.png)

### Quotes

14/14 rendered

- [ ] **`core_dark/quotes_daily_and_library/dark`** — Daily card, library and category filter (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/quotes_daily_and_library/dark.png" width="200" alt="core_dark/quotes_daily_and_library/dark"> [full size](visual_check/screenshots/core_dark/quotes_daily_and_library/dark.png)
- [ ] **`core_light/quotes_daily_and_library/light`** — Daily card, library and category filter (light; data `populated`) — <img src="visual_check/screenshots/core_light/quotes_daily_and_library/light.png" width="200" alt="core_light/quotes_daily_and_library/light"> [full size](visual_check/screenshots/core_light/quotes_daily_and_library/light.png)
- [ ] **`core_dark/quotes_spotlight/dark`** — Quote spotlight from Surprise me (dark; data `populated` + `spotlight`) — <img src="visual_check/screenshots/core_dark/quotes_spotlight/dark.png" width="200" alt="core_dark/quotes_spotlight/dark"> [full size](visual_check/screenshots/core_dark/quotes_spotlight/dark.png)
- [ ] **`core_light/quotes_spotlight/light`** — Quote spotlight from Surprise me (light; data `populated` + `spotlight`) — <img src="visual_check/screenshots/core_light/quotes_spotlight/light.png" width="200" alt="core_light/quotes_spotlight/light"> [full size](visual_check/screenshots/core_light/quotes_spotlight/light.png)
- [ ] **`core_dark/quotes_search_and_favourites/dark`** — Search query with Favourites only on (dark; data `populated` + `search_favourites`) — <img src="visual_check/screenshots/core_dark/quotes_search_and_favourites/dark.png" width="200" alt="core_dark/quotes_search_and_favourites/dark"> [full size](visual_check/screenshots/core_dark/quotes_search_and_favourites/dark.png)
- [ ] **`core_light/quotes_search_and_favourites/light`** — Search query with Favourites only on (light; data `populated` + `search_favourites`) — <img src="visual_check/screenshots/core_light/quotes_search_and_favourites/light.png" width="200" alt="core_light/quotes_search_and_favourites/light"> [full size](visual_check/screenshots/core_light/quotes_search_and_favourites/light.png)
- [ ] **`core_dark/quotes_empty/dark`** — No quotes match / empty library (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/quotes_empty/dark.png" width="200" alt="core_dark/quotes_empty/dark"> [full size](visual_check/screenshots/core_dark/quotes_empty/dark.png)
- [ ] **`core_light/quotes_empty/light`** — No quotes match / empty library (light; data `empty`) — <img src="visual_check/screenshots/core_light/quotes_empty/light.png" width="200" alt="core_light/quotes_empty/light"> [full size](visual_check/screenshots/core_light/quotes_empty/light.png)
- [ ] **`core_dark/quotes_share_image/dark`** — QuoteShareImage rendered for sharing (dark; data `populated` + `share_image`) — <img src="visual_check/screenshots/core_dark/quotes_share_image/dark.png" width="200" alt="core_dark/quotes_share_image/dark"> [full size](visual_check/screenshots/core_dark/quotes_share_image/dark.png)
- [ ] **`core_light/quotes_share_image/light`** — QuoteShareImage rendered for sharing (light; data `populated` + `share_image`) — <img src="visual_check/screenshots/core_light/quotes_share_image/light.png" width="200" alt="core_light/quotes_share_image/light"> [full size](visual_check/screenshots/core_light/quotes_share_image/light.png)
- [ ] **`monochrome/quotes_daily_and_library/dark-mono`** — Daily card, library and category filter (dark, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/quotes_daily_and_library/dark-mono.png" width="200" alt="monochrome/quotes_daily_and_library/dark-mono"> [full size](visual_check/screenshots/monochrome/quotes_daily_and_library/dark-mono.png)
- [ ] **`monochrome/quotes_daily_and_library/light-mono`** — Daily card, library and category filter (light, mono; data `populated`) — <img src="visual_check/screenshots/monochrome/quotes_daily_and_library/light-mono.png" width="200" alt="monochrome/quotes_daily_and_library/light-mono"> [full size](visual_check/screenshots/monochrome/quotes_daily_and_library/light-mono.png)
- [ ] **`tablet_600dp/quotes_daily_and_library/dark-w600`** — Daily card, library and category filter (dark, 600dp; data `populated`) — <img src="visual_check/screenshots/tablet_600dp/quotes_daily_and_library/dark-w600.png" width="200" alt="tablet_600dp/quotes_daily_and_library/dark-w600"> [full size](visual_check/screenshots/tablet_600dp/quotes_daily_and_library/dark-w600.png)
- [ ] **`tablet_840dp/quotes_daily_and_library/dark-w840`** — Daily card, library and category filter (dark, 840dp; data `populated`) — <img src="visual_check/screenshots/tablet_840dp/quotes_daily_and_library/dark-w840.png" width="200" alt="tablet_840dp/quotes_daily_and_library/dark-w840"> [full size](visual_check/screenshots/tablet_840dp/quotes_daily_and_library/dark-w840.png)

### Reminders

10/10 rendered

- [ ] **`core_dark/reminders_populated_with_preview/dark`** — Smart input preview, upcoming and missed sweep (dark; data `populated` + `input_preview`) — <img src="visual_check/screenshots/core_dark/reminders_populated_with_preview/dark.png" width="200" alt="core_dark/reminders_populated_with_preview/dark"> [full size](visual_check/screenshots/core_dark/reminders_populated_with_preview/dark.png)
- [ ] **`core_light/reminders_populated_with_preview/light`** — Smart input preview, upcoming and missed sweep (light; data `populated` + `input_preview`) — <img src="visual_check/screenshots/core_light/reminders_populated_with_preview/light.png" width="200" alt="core_light/reminders_populated_with_preview/light"> [full size](visual_check/screenshots/core_light/reminders_populated_with_preview/light.png)
- [ ] **`core_dark/reminders_empty/dark`** — Dashed empty state (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/reminders_empty/dark.png" width="200" alt="core_dark/reminders_empty/dark"> [full size](visual_check/screenshots/core_dark/reminders_empty/dark.png)
- [ ] **`core_light/reminders_empty/light`** — Dashed empty state (light; data `empty`) — <img src="visual_check/screenshots/core_light/reminders_empty/light.png" width="200" alt="core_light/reminders_empty/light"> [full size](visual_check/screenshots/core_light/reminders_empty/light.png)
- [ ] **`core_dark/reminders_missed_sweep/dark`** — Missed tasks list without an input preview (dark; data `populated` + `missed`) — <img src="visual_check/screenshots/core_dark/reminders_missed_sweep/dark.png" width="200" alt="core_dark/reminders_missed_sweep/dark"> [full size](visual_check/screenshots/core_dark/reminders_missed_sweep/dark.png)
- [ ] **`core_light/reminders_missed_sweep/light`** — Missed tasks list without an input preview (light; data `populated` + `missed`) — <img src="visual_check/screenshots/core_light/reminders_missed_sweep/light.png" width="200" alt="core_light/reminders_missed_sweep/light"> [full size](visual_check/screenshots/core_light/reminders_missed_sweep/light.png)
- [ ] **`monochrome/reminders_populated_with_preview/dark-mono`** — Smart input preview, upcoming and missed sweep (dark, mono; data `populated` + `input_preview`) — <img src="visual_check/screenshots/monochrome/reminders_populated_with_preview/dark-mono.png" width="200" alt="monochrome/reminders_populated_with_preview/dark-mono"> [full size](visual_check/screenshots/monochrome/reminders_populated_with_preview/dark-mono.png)
- [ ] **`monochrome/reminders_populated_with_preview/light-mono`** — Smart input preview, upcoming and missed sweep (light, mono; data `populated` + `input_preview`) — <img src="visual_check/screenshots/monochrome/reminders_populated_with_preview/light-mono.png" width="200" alt="monochrome/reminders_populated_with_preview/light-mono"> [full size](visual_check/screenshots/monochrome/reminders_populated_with_preview/light-mono.png)
- [ ] **`tablet_600dp/reminders_populated_with_preview/dark-w600`** — Smart input preview, upcoming and missed sweep (dark, 600dp; data `populated` + `input_preview`) — <img src="visual_check/screenshots/tablet_600dp/reminders_populated_with_preview/dark-w600.png" width="200" alt="tablet_600dp/reminders_populated_with_preview/dark-w600"> [full size](visual_check/screenshots/tablet_600dp/reminders_populated_with_preview/dark-w600.png)
- [ ] **`tablet_840dp/reminders_populated_with_preview/dark-w840`** — Smart input preview, upcoming and missed sweep (dark, 840dp; data `populated` + `input_preview`) — <img src="visual_check/screenshots/tablet_840dp/reminders_populated_with_preview/dark-w840.png" width="200" alt="tablet_840dp/reminders_populated_with_preview/dark-w840"> [full size](visual_check/screenshots/tablet_840dp/reminders_populated_with_preview/dark-w840.png)

### Settings

4/4 rendered

- [ ] **`core_dark/settings_populated/dark`** — Name, theme, dynamic colour, mono, quote hour, cadence, backup (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/settings_populated/dark.png" width="200" alt="core_dark/settings_populated/dark"> [full size](visual_check/screenshots/core_dark/settings_populated/dark.png)
- [ ] **`core_light/settings_populated/light`** — Name, theme, dynamic colour, mono, quote hour, cadence, backup (light; data `populated`) — <img src="visual_check/screenshots/core_light/settings_populated/light.png" width="200" alt="core_light/settings_populated/light"> [full size](visual_check/screenshots/core_light/settings_populated/light.png)
- [ ] **`core_dark/settings_message_banner/dark`** — Export/import/seed result message shown (dark; data `populated` + `message`) — <img src="visual_check/screenshots/core_dark/settings_message_banner/dark.png" width="200" alt="core_dark/settings_message_banner/dark"> [full size](visual_check/screenshots/core_dark/settings_message_banner/dark.png)
- [ ] **`core_light/settings_message_banner/light`** — Export/import/seed result message shown (light; data `populated` + `message`) — <img src="visual_check/screenshots/core_light/settings_message_banner/light.png" width="200" alt="core_light/settings_message_banner/light"> [full size](visual_check/screenshots/core_light/settings_message_banner/light.png)

### Notes

4/4 rendered

- [ ] **`core_dark/notes_populated/dark`** — Today's lines, with the days before them underneath (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/notes_populated/dark.png" width="200" alt="core_dark/notes_populated/dark"> [full size](visual_check/screenshots/core_dark/notes_populated/dark.png)
- [ ] **`core_light/notes_populated/light`** — Today's lines, with the days before them underneath (light; data `populated`) — <img src="visual_check/screenshots/core_light/notes_populated/light.png" width="200" alt="core_light/notes_populated/light"> [full size](visual_check/screenshots/core_light/notes_populated/light.png)
- [ ] **`core_dark/notes_empty/dark`** — Nothing written yet, and the field waiting for the first line (dark; data `empty`) — <img src="visual_check/screenshots/core_dark/notes_empty/dark.png" width="200" alt="core_dark/notes_empty/dark"> [full size](visual_check/screenshots/core_dark/notes_empty/dark.png)
- [ ] **`core_light/notes_empty/light`** — Nothing written yet, and the field waiting for the first line (light; data `empty`) — <img src="visual_check/screenshots/core_light/notes_empty/light.png" width="200" alt="core_light/notes_empty/light"> [full size](visual_check/screenshots/core_light/notes_empty/light.png)

### Paste a routine

4/4 rendered

- [ ] **`core_dark/paste_preview/dark`** — A routine pasted, parsed into rows of subject, day and time (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/paste_preview/dark.png" width="200" alt="core_dark/paste_preview/dark"> [full size](visual_check/screenshots/core_dark/paste_preview/dark.png)
- [ ] **`core_light/paste_preview/light`** — A routine pasted, parsed into rows of subject, day and time (light; data `populated`) — <img src="visual_check/screenshots/core_light/paste_preview/light.png" width="200" alt="core_light/paste_preview/light"> [full size](visual_check/screenshots/core_light/paste_preview/light.png)
- [ ] **`core_dark/paste_added/dark`** — What the importer reports after writing the tasks (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/paste_added/dark.png" width="200" alt="core_dark/paste_added/dark"> [full size](visual_check/screenshots/core_dark/paste_added/dark.png)
- [ ] **`core_light/paste_added/light`** — What the importer reports after writing the tasks (light; data `populated`) — <img src="visual_check/screenshots/core_light/paste_added/light.png" width="200" alt="core_light/paste_added/light"> [full size](visual_check/screenshots/core_light/paste_added/light.png)

### Licences

2/2 rendered

- [ ] **`core_dark/licences_default/dark`** — Bundled font and library licences (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/licences_default/dark.png" width="200" alt="core_dark/licences_default/dark"> [full size](visual_check/screenshots/core_dark/licences_default/dark.png)
- [ ] **`core_light/licences_default/light`** — Bundled font and library licences (light; data `populated`) — <img src="visual_check/screenshots/core_light/licences_default/light.png" width="200" alt="core_light/licences_default/light"> [full size](visual_check/screenshots/core_light/licences_default/light.png)

### Onboarding

10/10 rendered

- [ ] **`core_dark/onboarding_welcome/dark`** — Page 1 — name (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/onboarding_welcome/dark.png" width="200" alt="core_dark/onboarding_welcome/dark"> [full size](visual_check/screenshots/core_dark/onboarding_welcome/dark.png)
- [ ] **`core_light/onboarding_welcome/light`** — Page 1 — name (light; data `populated`) — <img src="visual_check/screenshots/core_light/onboarding_welcome/light.png" width="200" alt="core_light/onboarding_welcome/light"> [full size](visual_check/screenshots/core_light/onboarding_welcome/light.png)
- [ ] **`core_dark/onboarding_permission_allowed/dark`** — Page 2 — notifications already on (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/onboarding_permission_allowed/dark.png" width="200" alt="core_dark/onboarding_permission_allowed/dark"> [full size](visual_check/screenshots/core_dark/onboarding_permission_allowed/dark.png)
- [ ] **`core_light/onboarding_permission_allowed/light`** — Page 2 — notifications already on (light; data `populated`) — <img src="visual_check/screenshots/core_light/onboarding_permission_allowed/light.png" width="200" alt="core_light/onboarding_permission_allowed/light"> [full size](visual_check/screenshots/core_light/onboarding_permission_allowed/light.png)
- [ ] **`core_dark/onboarding_permission_undecided/dark`** — Page 2 — Allow notifications (never asked) (dark; data `populated` + `permission_undecided`) — <img src="visual_check/screenshots/core_dark/onboarding_permission_undecided/dark.png" width="200" alt="core_dark/onboarding_permission_undecided/dark"> [full size](visual_check/screenshots/core_dark/onboarding_permission_undecided/dark.png)
- [ ] **`core_light/onboarding_permission_undecided/light`** — Page 2 — Allow notifications (never asked) (light; data `populated` + `permission_undecided`) — <img src="visual_check/screenshots/core_light/onboarding_permission_undecided/light.png" width="200" alt="core_light/onboarding_permission_undecided/light"> [full size](visual_check/screenshots/core_light/onboarding_permission_undecided/light.png)
- [ ] **`core_dark/onboarding_permission_denied/dark`** — Page 2 — Open notification settings (refused twice) (dark; data `populated` + `permission_denied`) — <img src="visual_check/screenshots/core_dark/onboarding_permission_denied/dark.png" width="200" alt="core_dark/onboarding_permission_denied/dark"> [full size](visual_check/screenshots/core_dark/onboarding_permission_denied/dark.png)
- [ ] **`core_light/onboarding_permission_denied/light`** — Page 2 — Open notification settings (refused twice) (light; data `populated` + `permission_denied`) — <img src="visual_check/screenshots/core_light/onboarding_permission_denied/light.png" width="200" alt="core_light/onboarding_permission_denied/light"> [full size](visual_check/screenshots/core_light/onboarding_permission_denied/light.png)
- [ ] **`core_dark/onboarding_purpose/dark`** — Page 3 — purpose (dark; data `populated`) — <img src="visual_check/screenshots/core_dark/onboarding_purpose/dark.png" width="200" alt="core_dark/onboarding_purpose/dark"> [full size](visual_check/screenshots/core_dark/onboarding_purpose/dark.png)
- [ ] **`core_light/onboarding_purpose/light`** — Page 3 — purpose (light; data `populated`) — <img src="visual_check/screenshots/core_light/onboarding_purpose/light.png" width="200" alt="core_light/onboarding_purpose/light"> [full size](visual_check/screenshots/core_light/onboarding_purpose/light.png)

### Shell and Adaptive Navigation

2/2 rendered

- [ ] **`core_dark/shell_compact_mini_timer/dark`** — Compact bottom bar + MiniTimer mid-session (dark; data `populated` + `mini_timer`) — <img src="visual_check/screenshots/core_dark/shell_compact_mini_timer/dark.png" width="200" alt="core_dark/shell_compact_mini_timer/dark"> [full size](visual_check/screenshots/core_dark/shell_compact_mini_timer/dark.png)
- [ ] **`core_light/shell_compact_mini_timer/light`** — Compact bottom bar + MiniTimer mid-session (light; data `populated` + `mini_timer`) — <img src="visual_check/screenshots/core_light/shell_compact_mini_timer/light.png" width="200" alt="core_light/shell_compact_mini_timer/light"> [full size](visual_check/screenshots/core_light/shell_compact_mini_timer/light.png)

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
| `core_dark` | 54 | 54 | baseline (dark, 1.0×, 393dp, LTR) |
| `core_light` | 54 | 54 | theme=light |
| `tall_phone` | 2 | 2 | height_dp=1400 |
| `monochrome` | 12 | 12 | monochrome=True, theme=dark + light |
| `dynamic_color` | 6 | 6 | dynamic_color=True, theme=dark + light |
| `font_150` | 3 | 3 | font_scale=1.5 |
| `font_200` | 3 | 3 | font_scale=2.0 |
| `narrow_320dp` | 3 | 3 | width_dp=320, height_dp=647 |
| `rtl` | 3 | 3 | direction=rtl |
| `hostile_data` | 4 | 4 | font_scale=1.5, theme=dark (+ 1 light empty state) |
| `tablet_600dp` | 6 | 6 | width_dp=600, height_dp=960 |
| `tablet_840dp` | 6 | 6 | width_dp=840, height_dp=1184 |
| **Total** | **156** | **156** | |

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

Every row above has a `paparazzi.snapshot { ... }` JUnit `@Test` behind it. A new row needs one too, in `screenshots/src/test/kotlin/com/mahimmazidul/tiringbiring/screenshots/` (or `app/src/test/kotlin/com/mahimmazidul/tiringbiring/gallery/` for the screens that live in the application module), calling the real composable, the fixture named in the row, and the condition from its group.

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
- [ ] **`shell.splash_loading`** — The first frame is the platform splash, held by setKeepOnScreenCondition until DataStore answers — there is no composable to render
- [ ] **`dashboard.habits_sheet`** — HabitSheet open — a dialog window Paparazzi does not compose
- [ ] **`tasks_board.add_task_sheet`** — AddTaskSheet open — a dialog window Paparazzi does not compose
- [ ] **`tasks_board.edit_task_sheet`** — TaskEditSheet open — a dialog window Paparazzi does not compose
- [ ] **`tasks_board.calendar_picker_sheet`** — CalendarPickerSheet open — a dialog window Paparazzi does not compose
- [ ] **`tasks_board.board_manage_sheet`** — BoardManageSheet open — a dialog window Paparazzi does not compose
- [ ] **`people.editor_add_sheet`** — PersonEditorSheet (adding) open — a dialog window Paparazzi does not compose
- [ ] **`people.editor_edit_sheet`** — PersonEditorSheet (editing) open — a dialog window Paparazzi does not compose
- [ ] **`person_detail.edit_sheet`** — PersonEditorSheet over a person open — a dialog window Paparazzi does not compose
- [ ] **`task_detail.edit_sheet`** — TaskEditSheet over a task open — a dialog window Paparazzi does not compose
