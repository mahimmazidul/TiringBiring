# DESIGN.md — the paper-and-ink system

The app is a sheet of warm stock with near-black ink on it, and one green it is allowed to rest
on. Cards are cut out of the paper, edges are drawn rather than blurred. This is the reference
for anyone adding a screen: if a decision is not written here, the answer is usually "a 1.5dp
edge and no shadow".

## 1. Colour

Every token lives in `core/ui/src/main/kotlin/.../theme/Color.kt`. `TiringColors` holds four
absolute palettes plus one moving colour.

| token | light | dark | use |
|---|---|---|---|
| `paper` | `#f6f1e6` | `#14130f` | window, page background |
| `card` | `#fefbf4` | `#1c1a15` | cards, sheets, inputs |
| `sunk` | `#ede6d7` | `#100f0c` | wells, tracks, pressed surfaces |
| `raised` | `#fffefc` | `#232019` | the highest surface on a screen |
| `ink` | `#211f19` | `#f1ecdf` | primary type, borders, hard shadows |
| `soft` | `#5b5546` | `#b5ae9c` | body copy, descriptions |
| `faint` | `#847c69` | `#8a8372` | kickers, meta, disabled |
| `line` | `#e8e1ce` | `#2b2823` | hairlines and dividers |
| `lineStrong` | `#d3cab3` | `#3d3a31` | the edge of something you can press |
| `sage` | `#5e7154` | `#a6be9e` | the accent: primary action, rings, the active pill |
| `sageSoft` | `#e8ebdf` | `#232e24` | a hand taken off the accent |
| `ember` | `#e2522d` | `#ff8767` | only what is *live*: a running session, a high priority |
| `tomato` | `#ee5b37` | `#ff6b47` | data: overdue, destructive emphasis |
| `sun` | `#f3b52f` | `#f7c14b` | data: today's chip, P2, amber person |
| `rose` | `#e9799c` | `#f08dab` | data: a person |
| `lake` | `#4a86bc` | `#6ba3d6` | data: a quote card |
| `leaf` | `#4fa066` | `#6bbb82` | data: a reminder |
| `tintSage` `tintSand` `tintClay` `tintSlate` `tintMoss` | `#dee5d5` `#efe4cc` `#f3ddd4` `#dbe4e9` `#e7e5d3` | `#2a3327` `#37311f` `#3c2a23` `#24313a` `#2f3124` | chip tints, never type |
| `danger` | `#c2412b` | `#ff8a73` | destructive action |
| `chrome` | `card` at 88% | `card` at 88% | anything floating over content: the nav pill, the mini timer, the top bar |
| `onAccent` | computed | computed | type on an accent fill, by the fill's own lightness |

The paper is warm and the sage leans olive, so the two read as a page and a green ink. Text on paper
was measured rather than eyeballed: ink sits at 14.6:1, soft at 6.6:1, faint at 3.7:1, and cream on
sage at 5.1:1.

`chrome` is the one translucent surface. It is the card at 88%, which is opaque enough that a label
on it is still a label, and transparent enough that the last row you were reading shows through it —
that show-through is what says a bar is floating rather than welded on. Screens that scroll under the
top bar add `LocalChromeTopInset` to their own top padding.

The rule that keeps the app calm: **chrome is sage, and the five hues label data**. A high
priority is ember, a person is rose, a quote card is lake — but the bottom bar, the kickers and
the primary buttons are all the same green in every room, so walking between rooms feels like one
room.

`accent` is the only field that moves, and today it moves nowhere: `TiringColors.forSection`
returns sage for every room, so screens can keep calling it and never name a hue directly.
`onAccent` is not hand-picked — `Color.readableInk()` reads the fill's own luminance and returns
cream on the deep hues and ink on the pale ones, which is how a yellow pill stops getting white
words.

