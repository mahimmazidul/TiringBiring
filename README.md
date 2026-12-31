# TiringBiring

An Android app for the day you are actually having: tasks with due dates and repeats, a focus timer
that books its minutes onto the task you picked, reminders, the people you keep meaning to call, and
one quote that changes at midnight.

[![CI](https://github.com/mahimmazidul/TiringBiring/actions/workflows/ci.yml/badge.svg)](https://github.com/mahimmazidul/TiringBiring/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/mahimmazidul/TiringBiring?color=5c7a5c)](https://github.com/mahimmazidul/TiringBiring/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/mahimmazidul/TiringBiring/total)](https://github.com/mahimmazidul/TiringBiring/releases)
[![Licence](https://img.shields.io/github/license/mahimmazidul/TiringBiring)](LICENSE)
[![minSdk](https://img.shields.io/badge/minSdk-26-4a4a4a)](https://developer.android.com/studio)
[![On-device](https://img.shields.io/badge/storage-on--device-5c7a5c)](#permissions)

<p align="center">
  <a href="https://mahimmazidul.github.io/TiringBiring/">
    <img src="docs/screenshots/dashboard.png" width="330" alt="Today: open tasks, the focus pill, and the quote of the day">
  </a>
</p>

It looks like paper, and it keeps its own records. Those are the two decisions the rest of it
follows from.

Paper means warm stock, near-black ink, one saturated accent per section, and cards drawn with a
1.5px edge and a hard offset shadow. The serif stays upright everywhere, the way the drawing sets
it. The tokens, the type, the components and the mark are written down in
[docs/DESIGN.md](docs/DESIGN.md). The landing page at https://mahimmazidul.github.io/TiringBiring/
is built from the same ones, so the site and the app read as one thing.

Keeping its own records means a Room database living on the phone, which is where your tasks,
timers, people and quotes exist. Getting any of it out is a button in Settings: export writes a JSON
file and you pick the folder. That file is also how you move to a new phone, and importing one
merges into whatever is already there.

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
takes itself away after a few seconds), and a missed sweep that lists what slipped.

A task can be due on a date, and it can come back. Four ways: every day, every N days, a set of
weekdays, or a cycle such as three days on and two off. A repeating task stays a single row in the
database and the rule works out the next date, so a daily habit stays a single line on the board
however far ahead you look.

Tasks has three views behind one switch. **Board** is the list. **Calendar** draws the month with a
dot on every day that holds something, the day you tapped underneath it, and the next two weeks
below that. **Done** is the history: everything you finished, newest first, grouped under Today,
Yesterday and the day itself, each title struck through with the time it was ticked, plus a count
for the week. Finishing a task files it here, with the hour it happened.

Tap the microphone and speak the task; the words arrive typed. Blips of thought can be recorded as
voice notes on a task and played back later.

A routine can be pasted in instead of typed. Press **Paste a list** under the board's header, paste
an exam routine — or any list of dates and subjects — and every line with a date on it comes back as
a row: subject, day, hour, with a box to leave that row out. Press Add and each included row is a
task due at the hour on the line, with a reminder an hour before. Nothing is written until you press
Add, so a wrapped or mangled copy is fixed in the preview rather than on the board. Bengali numerals
and Bengali month names are read as written, which is the reason this is a paste box rather than a
camera: no on-device recogniser reads Bengali.

### Notes

One page, reached from the card at the bottom of Today rather than a seventh seat in the bar. A note
is a line and the hour you wrote it: no title, no folder. Today's lines stack newest first, the days
before them underneath, and every line is editable where it sits. The header menu clears either
*previous days* or *everything including today*, each naming the count before it takes anything.
See [docs/NOTES.md](docs/NOTES.md).

### Focus

A Pomodoro timer with three profiles: 25/5, 50/10 and 90/20. Flow mode counts up and pays out break
time as you go. Pick the task you are on and each session books itself against it in `spent_millis`,
so the list eventually tells you how long a thing really took; a break spends no minutes on any
task. Sessions land in
the history, and a running session follows you around the app as a small pill in the shell.

### People

A grid of the people you keep close. Each one gets a photo or a hand-cut blob monogram, a birthday,
how often you mean to talk, the last time you actually did, and a timeline of small moments. The
reach-out button schedules a reminder that arrives with a time on it.

### Quotes

520 lines live in `core/data/src/main/assets/quotes.json` and are seeded into the database once. The
daily card follows the date, so the same day hands you the same line. Anything can be shared as a
rendered image.

### Reminders

Say or type "call mum tomorrow at 6pm" and it becomes a reminder with a time and a repeat. Exact
alarms where the system allows them, snooze straight from the notification, and the whole schedule
is rebuilt after a reboot, a timezone change or an app update.

### Settings, backup and the widget

Theme, dynamic colour, the hour the daily quote turns over, contact cadence, focus lengths. Export
writes everything to a JSON document you choose; an import merges by id, so a second file adds to
the shelf. A
home-screen widget lists today's open tasks.

### About the microphone

Dictation and voice notes work through the phone's own machinery. Dictation hands the microphone to
the system recogniser with an `ACTION_RECOGNIZE_SPEECH` intent, so the APK carries a small app's
worth of code and the recogniser does the listening. That recogniser belongs to another app, usually
Google's, and it handles the audio under its own rules, which can include a network hop. A phone
with no recogniser installed gets no microphone button.

Voice notes are the local path: `MediaRecorder` writes them into the app's own directory, they play
back inside the task they belong to, and the microphone is asked for at the moment you tap record.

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

The table above is the short version. Every screen in every state it can be in — 156 renders of 55
states, plus the 22 that need a real device and why — is indexed in
[`visual_check.md`](visual_check.md) and stored under `visual_check/screenshots/`. That index is
generated from the tests, not hand-maintained: `python3 scripts/visual_check.py validate` fails if
it and the galleries ever disagree.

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
and where its limits sit.

## Where everything lives

```
app/                navigation, settings, onboarding, widget, launcher icon
core/domain/        models, engines, use cases, interfaces, in plain Kotlin
core/data/          Room with migrations, DataStore, alarms, notifications, repositories
core/ui/            theme, motion, components, platform helpers (dictation, recorder, photos)
feature/            dashboard, tasks, notes, timers, people, quotes, reminders
screenshots/        Paparazzi galleries that render the real screens
site/               the landing page, a static build deployed on its own
```

| Document | What is in it |
|---|---|
| [docs/DESIGN.md](docs/DESIGN.md) | the paper-and-sage system: tokens, type, edge, shadow, the mark |
| [ARCHITECTURE.md](ARCHITECTURE.md) | modules, data flow, why the boundaries sit where they do |
| [docs/NOTES.md](docs/NOTES.md) | notes, and what the paste importer reads and refuses |
| [docs/QA.md](docs/QA.md) | what the snapshot pass covers, and its limits |
| [ROADMAP.md](ROADMAP.md) | what is shipped, what is next, what was dropped and why |
| [BUILD.md](BUILD.md) | signing, splitting, versionCodes, reproducible builds |
| [SETUP.md](SETUP.md) | getting a machine from zero to a running build |
| [CHANGELOG.md](CHANGELOG.md) | every release, in prose |

## Permissions

The manifest asks for six permissions. Here is each one and the moment it is used:

| Permission | Why |
|---|---|
| `RECORD_AUDIO` | voice notes, and dictation handed to the system recogniser |
| `POST_NOTIFICATIONS` | timer and reminder notifications |
| `SCHEDULE_EXACT_ALARM` | reminders that arrive at the minute you asked for |
| `RECEIVE_BOOT_COMPLETED` | rebuilding the alarm schedule after a reboot |
| `VIBRATE` | the quiet buzz when a phase ends |
| `WAKE_LOCK` | keeping the timer honest while the screen is off |

That is the whole list, and all six are about the phone itself, so the app keeps working in a tunnel,
on a plane, and with mobile data switched off.

## Licence

GPL-3.0-or-later. The full text is in [LICENSE](LICENSE). Bundled fonts and libraries keep their own
licences, collected in [LICENSES/](LICENSES/) and also listed inside the app under Settings →
Licences.

Three projects taught me something before I wrote any of this: [tasks/tasks](https://github.com/tasks/tasks)
(GPL-3.0) for the shape of the task tree, [Goodtime](https://github.com/adrcotfas/Goodtime)
(Apache-2.0) for how a timer sits next to a task, and [Monica](https://github.com/monicahq/monica)
(AGPL-3.0) for the person-and-moments schema. Monica's tables were studied and then redrawn to fit
this app, and its AGPL-3.0 code stays in its own repository.
