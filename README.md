# TiringBiring

An Android app for the day you are actually having: tasks, a focus timer, reminders, the people
you keep meaning to call, and one quote that changes at midnight.

It looks like paper. Warm stock, near-black ink, one saturated accent per section, cards drawn
with a 1.5px edge and a hard offset shadow instead of a blur. The whole system — tokens, type,
components, the mark — is written down in [docs/DESIGN.md](docs/DESIGN.md).

Works offline. No account, no sync server, no analytics, and no `INTERNET` permission in the
manifest at all. Everything lives in a local database, and you can export it to a JSON file
whenever you want.

The landing page is live at **https://mahimmazidul.github.io/TiringBiring/** — built from
[`site/`](site/) in the app's own tokens and type, deployed by
[`.github/workflows/pages.yml`](.github/workflows/pages.yml) on every push that touches it.

## Screenshots

Rendered from the real composables on the JVM (Paparazzi, `:screenshots`), so they cannot drift
away from the code. Regenerate with
`./gradlew :screenshots:recordPaparazziDebug -Ppaparazzi.test.record=true --rerun-tasks`.

| Today | Tasks | Focus |
|---|---|---|
| ![Today](docs/screenshots/dashboard.png) | ![Tasks](docs/screenshots/tasks.png) | ![Focus](docs/screenshots/timers.png) |

| People | Quotes | Reminders |
|---|---|---|
| ![People](docs/screenshots/people.png) | ![Quotes](docs/screenshots/quotes.png) | ![Reminders](docs/screenshots/reminders.png) |

| The shell, mid-session | The same day on paper |
|---|---|
| ![Shell](docs/screenshots/shell.png) | ![Light](docs/screenshots/dashboardLight.png) |

| Monochrome at night | Monochrome on paper |
|---|---|
| ![Mono night](docs/screenshots/dashboardMono.png) | ![Mono light](docs/screenshots/dashboardMonoLight.png) |

| The month, and what is coming | Done, in order |
|---|---|
| ![Calendar](docs/screenshots/tasksCalendar.png) | ![Done](docs/screenshots/tasksDone.png) |

## What it does

**Tasks.** One ordered list you drag into shape. Priorities from None to High, due dates that
say the year when it is not this one, undo after delete, and a "missed" sweep that tells you what
slipped instead of hiding it. Tap the microphone and say the task instead of typing it; blips of
thought can be recorded as **voice notes** on the task and played back later.

**Focus.** A Pomodoro timer with three saved profiles (25/5, 50/10, 90/20) and a flow mode that
counts up and pays out break time. Pick the task you are on and each focus session books itself
against it (`spent_millis`), so the task list shows how long a thing actually took; breaks book
nothing. Sessions go into the history, and a running session follows you around the app as a
small pill in the shell.

**People.** A grid of the people you keep close: **a photo or a hand-cut blob monogram**,
birthday, contact cadence, the last time you actually talked, and a timeline of small moments per
person. "Remind me to reach out" schedules a real reminder.

**Quotes.** 520 lines in a local database. The daily card is a function of the date, not of how
often you open the app. Anything can be shared as a rendered image.

**Reminders.** Say — or type — "call mum tomorrow at 6pm" and it becomes a reminder with a time
and a repeat. Exact alarms where the system allows them, snooze from the notification, and a
rebuild of the whole schedule after reboot, timezone change or app update.

**Settings and backup.** Theme, dynamic colour, daily quote hour, contact cadence, focus lengths.
Export writes everything to a JSON document you pick; import merges by id. There is also a
home-screen widget with today's open tasks.

### About dictation and voice notes

Both use the phone, not the app. Dictation opens the system recogniser through an
`ACTION_RECOGNIZE_SPEECH` intent — there is no speech library bundled and nothing to download.
That recogniser belongs to another app (usually Google's), so what it does with the audio is its
business, and it may use a network; TiringBiring itself still has no network permission. If the
phone has no recogniser, the microphone simply is not drawn. Voice notes are recorded locally
with `MediaRecorder` into the app's own directory, and the microphone is asked for at the moment
you tap record.

## Install

Grab the APK for your phone's CPU from [Releases](https://github.com/mahimmazidul/TiringBiring/releases):

- `arm64-v8a` — almost every phone made since 2016
- `armeabi-v7a` — older 32-bit devices
- `x86_64` — emulators and Intel tablets
- `universal` — works anywhere, about a third larger

Every release uses the same signing key and a higher versionCode, so a new APK installs over the
old one and keeps your data.

## Build

```bash
git clone https://github.com/mahimmazidul/TiringBiring.git
cd TiringBiring
git switch dev
./gradlew assembleDebug
```

Requires JDK 21 and the Android SDK (compileSdk 37, minSdk 26). Every push to `dev` runs detekt,
Android lint, the unit tests, the DAO tests on an emulator, and a debug build — see
[.github/workflows/ci.yml](.github/workflows/ci.yml). Signing, release and reproducible-build
notes are in [BUILD.md](BUILD.md).

## Tests

```bash
./gradlew :core:domain:test            # engines and use cases, JUnit 5
./gradlew testDebugUnitTest            # ViewModels, Paparazzi snapshots
./gradlew connectedDebugAndroidTest    # Room DAOs and migrations, on a device or emulator
```

The gallery renders the shipping screens *and* the awkward ones — long names, midnight typing,
years-late dates, empty lists, all at 1.5× text. What that pass covers, and what it does not, is
in [docs/QA.md](docs/QA.md).

## Layout

```
app/                navigation, settings, onboarding, widget, launcher icon
core/domain/        models, engines, use cases, interfaces — no Android
core/data/          Room + migrations, DataStore, alarms, notifications, repositories
core/ui/            theme, motion, components, and the platform helpers (dictation, recorder, photos)
feature/            dashboard, tasks, timers, people, quotes, reminders
screenshots/        Paparazzi galleries that render the real screens
```

Details in [ARCHITECTURE.md](ARCHITECTURE.md). Plan and current state in [ROADMAP.md](ROADMAP.md).
The marketing page lives in [`site/`](site/) and is a static build, not part of the APK.

## Licence

GPL-3.0-or-later. Full text in [LICENSE](LICENSE); bundled fonts and libraries keep their own
licences, collected in [LICENSES/](LICENSES/) and listed inside the app under Settings →
Licences.

Ideas were studied from [tasks/tasks](https://github.com/tasks/tasks) (GPL-3.0),
[Goodtime](https://github.com/adrcotfas/Goodtime) (Apache-2.0) and the schema design of
[Monica](https://github.com/monicahq/monica) (AGPL-3.0). No Monica code is copied: AGPL-3.0 and
GPL-3.0 cannot be combined in that direction.
