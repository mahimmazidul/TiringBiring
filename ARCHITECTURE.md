# ARCHITECTURE.md

## 1. Module graph

Dependency direction is strictly downward. Feature modules never depend on each
other; they communicate through `:core:domain` contracts and, where a feature
must render another's data (dashboard), through read-only domain models + use
cases only.

```
:app
 ├── :feature:dashboard
 ├── :feature:tasks
 ├── :feature:timers
 ├── :feature:people
 ├── :feature:quotes
 ├── :feature:reminders
 ├── :feature:notes
 ├── :core:ui
 ├── :core:data
 └── :core:domain
```

```
:feature:* ──> :core:ui ──────> :core:domain
     │
     ├────────> :core:domain
     └────────> :core:data (DI wiring only, via repository interfaces)
```

`:core:data` -> `:core:domain`
`:core:ui`   -> `:core:domain` (for model-driven rendering) and nothing else
`:core:domain` -> no project dependencies (pure Kotlin + kotlinx-datetime)

Enforced with a detekt/`forbiddenApis`-style Gradle check in a future step:
no `:feature:*` may appear in another `:feature:*`'s `implementation`.

## 2. Layering inside a feature

```
feature/tasks/
├── data/            (empty of impl; repository impls live in :core:data)
├── domain/          (feature-local use cases that are not shared)
└── presentation/
    ├── TasksViewModel.kt
    ├── TasksUiState.kt
    ├── TasksRoute.kt      collects state, dispatches intents
    ├── TasksScreen.kt     stateless renderer, previewable
    └── components/        focused composables, each with @Preview
```

`TasksScreen` takes `(state, onIntent)` and knows nothing about Hilt or
Navigation. `TasksRoute` is the only Hilt-aware composable per screen. This
keeps every screen previewable and screenshot-testable (Paparazzi).

## 3. MVI contract

```kotlin
interface UiIntent
data class UiState(...)
data class UiEffect(...)   // one-shot: navigation, snackbar, share
```

- ViewModel: `StateFlow<UiState>` (always initialised, never null) and
  `Channel<UiEffect>` exposed as `Flow<UiEffect>`.
- Reducers are pure functions so they can be unit tested without coroutines.
- No `LiveData`. No `MutableState` in ViewModels.

## 4. Room schema (v3)

Database name `tiringbiring.db`. Exported schema committed to `/schemas/`.

### tasks
| column | type | notes |
|---|---|---|
| id | TEXT PK | UUID |
| title | TEXT NOT NULL | |
| description | TEXT | |
| due_at | INTEGER | epoch millis, nullable |
| priority | INTEGER NOT NULL | 1..4 |
| project_id | TEXT | FK projects.id, SET_NULL |
| parent_task_id | TEXT | FK tasks.id, CASCADE, self-referential for subtasks |
| recurrence_rule | TEXT | RFC-5545 subset, null = one-off |
| streak_count | INTEGER NOT NULL | default 0 |
| streak_last_date | TEXT | ISO-8601 local date |
| completed_at | INTEGER | null = open |
| is_completed | INTEGER NOT NULL | denormalised flag so `WHERE is_completed = 0` is index-only |
| sort_index | REAL NOT NULL | fractional index for spring drag-reorder |
| created_at / updated_at | INTEGER NOT NULL | |

Indices: `due_at`, `is_completed`, `project_id`, `parent_task_id`.

Shipped in v1: every column above. Deferred to their own steps and added by
explicit migration (never destructive): `recurrence_rule`, `streak_last_date`,
`focus_session_id`, and the `projects` / `tags` / `task_tags` tables.
`tags` via `task_tags` join (task_id, tag_id). `focus_session_id` nullable FK.

### projects, tags, task_tags
Simple tables; `task_tags` is a composite-PK join.

### timer_profiles
`id`, `name`, `work_minutes`, `short_break_minutes`, `long_break_minutes`,
`sessions_before_long_break`, `auto_start_next`, `sound`, `vibration`,
`created_at`.

