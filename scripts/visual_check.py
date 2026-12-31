from __future__ import annotations

import sys
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parent.parent
MANIFEST = ROOT / "visual_check.yml"
REPORT = ROOT / "visual_check.md"
IMAGES = ROOT / "screenshots/src/test/snapshots/images"
STAGED = ROOT / "visual_check/screenshots"
DOCS = ROOT / "docs/screenshots"

STATES: list[tuple[str, str, str]] = [
    ("dashboard", "loading", "DashboardUiState.Loading shimmer"),
    ("dashboard", "ready_populated", "Ready: tasks, quote, habits, birthday, focus total"),
    ("dashboard", "ready_empty", "Ready with no tasks, habits, birthdays or reminders"),
    ("dashboard", "birthday_and_anniversary", "Ready with a birthday today and a coming anniversary"),
    ("dashboard", "habits_sheet", "HabitSheet open over the dashboard"),
    ("dashboard", "quick_add_speed_dial", "QuickAddSpeedDial expanded"),
    ("tasks_board", "populated", "BOARD with projects, tags, priorities, repeats and spent time"),
    ("tasks_board", "empty", "BOARD with the dashed empty state"),
    ("tasks_board", "tag_filtered", "BOARD narrowed to one tag"),
    ("tasks_board", "bulk_selecting", "Picking mode with a selection and the bulk action bar"),
    ("tasks_board", "pending_undo", "Delete undo bar above the list"),
    ("tasks_board", "add_task_sheet", "AddTaskSheet open"),
    ("tasks_board", "edit_task_sheet", "TaskEditSheet / template pills open"),
    ("tasks_board", "repeat_picker", "RepeatPicker: daily, every N days, weekdays, cycle"),
    ("tasks_board", "calendar_picker_sheet", "CalendarPickerSheet open"),
    ("tasks_board", "board_manage_sheet", "BoardManageSheet (projects, tags, templates)"),
    ("tasks_calendar", "populated", "CALENDAR with a dotted month and the next two weeks"),
    ("tasks_calendar", "empty", "CALENDAR with no dated tasks"),
    ("tasks_week", "populated", "WEEK with repeating rows and empty days"),
    ("tasks_week", "empty", "WEEK with nothing on any day"),
    ("tasks_done", "populated", "DONE grouped under Today / Yesterday / date, weekly count"),
    ("tasks_done", "empty", "DONE with no history"),
    ("task_detail", "ready_with_media", "Ready with description, attachments and voice notes"),
    ("task_detail", "minimal", "Ready: title only"),
    ("task_detail", "loading", "TaskDetailUiState.Loading"),
    ("task_detail", "edit_sheet", "TaskEditDraft / TaskFactsEditor open"),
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
    ("people", "editor_add_sheet", "PersonEditorSheet adding a person"),
    ("people", "editor_edit_sheet", "PersonEditorSheet editing a person"),
    ("person_detail", "with_moments", "Timeline of moments, birthday and reminder scheduled"),
    ("person_detail", "no_moments", "Empty timeline"),
    ("person_detail", "moment_composer", "MomentComposer open"),
    ("person_detail", "edit_sheet", "PersonDetailEditor open"),
    ("quotes", "daily_and_library", "Daily card, library and category filter"),
    ("quotes", "spotlight", "Quote spotlight from Surprise me"),
    ("quotes", "search_and_favourites", "Search query with Favourites only on"),
    ("quotes", "empty", "No quotes match / empty library"),
    ("quotes", "share_image", "QuoteShareImage rendered for sharing"),
    ("reminders", "populated_with_preview", "Smart input preview, upcoming and missed sweep"),
    ("reminders", "empty", "Dashed empty state"),
    ("reminders", "missed_sweep", "Missed tasks list without an input preview"),
    ("settings", "populated", "Name, theme, dynamic colour, mono, quote hour, cadence, backup"),
    ("settings", "loading", "SettingsUiState.isLoading = true"),
    ("settings", "message_banner", "Export/import/seed result message shown"),
    ("licences", "default", "Bundled font and library licences"),
    ("onboarding", "welcome", "Page 1 — name"),
    ("onboarding", "permission_undecided", "Page 2 — Allow notifications (never asked)"),
    ("onboarding", "permission_denied", "Page 2 — Open notification settings (refused twice)"),
    ("onboarding", "purpose", "Page 3 — purpose"),
    ("shell", "compact_mini_timer", "Compact bottom bar + MiniTimer mid-session"),
    ("shell", "medium_rail", "600dp navigation rail"),
    ("shell", "expanded_rail", "840dp navigation rail"),
    ("shell", "splash_loading", "RootUiState.isReady = false"),
]

