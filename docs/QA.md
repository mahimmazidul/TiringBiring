# QA.md — the awkward cases

The happy path is covered by the unit tests. This file is about the person who is not on the
happy path: the one with 1.5× system text, a name longer than the card, a due date from 2022,
and forty unanswered reminders.

The renders come from `:screenshots` — `ScreenGalleryTest` for the screens as designed and
`EdgeCaseGalleryTest` for the same screens at 1.5× text with hostile data:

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

## Still unverified, and why

- **Anything that needs a running app**: sheets, sheets-with-keyboard, notification permission
  flow, exact alarms, the widget refresh, undo after delete. There is no emulator in the build
  environment, so these are reviewed by reading the code. The DAO tests do run on an emulator in
  CI, so storage behaviour is real.
- **RTL and 200% display zoom** are not rendered. The layouts are start/end based, so this is a
  reading, not a test.
- **A 4-inch device** (Paparazzi renders PIXEL_5 only). The people grid at 320dp wide with 1.5×
  text is the worst case and is not covered by a render.

Add a render before claiming any of those.
