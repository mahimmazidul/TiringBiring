# Changelog

All notable changes to TiringBiring are documented here.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
Versioning follows [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.3.0] — 2026-12-31

Two ways to get things out of your head and into the app, and both of them start from a screen you
already had open.

The first is Notes. It is one page, reached from a card on Today, and a note is a line and a clock
time. There is no title field, no folder, no colour: you write "the boiler man comes at four" and it
keeps the hour. A day's lines stack under that day, newest first, and the days before it stack
underneath — Today, Yesterday, then dates — so this morning is a tap away and last Tuesday is still
findable without a search box. Everything written is editable where it sits, and a line you regret
goes with the bin beside it.

Clearing is asked for, never assumed. The menu offers two different verbs — *clear previous days*
and *clear everything, including today* — and each one names how many lines it would take before it
takes them. There is no undo yet; the confirm dialog says so in as many words.

The second is Paste a list, which lives on the Tasks board beside Select. An exam routine pasted
into that box — a term's worth of papers copied out of a PDF or a message — is read line by line and
shown back to you as tasks before anything is written: subject, date, time, one row per paper, each
with a box to leave it out. Press the button and each row becomes a task due at the hour on the line,
with a reminder an hour before it.

It reads what people actually paste: `12/01/2027`, `20-01-2027`, `12.1.27`, `18 Jan 2027`,
`January 24, 2027`, `১০:০০` and `১২/০১/২০২৭` and `১৮ জানুয়ারি ২০২৭`, `10:00 AM`, `2:00pm`, `10.30`,
`সকাল ১০টা`, `দুপুর ২টা`. Headers, page numbers and "Exam Centre" lines carry no date, so they drop
out by themselves instead of becoming tasks called "Page 1 of 2". A line with a date but no hour
still becomes a task, at nine in the morning, and the preview says so rather than pretending. A
paper whose hour has already passed is still added — it just does not get a reminder for a time that
is gone. Bengali numerals are read as numerals, which is the reason this is a paste box and not a
camera: no on-device text recogniser reads Bengali, so a photo of a Bengali routine would give back
noise, and a photographed table wraps and misaligns even when it does work.

### Added

- **Notes**, reached from Today instead of taking a seventh seat in the bar — the six sections stay
  as they are. Many notes per day, grouped by day, editable in place, deletable one at a time, and
  clearable by one of two explicitly different scopes, each with a count and a confirm.
- **Paste a list** on the board: an editable preview of what was understood, one row per paper, and
  a task per included row at the time on the line with a reminder an hour before.
- Notes are part of the backup file. The export format went to version 4 and carries a `notes`
  array; an older file still imports, it simply has no notes to bring back.
- **156 photographs** of 55 screen/state combinations, up from 148, with the two new screens in both
  themes — the gallery runs the real parser over a real routine rather than a fixture typed to look
  right.

### Changed

- The Tasks board's quiet row is now two pills, Select and Paste a list. Pasting is offered even on
  an empty board, which is when a whole routine is worth adding at once; picking rows still waits
  for rows.
- Today ends with a Notes card that shows the last line written today, or says that nothing has been
  written yet. A card that only said "Notes" would never tell you whether you already wrote one.
- The database is at version 12: one new `notes` table, indexed by day, with a migration from 11.

## [1.2.0] — 2026-12-31

This one is mostly about a machine looking at the app instead of me guessing at it — and about what
it saw. Four things changed on screen, all of them small, all of them the kind nobody writes a test
for.

### Changed

- **The phone screens own their top edge.** Every screen used to sit under a thin strip that held the
  wordmark and nothing else: no search, no settings, nothing to press. It was a second heading above
  screens that already print one, and on a person it overlapped the back and edit buttons. It is
  gone. On a tablet the rail still carries the wordmark, because there
  it is the only place the app says its name, and the thin strip above the content no longer repeats
  it in small caps.
- **Telling you something happens where you are looking.** The confirmation after an export, an
  import or a sample week used to be the last row of the Settings list — under About, off the bottom
  of the screen. It sits under the header now, where the button you pressed was.
- **A person's header says "One person".** It said "One person · the whole thread", which had to
  truncate to reach Edit and Archive; the line fits without an ellipsis now.
- **The wordmark is legible in the dark.** It was drawn in the colour of the ink on paper — nearly
  black — so on the dark onboarding page "Tiring" was invisible against the page behind it.
- **Archive is a word again.** On a person, the header gave all its spare width to a spacer, so
  "Archive" was measured into what was left and came out one letter per line.

### Added

- **A picture of everything.** `visual_check.md` is now 148 photographs of 55 screen/state
  combinations, and every one of them names the test that draws it. Settings, Licences and onboarding
  are photographed for the first time — they live in the application module, which no feature module
  can reach, so no gallery had ever seen them. So is the quote card that leaves the app in a share
  sheet.
- **`validate --images`, a check with teeth.** It fails when a picture's shape disagrees with the
  window its row asks for, when two rows are the same bytes, when a dark row names a light test, and
  when a "dark" picture is lighter than its "light" twin. It found four states that were one picture
  under several names, the two swapped theme tables, and a 840dp capture that was a phone picture.
- **A phone taller than any phone** (393x1400dp), so the part of a page below the fold is in a
  picture: the birthday card, the anniversary, the habits, the quote.

### Fixed


- Twenty-two states that cannot be photographed on the JVM — nine bottom sheets, the platform splash,
  the keyboard, permissions, the notification shade, the widgets — are listed with the reason instead
  of being counted as rendered.

## [1.1.0] — 2026-12-31

A moment can now carry a date, Today can count the ones ahead, and the app is set in type that has a
file for every weight it asks for.

### Added

