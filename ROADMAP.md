# ROADMAP.md

Status legend: `[ ]` not started · `[~]` in progress · `[x]` done

## Sprint 1 — Foundation (current)

### Step 1 — Project scaffold
- [x] Repo hygiene: LICENSE (GPL-3.0), .gitignore, README, CHANGELOG
- [x] Gradle version catalog `libs.versions.toml` (AGP 9.5.3, Gradle 9.6.0, Kotlin 2.4.21, KSP 2.3.16, compileSdk 37)
- [x] `settings.gradle.kts` with the 10 modules
- [x] Convention plugins in `build-logic` (android.library, library.compose, hilt, application, jvm) — module build files are now 5-20 lines each
- [x] `:core:domain` pure-Kotlin module (ClockProvider, DayPhaseResolver, settings models + tests)
- [x] `:core:data` module with Room + DataStore + Hilt bindings (app_meta table, settings repository)
- [x] `:core:ui` theme system: color, typography, shape, spacing, motion tokens
- [x] `:app` Application class, MainActivity, NavHost, animated transitions
- [x] Hilt wiring end to end
- [x] CI: lint / detekt / unit test / assembleDebug on every push
- [x] Compile verification: CI green on dev (detekt, lint, unit tests, assembleDebug, APK artifact)

### Step 2a — Kindred design port
- [x] Moss palette (dark + light) with sidebar, lavender and ring-track roles
- [x] Plus Jakarta Sans + Lora variable fonts replacing Nunito + Fraunces
- [x] Kindred radii scale (7 / 11 / 13 / 16dp) and hairline-first surfaces
- [x] Token names renamed to what they mean: `accent`, `accentDeep`, `danger`
- [x] `PageIntro` component (eyebrow, display title, muted description, action slot)
- [x] Six destinations wired: Overview, Tasks, Focus, People, Quotes, Reminders
- [ ] Sidebar "garden" quote block and footer status
- [ ] Page padding 36dp on expanded widths
- [x] Light-mode preview render for the README

### Step 2 — Core UI library
- [x] Design tokens: elevation, spacing, radii, motion durations
- [x] `AnimatedVisibility` presets (staggered item entrance)
- [x] `pressScale` modifier, `TiringButton`, `TiringTextButton`, custom `AnimatedCheckbox`
- [x] `GlassCard`, `ShimmerBox`, `ParticleBurst`
- [x] `SmoothBottomBar` with sliding indicator
- [x] `AnimatedEmptyState` with breathing-ring illustration (Lottie slot still open)
- [x] Responsive layer: `rememberWindowWidthClass()`, `AdaptiveScaffold` with bottom bar on compact and navigation rail on medium/expanded widths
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
- [x] Animated donut driven by live task data (`ObserveTaskSummaryUseCase`)
- [x] Quick-add speed-dial FAB (expands into the destinations that exist)

### Step 4 — Tasks module
- [x] Room entity, DAO, mappers and repository (`tasks` table, v1, 4 indices)
- [x] Domain use cases: observe open tasks, observe summary, create, toggle completion, delete, restore
- [~] Task list and editor — list, priority picker, create sheet and empty state shipped; detail screen pending
- [x] Delete with undo bar (batch list already flows through `DeleteTasksUseCase` / `RestoreTasksUseCase`)
- [x] Swipe complete / delete gesture containers (sage and ember washes)
- [x] Long-press drag-reorder writing a fractional `sort_index`
- [ ] Missed tab and missed-task worker
- [ ] Filters, projects, tags
- [ ] Streaks
- [ ] Shared element list -> detail
- [ ] Task detail route and `SharedTransitionLayout` flight
- [ ] Index renormalisation once neighbouring indices converge

## Sprint 3 — Timers & quotes

### Step 5 — Timers
- [x] Pomodoro state machine + tests
- [x] Flow timer with break budget (5 focus minutes earn 1 break minute, 15 minute ceiling)
- [ ] Custom profiles
- [x] Session history (recorded per phase, completed vs skipped)
- [x] Timer notifications on phase finish (channel, runtime permission prompt)
- [ ] Timer notification actions (pause / skip from the shade)
- [ ] Survives process death (persist running session)

