# TiringBiring

An Android app for the day you are actually having: tasks with due dates and repeats, a focus timer
that books its minutes onto the task you picked, reminders, the people you keep meaning to call, and
one quote that changes at midnight.

[![CI](https://github.com/mahimmazidul/TiringBiring/actions/workflows/ci.yml/badge.svg)](https://github.com/mahimmazidul/TiringBiring/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/mahimmazidul/TiringBiring?color=5c7a5c)](https://github.com/mahimmazidul/TiringBiring/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/mahimmazidul/TiringBiring/total)](https://github.com/mahimmazidul/TiringBiring/releases)
[![Licence](https://img.shields.io/github/license/mahimmazidul/TiringBiring)](LICENSE)
[![minSdk](https://img.shields.io/badge/minSdk-26-4a4a4a)](https://developer.android.com/studio)
[![No network](https://img.shields.io/badge/permissions-no%20internet-5c7a5c)](#permissions)

<p align="center">
  <a href="https://mahimmazidul.github.io/TiringBiring/">
    <img src="docs/screenshots/dashboard.png" width="330" alt="Today: open tasks, the focus pill, and the quote of the day">
  </a>
</p>

It looks like paper, and it works with the radio off. Those are the two decisions the rest of it
follows from.

Paper means warm stock, near-black ink, one saturated accent per section, and cards drawn with a
1.5px edge and a hard offset shadow instead of a blur. The serif stays upright everywhere: italics
were the one thing the drawing never had. The tokens, the type, the components and the mark are
written down in [docs/DESIGN.md](docs/DESIGN.md). The landing page at
https://mahimmazidul.github.io/TiringBiring/ is built from the same ones, which is why it looks like
the app rather than like a template.

Radio off means there is no `INTERNET` permission in the manifest. Not a switch you can turn off, a
permission that was never asked for. There is no account to make, no sync server to reach, and
nothing to report to. Your data sits in a local Room database and leaves the phone only when you
export it to a file.

- [What it does](#what-it-does)
- [Install](#install)
- [Screenshots](#screenshots)
- [Build and test](#build-and-test)
- [Where everything lives](#where-everything-lives)
- [Permissions](#permissions)
- [Licence](#licence)

## What it does

### Tasks

One ordered list you drag into shape. Priorities from None to High, undo after a delete (the bar
leaves on its own after a few seconds), and a "missed" sweep that tells you what slipped instead of
quietly hiding it.

A task can be due on a date, and it can come back. Four ways: every day, every N days, a set of
weekdays, or a cycle such as three days on and two off. A repeating task stays a single row in the
database; the next date is worked out from the rule, so a daily habit does not fill the table with
copies of itself.

Tasks has three views behind one switch. **Board** is the list. **Calendar** draws the month with a
dot on every day that holds something, the day you tapped underneath it, and the next two weeks
below that. **Done** is the history: everything you finished, newest first, grouped under Today,
Yesterday and the day itself, each title struck through with the time it was ticked, plus a count
for the week. Finishing a task no longer deletes it.

Tap the microphone and say the task instead of typing it. Blips of thought can be recorded as voice
notes on a task and played back later.

### Focus

A Pomodoro timer with three profiles: 25/5, 50/10 and 90/20. Flow mode counts up and pays out break
time as you go. Pick the task you are on and each session books itself against it in `spent_millis`,
so the list eventually tells you how long a thing really took; breaks book nothing. Sessions land in
the history, and a running session follows you around the app as a small pill in the shell.

### People

A grid of the people you keep close. Each one gets a photo or a hand-cut blob monogram, a birthday,
how often you mean to talk, the last time you actually did, and a timeline of small moments. The
"remind me to reach out" button schedules a real reminder rather than a note to self.

### Quotes

520 lines live in `core/data/src/main/assets/quotes.json` and are seeded into the database once. The
daily card is a function of the date, not of how often you open the app, so it cannot be rerolled by
restarting. Anything can be shared as a rendered image.

### Reminders

Say or type "call mum tomorrow at 6pm" and it becomes a reminder with a time and a repeat. Exact
alarms where the system allows them, snooze straight from the notification, and the whole schedule
is rebuilt after a reboot, a timezone change or an app update.

### Settings, backup and the widget

Theme, dynamic colour, the hour the daily quote turns over, contact cadence, focus lengths. Export
writes everything to a JSON document you choose; import merges by id rather than replacing. A
home-screen widget lists today's open tasks.

### About the microphone

Dictation and voice notes use the phone, not the app. Dictation opens the system recogniser through
an `ACTION_RECOGNIZE_SPEECH` intent, so there is no speech library bundled and nothing to download.
That recogniser belongs to another app, usually Google's, and what it does with the audio is its
business; it may use a network, while TiringBiring still has none. If the phone has no recogniser
installed, the microphone is simply not drawn.

Voice notes are recorded locally with `MediaRecorder` into the app's own directory, and the
microphone is requested at the moment you tap record, not on first launch.

## Install

Download from [Releases](https://github.com/mahimmazidul/TiringBiring/releases/latest) and pick the
build for your CPU:

| APK | Who it is for |
|---|---|
| `arm64-v8a` | almost every phone made since 2016 |
| `armeabi-v7a` | older 32-bit devices |
| `x86_64` | emulators and Intel tablets |
| `universal` | works anywhere, about a third larger |

Every release is signed with the same key and carries a higher versionCode, so a new APK installs
over the old one and keeps your data. Android 8.0 (API 26) or newer.

## Screenshots

Rendered from the real composables on the JVM by Paparazzi (`:screenshots`), so they cannot drift
away from the code. Regenerate with:

```bash
./gradlew :screenshots:recordPaparazziDebug -Ppaparazzi.test.record=true --rerun-tasks
```

| Tasks, three views | The month | Done, in order |
|---|---|---|
| ![Tasks](docs/screenshots/tasks.png) | ![Calendar](docs/screenshots/tasksCalendar.png) | ![Done](docs/screenshots/tasksDone.png) |

| Focus | People | Quotes | Reminders |
|---|---|---|---|
| ![Focus](docs/screenshots/timers.png) | ![People](docs/screenshots/people.png) | ![Quotes](docs/screenshots/quotes.png) | ![Reminders](docs/screenshots/reminders.png) |

<details>
<summary>Light theme, monochrome, and the shell mid-session</summary>

| The same day on paper | Monochrome at night | Monochrome on paper |
|---|---|---|
| ![Light](docs/screenshots/dashboardLight.png) | ![Mono night](docs/screenshots/dashboardMono.png) | ![Mono light](docs/screenshots/dashboardMonoLight.png) |

| The shell, mid-session | Tasks on paper |
|---|---|
| ![Shell](docs/screenshots/shell.png) | ![Tasks light](docs/screenshots/tasksLight.png) |

</details>

## Build and test

JDK 21 and the Android SDK are needed (compileSdk 37, minSdk 26).

```bash
git clone https://github.com/mahimmazidul/TiringBiring.git
cd TiringBiring
git switch dev
./gradlew assembleDebug
```

```bash
./gradlew :core:domain:test            # engines and use cases, JUnit 5
./gradlew testDebugUnitTest            # ViewModels and Paparazzi snapshots
./gradlew connectedDebugAndroidTest    # Room DAOs and migrations, on a device or emulator
```

Every push to `dev` runs detekt, Android lint, the unit tests, the DAO and migration tests on an
emulator, and a debug build. See [.github/workflows/ci.yml](.github/workflows/ci.yml). A tag builds
the four APKs and attaches them to a release; the signing key, the versionCode rule and the
reproducible-build notes are in [BUILD.md](BUILD.md).

The gallery renders the shipping screens and the awkward ones: long names, midnight typing,
years-late dates, empty lists, all at 1.5× text. [docs/QA.md](docs/QA.md) says what that pass covers
and what it does not.

## Where everything lives

```
app/                navigation, settings, onboarding, widget, launcher icon
core/domain/        models, engines, use cases, interfaces — no Android
core/data/          Room with migrations, DataStore, alarms, notifications, repositories
core/ui/            theme, motion, components, platform helpers (dictation, recorder, photos)
feature/            dashboard, tasks, timers, people, quotes, reminders
screenshots/        Paparazzi galleries that render the real screens
site/               the landing page, a static build that is not part of the APK
```

| Document | What is in it |
|---|---|
| [docs/DESIGN.md](docs/DESIGN.md) | the paper-and-sage system: tokens, type, edge, shadow, the mark |
| [ARCHITECTURE.md](ARCHITECTURE.md) | modules, data flow, why the boundaries sit where they do |
| [docs/QA.md](docs/QA.md) | what the snapshot pass covers, what it does not |
| [ROADMAP.md](ROADMAP.md) | what is shipped, what is next, what was dropped and why |
| [BUILD.md](BUILD.md) | signing, splitting, versionCodes, reproducible builds |
| [SETUP.md](SETUP.md) | getting a machine from zero to a running build |
| [CHANGELOG.md](CHANGELOG.md) | every release, in prose |

## Permissions

Six are declared, and none of them is `INTERNET`:

| Permission | Why |
|---|---|
| `RECORD_AUDIO` | voice notes, and dictation handed to the system recogniser |
| `POST_NOTIFICATIONS` | timer and reminder notifications |
| `SCHEDULE_EXACT_ALARM` | reminders that arrive at the minute you asked for |
| `RECEIVE_BOOT_COMPLETED` | rebuilding the alarm schedule after a reboot |
| `VIBRATE` | the quiet buzz when a phase ends |
| `WAKE_LOCK` | keeping the timer honest while the screen is off |

## Licence

GPL-3.0-or-later. The full text is in [LICENSE](LICENSE). Bundled fonts and libraries keep their own
licences, collected in [LICENSES/](LICENSES/) and also listed inside the app under Settings →
Licences.

Three projects taught me something before I wrote any of this: [tasks/tasks](https://github.com/tasks/tasks)
(GPL-3.0) for the shape of the task tree, [Goodtime](https://github.com/adrcotfas/Goodtime)
(Apache-2.0) for how a timer sits next to a task, and [Monica](https://github.com/monicahq/monica)
(AGPL-3.0) for the person-and-moments schema. Nothing from Monica is copied into this repository.
Its licence and this one cannot be combined in that direction, so its tables were studied and then
redrawn.