- **A day on a moment.** The composer on a person opens a calendar under the day pill: behind today
  for something that happened, ahead of it for something that will. Another day lands at noon in the
  phone's own zone, so it cannot slip into the day before. The timeline reads "Today · 20:15", "4
  Jan 2027 · in 4 days" or "28 Dec 2026" depending on where the day sits.
- **Event**, a sixth moment kind that assumes nothing — the other five are about contact, this one
  leaves the words to the reader.
- **Coming up on Today.** Moments dated inside thirty days appear as a card under the anniversary:
  the person, the words, the date and "in 4 days", three at most, opening People. One query across
  every person; forgotten and archived people are left out, and today counts as coming up.
- `docs/LEFT.md` — what is built but unproven, what is not built, what is deliberately not being
  fixed and why, and the next three things worth doing.
- `docs/BACK.md` — where back goes on every screen and panel, and the code behind the two places
  that needed it.
- Four tests over the upcoming-moments arithmetic with a fixed clock.

### Changed

- **The mark is sage everywhere**: launcher tile at every density and its round twin, the monochrome
  twin, the web foreground, the splash and the in-app logo. The tomato is gone from the icon.
- **The bottom bar fits six labels.** Labels take their size from the slot they sit in — 8sp at or
  below 52dp, 9sp above — with an ellipsis for translations longer than English.
- **Roboto and Hind Siliguri replace the three old families.** Hind Siliguri is the display face
  (it draws Bengali and Latin to match, so a heading can hold both), Roboto carries the structure,
  Roboto Mono carries counts and clocks. Nothing is italic: no style asks for one and no file offers
  one.
- **The About card is a door, not a wall**: code, site, GitHub, Telegram, Facebook, email and the
  licences on one wrapping row, so 320dp and 200% text push the last pill to a second line instead
  of off the card.
- A moment kind the importer has never heard of now reads as Event rather than failing the import.

### Documentation

- `docs/QA.md` gains the pass this release needs: what the tests hold and what only a phone can
  answer. `docs/DESIGN.md` §2 describes the new type stack, `LICENSES/` matches the shipped files,
  and the site — fonts, tokens, social cards — is re-anchored to the same faces.

## [1.0.2] — 2026-12-30

The board joins the rest of the app: the last screen that still kept a shelf of header above a
strip of scrolling rows now scrolls as one page, under the top bar.

### Changed

- The board's heading, progress ring, project card, tags and anniversary are the first item of the
  list the rows live in, so the whole page passes under the bar like every other screen. Drag to
  reorder is unchanged from the outside — the handle now counts rows from where the rows start —
  and the other three faces keep a heading that stays over a panel that scrolls, because a
  calendar you cannot see is not a calendar.

### Documentation

- The README screenshots are re-recorded from this build, and `docs/DESIGN.md` says what the board
  is now.

## [1.0.1] — 2026-12-30

The release after the release: a permissions page that actually asks, an icon in the app's own
colour instead of the colour reserved for live things, and a website that finally uses the palette
it has been describing.

### Changed

- The launcher icon is filled with the palette's tomato — the same fill the mark inside the app
  uses — instead of the hotter ember, which the palette keeps for live things only. The adaptive
  icon, the ten raster icons and the store icon all moved; the rasters were drawn again from the
  same 108-unit geometry, which also cleared the red seams the old smile carried along its inner
  curve.
- The website's tokens are the app's tokens: warm paper, olive sage, the sharper line and the
  deeper ink, in both light and dark, plus the mark's favicon set to the current ink.

### Fixed

- The notification question is asked by the button that asks it, and only there. A request fired at
  launch spent one of Android's two dialogs before the permission page had been read, and after two
  the system stops showing the dialog at all — which is why that page could stop asking on a fresh
  install. When a dialog can no longer appear, the button says "Open notification settings" and
  does that instead.
- Settings now carries the notification answer, so a refusal taken during onboarding can be undone
  later without hunting through the system settings.

### Documentation

- The README screenshots are the build that shipped as 1.0.0: the warmer paper, the olive sage and
  the top bar as a material.
- `docs/DESIGN.md` carries the real token table again, including `raised`, `lineStrong` and the
  night tints, and `docs/QA.md` writes down the notification states and the device checks for them.

## [1.0.0] — 2026-12-30

The first release. Everything below the line was already in the app; what is new here is the
material, the palette and a deleted task that can actually be brought back whole.

### Added
- **Files on a task.** A task can carry the form, the receipt, the photo of the meter reading: pick a
  file, and a copy is kept in the app's own directory so it still opens when the phone tidies its
  downloads. Each row opens in whatever app can read it, and removing the row removes the copy.
- **A week view.** Monday to Sunday, with the quiet days left in. A task that repeats appears on the
  day its rule says, without a copy of it existing per week. The month still answers "when is this
  due"; the week answers what this week looks like.
- **Task shapes.** The add sheet can keep the words and priority it is holding, and offer them as a
  pill next time. A shape is not a repeating task — the repeats already have rules — it is the answer
  to typing the same thing every Monday. Shapes travel in a backup file (format v3).
- **Bulk actions.** A pill under the tags switches picking on: tap rows to pick them, then mark them
  all done or delete them together. Deleting a handful still leaves the undo bar, and it takes all of
  them back.
- **A person can be edited where they live.** Their own screen now carries *Edit*, which opens the
  same sheet the grid uses, already filled in. While editing, the sheet also carries *Forget*: the
  first tap asks, the second takes the person and their moments and hands you back to the grid.
- **A task can be rewritten.** *Edit* on a task opens the title, the note underneath it and the
  priority. Until now a typo was permanent and the notes block could never be filled, because
  neither was reachable after the task was created.
- **A sample week.** Settings can write five tasks, one daily, one on a three-on two-off cycle, one
  on a Friday, two dated ahead, and two people. Every row is ordinary and can be edited or deleted.
