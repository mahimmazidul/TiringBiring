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

## 7. Real-life scenarios

These are not feature tests. Each one is a person, a phone, and a day, and each one is walked by
hand before a release. Where a step can also be a unit test, the test is named beside it.

### A. Fatima, a nurse on nights, cannot lose anything she typed

1. 06:40, after a night shift. She opens the app, taps *Add*, types "Ask Dr Rahman about the
   potassium result", picks *High*, sets it for 14:00 today, and saves.
2. She opens the same task, taps *Edit*, fixes the spelling to "Dr Rahman", adds a note —
   "ward 4, bed 12" — and saves.
3. She force-closes the app from recents and opens it again.

Pass: the spelling is fixed, the note reads "ward 4, bed 12", the priority is still *High*, and the
task still sits at 14:00. Nothing about the note or the priority moved when the title changed.

Unit: `TaskFactsEditor` rewrite keeps description and priority; `UpsertPersonUseCase` edit tests.

### B. Rafiq photographs a bill and cannot lose it

1. He opens "Pay the internet bill", taps *Attach a file*, and picks a photo of the bill from
   Downloads.
2. He taps *Open* on the row: the photo opens in the gallery.
3. Back in the app, he deletes the task and confirms.
4. He opens the phone's Files app and looks inside the app's own storage.

Pass: the row shows the bill's name and size; the photo opens; after deleting the task the copy is
gone from the app's directory, not just from the list.

Unit: `TaskExtrasUseCasesTest` — the file that goes with the row.

### C. Ayesha types the same Sunday list every week

1. She taps *Add*, types "Sunday: bins, plants, laundry", picks *Medium*.
2. Before saving, she taps "Keep these words for next time". The pill appears above the title field.
3. She saves and completes the task. Next Sunday she opens *Add*.

Pass: the shape is offered as a pill; tapping it fills the words and the priority; saving the same
words twice leaves one pill, not two, and changes only the priority.

Unit: the second save lands on the first.

### D. Mr Karim looks at his week on Sunday evening with a pen

1. He opens Tasks, taps *Week*.
2. The page starts on the current Monday; each day says either its tasks or "Nothing on this day."
3. He taps *Next week*, then *This week*.

Pass: a task that repeats on Fridays appears on every Friday he pages to, without duplicates in the
board; a day with nothing still appears; tapping a row opens the task; the tick on a row completes
it and the row leaves the week.

### E. Ruma clears six rows at once

1. She taps *Pick a few* under the tags, then taps four rows.
2. She taps *Mark done*, then picks three more and taps *Delete*.
3. The undo bar appears. She taps *Undo*.

Pass: the four dropped out of the board with the count in the ring going up; the three deleted came
back from undo together, not one at a time; the bar left on its own after its window.

### F. The phone is handed to somebody else, and then given back

1. A colleague borrows the phone, opens People, and archives a person by accident.
2. He scrolls to the bottom of the grid: *Put away* lists that person with *Put back*.
3. He taps it.

Pass: the person returns with their moments, notes, birth year and photo intact. Editing them after
the restore does not erase the notes or the photo — that was the bug that made this scenario worth
writing down.

Unit: an edit writes the photo; an edit writes the birthday, the year and the notes.

### G. Shahid's phone is two years old and half full

1. He exports a backup, then imports it on the same phone.
2. He opens the app on a phone with no data.

Pass: import twice adds nothing twice; templates arrive with the backup; attachments do not, and the
settings screen does not claim they do — the file itself stays on the phone it was attached to.

### H. Somebody presses everything twice

1. Press *Write the sample week* twice in Settings.
2. Save the same person twice without changing anything.
3. Save an edit with the birth year field empty.

Pass: the second press writes nothing and says so; the second save keeps the notes and the year; an
empty year field means "not given", not "the year zero", and the birthday card stops claiming an age
rather than claiming a wrong one.

### I. TalkBack, one hand, 200% type

1. Turn TalkBack on, navigate to a task, attach a file, open it, come back, remove it.
2. Set font scale to 2.0 and repeat the four new surfaces: week, shapes, attachments, picking.

Pass: every step is announced with a name — "Attach a file", "Open receipt.pdf", "Remove" — and
nothing overlaps at double type: the picking bar wraps, the week rows grow, the attachment row's two
pills stay tappable at 48dp.
