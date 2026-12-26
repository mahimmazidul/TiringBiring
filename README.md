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
  <sub><b>Design previews.</b> Vector renderings built from the app's real design tokens — the moss palette, Lora display type and 7/11/13dp radii the code ships with, ported from the Kindred web edition. They are not device screenshots; screenshot tests land with Paparazzi in the QA step. Full port spec: <a href="docs/DESIGN-KINDRED.md">docs/DESIGN-KINDRED.md</a>.</sub>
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
| Design system | ✅ Kindred moss palette (light/dark/dynamic), Plus Jakarta Sans + Lora bundled, 7/11/13dp radii, spacing/motion tokens |
| Component library | ✅ `pressScale`, `TiringButton`, `AnimatedCheckbox`, `GlassCard`, `ShimmerBox`, `ParticleBurst`, `StaggeredEntrance`, `SmoothBottomBar`, `AnimatedEmptyState` |
| Responsive layout | ✅ Window-size classes, bottom bar on phones, navigation rail + capped content width on tablets |
| Dashboard | 🟡 Greeting, day-phase badge, live task donut, quick-add speed dial, staggered entrance — quote card and birthdays strip pending |
| Tasks | 🟡 Create / complete / delete with undo, swipe gestures, drag-reorder, searchless list + shared-element detail — tags, projects, subtasks, recurrence pending |
| Timers | 🟡 Pomodoro engine with tests, session history in Room, focus dial and controls — flow timer, profiles, notification controls pending |
| People diary | ⬜ Route and empty state in place; schema and screens next |
| Quotes engine | ⬜ Route and empty state in place; 464-quote import next |
| Reminders & missed engine | ⬜ Route and empty state in place; alarms and sweep next |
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

Kotlin · Jetpack Compose · MVI + clean architecture · Hilt · Room (schema v2) · DataStore · Coroutines/Flow · WorkManager + AlarmManager · Glance widgets.

No Google Play Services dependency. No Firebase, no analytics, no trackers — F-Droid compatible by construction.

## Install

Release APKs are attached to [Releases](https://github.com/mahimmazidul/TiringBiring/releases).
Pick the file for your phone's CPU — `arm64-v8a` covers almost every phone made since 2016,
`armeabi-v7a` is the 32-bit fallback, `x86_64` is for emulators and Intel devices, and
`universal` works anywhere at roughly three times the size.

Every release is signed with the same key and a higher versionCode, so a new APK installs over
the old one and keeps your data. No uninstall, no reinstall.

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