- **Archived people come back.** The grid lists them at the bottom with *Put back* on each. Archiving
  used to leave the record in the database with nothing on screen pointing at it.
- **A top bar that is part of the page.** On a phone the bar floats over the content instead of
  sitting above it: a card slides under the wordmark, and the bar's translucent chrome has something
  to be translucent about. Screens whose header is already a row of the list — Today, Focus, Quotes,
  Reminders, one person — scroll all the way under it.
- **Pills answer the finger that is already on them.** Every pill in the app shrinks a touch and
  takes a wash of ink on pointer-down, not on release, and both spring back when the finger lifts.

### Changed
- **Warmer paper, quieter sage.** The paper is lighter and warmer, the card is nearly white, and the
  sage leans olive so it reads as green ink on that paper. Small print came down a shade darker to
  survive the lighter stock: faint text on paper went from 3.2:1 to 3.7:1.
- **The navigation pill and the mini timer are chrome, not lids.** The last row you were reading
  shows through them faintly, which is what says they are floating.
- **A swipe says its verb.** Done and Delete are words beside the glyph, and swiping to either one
  taps once it commits. A row that springs back stays quiet.

### Fixed
- **Undo gives back everything the delete took.** Deleting a task drops its attachments, tags and
  voice notes with it, and the copied files were being unlinked immediately — so undo used to return
  a task with no files, no chips and nothing to play. The files now wait for the undo bar to lapse,
  and undo puts the task and everything it carried back together.
- A deleted task takes its steps with it, and undo brings them back. Before, the steps were orphaned:
  their parent was gone, the rows stayed, and nothing on the board could reach them again.
- Deleting from a task's own screen now takes the recordings too, instead of leaving the audio behind.
- Editing somebody no longer erases their notes or the year they were born.
- A photo chosen for somebody who already exists is now saved; before, the update path dropped it.
- A sample week writes nothing, and says so, on a phone that already holds tasks or people.
- Every screen scrolls to its bottom edge; the add-person sheet keeps its Save visible; the dashboard
  and the task list no longer carry dead gaps under their headers.

## [0.22.0] — 2026-12-29

### Added
- **A finished task is kept, and dated.** Completing a task now records when it happened, and the
  Done view lists everything finished newest first, grouped under *Today*, *Yesterday* and the day
  itself, each title struck through with the time it was ticked. A count at the top says how many
  were finished and how many of those this week. Nothing is deleted on completion any more.
- **Repeats.** A task can now say *every day*, *every N days*, a set of weekdays, or an on/off cycle
  — three days on and two off — and the rule decides on which days it is due. A repeating task is
  one row in the database, not a copy per day: the next occurrence is worked out from the rule.
- **Due dates, and a month to put them on.** The task form asks when a task is due and how it
  repeats, both when adding and when opening a task. The Calendar view draws the month with a dot
  per day that holds something, the day you tapped underneath it, and the next two weeks below
  that, so what is coming is visible without opening anything.

### Changed
- **Tasks has three views, not one.** Board, Calendar and Done sit in one switch at the top; the
  board is what it was, and the other two answer *when* and *what is finished*.
- **The undo bar leaves on its own.** Deleting shows it for a few seconds and it goes away by
  itself; deleting again starts the clock over.
- **No italics anywhere.** The serif is upright for everyone, in the app and on the site.

### Migrations
- Database schema 10: `tasks.due_at`, `tasks.repeat_rule`, `tasks.repeat_days` and
  `tasks.completed_at`, added empty by `MIGRATION_9_10`. A rule is written into two columns — the
  kind, and its numbers — so the four repeat shapes need no further columns. Existing tasks stay
  undated and one-off; tasks already finished have no date, so the Done view leaves them out until
  they are ticked again.

## [0.21.0] — 2026-12-28

### Changed
- **A task is one surface, not a card per row.** The board draws each task as a single rounded
  surface with its subtasks inside it and hairlines between the parent, each subtask and the
  `+ subtask` line — the shape the drawing uses. Swiping still works on the parent row.
- **A habit can ask for some days.** Habits carry the days they mean to happen, Monday first,
  and nothing picked still means every day. A dot on a day the habit never asked for is drawn as
  a rest rather than a miss, today says *resting today* instead of a streak, and the streak walks
  the scheduled days only — a Tuesday skipped by a Mon-Wed-Fri habit does not break it.
- **The habit drawer does more than add.** Rename in place, move a habit up or down the week, and
  put one away without losing a tick. The archive flag was already a column; the mapper never
  carried it, so every habit came back unarchived. Forgetting a habit outright still exists,
  inside the edit state.
- **Backup format 2.** A backup now carries projects, tags, the tags on each task, habits and
  every tick, as well as what version 1 already held. Version 1 files still import, with the new
  lists empty.
- **The anniversary card is on the board too.** It left the dashboard module for `core/ui` and
  takes its words from the caller, so Today keeps its plural and Tasks draws the same card under
  its tags.
- The weekday chips are one control in `core/ui`; the task detail and the habit drawer share it.

### Added
- Tests for `ManageBoardUseCase` (habits, tags, projects, trimming, blank names refused) and for
  the habit week: the seven-day window, an unbroken run, the grace a day gets before it is over,
  a skipped weekday stepped over, and what a rest day looks like.

### Migrations
- Database schema 9: `habits.days`, added empty by `MIGRATION_8_9`. Existing habits keep saying
  every day.

## [0.20.0] — 2026-12-28

