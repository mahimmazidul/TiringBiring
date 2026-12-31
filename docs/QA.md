# QA.md — the awkward cases

The happy path is covered by the unit tests. This file is about the person who is not on the
happy path: the one with 1.5× system text, a name longer than the card, a due date from 2022,
and forty unanswered reminders.

The renders come from `:screenshots` — `ScreenGalleryTest` for the screens as designed,
`EdgeCaseGalleryTest` for the same screens at 1.5× text with hostile data, and four condition
classes that re-render the task list, the people cards and the task detail under the conditions the
design was not drawn for: `RtlGalleryTest` (mirrored), `LargeFontGalleryTest` (200% text),
`NarrowGalleryTest` (320dp) and `DynamicColorGalleryTest` (the platform's accent, light and dark).
Their fixtures are deliberately hostile — a URL with nowhere to wrap, a German compound word, a
line of Arabic, a name longer than its card:

```
./gradlew :screenshots:recordPaparazziDebug -Ppaparazzi.test.record=true --rerun-tasks
```

Output lands in `screenshots/src/test/snapshots/images/`, which CI uploads as the `screenshots`
artifact. `edge-*.png` are for looking at; they are not shipped in the README.

## What the edge pass covers

| case | how it is exercised | what must be true |
|---|---|---|
| 1.5× system text | every edge render | nothing clips, overlaps or escapes its card |
| a title that will not fit | 130-character task titles | two lines, then an ellipsis — never a squashed row |
| an em-dash name | "Mohammad Rafiqul Islam Chowdhury" | one line plus ellipsis, button still reachable |
| no relationship | person with `relationship = null` | the kicker line simply does not appear |
| never contacted | `lastContactedAt = null` | "Not talked yet", no fake day count |
| no cadence | `contactCadenceDays = null` | "no rhythm", not "every 0d" |
| late by years | 3 988 days overdue | a single line, plural-correct ("days late") |
| a due date in another year | due 2022, today 2026 | prints the year: "4 Jan 2022" |
| an empty list | no tasks, no reminders, no people | the dashed empty state, with the action that fixes it |
| light theme | the empty reminders render | text stays ink-on-paper, no washed-out grey |
| a mirrored layout | `RtlGalleryTest`, 3 screens | text, avatars, checkboxes and the undo bar's two controls swap edges; nothing overlaps |
| 200% text | `LargeFontGalleryTest`, 3 screens | the title wraps, every button stays on screen |
| a 320dp screen | `NarrowGalleryTest`, 3 screens | the pill track keeps its shape, nothing bleeds past the padding |
| the platform's accent | `DynamicColorGalleryTest`, light and dark | type on the accent stays legible against a hue we did not choose |

## Found and fixed in this pass

1. **A due date in another year lied.** A task due 4 January 2022 rendered as "4 Jan", which
   reads as next week. Any date outside the current year now prints its year, and yesterday has
   a word of its own instead of a bare date.
2. **An untracked person read "every 0d".** A person with no cadence now says "no rhythm".
3. **"1 days late".** Overdue days are a plural resource now, so one day reads "1 day late".
4. **Long names escaped their cards at 1.5×.** The name on a card and on a reach-out row is one
   line with an ellipsis, and the relationship is one line with an ellipsis. At large text the
   reach-out row also gives its button a line of its own, so the late-by line stops being clipped
   mid-word.
5. **Two columns stayed two columns at 1.5×.** The people grid drops to one column once the font
   scale passes 1.3, because two cards at that size are each a word wide.
6. **The launcher and splash icons were pre-restyle.** Both showed the old amber ring; they are
   the app's own mark now, with a monochrome twin for themed icons, and the window background
   follows light and night instead of the old navy.
7. **The view switch poured off a 320dp screen.** Its track was painted inside the horizontal
   scroll, so it sized itself to all four labels at once, lost its rounded end and ran to the edge.
   The track is fixed now and the pills scroll inside it.
8. **"no rhythm" was said twice.** An untracked person showed it beside the empty bar and again in
   the chip below. The chip keeps the words; the bar is only a track.
9. **At 200% text the Edit button left the screen.** The detail eyebrow wrapped to two lines and,
   measured before the button, took the width the button needed. The eyebrow is weighted now.
10. **A borrowed accent took cream text.** With dynamic colour on, the selected pill was cream on
    Android's default periwinkle — about three to one. A borrowed accent now re-chooses its own
    type colour with the same `readableInk` rule the sections use.

## The newest ground: voice and photos

| case | what happens | verified how |
|---|---|---|
| phone has no speech recogniser | the microphone is not drawn — `rememberDictation` reports `available = false` | rendered in the harness, where no registry exists |
| host with no activity-result registry (preview, widget, screenshot harness) | nothing throws; the microphone and recorder stay unavailable | the whole Paparazzi suite runs through this path |
| microphone permission never granted | the card shows "Allow the microphone" instead of a dead record button | rendered |
| permission refused after being asked | the same button comes back; nothing else changes | code path only |
| recording under half a second | the file is discarded rather than kept as an unplayable stub | code path only |
| a voice note whose file was deleted behind our back | playback fails quietly and the row still deletes | code path only |
| a photo the picker cannot decode | `importAvatarPhoto` returns null and the monogram stays | code path only |
| a person with a photo path that no longer exists | `BlobAvatar` falls back to the monogram | code path only |
| upgrading a v5 database to v6 | `MIGRATION_5_6` adds `people.photo_path` and creates `voice_notes` | **not yet covered by a test** — see below |

## The notification answer

Notifications are the one permission the app asks for with a page of its own, so the page has to be
the only thing that asks. The old code also asked on every launch, from a `LaunchedEffect` at
composition time: that dialog arrives before the permissions page has been read, and Android allows
two of them. Two spent dialogs later, the button on the page launched a request the system silently
refused — the page appeared to do nothing, on a fresh install, on Android 15.

What the page and the Settings row do now:

| the state of the system | what the button says | what it does |
|---|---|---|
| notifications on | *(no button — a line saying "Notifications are on.")* | nothing to ask |
| never asked | Allow notifications | opens the system dialog |
| asked once, refused once | Allow notifications | opens it again — Android still will |
| refused twice, or off in system settings | Open notification settings | opens the app's own notification page |
| a build older than Android 13 | Open notification settings | the dialog does not exist there |

The state is read again every time the screen resumes, so coming back from the system settings
shows the new answer without a relaunch.

**On a device, check:** fresh install → onboarding page 2 → the dialog appears exactly once; refuse
it → the button still says "Allow notifications"; refuse again → the button becomes "Open
notification settings"; allow it there → return to Settings → the row says notifications are on
without a restart.

## A date on a moment, and what Today does with it

A moment's day is now the reader's choice, so the questions moved from "does the timeline sort
correctly" to "does the app agree with the calendar on the wall".

**What runs in CI.** `UpcomingMomentsTest` in `:core:domain` holds four claims: only days ahead
appear, only inside the thirty-day horizon, a person who was forgotten or archived never appears,
and today itself counts with `daysAway == 0`. The clock is fixed, so the arithmetic cannot drift
with the machine running the test.

**What only a phone can answer:**

- Set a moment to **three days ago** on a person. The timeline row reads "28 Dec 2026" with no "in
  N days", and Today does not show it. Set it to **three days ahead**: the row reads "31 Dec 2026 ·
  in 3 days" and Today shows it under the anniversary card.
- Set a moment to **today** twice — once through the pill left untouched, once by picking today in
  the calendar. Both read "Today · HH:mm" and neither is counted as coming up.
- Pick a day **in the last week of a month** and step forward one month, then back: the grid must
  land on the same month you were looking at, short months included.
- Timezone: a moment dated tomorrow still reads "tomorrow" with the phone set to another zone, or
  at worst "today". A moment dated another day is stored at noon in the phone's own zone, which is
  what keeps it away from midnight.
- Fill in **five** moments dated ahead. Today shows three and no more; forgetting the person who
  owns one of them removes it without a relaunch.

**Fonts, for this release.** Both families ship as static files, so a weight that is asked for
exists. The checks that a picture cannot make: open a quote in Bengali beside an English one and
confirm the two share a baseline, watch the timer's digits for a jump as the seconds change (they
must not move — that is what the mono is for), and set the system font scale to 200% on the Today
screen: Hind Siliguri's descenders must not clip inside the headline card.

