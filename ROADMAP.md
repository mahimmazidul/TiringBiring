# ROADMAP.md

Status legend: `[ ]` not started · `[~]` in progress · `[x]` done

## Sprint 1 — Foundation (current)

### Step 1 — Project scaffold
- [x] Repo hygiene: LICENSE (GPL-3.0), .gitignore, README, CHANGELOG
- [x] Gradle version catalog `libs.versions.toml` (AGP 9.5.3, Gradle 9.6.0, Kotlin 2.5.0, KSP 2.3.16, compileSdk 37)
- [x] `settings.gradle.kts` with the 10 modules
- [x] Convention plugins in `build-logic` (android.library, library.compose, hilt, application, jvm) — module build files are now 5-20 lines each
- [x] `:core:domain` pure-Kotlin module (ClockProvider, DayPhaseResolver, settings models + tests)
- [x] `:core:data` module with Room + DataStore + Hilt bindings (app_meta table, settings repository)
- [x] `:core:ui` theme system: color, typography, shape, spacing, motion tokens
- [x] `:app` Application class, MainActivity, NavHost, animated transitions
- [x] Hilt wiring end to end
- [x] CI: lint / detekt / unit test / assembleDebug on every push
- [x] Compile verification: CI green on dev (detekt, lint, unit tests, assembleDebug, APK artifact)

### Step 2 — Core UI library
- [x] Design tokens: elevation, spacing, radii, motion durations
- [x] `AnimatedVisibility` presets (staggered item entrance)
- [x] `pressScale` modifier, `TiringButton`, `TiringTextButton`, custom `AnimatedCheckbox`
- [x] `GlassCard`, `ShimmerBox`, `ParticleBurst`
- [x] `SmoothBottomBar` with sliding indicator
- [ ] `AnimatedEmptyState` shell (Lottie slot)
- [ ] Lottie JSON assets (completion burst, quote reveal, empty states, timer pulse)
- [ ] Swipe-to-complete / swipe-to-delete gesture containers
- [ ] Drag-to-reorder container with spring physics
- [ ] Pull-to-refresh with custom illustration
- [ ] Component screenshot tests (Paparazzi)

## Sprint 2 — Hero experience

### Step 3 — Dashboard shell
- [x] Static layout with real tokens
- [x] Staggered card entrance
- [x] Typewriter greeting
- [x] Animated day-phase badge and loading shimmer
- [ ] Animated donut (needs task data from Step 4)
- [ ] Quick-add speed-dial FAB

### Step 4 — Tasks module
- [ ] Room entities, DAOs, migrations
- [ ] Repository + use cases (create, complete, reorder, recur)
- [ ] Task list, detail, editor
- [ ] Drag-reorder with spring physics
- [ ] Swipe complete / delete with undo
- [ ] Missed tab
- [ ] Filters and projects
- [ ] Streaks
- [ ] Shared element list -> detail

## Sprint 3 — Timers & quotes

### Step 5 — Timers
- [ ] Pomodoro state machine + tests
- [ ] Flow timer with break budget
- [ ] Custom profiles
- [ ] Session history
- [ ] Timer notification with actions
- [ ] Survives process death (persist running session)

### Step 6 — Quotes engine
- [ ] `quotes.json` with 500+ entries
- [ ] Import to Room on first run
- [ ] Daily rotation via DataStore
- [ ] Swipe card on dashboard
- [ ] Library, search, favourites
- [ ] Share-as-image

## Sprint 4 — People & reminders

### Step 7 — People diary
- [ ] Entities + DAOs
- [ ] Person card grid with shared element
- [ ] Profile with facts, timeline, reminders
- [ ] Birthday/anniversary engine
- [ ] "Haven't talked in a while" list

### Step 8 — Reminders & missed engine
- [ ] Smart input parser + tests
- [ ] AlarmScheduler with reboot/timezone/app-update rescheduling
- [ ] MissedTaskWorker
- [ ] Grouped missed notification
- [ ] Snooze actions

### Step 9 — Notification wiring
- [ ] Channels per module
- [ ] POST_NOTIFICATIONS flow
- [ ] Deep links from notification to screen
- [ ] Timer notification actions

## Sprint 5 — Ship

### Step 10 — Onboarding + settings
- [ ] 3-screen Lottie onboarding
- [ ] Settings screen with all toggles
- [ ] JSON export / import
- [ ] OSS licenses screen

### Step 11 — Glance widgets
- [ ] Today's tasks widget
- [ ] Timer widget

### Step 12 — Polish pass
- [ ] Animation audit of every screen
- [ ] Accessibility audit: TalkBack, contrast, touch targets, font scale
- [ ] Baseline profile
- [ ] Startup under 2s cold start

### Step 13 — Tests
- [ ] Unit tests for all use cases (80%+)
- [ ] DAO tests on in-memory DB
- [ ] Paparazzi screenshots: light / dark / dynamic, font scale 1.0 and 1.5
- [ ] Compose UI tests on critical flows
- [ ] Edge cases from QA.md

### Step 14 — F-Droid compliance
- [ ] No Play Services, Firebase, or proprietary SDKs
- [ ] `fastlane/metadata/android/en-US/` listing
- [ ] Reproducible build check
- [ ] `LICENSES/` complete

## Backlog (post-1.0)
- [ ] CSV import from other task managers
- [ ] Recurring-task exceptions (skip one occurrence)
- [ ] Wear OS timer companion
- [ ] Encrypted JSON export with passphrase
- [ ] Photo attachments on people and interactions