### Changed
- **Focus is the drawing's Focus.** The dial is a hairline: a 256dp ring with a 2dp track and a
  2.8dp sage arc, a sage-soft halo breathing behind it on a 6.5s cycle (held still when motion is
  reduced), the clock in the serif at 56sp, and one word under it — *running*, *paused*, *ready when
  you are*. The booked task is a lifted surface pill with a priority dot and a faint "· booked 25m".
  Controls are `[Pause][End session]` side by side with a glyph in the primary, presets sit under
  them in sage-soft, and the note underneath says what a break costs. The kicker reads
  "Focus · pomodoro 25", the heading breaks onto its second line.
- **A task row is one line of facts, not a row of chips.** The priority is a dot — ember, a hollow
  ring, a pale slate — then the tag, then the facts as words: due, tracked, *repeats · Mon, Fri*,
  how many subtasks are left. Medium is hollow and low is slate, exactly as the drawing has them.
  The repeat glyph sits at the end of the row, and a finished row says "done 11:20".
- **Nothing casts a hard shadow.** The ink slab behind buttons and cards is gone; a button is a fill
  and an edge, and the one card that asks to sit above the paper gets a soft lift instead.
- **Kickers lost their dot.** No eyebrow in the drawing carries a coloured dot, and ember is kept
  for what is actually live.
- `+ tag` no longer arrives with a second plus. The Today ring is 58dp with a 3.4dp stroke.

### Added
- **Subtasks can be created again — from the board and from a task.** A quiet "+ subtask" line sits
  under a task that already has subtasks, and the task's own screen offers it for every task;
  `CreateTaskUseCase` takes a `parentTaskId`.
- **A repeat now actually repeats.** Completing a task with repeat days stamps the one you did and
  puts the next on the board: same title, priority, project and days, due on the next repeat day at
  the same hour, with no time booked against it and no streak carried over.

### Fixed
- The dial's halo was drawn as a rectangular gradient, which read as a pale square behind the clock;
  it is a filled circle now.
- The launcher icon is a proper icon map: ember to the edges of the adaptive background, the face
  alone on top, a monochrome layer for themed launchers, and every legacy raster regenerated from
  the same geometry.

## [0.19.0] — 2026-12-28

### Changed
- **All four palettes are now photographed across the app**, not just today: Tasks, People and
  Focus each have their paper and night plates, and their hue-free twins. Sixteen snapshots where
  there were ten. The theme has always had four palettes — paper, night, and a grey twin of each,
  chosen by MODE (system/light/dark) × PALETTE (colour/monochrome) — but only Today had ever been
  rendered in more than one.

### Fixed
- **A monogram could smuggle a hue into a hue-free theme.** `BlobAvatar`'s fallback colour came
  from a private list of five raw hexes rather than from the palette, so any avatar drawn without
  an explicit fill would have kept its colour with monochrome on. It reads the palette's five
  accents now, which are five greys when the hues are gone.
- Four of the gallery's snapshots were never actually run: they had no `@Test`, so JUnit skipped
  them and only the ten annotated ones recorded.

## [0.18.0] — 2026-12-28

### Changed
- **The board wears the drawing's words.** Kicker "The four, then habits", hero "Growing,
  *slowly*.", sub "The four that come first, then the long arcs." — the third phone's own copy,
  rather than the "Get it out of your head." the screen had been titled with.
- **`line-strong` and `raised` are shipped.** They were the last two tokens in the drawing's
  palette we had never emitted. `line-strong` is now the edge of an unfilled week dot and of every
  field, which is where the drawing puts it; the dots had been drawn on the softer hairline.

## [0.17.0] — 2026-12-28

### Added
- **Habits can be made now.** The card on Today always draws itself, even with nothing in it, and
  its header carries an add. A sheet takes a name — "Read twenty pages" — and lists what you keep
  so one can be taken away. Before this the section was unreachable: it appeared only when a habit
  already existed, and nothing could create one.
- **Manage, where the drawing puts it.** The link beside TAGS opens a drawer with every word and
  every box: rename one where it stands, delete it, or add another. Projects can be made here too,
  which means the board is one tap from empty to the drawing's "Q1 planning".

### Fixed
- **The launch icon is the whole icon.** The splash theme was handing the system the foreground
  vector alone, so the mark arrived without its paper and at 61% of the space the mask keeps. It
  now gets the adaptive icon, and the icon's background follows the theme into the dark instead of
  flashing cream at midnight.
- The empty habits card told you to go to Tasks and add one, which was never possible.

## [0.16.0] — 2026-12-28

### Added
- **Anniversaries.** Today carries a marriage the way the drawing does: the years as one upright
  number in sage, the two names beside it, and "12 March · 34 years married" under them. The next
  one is whichever comes round soonest, whichever year it falls in — a day already gone this year
  rolls to next year, and a day that is today counts as today. The person editor takes the date
  and the year it started, read as leniently as a birthday.

### Changed
- The two people reads behind Today — whose birthday is next, which anniversary is next — are one
  reader now, and the tail of Today is one composable. Nothing moves on screen.

## [0.15.0] — 2026-12-28

### Added
- **Projects.** A project is a box a few tasks live in, and the Tasks board opens with the one
  the day is really about: its name, a five-pixel rule, and "3 of 7 done · 2 subtasks left".
  A task joins a project from its own screen, and a project can be invented from there.
- **Tags.** A tag is a word you put on tasks — Home, Work, Health. The board has a row of them,
  choosing one filters the list, and a chip on the task's screen decides which words it wears.
- **Subtasks.** A task can hang off another one. Children are drawn under their parent, indented,
  with their own boxes; the parent says how many are left. They are not draggable and not
  swipeable, because they belong to the row above them.
- **Repeat days.** A task can come back on Monday and Friday and says so on its row, with a
  glyph, in the phone's own words for the days.
- **Habits.** Today carries the long arcs: each habit is seven dots, filled where it was kept,
  and a streak beside it. Tapping a row ticks today. The streak counts back from today but
  forgives today — a habit you have not ticked yet is not broken until the day is over.
