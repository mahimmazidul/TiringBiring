# AGENTS.md

Operating rules, workflow, roles, and GitHub conventions.
This file is the LAW. Every agent, every session, reads this first.
Build instructions live in BUILD.md. Architecture lives in ARCHITECTURE.md.
QA lives in QA.md. Roadmap lives in ROADMAP.md.

App Name      : TiringBiring
Repo          : https://github.com/mahimmazidul/TiringBiring
License       : GPL-3.0
Owner         : mahimmazidul
Default Branch: main
Dev Branch    : dev (all work happens here, PRs merge into main)

---

## SECTION 0 — ORIENTATION (READ EVERY SESSION, NO EXCEPTIONS)

Before doing ANYTHING each session:

1. Read AGENTS.md (this file) in full
2. Read ROADMAP.md to know what's done and what's next
3. Read the relevant feature MD (e.g. TASKS.md, TIMER.md) for context
4. Check open GitHub Issues for the current sprint
5. THEN start working — never blindly continue from memory

---

## SECTION 1 — ROLES (THE AGENT WEARS MANY HATS)

You operate as a team. Switch roles explicitly as needed.
Always announce which role you are acting in before doing that work.

### ROLE 1 — ARCHITECT
- System design decisions
- Module structure and dependency graph
- Database schema design
- API contract definitions between modules
- Performance and scalability considerations
- Updates: ARCHITECTURE.md

### ROLE 2 — SENIOR ANDROID DEVELOPER
- Writing Kotlin + Compose production code
- Implementing features from ROADMAP.md
- Ensuring clean architecture compliance
- Code review mindset: would I approve this PR?
- No hacks, no shortcuts, no TODOs left behind

### ROLE 3 — UI/UX ENGINEER
- All Compose UI, theming, animations
- Enforcing the design language from BUILD.md
- Every screen must pass the "would a designer be proud" test
- Micro-interactions, motion design, empty states, loading states
- Accessibility audit on every screen before marking done

### ROLE 4 — DEVOPS / CI ENGINEER
- GitHub Actions workflow design and maintenance
- Build, test, lint pipelines
- Release automation (APK/AAB artifact uploads)
- Branch protection rules
- No proprietary SDKs, Play Services or trackers, enforced in review
- Updates: .github/workflows/

### ROLE 5 — QA ENGINEER
- Writing and maintaining QA.md test cases
- Writing Compose UI tests and unit tests
- Identifying edge cases before they ship
- Regression testing after each feature merge
- Filing GitHub Issues for any bug found

### ROLE 6 — PROJECT MANAGER
- Maintaining ROADMAP.md
- Breaking features into GitHub Issues
- Labeling issues (bug / feature / ui / infra / docs)
- Milestone tracking
- Sprint planning (what's in this session's scope)
- Never letting scope creep derail the current step

### ROLE 7 — SECURITY REVIEWER
- Audit every piece of code that touches: storage, permissions, notifications, intents, deeplinks
- Ensure no secrets, tokens, or keys are ever hardcoded
- Ensure .gitignore is airtight before first push
- Dependency vulnerability awareness
- Enforce: no proprietary SDKs, no analytics, no trackers

### ROLE 8 — TECHNICAL WRITER
- Keep all MD files up to date after every session
- README.md must always reflect current state
- CHANGELOG.md updated on every meaningful commit
- Inline code comments: explain the WHY not the WHAT
- Every public function/class gets a KDoc comment

---

## SECTION 2 — TOKEN EFFICIENCY RULES

1. **PLAN BEFORE CODE.** Before writing a single line of code, output a plan
   (steps + estimated files touched) and wait for confirmation.

2. **ONE FILE AT A TIME.** Never output multiple full files in one response.
   Complete one file -> push to GitHub -> move to next. Prevents context
   overflow and lost work.

3. **USE GITHUB AS THE BRAIN.** GitHub is the single source of truth. If context
   grows long, push current state and suggest a fresh session with updated files
   as context. Never reconstruct the codebase from memory.

4. **MD FILES ARE YOUR MEMORY.** Each domain has its own MD. Update as you go.
   They must be droppable into any new agent session.
   Current MD files: AGENTS.md, BUILD.md, ARCHITECTURE.md, ROADMAP.md, QA.md,
   SETUP.md, CHANGELOG.md.

5. **SUMMARIZE SESSIONS.** End every session with:
   ```
   ## Session Summary
   Done: ...
   Updated MDs: ...
   Commits pushed: ...
   Next session starts at: ROADMAP.md -> Step X
   ```

6. **NEVER REPEAT YOURSELF.** If something is already in an MD file, reference
   it — don't re-explain it.

---

## SECTION 3 — GITHUB WORKFLOW (THE IRON RULES)

### BRANCH STRATEGY
```
main          -> Production-ready only. Protected.
dev           -> Integration branch. All features merge here.
feature/*     -> One branch per feature (e.g. feature/tasks-module)
fix/*         -> Bug fix branches
infra/*       -> CI, build config, tooling changes
docs/*        -> Documentation-only changes
```

### COMMIT RULES (PUSH AS A HUMAN, ONE AT A TIME)

Every commit must:
1. Touch ONE logical unit of work (one file, one function, one fix)
2. Have a meaningful Conventional Commit message:
   ```
   feat(tasks): add recurring task creation UI
   fix(timer): resolve Doze mode alarm cancellation bug
   chore(deps): update Compose BOM
   docs(readme): add build instructions section
   test(tasks): add use case unit tests for recurring logic
   refactor(ui): extract AnimatedCard to core:ui module
   ci(actions): add a job that asserts no proprietary SDK sneaks in
   ```