### Step 6 — Quotes engine
- [x] `quotes.json` with 520 entries (56 curated daily + 464 library, ported from the web edition)
- [x] Import to Room on first run (`QuoteSeeder`, idempotent, keeps favourites)
- [x] Daily rotation as a pure function of the calendar date (`DailyQuotePicker`)
- [x] Library, search over text/author/category, favourites
- [ ] Swipe card on dashboard
- [ ] Share-as-image

## Sprint 4 — People & reminders

### Step 7 — People diary
- [x] Entities + DAOs (`people`, `person_moments`, `MIGRATION_2_3`)
- [x] Birthday engine (`BirthdayEngine`, leap-day fallback, age turning)
- [x] "Haven't talked in a while" list (`CareEngine`, cadence-based, ranked)
- [x] Person card grid, reach-out strip, birthdays and the add/edit sheet
- [x] Shared element from a card into the person detail
- [x] Person detail: birthday panel, moments timeline and the moment composer
- [ ] Facts (key-value favourites) and person reminders
- [ ] Anniversaries (only birthdays are modelled so far)

### Step 8 — Reminders & missed engine
- [x] Smart input parser + 9 tests (durations, day words, weekdays, clock times, repeats)
- [x] AlarmScheduler with reboot/timezone/clock/app-update rescheduling, exact with an inexact fallback
- [x] MissedTaskWorker on a daily unique periodic sweep
- [x] Grouped missed notification (inbox style + summary)
- [x] Snooze (10 min from now) and Done actions straight from the notification
- [ ] Per-reminder notification toggles in settings

### Step 9 — Notification wiring
- [x] Channels per module (tasks, timers, people, quotes, reminders, system)
- [x] POST_NOTIFICATIONS flow
- [x] Deep links from notification to screen (cold and warm starts)
- [~] Timer notification actions — "Open focus" now; true Pause / Skip needs a foreground
      service so the timer outlives the ViewModel

## Sprint 5 — Ship

### Step 10 — Signed release pipeline
- [x] Release signing from env/`keystore.properties`, key held in repo secrets
- [x] Per-CPU APK splits (`armeabi-v7a`, `arm64-v8a`, `x86_64`) plus a universal APK
- [x] versionCode from the commit count so updates install in place
- [x] `release.yml`: tag or dispatch, apksigner verification, SHA256SUMS, GitHub release
- [ ] Play Store bundle (`.aab`) if the app ever ships there

### Step 10b — Onboarding + settings
- [x] 3-screen onboarding (static pages, no Lottie dependency)
- [x] Settings screen with all toggles
- [x] JSON export / import
- [x] OSS licenses screen
- [ ] Lottie animation on the onboarding pages (deferred: adds a 300 KB dependency)

### Step 11 — Glance widgets
- [x] Today's tasks widget (`TodayTasksWidget`, tapping the card opens the app, tapping
      "Refresh" reloads it in place, 30-minute system refresh as the floor)
- [ ] Timer widget (needs a foreground service to be honest about a running countdown)

### Step 12 — Polish pass
- [x] Animation audit of every screen: entrance staggers, the drag ghost, and the screens that
      animate at all. `LocalReduceMotion` follows the platform's animation scale, so a phone
      with animations turned off gets still frames instead of half-drawn ones.
- [x] Accessibility audit: content descriptions on every icon-only control, checkboxes that
      expose their state, 48dp minimum touch targets, and screenshots at 1.5x text.
- [ ] Baseline profile
- [ ] Startup under 2s cold start (needs the baseline profile first to be worth measuring)