- `people` now carries an anniversary date beside the birthday.

### Changed
- **The palette and the type now come from the drawing itself.** Paper is `#f3ede1` and night is
  `#14130f` exactly, the faint greys are the drawing's rather than near-misses, the hero drops
  from 40 to 32 to sit at the drawing's 30px, quotes and card numbers are upright Newsreader
  (italic is for an aside, not for a passage), row names are Bricolage Medium 15 instead of
  semibold 16, the meta line is 12, and the ring's count splits into what is done and what the
  day holds.

### Fixed
- A metadata pill was being given twelve pixels of width and stacking its text one letter per
  line; chips are one line now and a row's meta flows onto a second row when it needs to.

## [0.14.0] — 2026-12-28

### Changed
- **Focus is the drawing too.** The dial was a card with a mode chip beside it and the presets
  above it — the old arrangement in the new palette. It is now the ring drawn straight on the paper
  in a four-pixel stroke, the clock in the serif, and one word in ember underneath while it runs;
  the phase word only appears while the timer is stopped or paused. The task being booked is a
  single sage pill with an ember dot, and the tasks you can book scroll beneath it one after
  another. Then the two buttons, the three presets, and the flow note in italic serif.
- **Today keeps the lines it crossed out.** The last two rows ticked off today stay under the open
  ones, struck through and stamped with the time, with the same checkbox to undo one. The ring
  still says 2/5; this says *which* two.
- The quote at the end of Today now names its category next to the author — `— MARCUS AURELIUS ·
  STOICISM` — so a shared screenshot says what kind of line it was.

### Fixed
- The Focus dial's phase word was being drawn under a running clock, and the booked pill and the
  preset row were compiled out. Both are back.

## [0.13.0] — 2026-12-27

### Changed
- **Today was a reskin and is now the drawing.** The first pass moved the palette, the type, the
  radii and the easing but kept the old screen arrangement — the ring inside a card that announced
  itself, a day-phase stamp, no way to add a task without leaving the room, and the quote in a blue
  block with nothing after it. Today now runs in the order the redesign has it: date and the day's
  ring at the top, the greeting, one line about what is left and the next reminder, the quick-add
  line with its microphone, On today with its rows, the two readings (minutes focused today from the
  timer's own history, and the closest birthday from the people), then the quote on paper at the
  end. `TodayReader` reads those four rooms; the view model only stamps the clock and writes.

### Fixed
- **The microphone in a bottom sheet did nothing, and no dialog appeared.** Compose finds an
  activity-result registry by walking up from the view it draws into, and a sheet lives in its own
  dialog window, so the walk found nothing: dictation quietly hid its button, the voice-note
  permission ask was a no-op, and the photo picker in the person editor had no registry at all.
  `MainActivity` now provides its activity's registry to the whole tree.
- **Dictation could open the recogniser and never hear back.** The speech intent carried
  `FLAG_ACTIVITY_NEW_TASK`, which starts the recogniser in a task of its own; a result cannot come
  back across that boundary. The flag is gone, and an instrumented test now pins it that way.
- **A refused microphone used to look like a broken button.** The permission has three answers, not
  two: Android stops showing its dialog after the second refusal and returns "denied" immediately.
  `MicrophoneAccess` (with `microphoneAccess()` and a unit test) separates *ask* from *blocked*, so
  the voice-note card offers the app's settings page and says why, and the two dictation buttons
  say so when the phone has no speech app to open.

## [0.12.0] — 2026-12-27

### Added
- **Monochrome, as a twin of light and dark.** `TiringColors` grew two hue-free palettes
  (`TiringMonoLightColors`, `TiringMonoDarkColors`) and `monochrome` became a stored preference
  next to the theme mode, so a reader can ask for no colour at either lightness. The five data
  hues collapse to ink and the five chip tints to greys; hierarchy survives, hue does not, and
  "follow the system palette" is ignored while it is on.

- **A landing page.** `site/` is a React + Vite page in the app's own tokens and type — the
  paper-and-ink palettes from `docs/DESIGN.md`, the same three font families converted to woff2,
  the squircle-and-smile mark — built to one self-contained `index.html` and deployed to GitHub
  Pages by `.github/workflows/pages.yml`. It is checked against the app, not a wishlist: the
  status table is what this changelog says has shipped.
- **Search metadata for that page.** Canonical URL, `og:` and Twitter cards with a 2400×1260
  card rendered from the page's own tokens, JSON-LD `@graph` (WebSite, Person, MobileApplication
  with the shipped version, licence and price), `robots.txt` and `sitemap.xml`. The head is
  written for what the page is, not a wishlist.
- **Cards and screenshots that come from the source, not from memory.** `site/tools/make-og.py`
  rebuilds `site/public/og.png` out of the app's own TTFs and the CI screenshot of the dashboard,
  so the social card cannot describe a theme the app no longer wears.
- A no-JavaScript fallback: `<noscript>` carries the real copy and the APK/source/changelog links,
  so a crawler or a reader with script off still gets the page.

### Changed
- **Sage leads, ember marks what is live.** The accent is one green in every room — the bottom
  bar, the kickers, the rings, the primary buttons — while tomato, sun, rose, lake and leaf move
  down a level to label data: a priority, a person, a quote card, a completed session. Type that
  sits on an accent fill is now chosen by the fill's own luminance (`Color.readableInk()`)
  instead of being hand-picked, so a pale pill stops getting cream words.
- **Newsreader replaces Instrument Serif.** Headlines, the word that should sing, quotes and the
  focus dial are now one serif with an upright weight and a real italic; Bricolage keeps the
  structural voice, and kickers moved from mono to a letterspaced sans. Radii came down (cards
  24 → 20), and the standard easing now settles instead of snapping.
