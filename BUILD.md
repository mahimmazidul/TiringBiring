# BUILD.md — Feature, UI, and Animation Specification

This is the authoritative build spec for TiringBiring. AGENTS.md is the law;
this file is the design and feature contract.

TiringBiring is a personal life management companion. It is not a simple
productivity app. It is a living daily partner. The UI must be lively, animated,
and emotionally engaging. No AI slop. No generic Material3 defaults. Every
screen handcrafted. GPL-3.0 compatible code only.

---

## 1. TECH STACK (NON-NEGOTIABLE)

| Concern        | Choice |
|----------------|--------|
| Language       | Kotlin, 100%, no Java |
| UI             | Jetpack Compose (1.10.x) |
| Architecture   | MVI + clean layers (data / domain / presentation) |
| DI             | Hilt |
| Navigation     | Compose Navigation with animated transitions, no fragments |
| Database       | Room + SQLite, local-first, no cloud |
| Async          | Coroutines + Flow (StateFlow / SharedFlow) |
| Background     | WorkManager + AlarmManager (exact, survives reboot/Doze/timezone/app update) |
| Preferences    | DataStore |
| Build          | Gradle with version catalogs (libs.versions.toml) |
| Min SDK        | 26 |
| Target SDK     | Latest stable |

---

## 2. UI / DESIGN PHILOSOPHY

### Design language
- Base Material3 with deep custom theming; override every default token.
- Rich warm dark theme by default (deep navy/slate + warm amber accents) with an
  equally premium light mode.
- Dynamic color (Material You) support.
- Glassmorphism cards with frosted blur where appropriate.
- Subtle gradient backgrounds per section; no flat monotone screens.
- Custom typography via Google Fonts: Nunito or Plus Jakarta Sans for body,
  Playfair Display or Fraunces for headers and quotes.

### Animations — mandatory, not optional
1. `SharedTransitionLayout` + `SharedTransitionScope` for list -> detail on
   tasks, people, diary.
2. `AnimatedVisibility` with custom enter/exit specs: every list item enters
   with slide-from-bottom + fade, staggered; sheets spring up; FAB scales and
   rotates on appearance.
3. `animate*AsState` for color shifts on completion, animated progress, focus
   elevation pulses.
4. `updateTransition()` for multi-property animation: tab switching, timer state
   (idle -> running -> break -> done).
5. Lottie Compose for task completion confetti, quote reveal, animated empty
   state illustrations, timer pulse, birthday popup.
6. `rememberInfiniteTransition` for the timer's pulsing ring, Pomodoro breathing
   glow, quote card shimmer on load.
7. Drag and drop with spring-physics reordering on task lists.
8. Particle burst composable at the tap point on task completion.
9. Orbital or native shared element: people cards expand into profiles.
10. Smooth bottom navigation with a sliding active-tab indicator.

### Micro-interactions
- Every button: ripple plus scale-down to 0.95f on press.
- Custom-drawn checkbox path animation, not the default.
- Swipe-to-complete: color wash left to right with icon reveal.
- Swipe-to-delete: red wash from the right plus shake before removal.
- Pull-to-refresh: custom animated illustration, not a spinner.
- Long press: haptic feedback plus card lift (elevation + scale).

---

## 3. FEATURE MODULES

### Module 1 — Tasks & To-Do
Reference reading: github.com/tasks/tasks (GPL-3.0) for the data model,
recurring logic, and filter engine; github.com/0xAliRaza/daily-todos for
per-task focus timer and missed-reminder handling.

- Tasks with title, description, due date/time, priority P1-P4, tags, and
  infinitely nestable subtasks.
- Recurring tasks: daily, weekly, monthly, custom intervals.
- Projects / life areas.
- Missed task detection: when due time passes uncompleted, fire a "you missed
  this" notification and surface it in a Missed tab.
- Manual sort with drag-to-reorder.
- Filters: tag, priority, project, due date, overdue.
- Habit streaks on recurring tasks.
- Optional per-task focus timer.
- Batch complete and batch delete with snackbar undo.
- Glance home screen widget for today's tasks.

### Module 2 — Study / Focus Timers
Reference: github.com/adrcotfas/Goodtime (Apache-2.0) for timer logic, session
management, notification handling.

- Pomodoro: configurable work (25), short break (5), long break (15 after N);
  session counter with animated ring; notification controls (pause/resume/skip);
  configurable sound + vibration; auto-start next toggle.
- Flow timer (count-up) with proportional break budget shown as a filling gauge.
- Custom named timer profiles ("Deep Work", "Revision", "Language Practice").
- Session history with timestamps and durations.
- Glance timer widget.

