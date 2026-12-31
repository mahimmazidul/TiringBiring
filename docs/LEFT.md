# What is left

Written 2026-12-31, at `v1.0.2` on `dev`. This is the honest list: what is not built, what is built
but unproven, and what is deliberately not going to be built. If something here stops being true,
delete the line — a stale list is worse than no list.

## Built, waiting on nothing but a release

- **Moments can be dated.** A moment can now be behind today or ahead of it, and the timeline says
  "Today · 20:15" for a call and "4 Jan 2027 · in 4 days" for something still to come.
- **A general event kind.** `Event` sits beside Note, Call, Met, Gift and Letter, with the words
  left to whoever is writing.
- **Coming up on Today.** Moments dated ahead show on the Today screen for the next thirty days,
  three at most, and open People.
- **The icon is the sage mark** — launcher tile, monochrome twin, the top bar, the splash and the
  social cards all draw the same squircle.
- **The nav bar fits six labels** at 320dp instead of letting the last one spill past the pill.
- **Back is mapped** — `docs/BACK.md`, and the two places that needed code now have it.
- **Roboto and Hind Siliguri** replace the old three families, with the licences and the site
  brought along.
- **The About card** carries the code, the site, GitHub, Telegram, Facebook, email and the
  licences, on one wrapping row.

## Built but unproven

These run in CI, so they are not guesses — but nothing here has been tried by a hand on a phone:

- Process death mid-timer, mid-sheet and mid-composer.
- The timer's actions from the notification shade.
- Exact alarms and a reminder actually ringing.
- CSV import and the recurring-task exception path.
- The baseline profile and the `.aab` (only the universal APK has been built and signed).

## Not built

- **Android's own share sheet.** Export writes a file and says where; sharing it to Drive or
  Telegram from inside the app is not wired.
- **Anniversaries of past moments.** A moment dated 12 March 2019 does not come round again on
  Today — only the future-dated ones do. Deliberate for now: an anniversary of "we had lunch" would
  be noise, and a person already has a birthday and one anniversary of their own.
- **Bengali UI strings.** The font is bundled and the display family draws Bengali, but every
  string in the app is English. `values-bn/strings.xml` is the work, not the font.
- **Widget, watch, tablet layout.** Phone only: the `600dp` breakpoint widens the shell, and that
  is the whole of it.
- **Sync of any kind.** No cloud, no account, no network permission. This is the product, not a
  gap.

## Deliberately not fixed, with reasons

- **Migrations 1 → 6** cannot be replayed: Room only started exporting schemas at version 7.
  Documented in `docs/QA.md` rather than faked.
- **RTL with real Arabic or Bengali strings** is rendered, but the locale is not forced — what the
  pictures prove is that the screens mirror, not that a translated app reads well.
- **320dp at 200% text together** is not rendered. Each is; the stack is not, and it is narrower
  than any phone in use.
- **`BackupFile.CURRENT_VERSION = 3` against `Database.VERSION = 11`** is not a bug: they version
  different things, and the importer refuses a file from the future.

## The next three, if there is a next three

1. A Bengali string set (`values-bn`) — the font is already paid for.
2. Share the backup through the system sheet instead of only writing it.
3. The timer's shade actions, proven on a phone rather than read.