assert len(STATES) == 63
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
    "shell.compact_mini_timer": "ScreenGalleryTest.shell",
    "dashboard.ready_populated": "ScreenGalleryTest.dashboard",
    "tasks_board.populated": "ScreenGalleryTest.tasks",
    "tasks_calendar.populated": "ScreenGalleryTest.tasksCalendar",
    "tasks_done.populated": "ScreenGalleryTest.tasksDone",
    "timers.pomodoro_focus_running": "ScreenGalleryTest.timers",
    "people.populated": "ScreenGalleryTest.people",
    "quotes.daily_and_library": "ScreenGalleryTest.quotes",
    "reminders.populated_with_preview": "ScreenGalleryTest.reminders",
}
CORE_LIGHT_EXISTING = {
    "dashboard.ready_populated": "ScreenGalleryTest.dashboardLight",
    "tasks_board.populated": "ScreenGalleryTest.tasksLight",
    "tasks_calendar.populated": "ScreenGalleryTest.tasksCalendarLight",
    "tasks_done.populated": "ScreenGalleryTest.tasksDoneLight",
    "timers.pomodoro_focus_running": "ScreenGalleryTest.timersLight",
    "people.populated": "ScreenGalleryTest.peopleLight",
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
    ("dashboard.ready_populated", "dark"): "ScreenGalleryTest.dashboardMono",
    ("dashboard.ready_populated", "light"): "ScreenGalleryTest.dashboardMonoLight",
    ("tasks_board.populated", "dark"): "ScreenGalleryTest.tasksMono",
    ("tasks_board.populated", "light"): "ScreenGalleryTest.tasksMonoLight",
    ("timers.pomodoro_focus_running", "dark"): "ScreenGalleryTest.timersMono",
    ("timers.pomodoro_focus_running", "light"): "ScreenGalleryTest.timersMonoLight",
    ("people.populated", "dark"): "ScreenGalleryTest.peopleMono",
    ("people.populated", "light"): "ScreenGalleryTest.peopleMonoLight",
}
DYNAMIC_SURFACES = [
    "tasks_board.populated",
    "people.populated",
    "dashboard.ready_populated",
]
DYNAMIC_EXISTING = {
    ("tasks_board.populated", "light"): "DynamicColorGalleryTest.taskListWithTheSystemAccent",
    ("tasks_board.populated", "dark"): "DynamicColorGalleryTest.taskListWithTheSystemAccentInTheDark",
    ("people.populated", "light"): "DynamicColorGalleryTest.peopleWithTheSystemAccent",
}
DENSE_SURFACES = [
    "tasks_board.populated",
    "people.populated",
    "task_detail.ready_with_media",
]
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
    "rtl": "Forced RTL layout direction on the same three screens",
    "hostile_data": "1.5x text with unbreakable URLs, German compounds, Arabic, long names, years-late dates, empty lists",
    "tablet_600dp": "600dp medium width — AdaptiveScaffold navigation rail",
    "tablet_840dp": "840dp expanded width — AdaptiveScaffold navigation rail",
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


def build_captures() -> list[dict]:
    out: list[dict] = []
    for surface, state, _ in STATES:
        state_id = f"{surface}.{state}"
        for theme, existing in (("dark", CORE_DARK_EXISTING), ("light", CORE_LIGHT_EXISTING)):
            test = existing.get(state_id)
            out.append(capture(
                group=f"core_{theme}",
                state=state_id,
                theme=theme,
                status="existing" if test else "needed",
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
    for scale, group, existing in ((1.5, "font_150", {}), (2.0, "font_200", FONT_200_EXISTING)):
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
            height_dp=445,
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
    for width in (600, 840):
        for state_id in TABLET_SURFACES:
            out.append(capture(
                group=f"tablet_{width}dp",
                state=state_id,
                width_dp=width,
                height_dp=960 if width == 600 else 1184,
                status="needed",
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
            "catalogued_states": len(STATES),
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
    rendered = sorted(IMAGES.glob("*.png")) if IMAGES.exists() else []
    count = 0
    for c in captures:
        target = staged_path(c["id"])
        source = None
        for file in rendered:
            if c.get("test") and c["test"].split(".")[-1] in file.name:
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


def cmd_generate() -> int:
    manifest = build_manifest()
    MANIFEST.write_text(yaml.safe_dump(manifest, sort_keys=False, width=100), encoding="utf-8")
    print(f"Wrote {MANIFEST.relative_to(ROOT)}: {manifest['summary']}")
    return 0


def cmd_validate() -> int:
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
            path = staged_path(c["id"])
            if path.exists():
                rel = f"visual_check/screenshots/{c['id']}.png"
                lines.append(
                    f"- [ ] **`{c['id']}`** — {desc} ({cond})"
                    f" — <img src=\"{rel}\" width=\"200\" alt=\"{c['id']}\">"
                    f" [full size]({rel})"
                )
            else:
                lines.append(f"- [ ] **`{c['id']}`** — {desc} ({cond}) — *not rendered yet*")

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
        manifest["command"],
        "python3 scripts/visual_check.py validate",
        "python3 scripts/visual_check.py report",
        "```",
        "",
        "Paparazzi writes PNGs to `screenshots/src/test/snapshots/images/`;"
        " `report` sorts them into `visual_check/screenshots/<group>/<surface>_<state>/<condition>.png`"
        " and rebuilds this checklist. `.github/workflows/visual-check.yml` does the same in CI,"
        " uploads the `visual-check` artifact, and commits `visual_check.md` plus the staged PNGs"
        " back to the branch on `workflow_dispatch` / pushes to `dev`.",
        "",
        "Each *not rendered yet* row needs a `paparazzi.snapshot { ... }` JUnit `@Test` in"
        " `screenshots/src/test/kotlin/com/mahimmazidul/tiringbiring/screenshots/` calling the"
        " real composable, the fixture described in the row, and the condition from its group.",
        "",
        "## Manual device pass (not renderable on the JVM)",
        "",
    ]
    for item in manifest["device_only"]:
        lines.append(f"- [ ] **`{item['id']}`** — {item['description']}")
    lines.append("")
    REPORT.write_text("\n".join(lines), encoding="utf-8")
    print(f"Wrote {REPORT.relative_to(ROOT)}: {len(ready)} ready, {len(missing)} pending, {staged} staged")
    return 0


COMMANDS = {"generate": cmd_generate, "validate": cmd_validate, "report": cmd_report}

if __name__ == "__main__":
    if len(sys.argv) != 2 or sys.argv[1] not in COMMANDS:
        raise SystemExit(2)
    raise SystemExit(COMMANDS[sys.argv[1]]())
