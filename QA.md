# QA.md

Every rule here is mandatory. A feature is not done until its row is checked.

## 1. Unit tests (JUnit5 + MockK, target 80%+ coverage)

### Tasks
- Create task with all fields; create with only a title
- Subtask nesting to depth 5
- Recurring: next occurrence for daily / weekly / monthly / every-N-days
- Recurring: DST boundary does not skip or duplicate an occurrence
- Recurring: completing an instance advances `streak_count` and resets on gap
- Reorder: fractional index stays ordered after 20 consecutive moves
- Filters: tag, priority, project, due-date range, overdue
- Batch complete returns the previous states for undo

### Timers
- Pomodoro state machine: idle -> work -> short break -> work -> long break
- Long break fires only after N work sessions
- Pause/resume preserves remaining time within 1s
- Skip advances the phase and still counts the session
- Flow timer break budget accrues at the configured ratio
- Session persisted on process death restores with correct remaining time

### People
- Next birthday for a person born on Feb 29
- Notification date = birthday minus `notify_days_before`
- "Haven't talked" list respects `contact_cadence_days`
- Interaction insert updates `last_contacted_at`

### Reminders
- Parser: "remind me to call mom tomorrow at 7pm" -> title "call mom",
  time = tomorrow 19:00 local
- Parser: "in 20 minutes", "next friday", "at 9am", "tonight"
- Parser: no date given -> defaults to the next round hour, flagged for review
- Parser: ambiguous input never throws; falls back to raw text as title

### Quotes
- Daily rotation is stable within one local day
- Rotation changes at local midnight
- Favourite toggle is idempotent

### Missed engine
- Task past due and open -> missed
- Task past due and completed -> not missed
- 10 missed tasks produce exactly one grouped notification

## 2. DAO tests (in-memory Room)
- Every query returns the expected Flow emission order
- Cascade delete removes subtasks, facts, interactions, reminders
- `SET_NULL` on project delete keeps the task
- Migration v1 -> v2 via MigrationTestHelper

## 3. Compose UI tests
- Task creation happy path
- Completing a task triggers the completion animation node
- Timer start -> pause -> resume -> stop
- Navigate every top-level destination and back
- Onboarding completion writes the first-launch flag
- Create and edit a person profile
- Quote swipe left replaces, swipe right favourites
- Notification tap deep-links to the correct screen
- Empty, loading, and error states each render their own treatment

## 4. Paparazzi screenshots
- Dashboard: light, dark, dynamic light, dynamic dark
- Every screen: empty state and populated state
- Every screen at font scale 1.0 and 1.5
- Long title (120 chars) does not clip or overflow
- RTL locale (`ar`) mirrors layout correctly

## 5. Edge cases
- App killed mid-timer -> state restored on reopen
- Device rebooted with pending reminders -> alarms fire on schedule
- Timezone changed -> reminders adjust, none lost or duplicated
- 0 tasks -> animated empty state, not a blank screen
- 1000+ tasks -> smooth scroll, no dropped frames
- Very long task title -> ellipsized, layout intact
- Birthday today -> notification fires and dashboard shows it
- 10 missed tasks -> one grouped notification
- Offline -> app fully functional
- Doze -> exact alarms still fire
- Android 13+ notification permission denied -> in-app surfaces still work,
  one-time rationale shown, never a crash
- Dark mode toggled mid-session -> no visual glitch
- Back gesture during a shared element transition -> animation cancels cleanly
- SCHEDULE_EXACT_ALARM denied -> falls back to inexact alarm with a settings hint

## 6. Manual checklist before every merge to main
- [ ] Cold start under 2 seconds
- [ ] No ANR in any flow
- [ ] No visible jank (GPU rendering profile)
- [ ] Animations smooth on a mid-range device
- [ ] TalkBack: whole app navigable without sight
- [ ] No unnecessary wakelocks (Battery Historian)
- [ ] No leaks (LeakCanary clean over a 10-minute session)
- [ ] Every tap target >= 48dp
- [ ] Contrast >= 4.5:1 in both themes