- The landing page is responsive from 320px to 1920px. A hamburger menu below `lg` with a real
  `aria-expanded` panel, icon tabs in the rooms carousel so six sections fit a phone, 44px
  minimum on every control, one column below `sm` with full-width buttons, and a shorter scroll
  budget for the layers section on narrow screens. No horizontal scroll at any width.
- The theme now follows the operating system on a first visit and only pins the reader's choice
  once they pick one; an inline script sets it before paint, so there is no flash and
  `theme-color` follows the palette.

### Removed
- The F-Droid artefacts: `docs/FDROID.md`, the `fastlane/` metadata tree and the recipe step in
  the roadmap. Releases ship from GitHub only, so there is no store listing to keep in sync.
  Both are still in the history if a store ever happens.

## [0.11.0] — 2026-12-27

### Added
- **Time books itself.** Pick the task you are working on in the timers screen and every focus
  session lands on it: `spent_millis` on the task row, "Focused for 1h 20m" on its detail page
  and a small tracked chip in the task list. Breaks and abandoned runs book nothing, and a
  session with no task chosen still goes into the history exactly as before.
- Database schema 7, one additive migration (`ALTER TABLE tasks ADD COLUMN spent_millis`), with
  `MIGRATION_6_7` registered and the exported schemas uploaded from CI.
- Tests for the new surfaces: `TrackedTimeTest` (formatting), `DictationIntentTest` (the
  dictation intent and its reply parsing, on an emulator), spent-time accumulation and
  completion cases in `TaskDaoTest`, and focus/break/no-task booking in `TimerUseCasesTest`.
- **Dictation.** The microphone on the add-task field and on the reminders composer opens the
  system recogniser through `ACTION_RECOGNIZE_SPEECH` — no speech library bundled, English-first,
  and the button is not drawn at all when the phone has no recogniser.
- **Voice notes.** A task can carry recordings: record with `MediaRecorder` into the app's own
  directory, play them back one at a time, delete one and its file goes with it.
- **Photos for people.** The photo picker needs no storage permission; the chosen image is
  copied into the app at a square 256px and drawn inside the same blob the monogram used.
- The launcher mark is the redesigned one: dots and a smile, which survives a 24dp preview.
- `docs/DESIGN.md`: the paper-and-ink system written down — tokens, type slots, edges, shadows,
  every component and what it is for — so a new screen has something to be measured against.
- `docs/QA.md` and an edge-case gallery: the shipping screens rendered at 1.5× text with long
  names, midnight typing, years-late dates and empty lists.
- The launcher and splash icons are the app's own mark now, with a monochrome twin for themed
  icons and paper/night window colours instead of the old navy.

### Changed
- Detekt's interface ceiling matches its class ceiling (15): a DAO is a list of queries, and the
  twelfth one is the spent-time update.
- The grain overlay is a single tiled shader instead of a few thousand blended rectangles per
  frame, the entrance stagger stops after the first screenful, and avatars decode through Coil —
  the scrolling hitching was mostly the grain layer drawing itself every frame.

### Fixed
- A due date in another year printed without its year, so a task from 2022 looked like next
  week; yesterday has a word of its own.
- A person with no contact cadence read "every 0d" over a full red bar, as if they were late for
  a rhythm nobody set. They now read "no rhythm" over an empty track.
- "1 days late" is "1 day late".
- Long names and relationships ellipsized instead of wrapping out of their cards at large text,
  the people grid drops to one column past 1.3× font scale, and the reach-out row gives its
  button a line of its own rather than clipping the late-by line.

## [0.10.0] — 2026-12-27

### Changed
- Every screen wears the paper-and-ink design from the web mockup: warm stock, near-black type,
  five accents that each own a section, hard offset shadows instead of glows, a grain layer over
  the shell, and cards that are 1.5px edges rather than blur. The bottom bar is a floating pill
  with per-section accents.
- Priorities read as High, Medium, Low and None instead of P1–P4.
- Contact cadence is written as "every 30d" beside its bar instead of colliding with it, and
  person avatars take the person's own accent rather than a sixth pastel colour.

### Removed
- The unused glass/translucent surfaces: `GlassCard` and thirteen colour fields nothing read.

## [0.9.0] — 2026-12-26

### Added
- Screenshot gallery module: the six shipping screens are rendered from the real composables by
  Paparazzi and published as PNGs, in `docs/screenshots/` and in the F-Droid listing.
- Use case tests for tasks, people, quotes, reminders and timers, plus Room DAO tests on an
  in-memory database, and a CI job that runs the DAO tests on an emulator.
- `docs/FDROID.md`: the draft F-Droid recipe — id, category, licence, anti-features, build
  block — and where each piece of store text lives.

### Changed
- The theme follows the system "remove animations" setting: decorative motion is skipped and
  the dashboard greeting prints in one go instead of typing.
- The tasks header counts open tasks, not every row the list holds.
- The README is app information now (what it does, how to install, build and test) instead of a
  status table, and the hand-drawn SVG mockups are gone.
- Store listing rewritten in the same plain voice, with a summary under 80 characters.

### Fixed
- Room: the ordering assertion moved to the query that actually declares ordering.
- Quote use case tests asserted an author and a favourite the fixtures never had.

## [0.8.0] — 2026-12-26

### Added
- Home-screen widget with today's open tasks, built with Glance. Tapping the card opens the
  app; tapping "Refresh" reloads it in place, and the system refreshes it every 30 minutes.
- The dashboard carries today's quote under the task card and opens the library when tapped.
- Quotes can be shared as an image: a 1080×1350 card drawn on a Canvas, so it is the same
  picture on every device and in either theme.
- Person detail can schedule a "reach out to …" reminder for tomorrow at 09:00, using the
  same alarm pipeline as any other reminder.