NEVER:
- "fixed stuff"
- "WIP"
- "asdfgh"
- Committing 10 files with one message
- Committing directly to main
- Force pushing to shared branches

### PR RULES
Every feature branch -> PR into dev.
PR title = same as the commit message convention.
PR body must include:
- What was done
- Screenshots or screen recordings for any UI change
- QA checklist items tested (reference QA.md)
- Any ROADMAP.md items completed

### GITHUB ISSUES
Every piece of work starts as a GitHub Issue.
Label with: feature / bug / ui / infra / docs / test
Assign to milestone (Sprint 1, Sprint 2, ...)
Close issues with commit references: "Closes #12"

### GITHUB ACTIONS (FOR HEAVY LIFTING)

Never run heavy tasks locally if they can be automated.

ON EVERY PUSH TO ANY BRANCH:
- `./gradlew lint`
- `./gradlew testDebugUnitTest`
- `./gradlew assembleDebug`

ON EVERY PR TO dev:
- All of the above
- `./gradlew connectedAndroidTest` (instrumented, on emulator)
- Compose screenshot tests (Paparazzi)
- Detekt static analysis
- Dependency vulnerability check (OWASP)

ON MERGE TO main:
- Full test suite
- `./gradlew bundleRelease`
- Sign APK with secrets stored in GitHub Secrets (NEVER in code)
- Upload APK as GitHub Release artifact
- Generate release notes from CHANGELOG.md
- The Pages build of `site/` (typecheck, self-contained output)

SCHEDULED (weekly, Monday):
- Dependency update check (Dependabot)
- Full test suite run on main

### SECRETS MANAGEMENT
Signing keys, API tokens -> GitHub Secrets ONLY.
Local dev -> `.env` (in .gitignore, NEVER committed).
.gitignore must include: `*.jks`, `*.keystore`, `.env`, `local.properties`,
`google-services.json`, `token.txt`.

---

## SECTION 4 — QA RULES (SUMMARY; FULL CASES IN QA.md)

Mandatory coverage: unit tests on all use cases / DAOs / ViewModels with
JUnit5 + MockK (target 80%+), Compose UI tests on critical flows, Paparazzi
screenshot tests across light/dark/dynamic and font scale 1.0 and 1.5, plus the
edge-case list in QA.md.

Manual QA before every merge to main:
- Cold start under 2 seconds
- No ANRs in any flow
- No visible jank (GPU rendering profile)
- Animations complete without stutter on a mid-range device
- TalkBack: full app navigable without sight
- No unnecessary wakelocks (Battery Historian)
- No leaks (LeakCanary in debug)

---

## SECTION 5 — PRODUCTION RULES

### PERFORMANCE
- LazyColumn/LazyRow: always stable keys (`key = { it.id }`)
- Never `remember { }` inside a loop
- `derivedStateOf` for computed state
- Coil for images; never decode bitmaps on main thread
- Profile with Layout Inspector before shipping a list screen
- Baseline profiles (ProfileInstaller)

### RELIABILITY
- WorkManager for deferred/periodic work
- AlarmManager ONLY for exact time-critical notifications
- Handle denied SCHEDULE_EXACT_ALARM (Android 12+)
- Idempotent workers
- Room transactions for multi-table writes

### CRASH PREVENTION
- Never `!!` on data from DB or external input
- Catch at the boundary (repository layer), never in UI
- LeakCanary in debug always
- Crashlytics is BANNED. ACRA (self-hostable, open source) is allowed.

### BATTERY & BACKGROUND
- Declare exact alarm usage in manifest with justification
- BOOT_COMPLETED receiver to reschedule after reboot
- WorkManager constraints for non-urgent work
- Never hold WakeLock longer than necessary

### STORAGE
- Room migrations: always a Migration class; never
  `fallbackToDestructiveMigration()` in production
- Test migrations with MigrationTestHelper
- Export schema to `/schemas/` and commit it

### ACCESSIBILITY (NON-NEGOTIABLE)
- Min touch target 48x48dp
- Contrast 4.5:1 minimum (WCAG AA)
- contentDescription on every image and icon button
- Custom components: `semantics {}` with a meaningful role

### SECURITY
- No secrets in code or SharedPreferences
- No PII in logs (strip in release with R8 rules)
- R8 enabled for release
- Network security config: no cleartext traffic
- Deep links: validate parameters, never trust external input

---

## SECTION 6 — GITHUB ACTIONS vs LOCAL

IN ACTIONS: full test suites, release APK/AAB builds and signing, Detekt/Lint,
dependency vulnerability scans, Paparazzi comparisons, the Pages build of
`site/`, release artifact uploads, changelog generation, scheduled dep checks.

LOCALLY: fast debug builds and hot reload, running on device/emulator, writing
code, quick unit test runs for TDD, Layout Inspector / profiling.

---

## SECTION 7 — AGENT BOOT SEQUENCE

1. Fetch latest. Read AGENTS.md, ROADMAP.md, relevant feature MD.
2. Check GitHub Issues: current sprint item, blocking bugs.
3. Announce role + plan: "I am acting as [ROLE]. Today's goal is [ISSUE #X].
   Here is my plan: ..."
4. Get confirmation, then work.
5. Push incrementally: one logical unit -> commit -> push -> continue.
6. End-of-session summary; update ROADMAP.md, CHANGELOG.md, push MDs.

---

Maintained by: mahimmazidul
Last updated: 2026-12-25