### timer_sessions (v2)
Shipped in `MIGRATION_1_2`: `id` TEXT PK, `phase` TEXT
(`FOCUS | SHORT_BREAK | LONG_BREAK`), `started_at`, `ended_at`,
`planned_millis`, `actual_millis`, `was_completed` (bool). Index: `ended_at`.
Still deferred: `profile_id`, `task_id`, `mode`, `interruptions`.

### people (v3)

Shipped in `MIGRATION_2_3`:

| column | type | notes |
|---|---|---|
| id | TEXT PK | UUID |
| name | TEXT NOT NULL | |
| relationship | TEXT | free text ("sister", "old flatmate") |
| birthday_month / birthday_day | INTEGER | nullable pair; a birthday has no year |
| birth_year | INTEGER | nullable; enables "turns 33" |
| last_contacted_at | INTEGER | epoch millis, nullable |
| contact_cadence_days | INTEGER | nullable; null means "not tracked" |
| accent | TEXT NOT NULL | `PersonAccent` name, the card colour |
| notes | TEXT | |
| is_archived | INTEGER NOT NULL | archived people stay out of every list |
| created_at / updated_at | INTEGER NOT NULL | |

Indices: `(birthday_month, birthday_day)`, `is_archived`.

The birthday is stored as two integers, not an ISO `DATE`: a birthday is a
yearless `MonthDay`, and Room has no converter for it. February 29th resolves to
the last day of February in common years inside `BirthdayEngine`.

