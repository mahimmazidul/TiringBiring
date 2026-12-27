# TiringBiring

An Android app for the day you are actually having: tasks, a focus timer, reminders, the people
you keep meaning to call, and one quote that changes at midnight.

Works offline. No account, no sync server, no analytics, no network permission at all. Your data
lives in a local database and you can export it to a JSON file whenever you want.

## Screenshots

Taken by rendering the real screens on the JVM (Paparazzi, `:screenshots`), so they match the
code that ships. Regenerate with
`./gradlew :screenshots:recordPaparazziDebug -Ppaparazzi.test.record=true`.

| Today | Tasks | Focus |
|---|---|---|
| ![Today](docs/screenshots/dashboard.png) | ![Tasks](docs/screenshots/tasks.png) | ![Focus](docs/screenshots/timers.png) |

| People | Quotes | Reminders |
|---|---|---|
| ![People](docs/screenshots/people.png) | ![Quotes](docs/screenshots/quotes.png) | ![Reminders](docs/screenshots/reminders.png) |

| The shell, mid-session | The same day on paper |
|---|---|
| ![Shell](docs/screenshots/shell.png) | ![Light](docs/screenshots/dashboardLight.png) |

## What it does

**Tasks.** One ordered list you drag into shape. Priorities from None to High, due dates, undo
after delete, and a "missed" sweep that tells you what slipped instead of hiding it.

**Focus.** A Pomodoro timer with three saved profiles (25/5, 50/10, 90/20) and a flow mode that
counts up and pays out break time. Sessions go into the history.

**People.** A grid of the people you keep close: birthday, contact cadence, the last time you
actually talked, and a timeline of small moments per person. "Remind me to reach out" schedules
a real reminder.

**Quotes.** 520 lines in a local database. The daily card is a function of the date, not of how
often you open the app. Anything can be shared as a rendered image.

**Reminders.** Type "call mum tomorrow at 6pm" and it becomes a reminder with a time and a
repeat. Exact alarms where the system allows them, snooze from the notification, and a rebuild
of the whole schedule after reboot, timezone change or app update.

**Settings and backup.** Theme, dynamic colour, daily quote hour, contact cadence, focus lengths.
Export writes everything to a JSON document you pick; import merges by id.

There is also a home-screen widget with today's open tasks.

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

Requires JDK 21 and the Android SDK (compileSdk 37). Every push to `dev` runs detekt, Android
lint, the unit tests, the DAO tests on an emulator, and a debug build — see
[.github/workflows/ci.yml](.github/workflows/ci.yml). Signing, release and reproducible-build
notes are in [BUILD.md](BUILD.md).

## Tests

```bash
./gradlew :core:domain:test            # engines and use cases, JUnit 5
./gradlew testDebugUnitTest            # ViewModels, Paparazzi snapshots
./gradlew connectedDebugAndroidTest    # Room DAOs, on a device or emulator
```

## Layout

```
app/                navigation, settings, onboarding, widget
core/domain/        models, engines, use cases, interfaces — no Android
core/data/          Room, DataStore, alarms, notifications, repositories
core/ui/            theme, motion, shared components
feature/            dashboard, tasks, timers, people, quotes, reminders
screenshots/        Paparazzi gallery that renders the real screens
```

Details in [ARCHITECTURE.md](ARCHITECTURE.md). Plan and current state in [ROADMAP.md](ROADMAP.md).
The store listing — summary, category, licence, anti-features, draft F-Droid recipe — is in
[docs/FDROID.md](docs/FDROID.md).

## Licence

GPL-3.0-or-later. Full text in [LICENSE](LICENSE); bundled fonts and libraries keep their own
licences, collected in [LICENSES/](LICENSES/) and listed inside the app under Settings →
Licences.

Ideas were studied from [tasks/tasks](https://github.com/tasks/tasks) (GPL-3.0),
[Goodtime](https://github.com/adrcotfas/Goodtime) (Apache-2.0) and the schema design of
[Monica](https://github.com/monicahq/monica) (AGPL-3.0). No Monica code is copied: AGPL-3.0 and
GPL-3.0 cannot be combined in that direction.
