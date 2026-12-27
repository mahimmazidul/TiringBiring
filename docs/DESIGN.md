# DESIGN.md — the paper-and-ink system

The app is a sheet of warm stock with near-black ink on it. Cards are cut out of the paper,
edges are drawn rather than blurred, and each section owns one saturated accent. This is the
reference for anyone adding a screen: if a decision is not written here, the answer is usually
"a 1.5dp edge and no shadow".

## 1. Colour

Every token lives in `core/ui/src/main/kotlin/.../theme/Color.kt`. `TiringColors` holds two
absolute palettes plus one moving colour.

| token | light | dark | use |
|---|---|---|---|
| `paper` | `#f1ece0` | `#14130f` | window, page background |
| `card` | `#fbf8f1` | `#1d1b16` | cards, sheets, inputs |
| `sunk` | `#e8e2d2` | `#0f0e0b` | wells, tracks, pressed surfaces |
| `ink` | `#1c1a15` | `#f3eee2` | primary type, borders, hard shadows |
| `soft` | `#5b5546` | `#b5ae9c` | body copy, descriptions |
| `faint` | `#8c846f` | `#7d7767` | kickers, meta, disabled |
| `line` | `#dad2bf` | `#34312a` | hairlines and dividers |
| `tomato` | `#ee5b37` | `#ff6b47` | today, tasks, primary action |
| `sun` | `#f3b52f` | `#f7c14b` | timers |
| `rose` | `#e9799c` | `#f08dab` | people |
| `lake` | `#4a86bc` | `#6ba3d6` | quotes |
| `leaf` | `#4fa066` | `#6bbb82` | reminders |
| `danger` | `#c2412b` | `#ff8a73` | destructive action |
| `onAccent` | `#1c1a15` | `#1c1a15` | type on any accent fill |
| `onLake` | `#10161c` | `#10161c` | type on the quote card |

`accent` is the only field that moves: `TiringBiringTheme(..., section = TiringSection.TIMERS)`
recolours every accent-drawn thing on the screen at once, including the bottom bar's active pill
and the marks in `PageIntro`. Screens never name a hue directly.

There are no translucent surfaces. The one exception is `GrainOverlay`, a 0.022-alpha speckle
drawn over the shell so the paper is not perfectly flat; it disables itself when the system asks
for reduced motion and never sits above text.

## 2. Type

Three families, all bundled (`core/ui/src/main/res/font/`), all OFL:

- **Bricolage Grotesque** — everything structural: hero titles, card titles, buttons, body.
- **Instrument Serif Italic** — the second half of a headline, and quotes. A headline is always
  a sentence split between the two: *"Get it out of* **your head**".
- **JetBrains Mono** — kickers, timers, counts, `18:42`.

Slots live in `TiringType`: `hero` (34/36, −1.2), `display` (27/30, −0.9), `title` (16/21),
`subtitle` (15/20), `body` (15/22), `meta` (13/18), `kicker` (11/14, +0.12em, uppercase),
`mono`, `monoClock`, `serif`, `serifSmall`.

Kickers are uppercase, mono, letterspaced, and prefixed with a 6dp accent dot — that dot is the
only decoration a label gets.

## 3. Shape, edges and shadows

`Radii`: `xs 8`, `s 12`, `m 16`, `l 20`, `xl 24`, `xxl 32`, `pill 999`. Cards use `xl`, inputs
`m`, chips and buttons `pill`.

`Edges`: `hairline 1.5dp`, `strong 2dp`. Every card, chip, input and button is drawn with a
1.5dp `ink` edge. Nothing relies on a blur to separate itself from the page.

Shadows are **offset and hard**, never soft: a shape is drawn once in `ink` a few dp down and to
the right, and the fill sits on top. `PillButton` does this with `drawBehind` on its own padded
row (a sibling box would smear), and `PaperCard(hardShadow = true)` does it for cards. The
shadow offset is the "press depth": on touch the pill moves 2dp down and the offset collapses.

## 4. Components

Everything is in `core/ui/.../components/`. There is no Material button, chip, switch or text
field anywhere in the app — the Material namespace is used for layout, icons and text only.

| component | what it is |
|---|---|
| `PageIntro` | kicker + split headline + description + optional action, at the top of every screen |
| `PaperCard` | the surface: fill, 1.5dp edge, `xl` radius, optional hard shadow, 20dp padding |
| `PillButton` | the only button: `Accent`/`Primary`/`Outline`/`Ghost`/`Danger`, 32/40/52dp tall |
| `PillChip` | small state or metadata on one line (h24) |
| `SegmentedPills` / `ChoicePill` | the sliding-pill control for modes and presets |
| `PaperTextField` | 44dp input on `card` with a 1.5dp edge and a helper line |
| `PaperSwitchRow` | a settings row with the switch drawn as a paper toggle |
| `StepperPair` | −/+ number field for durations and cadences |
| `IconAction` | 38dp square icon button, optionally on a fill |
| `ProgressRing` | the dial and the "done today" ring; accent arc on a `sunk` track |
| `BlobAvatar` | a hand-cut blob per person, tinted from the five accents by name hash |
| `AnimatedCheckbox` | tick plus a 7-particle burst on completion |
| `MiniTimer` | the shell's live pill, with a 900ms pulsing dot while running |
| `GrainOverlay` | the paper speckle |
| `AnimatedEmptyState` | dashed-border empty state with a soft breathing illustration |
| `LogoMark` / `Wordmark` | the tomato squircle and "Tiring" + *Biring* |

Motion is short and mechanical: 120–260ms, `FastOutSlowIn`. `reduceMotion` (or the system
"remove animations" setting) turns every one of them into a plain state change.

## 5. The mark

`LogoMark` is a tomato squircle with two sleeping eyes and a small mouth, drawn on a 40-unit
grid. The eyes are dots and the mouth is a shallow curve, not the thin strokes of the original
web mockup, because the mark has to survive a 24dp launcher preview: below 32dp the strokes grey
out and a filled oval turns into a blob. While a timer runs the eyes open — the only place the
logo does anything.

The web mockup's version is kept as `WebLogoMark` in the same file, unused, as the backup —
swap the two bodies to go back. The launcher icon
(`app/src/main/res/drawable/ic_launcher_foreground.xml`) is the same geometry on a 108dp canvas,
with a monochrome twin for themed icons; the mockup's launcher drawable is kept next to it as
`ic_launcher_foreground_web.xml`.

## 6. Screens

| screen | accent | shape of the page |
|---|---|---|
| Today | tomato | greeting, the day's ring, today's quote, quick add |
| Tasks | tomato | the list, drag to order, swipe to complete or delete, missed sweep |
| Focus | sun | segmented mode, presets, the dial, history |
| People | rose | reach out, the grid of people, birthdays |
| Quotes | lake | one quote for the day, the library, share as an image |
| Reminders | leaf | say-it-plainly input with a preview, missed, coming up |

Screenshots of all of them, rendered by `:screenshots` from the real composables, are in
`screenshots/` and `docs/screenshots/`.