`person_moments` (the doc's `interactions`, renamed): `id` TEXT PK,
`person_id` TEXT FK -> `people.id` ON DELETE CASCADE, `kind` TEXT
(`NOTE | CALL | MEET | GIFT | LETTER`), `occurred_at` INTEGER, `note` TEXT.
Indices: `person_id`, `occurred_at`.

Still deferred to their own migrations: `person_facts` (key-value favourites),
`person_reminders`, `nickname`, `photo_uri`.

`person_reminders`: `id`, `person_id` FK CASCADE, `label`, `remind_at`,
`recurring_yearly` (bool), `notify_days_before` (int).

### quotes
Bundled read-only asset (`assets/quotes.json`) loaded once into Room table
`quotes` (id, text, author, category) on first run, so favourites and search are
SQL rather than in-memory.

`quote_favorites`: `quote_id` PK, `saved_at`.

### reminders
`id`, `title`, `notes`, `remind_at`, `recurrence_rule` (nullable),
`snoozed_until` (nullable), `linked_task_id` (nullable), `linked_person_id`
(nullable), `fired_at` (nullable), `created_at`.

### Missed bucket
Not a table. A derived query: open tasks / reminders where `due_at < now`.
Indexed so the 15-minute WorkManager sweep is a cheap index scan.

## 5. DI graph

`SingletonComponent`:
- `@Provides` Room database, DAOs, DataStore
- Repositories bound `@Binds` interface -> impl from `:core:data`
- Use cases constructed by `@Inject constructor` (constructor injection, no
  modules needed)
- `@ApplicationContext` scoped singletons: `NotificationChannels`,
  `AlarmScheduler`, `QuoteCatalog`, `ClockProvider`

Everything time-dependent takes an injected `ClockProvider` so tests are
deterministic instead of `System.currentTimeMillis()`.

## 6. Scheduling contracts

- `AlarmScheduler` — single owner of `AlarmManager`. Every exact alarm is
  registered in the `reminders` table with its `requestCode`, so
  `BOOT_COMPLETED` / `TIMEZONE_CHANGED` / `MY_PACKAGE_REPLACED` can re-derive the
  full alarm set from the database rather than from memory.
- `MissedTaskWorker` — 15-minute periodic WorkManager sweep; idempotent; only
  writes when the missed set changes, to avoid notification spam.
- `DailyQuoteWorker` — reschedules itself for the user's configured time
  (WorkManager for delivery, AlarmManager fallback for exactness when the
  permission is granted).

## 7. Navigation

Single `NavHost` in `:app`, type-safe destinations (Kotlin serialization),
`SharedTransitionLayout` wrapping the whole graph so list -> detail flights work
across module boundaries. Nested graphs per feature:
`tasks_graph`, `timers_graph`, `people_graph`, `quotes_graph`,
`reminders_graph`, `settings_graph`.

Each feature exposes a `*Navigation.kt` file with only its destination builders
and `navigateTo*` extension functions — features never reference each other's
screens directly.

### Adaptive layout

`rememberWindowWidthClass()` in `:core:ui` maps `LocalConfiguration.screenWidthDp`
onto `COMPACT` (<600dp), `MEDIUM` (600-839dp) and `EXPANDED` (>=840dp).
`AdaptiveScaffold` renders `SmoothBottomBar` on compact widths and a navigation
rail plus a width-capped content column on medium and expanded widths, so phone
and tablet share one destination list and one `NavHost`. Features stay
layout-agnostic: they fill the space they are given.

## 8. Toolchain (verified green on CI, 2026-12-25)

| Item | Pinned | Why |
|---|---|---|
| Gradle | 9.6.0 | AGP 9.5's documented default and tested pair |
| AGP | 9.5.3 | Latest stable; max supported API level is 37 |
| Kotlin (KGP) | 2.4.21 | Hilt 2.61's shaded metadata reader rejects Kotlin 2.5 metadata (max supported 2.4.0) |
| KSP | 2.3.16 | Decoupled versioning, requires KGP >= 2.2.10 |
| compileSdk | 37.2 | Current AndroidX AAR metadata (Coil 3.7, Compose 1.13) requires 37.1+ |
| targetSdk | 37 | Latest stable runtime behaviour |
| minSdk | 26 | java.time available without desugaring |
| Compose BOM | 2026.12.00 | Latest stable train |
| JDK target | 17 | Set on both compileJava and compileKotlin to avoid JVM target validation failure |

### AGP 9 facts that bite

1. **Built-in Kotlin.** AGP 9 compiles Kotlin itself. Applying
   `org.jetbrains.kotlin.android` fails the build outright. Remove it from every
   module and from the version catalog. `kotlin { compilerOptions { } }` still
   works because AGP registers the extension.
2. **Minor SDK levels.** `compileSdk = 37` alone means 37.0. Current AndroidX
   AARs demand 37.1+, so use the block form:
   `compileSdk { version = release(37) { minorApiLevel = 2 } }`.
3. **KGP alignment.** Declaring any Kotlin Gradle plugin
   (`plugin.compose`, `plugin.jvm`, `plugin.serialization`) at 2.4.21 in the
   root `plugins` block aligns AGP's built-in KGP to that version.
4. **Gradle 9 test discovery.** `failOnNoDiscoveredTests` defaults to true;
   modules whose tests arrive in later steps need it disabled at the root.

## 9. Decisions log

- **Fractional `sort_index` (REAL) over integer reindexing.** A drag between two
  neighbours writes one row instead of rewriting the whole list; the index is
  only renormalised when the gap between neighbours falls under epsilon.
- **Manual order beats priority order in the list.** `ObserveOpenTasksUseCase`
  sorts by `sort_index` alone, so a dragged row stays where the user put it;
  priority is surfaced as a coloured dot and will drive filters and sections
  rather than the sort. Drag in a priority-sorted list would otherwise be a
  no-op the user cannot explain.
- **Swipe and drag coexist through gesture type, not mode.** Swipe uses the
  horizontal `SwipeToDismissBox` axis; reorder starts only after a long press
  with haptic feedback, so neither steals the other's gesture.

| # | Decision | Rationale |
|---|---|---|
| 1 | No comments in code | Explicit project rule; naming carries intent |
| 2 | Fractional sort index | Drag-reorder writes one row, not N |
| 3 | Missed = derived query | Single source of truth; no state to desync |
| 4 | Bundled quotes into Room | Makes search/favourites SQL, not JSON scans |
| 5 | ClockProvider injected | Deterministic time in tests |
| 6 | Feature-local use cases stay in feature | Only cross-feature contracts go in `:core:domain` |
| 7 | java.time, not kotlinx-datetime | API 26 ships it; no desugaring, no extra dependency surface |
| 8 | Fonts bundled as TTFs | Downloadable Google Fonts need Play Services, and this app has no Play Services |
| 9 | Design tokens suppressed from detekt MagicNumber via path excludes | Hex literals in the palette are the tokens; the rule stays active everywhere else |
