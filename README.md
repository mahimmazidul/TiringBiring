# TiringBiring

A personal life companion for Android. Tasks, focus timers, the people you care
about, and a daily quote — all in one calm, animated place. Local-first. No
account. No cloud. No trackers.

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

> Status: early development. The foundation lands first; every roadmap step is
> tracked publicly in [ROADMAP.md](ROADMAP.md).

## Why

Most productivity apps are spreadsheets with a coat of paint. TiringBiring is
built around a different idea: a companion that notices when you have been
neglecting a friend, that remembers your mother's favourite flower when her
birthday notification fires, and that gives you a timer that breathes with you
instead of barking at you.

## Features (planned, in build order)

- **Tasks** — priorities P1–P4, tags, projects, infinitely nestable subtasks,
  recurring rules, habit streaks, drag-to-reorder, missed-task detection.
- **Focus timers** — Pomodoro with configurable phases, a count-up flow timer
  that earns you break budget, custom study profiles, full session history.
- **People diary** — a personal CRM that remembers birthdays, anniversaries,
  favourite things, and the last time you actually talked.
- **Quotes** — 500+ curated quotes, a daily card you can swipe, share-as-image.
- **Reminders** — type "remind me to call mom tomorrow at 7pm" and mean it.
  Exact alarms that survive reboot, Doze, and timezone changes.
- **Dashboard** — the hero screen: greeting, quote, today's ring, birthdays
  strip, running timer, missed banner.

## Tech

Kotlin · Jetpack Compose · MVI + clean architecture · Hilt · Room · DataStore ·
Coroutines/Flow · WorkManager + AlarmManager · Glance widgets · Gradle version
catalogs. Min SDK 26. No Google Play Services dependency — F-Droid compatible.

## Build

```bash
git clone https://github.com/mahimmazidul/TiringBiring.git
cd TiringBiring && git switch dev
./gradlew assembleDebug
```

Full instructions, including signing and test commands: [SETUP.md](SETUP.md).

## Documentation

| File | Purpose |
|---|---|
| [AGENTS.md](AGENTS.md) | Operating rules, roles, GitHub workflow (the law) |
| [BUILD.md](BUILD.md) | Feature, UI, and animation specification |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Module graph, Room schema, DI, contracts |
| [ROADMAP.md](ROADMAP.md) | Sprint plan and feature status |
| [QA.md](QA.md) | Test cases, edge cases, manual checklist |
| [SETUP.md](SETUP.md) | Local development setup |
| [CHANGELOG.md](CHANGELOG.md) | Human-readable history |

## Contributing

Read AGENTS.md first. Work on `dev`, one logical change per commit, Conventional
Commit messages, PR body with screenshots for any UI change and the QA checklist
items you exercised. Bugs and features start as issues.

## License

GPL-3.0. See [LICENSE](LICENSE). Third-party license texts are collected in
[LICENSES/](LICENSES/).

TiringBiring re-implements ideas studied from
[tasks/tasks](https://github.com/tasks/tasks) (GPL-3.0),
[Goodtime](https://github.com/adrcotfas/Goodtime) (Apache-2.0), and the schema
design of [Monica](https://github.com/monicahq/monica) (AGPL-3.0). Monica's code
is **not** copied — AGPL-3.0 and GPL-3.0 are not compatible in the direction
that would allow it. Attribution for every dependency is tracked as we add them.