### Step 13 — Tests
- [x] Unit tests for all use cases (`:core:domain`, 19 suites including the engines)
- [x] DAO tests on in-memory DB (`TaskDaoTest`, `ReminderDaoTest`), run on an emulator in CI
- [x] Paparazzi screenshots: light, dark and 1.5× text (needs Paparazzi 2.x — 1.3.5
      cannot read AGP 9's DSL at all)
- [ ] Dynamic-colour screenshots (dynamic colour follows the device wallpaper, so the
      snapshot would only prove that the fallback works)
- [ ] Compose UI tests on critical flows
- [x] Edge cases from QA.md covered where they are cheap to state as a test (empty states,
      undo, missed reminder sweep, reorder persistence)

### Step 15 — Notes, and a routine read back
- [x] Notes as a page behind Today rather than a seventh seat in the bar: a line and its hour, many
      per day, today first and the days before it underneath
- [x] Editing in place, a bin per line, and two clear verbs (previous days / everything) that each
      name the count before they take it — and say there is no undo
- [x] Notes in the backup file (format 4) and the database at version 12 with an index on the day
- [x] `ExamRoutineParser`: day-first dates, Bengali numerals and month names, `সকাল`/`দুপুর` clocks,
      a bare early hour read as the afternoon, and header lines dropped because they carry no date
- [x] Paste a list on the board: an editable preview of what was understood, a task per included row
      at the hour on the line, and a reminder an hour before when that hour is still ahead
- [ ] Undo after a clear. The dialog and the count are there; the shelf to put them back on is not.
- [ ] A camera path for a routine. Blocked on purpose: no on-device recogniser reads Bengali, and a
      photographed table wraps and misaligns even where one does.

### Step 14 — Portability (stores dropped)
- [x] No Play Services, Firebase, or proprietary SDKs
- [x] Reproducible build check (`BUILD.md` → "Reproducible builds")
- [x] `LICENSES/` complete (OFL texts for the three bundled families, GPL-3.0 note)
- [x] GitHub Releases only: no store listing, no F-Droid recipe — the APK and the source are
      the distribution channels
- [x] Landing page in `site/`, built and deployed to GitHub Pages by CI

## Backlog (post-1.0)
- [ ] CSV import from other task managers
- [ ] Recurring-task exceptions (skip one occurrence)
- [ ] Wear OS timer companion
- [ ] Encrypted JSON export with passphrase
- [ ] Photo attachments on people and interactions

## Session Log

```
## Session Summary
Done:          build-logic convention plugins verified green on CI; full :core:ui
               component library (pressScale, buttons, AnimatedCheckbox, GlassCard,
               ShimmerBox, ParticleBurst, StaggeredEntrance, SmoothBottomBar,
               AnimatedEmptyState); tasks slice end to end — domain model, repository
               contract, six use cases, Room entity/DAO/mappers/repository on a v1
               database, MVI task list with editor sheet, undo bar and completion
               burst; adaptive layer (window size classes, AdaptiveScaffold with
               navigation rail); :app shell with Tasks as a second destination;
               README design previews and module-graph diagram.
Updated MDs:   ROADMAP.md, ARCHITECTURE.md, CHANGELOG.md, README.md
Commits pushed: 45 on dev (last: docs(roadmap) session log)
Next session starts at: ROADMAP.md -> Step 3 (dashboard donut + speed-dial FAB),
               then Step 4 remainder: swipe containers, drag-reorder, task detail
               with SharedTransitionLayout.
```

```
## Session Summary (step 3 + step 4 remainder)
Done:          dashboard wired to live task data with an animated donut and a
               speed-dial FAB; tasks gained swipe-to-complete / swipe-to-delete
               washes and long-press drag-reorder backed by a fractional
               sort_index and ReorderTasksUseCase; ordering switched to manual
               so drags actually stick; adaptive shell now owns nav-bar insets;
               README dashboard preview redrawn to match what ships.
Updated MDs:   ROADMAP.md, ARCHITECTURE.md, CHANGELOG.md
Commits pushed: dashboard donut + speed dial, swipe and drag-reorder, quick
               action split, drag constants extraction
Next session starts at: ROADMAP.md -> Step 4 tail (task detail route with
               SharedTransitionLayout, index renormalisation), then Step 5 timers.
```

```
## Session Summary (kindred design port)
Done:          Kotlin kept, Kindred design adopted. Moss palette in light and dark,
               Plus Jakarta Sans + Lora bundled, Kindred radii, tokens renamed to
               accent/accentDeep/danger, sidebar surface role, PageIntro component,
               six destinations wired with People/Quotes/Reminders stubs, design
               port spec captured in docs/DESIGN-KINDRED.md.
Updated MDs:   ROADMAP.md, CHANGELOG.md, README.md, docs/DESIGN-KINDRED.md
Commits pushed: kindred palette + type, six destinations
Next session starts at: ROADMAP.md -> Step 5 tail: flow mode and notification
               controls, then the People schema and screens.
```

```
## Session Summary (step 5 tail + step 7 schema)
Done:          Timers finished: flow mode as a second TimerMode with a 5:1 break
               budget and a 15 minute ceiling, an explicit Take a break action,
               per-phase session history, phase notifications on a TIMERS
               channel and the POST_NOTIFICATIONS prompt. People groundwork:
               Room v3 with people + person_moments and MIGRATION_2_3,
               PersonRepository / PersonMomentRepository, BirthdayEngine and
               CareEngine with 14 unit tests, and the people use cases.
Updated MDs:   ROADMAP.md, ARCHITECTURE.md, CHANGELOG.md
Commits pushed: flow mode + notifications (3 fixes), people schema, repository
               split for detekt, docs
Next session starts at: ROADMAP.md -> Step 7 tail: person card grid with a
               shared element, person detail with moments, then Step 6 quotes.
```

```
## Session Summary (people UI + signed per-CPU releases)
Done:          People screen landed: card grid with monograms and late-contact borders,
               a ranked reach-out strip with "talked just now", upcoming birthdays,
               and a bottom-sheet editor (name, relationship, MM/DD birthday, cadence
               chips, card colour). Release engineering: release signing read from
               env or keystore.properties, ABI splits for armeabi-v7a / arm64-v8a /
               x86_64 plus universal, versionCode from the commit count, release.yml
               that verifies with apksigner and publishes a GitHub release. Key
               generated, four secrets stored on the repo; v0.2.0 published.
Updated MDs:   ROADMAP.md, CHANGELOG.md, BUILD.md, README.md
Commits pushed: people grid + editor, release pipeline, detekt and compile fixes
Next session starts at: ROADMAP.md -> Step 7 tail: person detail with a shared
               element and the moments timeline, then Step 6 quotes.
```

```
## Session Summary (step 7 tail)
Done:          Person detail route at people/detail/{personId}: shared element on the
               name from the grid card into the header, big monogram, contact recency
               and overdue chips, "Talked just now", archive, the next birthday panel,
               and a moments timeline with a composer (note / call / met up / gift /
               letter) and per-entry delete. Tapping a card opens detail, long-press
               edits. People tab now claims the people/ route prefix for the bottom bar.
Updated MDs:   ROADMAP.md, CHANGELOG.md
Commits pushed: person detail + timeline, detekt method-limit splits
Next session starts at: ROADMAP.md -> Step 6 quotes engine (asset, Room seed,
               daily rotation, swipe card), then Step 8 reminders.
```

```
## Session Summary (step 6 quotes)
Done:          Quotes engine end to end: 520 quotes ported from the uploaded web app
               into assets/quotes.json, Room v4 with quotes + MIGRATION_3_4, a
               mutex-guarded seeder that fills the table once and never clobbers a
               favourite, DailyQuotePicker (epoch day, floorMod, curated pool of 56
               preferred over the library) with 8 unit tests, and a Quotes screen
               with the daily card, a "Surprise me" spotlight, search, a favourites
               filter and per-quote keeping.
Updated MDs:   ROADMAP.md, CHANGELOG.md
Commits pushed: quotes data + domain + feature, seed mapping fix
Next session starts at: ROADMAP.md -> Step 8 reminders (parser, AlarmScheduler,
               MissedTaskWorker, snooze), then Step 9 notification wiring.
```

```
## Session Summary (step 8 + step 9)
Done:          Reminders end to end. SmartReminderParser understands "in 20 minutes",
               "tomorrow at 6pm", "Monday 9:30am", "every day at 8pm", "noon" and
               falls back to 09:00, with 9 unit tests. MissedTaskEngine (5 tests)
               defines missed as open + due date behind today in the user's zone.
               Room v5 reminders table, AlarmSchedulerImpl (exact with an inexact
               fallback), ReminderReceiver, ReminderActionReceiver (snooze/done),
               RescheduleReceiver for boot/time/timezone/app update, a daily
               MissedTaskWorker behind an entry point, and a grouped inbox
               notification. Notification wiring: every notification deep links to
               its screen via an intent extra read by MainActivity, cold or warm.
Updated MDs:   ROADMAP.md, CHANGELOG.md
Commits pushed: reminders stack, notification deep links, detekt fixes
Next session starts at: ROADMAP.md -> Step 12 polish pass (animation audit,
               accessibility, baseline profile) and Step 14 packaging.
```

```
## Session Summary
Done:          Batch C. Settings (name, theme, dynamic colour, daily quote time,
               contact cadence), JSON export/import through the document picker,
               three-page onboarding with a notification ask, licences page, and
               the real OFL texts in LICENSES/. Room entities are @Serializable and
               every DAO has listAll/upsertAll so import can merge by id.
Decisions:     Onboarding gate lives in MainActivity off RootUiState.onboardingCompleted
               rather than in the nav graph, so no back stack exists before it.
               Backup rejects version > 1 instead of half-reading a future file.
               Licences page is a static list plus a pointer to LICENSES/; shipping
               the full texts inside the APK would cost ~90 KB for no reader.
CI:            green on run 51932349155 (commit e0dec62).
Released:      v0.7.0.
Next session starts at: ROADMAP.md -> Step 11 Glance widget, then batch D.
```

```
## Session Summary
Done:          Batch D. Today's-tasks Glance widget, the daily quote on the dashboard,
               share-as-image for quotes (Canvas-rendered PNG through a FileProvider),
               a "remind me to reach out" action on person detail, persisted pomodoro
               profiles (three chips plus settings steppers), and Paparazzi snapshot
               tests for light, dark and 1.5x text.
Decisions:     Paparazzi 1.3.5 cannot configure under AGP 9 (it asks for BaseExtension);
               2.0.0-alpha05.1 can, and it wants Gradle's HTML test reports off. Both
               are recorded in core/ui/build.gradle.kts so the next person does not
               rediscover it.
               The widget reads the same ObserveOpenTasksUseCase as the Tasks screen
               through a single Hilt entry point.
               Quote sharing renders with plain Canvas, so the image does not depend on
               the current theme, font scale or scroll position.
CI:            green on run 51939961681 (commit 430f23b).
Released:      v0.8.0.
Remaining:     Step 12 (animation + accessibility audit, baseline profile, startup),
               Step 13 (use-case and DAO tests, Compose UI tests), Step 14 (fastlane
               metadata, reproducible build check).
```

```
## Session Summary
Done:          The paper-and-ink restyle. The theme is rebuilt from the uploaded web
               mockup — warm paper, ink type, five section accents, 1.5dp edges, hard
               offset shadows, grain over the shell, floating pill bottom bar — and every
               screen follows it: dashboard, tasks (with swipe actions and the missed
               sweep), timers with the dial and flow mode, people, quotes, reminders,
               settings and onboarding. Component set in core/ui is the vocabulary:
               PillButton, PillChip, PaperCard, PaperTextField, PaperSwitch, SegmentedPills,
               PageIntro, ProgressRing, BlobAvatar, MiniTimer, GrainOverlay.
Decisions:     Cards carry 1.5dp ink edges and a hard shadow instead of blur, so the shell
               stays quiet and type stays sharp at small sizes.
               PillButton draws its own offset shadow with drawBehind on the padded row —
               a sibling Box sized to the container smears the shadow across the screen.
               Section accent travels through the theme (one moving colour) so no screen
               names a hue; widgets compute locale-dependent strings outside the composable.
               The gallery renders light and dark, and the shell, so the design is checked
               as it ships rather than per-screen in isolation.
CI:            green on run 52071736488 (commit 714b1bd) — compile, detekt, lint, unit tests,
               Paparazzi record, the emulator DAO tests, and the artifact uploads.
Released:      v0.10.0 — versionCode 132, four signed APKs plus SHA256SUMS on the release page.
Open:          Rotate the PAT, back up signing/release.jks, confirm the default branch, settle
               the landing page wording.
```

```
## Session Summary
Done:          The mark redrawn for the sizes it appears at (dots and a smile) with the web
               mockup's version kept beside it as WebLogoMark and as ic_launcher_foreground_web;
               dictation through the system recogniser on the add-task field and the reminders
               composer; voice notes recorded into the app's own directory and attached to a
               task; photos for people through the photo picker, stored as a square 256px copy
               and drawn inside the same blob; the scrolling hitch traced to the grain overlay
               and replaced with a single tiled shader plus a capped stagger and Coil for
               avatars; README, DESIGN.md and QA.md rewritten around all of it.
Decisions:     No speech dependency and no INTERNET permission: the recogniser belongs to
               another app, and the README says so plainly.
               Photos are copied, not linked, because a content URI is a permission that can be
               revoked or moved.
               Room goes to 6 with one migration for both features.
CI:            green on run 52082797643 (commit 6e6f91d) — compile, detekt, lint, unit tests,
               Paparazzi (11 renders), the emulator DAO tests and the debug APK artifact.
Open:          A migration test for v5 -> v6 (needs the exported schemas in git); device testing
               of the recorder, the picker and the recogniser; rotate the PAT; back up the
               keystore; settle the landing page wording. v0.11.0 is ready to cut once the migration
               has a test.
```

```
## Session Summary (paper-and-sage port + monochrome)
Done:          The approved preview became the app. `Color.kt` holds four literal palettes —
               paper and night, plus a hue-free twin of each — with sage as the only accent and
               ember reserved for what is live; `Type.kt`, `Shape.kt` and `Motion.kt` follow the
               same source. Newsreader ships as the foundry's own 400 regular and italic, and the
               gallery now renders the mono twins alongside light and dark. The focus dial, the
               quote card, the day rings and the pill buttons all take the room accent.
               `site/` carries the same palette and serif, and `site/tools/make-og.py` rebuilds
               `og.png` from the app's fonts and the CI screenshot of the dashboard.
Decisions:     Monochrome is a switch over light *and* dark, not a fourth theme mode: the twin
               palettes keep every contrast relationship and drop every hue, and dynamic colour
               is ignored while it is on.
               The five data hues did not disappear with the accent change — they moved down a
               level, to priorities, blobs, quotes and completed sessions. Chrome is one green,
               which is what makes six rooms feel like one room.
               Fonts come from the foundry as statics. A varLib instance that was subset
               afterwards renders in the browser and falls back to the platform sans on Android;
               the CI gallery is what caught it, which is the argument for keeping it.
CI:            green on run 52127575060 (commit c495ec5) — compile, detekt, lint, unit tests,
               Paparazzi (14 renders), the emulator DAO tests and the artifact uploads.
Open:          Device testing of the sheets, the recorder, the picker and the recogniser; the
               standalone preview page's mono switch; rotate the PAT; back up signing/release.jks.
```

```
## Session Summary (1.0.1 — icon, permission, website)
Done:          The launcher icon moved from ember to the mark's own tomato, and the rasters were
               drawn again from the 108-unit geometry so the smile lost the seams it carried along
               its inner curve. The notification permission stopped being asked at launch — which
               spent Android's two dialogs before the permissions page was read — and is now asked
               by the button that asks it, with the app's notification settings offered when a
               dialog can no longer appear; the same control lives in Settings. The website's
               tokens were brought up to the app's palette in both themes, and its hero, status and
               install copy now name 1.0.1. README screenshots replaced with the recorded 1.0.0
               build; DESIGN.md token table reconciled with Color.kt.
Updated MDs:   CHANGELOG.md, ROADMAP.md, docs/DESIGN.md, docs/QA.md
CI:            green on dev through every commit of the session (compile, detekt, lint, unit
               tests, Paparazzi, instrumented tests); Pages rebuilt on each site change.
Next session starts at: a device pass on the notification states in docs/QA.md, then the board's
               fixed header so its list can scroll under the bar too.
```

```
## Session Summary (1.0.2 — the board under the bar)
Done:          The board was the last fixed shelf in the app: heading, switch and ring in a column
               above a list that scrolled by itself. It is now one LazyColumn — header item, then
               the rows — so the page passes under the top bar. The drag-to-reorder index maths
               was the reason it was left alone, so it was fixed properly: TaskListHandle carries
               firstRowIndex, dropTarget measures the dragged row by its list index and reports
               the move in row numbers. Header, spacing and the first screenful are unchanged at
               rest. Calendar, week and done keep their fixed heading over a scrolling panel.
Updated MDs:   CHANGELOG.md, ROADMAP.md, docs/DESIGN.md, plus docs/screenshots re-recorded.
CI:            green on dev (06649fa) — compile, detekt, lint, unit tests, Paparazzi, instrumented
               tests. The four board renders changed by a few pixels, all of them inside the row
               block; nothing moved to the eye, which is the point.
Next session starts at: a device pass on the drag gesture itself — it is the one part of this
               change a render cannot prove.
```