**Socials in the app.** The About card carries GitHub, Telegram, Facebook and email. Each opens the
browser or the mail client, including on a phone where the app is not installed — the links are
plain https and mailto, not intent URIs that need a package to be present.

## The picture pass, and what it is for

`visual_check.md` is the index: 156 renders of 55 screen/state combinations, plus 22 states that
need a device and say why. Every capture names the Paparazzi test that draws it, so "rendered" is a
claim the repository can check rather than a promise in a table. `visual_check.yml` is the manifest
it is generated from, and `python3 scripts/visual_check.py validate` fails when the two disagree.

Two families of pictures: `:screenshots` records the feature modules and the shell, and `:app`
records Settings, Licences and onboarding — they live in the application module, which no feature
module can depend on, which is why they had never been photographed before.

What the renders are for, in practice: this release they caught a chrome strip that held nothing,
"Archive" wrapping one letter per line on a person, a wordmark drawn in the colour of the dark page
behind it, a 600dp capture that was really a phone picture, and a composer asking "what happened?"
about a date in the future. None of those would have failed a unit test.

The pictures are only as good as their honesty, so the manifest is checked against them rather than
the other way round: `python3 scripts/visual_check.py validate --images` fails when a render's shape
disagrees with the window its row asks for (a 840dp capture that is really a phone picture), or when
two rows show the same bytes (a state the gallery never actually set). That check found four states
that were one picture wearing several names the first time it ran.

**Still not a picture.** Nine sheet states (the habit sheet, the task composer, the editors, the
calendar, the board's drawers) are dialog windows, which Paparazzi composes as the screen beneath
and not as the sheet; the platform splash is the system's, held until DataStore answers. All of them
are listed in the manifest's `device_only` section with that reason, rather than being counted as
rendered.

## Still unverified, and why

- **Migrations 1 → 6** cannot be replayed by a test: Room only started exporting schemas at
  version 7. Everything from 7 onwards is now covered — `MigrationTest` in `:core:data` validates
  each step against the exported schema (columns, order, defaults, `NOT NULL`s, foreign keys) and
  carries a row from 7 to 11 to prove it survives. The only way to close the gap would be to build
  the old versions of the app again to export their schemas, which is not worth the risk it
  carries; it is written down here instead.
- **Anything that needs a running app**: sheets, sheets-with-keyboard, the notification answer
  above, exact alarms, the widget refresh, undo after delete. There is no emulator in the build
  environment, so these are reviewed by reading the code. The DAO tests do run on an emulator in
  CI, so storage behaviour is real.
- **A mirrored layout with real Arabic strings** is rendered (the layout direction is forced, not the
  locale), so what the pictures prove is that the screens mirror — not that a translated app reads
  well. English words inside a right-to-left run still reorder their punctuation, which is bidi
  behaving correctly and not something a layout can fix.
- **320dp at 200% text together** is not rendered; each condition has its own render, and the two
  worst cases stacked would be narrower than any phone in use.
- **Anything with a real keyboard, a real permission dialog or a real notification shade** is still
  the device pass, which is yours.

Add a render before claiming any of those.
