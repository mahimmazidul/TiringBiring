# TiringBiring

A personal life companion for Android. Tasks, focus timers, the people you care about, and a daily quote — all in one calm, animated place. Local-first. No account. No cloud. No trackers.

[![CI](https://github.com/mahimmazidul/TiringBiring/actions/workflows/ci.yml/badge.svg?branch=dev)](https://github.com/mahimmazidul/TiringBiring/actions/workflows/ci.yml)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
![minSdk](https://img.shields.io/badge/minSdk-26-3DDC84)
![targetSdk](https://img.shields.io/badge/targetSdk-37-3DDC84)

<p align="center">
  <img src="docs/images/dashboard-dark.svg" width="330" alt="Dashboard — animated greeting, quote card, sliding bottom bar" />
  &nbsp;&nbsp;&nbsp;
  <img src="docs/images/tasks-dark.svg" width="330" alt="Tasks — custom checkboxes, priority dots, undo bar" />
</p>

<p align="center">
  <sub><b>Design previews.</b> Vector renderings built from the app's real design tokens — the exact navy/amber palette, radii and type scale the code ships with. They are not device screenshots; screenshot tests land with Paparazzi in the QA step.</sub>
</p>

## Why

Most productivity apps are spreadsheets with a coat of paint. TiringBiring is built around a different idea: a companion that notices when you have been neglecting a friend, that remembers your mother's favourite flower when her birthday notification fires, and that gives you a timer that breathes with you instead of barking at you.

## Architecture

<p align="center">
  <img src="docs/images/architecture.svg" width="820" alt="Module dependency graph" />
</p>

Ten Gradle modules, MVI + clean layers, dependency direction enforced by the module graph rather than by convention. Details in [ARCHITECTURE.md](ARCHITECTURE.md).

## Status

| Area | State |
|---|---|
| Build system | ✅ Gradle 9.6, AGP 9.5.3, Kotlin 2.4.21, KSP, version catalog, convention plugins in `build-logic` |
| Design system | ✅ Navy + amber palettes, light/dark/dynamic colour, Nunito + Fraunces bundled, spacing/shape/motion tokens |
| Component library | ✅ `pressScale`, `TiringButton`, `AnimatedCheckbox`, `GlassCard`, `ShimmerBox`, `ParticleBurst`, `StaggeredEntrance`, `SmoothBottomBar`, `AnimatedEmptyState` |
| Responsive layout | ✅ Window-size classes, bottom bar on phones, navigation rail + capped content width on tablets |
| Dashboard | 🟡 Greeting, day-phase badge, quote card shell, staggered entrance — donut and speed-dial pending |
| Tasks | 🟡 Create / complete / delete with undo, priorities, priority-sorted list, particle burst — tags, projects, subtasks, recurrence pending |
| Timers | ⬜ Not started |
| People diary | ⬜ Not started |
| Quotes engine | ⬜ Not started |
| Reminders & missed engine | ⬜ Not started |
| Onboarding & settings | ⬜ Not started |
| Widgets (Glance) | ⬜ Not started |

Full plan in [ROADMAP.md](ROADMAP.md).

## Features (planned, in build order)

- **Tasks** — priorities P1–P4, tags, projects, infinitely nestable subtasks, recurring rules, habit streaks, drag-to-reorder, missed-task detection.
- **Focus timers** — Pomodoro with configurable phases, a count-up flow timer that earns you break budget, custom study profiles, full session history.
- **People diary** — a personal CRM that remembers birthdays, anniversaries, favourite things, and the last time you actually talked.
- **Quotes** — 500+ curated quotes, a daily card you can swipe, share-as-image.
- **Reminders** — type "remind me to call mom tomorrow at 7pm" and mean it. Exact alarms that survive reboot, Doze, and timezone changes.
- **Dashboard** — the hero screen: greeting, quote, today's ring, birthdays strip, running timer, missed banner.

## Tech

Kotlin · Jetpack Compose · MVI + clean architecture · Hilt · Room · DataStore · Coroutines/Flow · WorkManager + AlarmManager · Glance widgets.

No Google Play Services dependency. No Firebase, no analytics, no trackers — F-Droid compatible by construction.

## Build

```bash
git clone https://github.com/mahimmazidul/TiringBiring.git
cd TiringBiring && git switch dev
./gradlew assembleDebug
```

Every push runs detekt, Android lint, unit tests and a debug APK build on GitHub Actions. Full instructions, including signing and test commands: [SETUP.md](SETUP.md).

## Documentation

| File | Purpose |
|---|---|
| [AGENTS.md](AGENTS.md) | Operating rules, roles, GitHub workflow (the law) |
| [BUILD.md](BUILD.md) | Feature, UI, and animation specification |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Module graph, Room schema, DI, contracts, toolchain facts |
| [ROADMAP.md](ROADMAP.md) | Sprint plan and feature status |
| [QA.md](QA.md) | Test cases, edge cases, manual checklist |
| [SETUP.md](SETUP.md) | Local development setup |
| [CHANGELOG.md](CHANGELOG.md) | Human-readable history |

## Contributing

Read AGENTS.md first. Work on `dev`, one logical change per commit, Conventional Commit messages, PR body with screenshots for any UI change and the QA checklist items you exercised. Bugs and features start as issues.

## License

GPL-3.0. See [LICENSE](LICENSE). Third-party license texts are collected in [LICENSES/](LICENSES/).

TiringBiring re-implements ideas studied from
[tasks/tasks](https://github.com/tasks/tasks) (GPL-3.0),
[Goodtime](https://github.com/adrcotfas/Goodtime) (Apache-2.0), and the schema
design of [Monica](https://github.com/monicahq/monica) (AGPL-3.0). Monica's code
is **not** copied — AGPL-3.0 and GPL-3.0 are not compatible in the direction
that would allow it. Attribution for every dependency is tracked as we add them.