- Pomodoro profiles are persisted: 25/5, 50/10 and 90/20 chips on the timers screen, plus
  focus and short-break steppers in settings. A saved profile survives a restart.
- Paparazzi snapshot tests for the theme in light, dark and 1.5× text.

## [0.7.0] — 2026-12-26

### Added
- Settings: display name, theme, dynamic colour, daily quote time, and the people
  contact cadence, all edited in place with steppers instead of pickers.
- Export to and import from a JSON document you choose. Import merges by id, so it
  can be run twice without duplicating a single row, and it refuses a file written
  by a newer version of the app.
- Three-page onboarding: a name, a notification ask, and one honest sentence about
  what the app is for. Everything is skippable.
- Licences screen listing the runtime stack, with the real OFL texts for Plus Jakarta
  Sans and Lora now shipped in `LICENSES/`.

### Changed
- Room entities are `@Serializable` and every DAO exposes `listAll`/`upsertAll`, so
  the backup file and the tables can never drift apart.
- The dashboard header carries a settings gear next to the greeting.

## [0.2.0 – 0.6.0] — released

<!-- This block consolidates the milestones shipped between the foundation and the
     reminders engine; they were written as they landed rather than per tag. -->

### Added
- Reminders: `SmartReminderParser` turns "call mum tomorrow at 6pm" into a title, an instant
  and a repeat rule; exact alarms (`AlarmScheduler`) with an inexact fallback, snooze and done
  actions on the notification, and a `RescheduleReceiver` that rebuilds the whole schedule after
  boot, a timezone change, a clock change or an app update.
- `MissedTaskEngine` plus a daily `MissedTaskWorker` that posts one grouped inbox notification
  for tasks whose due date has passed.
- Room v5 with a `reminders` table and `MIGRATION_4_5`.
- Notification deep links: every notification now opens the app on the screen it is about, for
  both cold and warm starts.
- Quotes engine: 520 quotes bundled in `assets/quotes.json` (56 curated daily lines plus the
  library), seeded into Room v4 exactly once, a `DailyQuotePicker` that maps the calendar date
  to a stable quote, and a Quotes screen with the daily card, surprise-me, search across text
  and author, and favourites.
- Person detail: `people/detail/{personId}` with a shared-element name transition from the
  grid card, contact recency and overdue chips, a "Talked just now" action, archive, the next
  birthday, and a moments timeline (note / call / met up / gift / letter) with a composer and
  per-entry delete.
- People screen: a two-column card grid with initial monograms, contact recency and a
  late-contact border, a ranked reach-out strip with a one-tap "talked just now", upcoming
  birthdays inside a 30-day window, and a bottom-sheet editor for name, relationship,
  birthday, contact cadence and card colour.
- `PeopleViewModel`: combines people, reach-out and birthday flows with the editor state and
  keeps `CareEngine` decisions out of the composables.
- Release pipeline: ABI splits (one signed APK per CPU plus a universal APK), a stable
  release signing key sourced from repository secrets, `versionCode` derived from the commit
  count, and `.github/workflows/release.yml` publishing verified APKs with checksums.
- `scripts/create-signing-key.sh` generates the release keystore and sets the four CI secrets.
- People schema (Room v3, `MIGRATION_2_3`): `people` and `person_moments` tables, DAOs,
  mappers, `PersonRepository` / `PersonMomentRepository` and their Hilt bindings.
- `BirthdayEngine`: next occurrence, days away and the age being turned, with February 29th
  resolving to the last day of February in common years.
- `CareEngine`: the "haven't talked in a while" logic — a per-person contact cadence, how many
  days overdue, and a ranked list of who to reach out to.
- People use cases: observe people, observe who to reach out to, upcoming birthdays, upsert
  from a `PersonDraft`, mark contacted, add a moment, delete.
- Timers slice: pure `PomodoroEngine` with unit tests, a MVI `TimersViewModel` driving a
  250 ms tick, and `TimerSession` history recorded for both finished and skipped phases.
- Flow mode with a break budget: `FlowEngine` accrues one break minute per five focused
  minutes, caps the budget at fifteen minutes, and clamps `spendBreak` to what is earned.
- Timer notifications: `TimerNotifier` domain contract, `TimerNotifierImpl` posting on a
  dedicated `TIMERS` channel, `NotificationChannels.ensure` at startup, and a
  `NotificationPermissionEffect` requesting `POST_NOTIFICATIONS` on Android 13+.
- People, quotes and reminders destination stubs on `PageIntro`, so all six Kindred
  destinations open from the bottom bar.
- Repository documentation set: AGENTS.md, BUILD.md, ARCHITECTURE.md,
  ROADMAP.md, QA.md, SETUP.md, README.md.
- GPL-3.0 license text and a `LICENSES/` folder for dependency notices.
- `.gitignore` covering keystores, `.env`, `token.txt`, and build output.
- Gradle build system: version catalog, wrapper, detekt config, ten modules.
- `:core:domain`: `ClockProvider`, `DayPhaseResolver`, settings models,
  `ObserveUserSettingsUseCase`, with JUnit 5 unit tests.
- `:core:data`: Room database (v1, `app_meta`), DataStore-backed
  `UserSettingsRepository`, Hilt modules for database, DataStore, repositories
  and the clock.
- `:core:ui`: full custom token layer — colours, Nunito/Fraunces typography,
  shapes, spacing, motion; dynamic-colour tinting; `TypewriterText`.
- `:feature:dashboard`: animated shell with staggered entrance, typewriter
  greeting, day-phase badge and loading shimmer.
- `:app`: `TiringBiringApplication`, edge-to-edge `MainActivity`, animated
  `NavHost`, animated adaptive launcher icon.