### Module 3 — People Diary / Personal CRM
Reference: github.com/monicahq/monica (AGPL-3.0) — study the schema and
relationship model only. DO NOT copy code. Re-implement in Room.

Entities: `Person` (name, nickname, photo, birthday + reminder toggle,
relationship type, notes, customizable key-value facts incl. favFlower,
favColor, favFood, favMusic, petName, address, phone, email, createdAt,
updatedAt), `Interaction` (personId, date, type, notes), `PersonReminder`
(personId, label, date, recurring-yearly flag, notifyDaysBefore).

- Add person with photo from gallery or camera.
- Any number of custom facts (extendable key-value).
- Chronological interaction timeline per person.
- Birthday reminders X days before and on the day, including name, age, and
  favorite things.
- Anniversaries and special dates on the same reminder engine.
- "People I haven't talked to in a while" smart list, configurable cadence.
- Search and filter by tag / relationship type.
- Shared element transition: person card -> full profile.

### Module 4 — Quotes Engine
Built from scratch.

- `quotes.json` with 500+ curated quotes across motivation, stoicism,
  mindfulness, creativity, discipline, love, humor.
- Daily quote selected at midnight, persisted in DataStore.
- Dashboard quote card with Lottie + fade reveal.
- Swipe right to favorite, swipe left for a new random quote.
- Daily quote notification at a user-configured time.
- Library screen: browse by category, search, favorites.
- Share quote as an image (compose to bitmap, share intent).

### Module 5 — Reminders & Missed Task System
Reference: github.com/ShuttleLab/secretary-android (AGPL-3.0) — study the
natural language parsing pattern only, re-implement from scratch.

- Smart reminder input: "remind me to call mom tomorrow at 7pm" parsed via regex
  plus date/time keyword matching into form fields.
- Exact alarms via `setExactAndAllowWhileIdle()`.
- Survives Doze, reboot (BOOT_COMPLETED receiver), app updates, timezone change.
- Missed task engine: WorkManager periodic check every 15 minutes; anything past
  due and uncompleted lands in the Missed bucket; grouped notification
  "You missed N tasks today" with an inbox list; in-app Missed tab sorted by
  overdue amount; one-tap reschedule.
- Snooze: 10 min / 30 min / 1 hour / tomorrow morning.

### Module 6 — Dashboard (hero screen)
- Greeting with animated time-of-day icon.
- Quote of the day card, animated reveal, swipeable.
- Today's tasks donut ring, animated draw-in.
- Upcoming birthdays horizontal strip, spring physics scroll.
- Active timer card when a session is running.
- Missed tasks banner, animated, amber/red.
- Upcoming reminders (next 3).
- Quick-add FAB expanding into a speed dial (task / reminder / person / note).
- First-load staggered entrance of cards with 80 ms delay; greeting typewriter
  animation.

---

## 4. NOTIFICATION SYSTEM

NotificationCompat with one channel per module, POST_NOTIFICATIONS handling,
action buttons (complete, snooze, dismiss), BigTextStyle or InboxStyle for
multi-item, custom per-channel icons, cancelable from inside the app.

Channels: `CHANNEL_TASKS`, `CHANNEL_TIMERS`, `CHANNEL_PEOPLE`, `CHANNEL_QUOTES`,
`CHANNEL_SYSTEM`.

---

## 5. ARCHITECTURE & CODE QUALITY RULES

Layers: `:app`, `:core:data`, `:core:domain`, `:core:ui`, `:feature:tasks`,
`:feature:timers`, `:feature:people`, `:feature:quotes`, `:feature:reminders`,
`:feature:dashboard`.

- ViewModels expose `StateFlow<UiState>` sealed classes only.
- No business logic in composables; composables are dumb renderers.
- Use cases are single-responsibility and testable.
- All Room queries return `Flow<T>`.
- Unit tests for all use cases (JUnit5 + MockK); UI tests for critical flows.
- No hardcoded strings: everything in `strings.xml` with plurals.
- No hardcoded colors: everything in theme tokens.
- Accessibility: contentDescription everywhere, 48dp minimum touch targets,
  TalkBack support.
- **No code comments.** Code must be self-documenting through naming. This
  overrides Role 8's KDoc guidance for implementation files.

---

## 6. ONBOARDING & SETTINGS

Onboarding (first launch only): 3 animated screens with Lottie illustrations;
collects name, notification permission, daily quote time; animated page
indicator.

Settings: theme (light/dark/system) + dynamic color toggle; per-channel
notification toggles; Pomodoro default durations; quote delivery time; "remind me
about people I haven't contacted in N days"; JSON export and import of all data;
About screen with OSS licenses.

---