There are four palettes, and they are not four modes: **paper**, **night**, and a hue-free twin
of each. `TiringBiringTheme(themeMode = …, monochrome = true)` swaps in `TiringMonoLightColors`
or `TiringMonoDarkColors`, so monochrome works at either lightness. In a hue-free palette the
five data hues collapse to `ink` and the five tints become five greys, so hierarchy survives
without colour. `useDynamicColor` is ignored while monochrome is on — borrowing the platform
accent would undo the point of it.

There are no translucent surfaces. The one exception is `GrainOverlay`, a 0.022-alpha speckle
drawn over the shell so the paper is not perfectly flat; it disables itself when the system asks
for reduced motion and never sits above text.

## 2. Type

Three families, all bundled (`core/ui/src/main/res/font/`): two Apache-2.0 and one OFL. Every
weight ships as its own file — a synthesised bold is a smeared bold, and a synthesised italic is a
lean nobody drew — and **nothing in the app is italic**:

- **Hind Siliguri** — anything that should carry a feeling: headlines, the one word in a sentence
  that should sing, big numbers, quotes. It is a Bengali face with a Latin companion drawn to
  match, which is why it is the display family: a heading can hold "আজ" and "Today" and neither
  turns into boxes.
- **Roboto** — everything structural: buttons, card titles, body, kickers.
- **Roboto Mono** — counts and small clocks, because a number that changes width is a number
  that jumps.

Slots live in `TiringType`: `hero` (Hind Siliguri 40/44, −0.8), `display` (Hind Siliguri 30/34,
−0.5), `title` (16/21), `subtitle` (15/20), `body` (15/22), `meta` (13/18), `kicker` (Roboto
SemiBold 11/14, +0.16em, uppercase), `mono`, `monoClock`, `serif` (Hind Siliguri 26/30),
`serifSmall`, and `dial` — the one number a focus screen is allowed to make a hero of. The slot
names survive the family change on purpose: a screen asks for "the voice that carries a feeling",
not for a foundry.

Kickers are uppercase, mono, letterspaced, and prefixed with a 6dp accent dot — that dot is the
only decoration a label gets.

## 3. Shape, edges and shadows

`Radii`: `xs 8`, `sm 12`, `md 16`, `lg 18`, `xl 20`, `xxl 28`, `pill 999`. Cards use `xl`, inputs
`md`, chips and buttons `pill`.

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

Motion is short and settles rather than snaps: 140–400ms on `cubic-bezier(0.2, 0.8, 0.2, 1)`. `reduceMotion` (or the system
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
`ic_launcher_foreground_web.xml`. The icon's field is `tomato`, the fill the mark itself uses —
not `ember`, which is reserved for the one thing on a screen that is currently live — so the tile
in the launcher and the mark in the greeting are the same colour.

## 6. Screens

| screen | accent | shape of the page |
|---|---|---|
| Today | sage | date and the day's ring, the greeting, one line of arithmetic, the quick-add line, On today (open rows then the ones ticked off today, struck through), Focus and Reach out side by side, the quote at the end |
| Tasks | sage | one page under the bar — heading, ring, project card, tags and then the rows in the same list; drag to order, swipe to complete or delete, missed sweep. Calendar, week and done keep a heading that stays over a panel that scrolls |
| Focus | sage | the ring drawn straight on the paper, one booked-task pill with the tasks to book scrolling under it, the two buttons, the three presets, an italic note, the history |
| People | sage | reach out, the grid of people, birthdays |
| Quotes | sage | one quote for the day, the library, share as an image |
| Reminders | sage | say-it-plainly input with a preview, missed, coming up |

Today and Focus follow the Paper & sage drawings line for line: their order, their sections and
their density come from the drawing, not from the theme. The other four rooms have no drawing in
the mock, so they keep their own arrangement on the same paper, type, radii and easing. The mock's
third phone — projects, tags, subtasks, recurrence and habits — is labelled *next, not built yet*
on its own page, and is now built: the project card, the tag row that filters, the indented
subtasks, the repeat glyph, the week's dots and the anniversary row all come from that drawing.

Screenshots of all of them, rendered by `:screenshots` from the real composables, are in
`screenshots/` and `docs/screenshots/`.