- CI workflow: detekt, lint, unit tests, debug APK, instrumented tests on PRs.
- `:core:domain` tasks slice: `Task`, `Priority`, `TaskSummary`,
  `TaskRepository` contract and six use cases (observe open, observe summary,
  create, toggle completion, delete, restore).
- `:core:data` tasks slice: `TaskEntity`, `TaskDao` (Flow observes, `@Upsert`,
  batch delete, sort-index updates), mappers, `TaskRepositoryImpl`; the database
  is now v1 with `tasks` + `app_meta`.
- `:core:ui`: `AnimatedEmptyState` with a breathing-ring illustration, and an
  adaptive layer — `rememberWindowWidthClass()` plus `AdaptiveScaffold` that
  swaps the bottom bar for a navigation rail and caps content width on tablets.
- `:feature:tasks`: MVI task list (route/screen split) with priority-ordered
  rows, custom animated checkbox, particle burst on completion, delete with an
  animated undo bar, bottom-sheet editor with a priority picker, shimmer
  loading, and animated empty state.
- `:app`: responsive shell (`AppScaffold`) hosting the `NavHost`, with Tasks as
  a second top-level destination and sliding indicator that tracks the stack.
- `docs/images`: SVG design previews and a module-graph diagram referenced from
  the README; generated from the shipped design tokens, not device screenshots.
- First unit tests for the tasks slice (`CreateTaskUseCaseTest`, JUnit 5 + MockK
  + Truth).
- Dashboard now reads real data: an animated donut fed by
  `ObserveTaskSummaryUseCase`, a filled-out "Your day" card, and a quick-add
  speed-dial FAB whose actions are supplied by the host so it only ever offers
  destinations that exist.
- Tasks gained gestures: swipe start-to-end to complete, end-to-start to delete
  (sage and ember washes), both funnelling into the same use cases as the tap
  paths; long-press drag-reorder with haptic lift, `zIndex` elevation and a
  fractional `sort_index` write through `ReorderTasksUseCase`.
- `ReorderTasksUseCase` tests covering midpoint drops, moves to the top,
  no-op moves and out-of-range indices, plus index renormalisation when neighbours converge.
- `:feature:timers`: Pomodoro state machine (`PomodoroEngine`, pure and tested), `TimerSession`
  storage with a real `1 → 2` Room migration, MVI focus screen with a breathing dial, phase
  controls and session history.
- `:core:ui`: `PageIntro`, `sharedElementBounds` shared-transition helper, `AnimatedEmptyState`.
- People, Quotes and Reminders routes with honest "in progress" panels describing what lands next.
- `docs/DESIGN-KINDRED.md`: the stack-neutral port spec extracted from the uploaded web edition.

### Changed
- **Design language replaced with the Kindred moss palette.** Navy/amber is gone: `background`,
  `surface`, `surfaceElevated`, `sidebar`, `outline`, `ink`, `mist`, `accent`, `accentDeep`,
  `sage`, `lavender`, `danger` and `ringTrack` now carry the uploaded web edition's values in both
  light and dark. Plus Jakarta Sans and Lora ship as bundled variable fonts in place of Nunito and
  Fraunces; radii tightened from 8/14/20/28dp to 6/7/11/13dp to match the reference's hairlines.
- Tokens were renamed to match their meaning while the codebase is small: `amber` → `accent`,
  `amberDeep` → `accentDeep`, `ember` → `danger`. Nothing else in the code moved.
- The adaptive shell and bottom bar now paint the `sidebar` role, and the six Kindred destinations
  (Overview, Tasks, Focus, People, Quotes, Reminders) are reachable from one list.
- Task ordering is now manual: `ObserveOpenTasksUseCase` sorts by `sort_index`
  only, with priority shown as a dot instead of driving the sort order. Without
  this, dragging a row inside a priority-sorted list could not take effect.
- Edge-to-edge insets: the adaptive shell owns the navigation-bar inset for the
  bottom bar and rail; screens pad for the status bar only.

### Changed
- Build configuration extracted into `build-logic` convention plugins
  (`tiringbiring.android.library`, `.library.compose`, `.android.hilt`,
  `.android.application`, `.jvm.library`). Module build files dropped from
  ~45 lines to 5-20; the SDK level, JDK target, test wiring and Compose stack
  now live in exactly one place.

### Added
- `:core:ui` component library: `pressScale` interaction modifier, `TiringButton`
  and `TiringTextButton`, path-animated `AnimatedCheckbox` with haptics,
  `GlassCard`, `ShimmerBox`, `ParticleBurst`, `StaggeredEntrance` and
  `SmoothBottomBar` with a spring-driven sliding indicator.

### Fixed
- CI ran `testDebugUnitTest`, which does not exist on the pure-Kotlin
  `:core:domain` module — every domain test was silently skipped. The workflow
  now runs `:core:domain:test testDebugUnitTest`, and the suite (day phase,
  create task, reorder) executes on every push.
- Build now passes on CI end to end: AGP 9 built-in Kotlin migration, minor
  SDK level 37.2, Kotlin pinned to 2.4.21 for Hilt metadata compatibility,
  JVM target alignment in `:core:domain`, `javax.inject` on the domain
  classpath, detekt config scoped out of the token layer, API 27 attribute
  removed from the launch theme.

### Notes
- Flow mode is a separate `TimerMode`, not a Pomodoro variant: it never auto-advances, the
  user spends the earned break explicitly with `TakeBreak`.
- Architecture decisions for the module graph, Room v1 schema, and MVI contract
  are locked in ARCHITECTURE.md ahead of the first code commit.
- Convention plugins in `build-logic` are deliberately deferred until the first
  green CI run, to avoid stacking unverified build logic on unverified builds.

## [0.1.0] — not yet released

First milestone target: foundation + dashboard shell + tasks module.