## 7. OPEN SOURCE HYGIENE

- License GPL-3.0.
- `LICENSES/` folder with all dependency licenses.
- README with description, screenshots, build instructions, contributing.
- `.github/workflows/` CI on every PR.
- CHANGELOG.md from day one.
- Store-agnostic: no proprietary SDKs, no Firebase, no Play Services.
- Reproducible builds where possible.

---

## 8. BANNED

- Generic card layouts with zero personality
- Default Material3 colors without customization
- Static empty states (must be animated)
- Instant screen transitions
- Lorem ipsum placeholder content
- Duplicate/boilerplate code without abstraction
- Magic numbers (use named constants or theme tokens)
- Single-file God composables
- Blocking main thread work
- Unhandled empty, loading, or error states

---

## 9. BUILD ORDER

1. Project scaffold: modules, Hilt, Navigation, theme system, typography
2. Core UI library: design tokens, animation utilities, shared components
3. Dashboard shell (static, then animated)
4. Tasks module (data -> domain -> UI)
5. Timer module
6. Quotes engine
7. People diary module
8. Reminders & missed task system
9. Notifications wiring
10. Onboarding + Settings
11. Glance widgets
12. Polish pass: audit every screen for animation completeness
13. Tests
14. The Pages build of `site/` (typecheck, self-contained output)

---

## 10. SIGNING & RELEASES

One key signs every release, for the life of the app. Android only installs an APK *over* an
existing install when both share the same applicationId, a versionCode that does not go
backwards, and the same signing certificate — otherwise it insists on an uninstall.

- Key: `signing/release.jks` (RSA 4096, 30 years, alias `tiringbiring`), gitignored.
  Generate one with `scripts/create-signing-key.sh`; it also sets the CI secrets.
- Secrets: `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`,
  `SIGNING_KEY_PASSWORD`. The Gradle build reads the same names from the environment, or from
  `keystore.properties` for a local `./gradlew assembleRelease`.
- Never rotate the key. Losing it means every user has to uninstall once; leaking it means
  someone else can sign updates.
- Per-CPU APKs: `armeabi-v7a`, `arm64-v8a`, `x86_64`, plus a universal fallback. All four carry
  the same versionCode and signature; a device installs only the split it needs.
- versionCode is the commit count (`-PversionCode`), so it strictly increases; versionName comes
  from the tag (`v0.2.0` -> `0.2.0`) or the catalog default.
- Debug builds keep the `.debug` applicationId suffix, so a debug build and a release build can
  sit side by side without either one overwriting the other.
- `.github/workflows/release.yml` runs on a `v*` tag (or manual dispatch): builds the four APKs,
  verifies each certificate with `apksigner`, writes `SHA256SUMS.txt`, uploads artifacts and
  publishes the GitHub release.
- A rebuild from source with a different key is expected and unrelated to these
  releases.

## Reproducible builds

Anyone rebuilding a release from source should get the same result, so the build has to be
deterministic. What the project does about it:

- **No timestamps in the APK.** Nothing writes `Build.TIME`; the only date-like values come
  from the source tree.
- **`versionCode` is the commit count** (`git rev-list --count HEAD`), so it is a function of
  the tag, not of when the build ran.
- **One signing key**, held in the maintainer's vault and in the repository secrets. Anyone who
  rebuilds from source uses their own key; the published APK uses ours, and the two are
  compared by content, not signature.
- **Room schemas are committed** under `core/data/schemas`, so the generated code does not
  depend on the machine that built it.
- **Gradle and the wrapper are pinned**; `--no-daemon --no-build-cache` is what the release
  workflow uses.

To check a local rebuild against a published artifact:

```bash
./gradlew clean :app:assembleRelease --no-daemon --no-build-cache
unzip -l app/build/outputs/apk/release/app-arm64-v8a-release.apk | sort > /tmp/local.txt
unzip -l tiringbiring-<version>-arm64-v8a.apk | sort > /tmp/published.txt
diff /tmp/local.txt /tmp/published.txt
```

Two known differences remain and are documented rather than papered over: R8 emits class
ordering that can depend on the JDK, and the APK signature block differs between rebuilders.
Compare the compiled dex and resource table, not the whole zip.

## Publishing

Releases go out as GitHub Release APKs from a `v*` tag; there is no store listing to keep in
sync, by choice. The marketing page is `site/`, deployed to GitHub Pages by
`.github/workflows/pages.yml`.

- No Play Services, no Firebase, no analytics SDK: the dependency list is AndroidX, Hilt,
  Room, WorkManager, Glance, kotlinx and three OFL font families.
- The licence is GPL-3.0-or-later and the full text ships in `LICENSE`.
