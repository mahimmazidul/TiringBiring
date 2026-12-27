> **Superseded.** This describes the previous identity (moss, Plus Jakarta Sans, Lora).
> The app now wears the paper-and-ink design in [DESIGN.md](DESIGN.md); this file is kept
> only as the record of what the earlier upload asked for.

# Kindred design port — source of truth

Captured from the uploaded web edition (`life-companion-app-development.zip`, Next.js + Postgres,
"Kindred"). This document is stack-neutral on purpose: it is the reference for porting the design
into either Compose or Flutter, so the work does not have to be redone if the stack changes.

The web edition is a **design reference and feature checklist**, not a build target: it needs a
server and Postgres, and it explicitly does not implement exact alarms, WorkManager, widgets or
no-proprietary-SDK packaging.

## 1. Palette

Mossy, low-contrast, warm-neutral. Two complete sets; the app ships both plus a system option.

| token | dark | light | use |
|---|---|---|---|
| `bg` | `#1a1e1b` | `#f4f3eb` | window background |
| `sidebar` | `#141815` | `#eeeee4` | rail / bottom bar |
| `panel` | `#222723` | `#fcfcf6` | cards, sheets |
| `panel-raised` | `#2a3029` | `#eeeee4` | raised surfaces, chips |
| `panel-hover` | `#2a3029` | `#f0f0e5` | hover / pressed |
| `border` | `#343b32` | `#dedfd1` | 1px hairlines |
| `border-subtle` | `#2e352c` | `#e7e7dc` | dividers |
| `text` | `#efefe7` | `#30392d` | primary ink |
| `muted` | `#9ba394` | `#79816e` | secondary ink |
| `accent` | `#e8e6b7` | `#d6dba7` | primary action, highlights |
| `accent-dark` | `#303627` | `#34412b` | ink on accent |
| `sage` | `#b4c69c` | `#71835d` | success, growth |
| `amber` | `#d4b28b` | `#a47c49` | warnings, focus |
| `lavender` | `#c5b7d1` | `#8d789c` | people / social |
| `danger` | `#d49a86` | `#b76f57` | destructive |
| `ring-track` | `#394134` | `#e2e5d5` | progress-ring track |

## 2. Type

- Body: **Plus Jakarta Sans** (variable), base size 13px, weight 400, letter-spacing −0.18px.
- Display: **Lora** (variable serif), weight 450, letter-spacing −0.4 … −1.0px; used for page titles,
  quotes, card headings, timer digits.
- Numerals and eyebrows are small (8–10px) and letter-spaced; UI text never exceeds 13px except
  display type.
- Both families are OFL and available from `google/fonts`, so they can be bundled as variable TTFs.

## 3. Shape, surface, depth

- Radii: inputs and small controls `7px`; panels `11px`; hero cards `13px`; dialogs `14px`.
- Depth comes from 1px hairline borders plus one surface step, **not** drop shadows. There is a
  soft ambient glow keyframe (`#dbe3ad` at ~4% alpha) used behind live/active elements.
- Cards sit on `panel`; anything interactive that lifts sits on `panel-raised`.

## 4. Layout and navigation

- Desktop: fixed 224px sidebar, page padding 36px, content max width ~1180px.
- Sidebar holds the brand mark, six destinations, a "garden" quote block, and a footer status.
- Destinations, in order: **Overview · Tasks & intentions · Focus room · My people ·
  A little inspiration · Reminders**, plus **Your preferences** (settings).
- Phone: sidebar collapses to a drawer/bottom bar; the same six destinations keep their order.
- Page padding becomes a 16–20px gutter; dashboard grid goes from three columns to one.

## 5. Screen inventory

| screen | blocks |
|---|---|
| Overview | greeting with sun illustration, date pill, quote card, daily-progress panel with ring, task panel with Today/Missed tabs, birthdays strip, running focus strip |
| Tasks & intentions | page intro, search/filter/sort row, grouped list with animated checks, nested steps, priority + tags + area, recurrence chips, drag handle, bulk action bar, undo toast |
| Focus room | large timer dial, profile list, session history bars, break-budget readout, start/pause/skip/reset controls |
| My people | person cards with avatar, relationship filter, reconnect list, person detail with facts, contact rows, interaction timeline, interaction form |
| A little inspiration | quote-of-day hero card, category filter chips, progressive library list, favourite toggle, share-as-image |
| Reminders | natural-language quick add, upcoming groups, missed section, snooze actions (10/30/60 min, next morning) |
| Your preferences | theme selector, per-channel notification toggles, timer defaults, quote time, contact cadence, data export/import, licences |
| Overlays | task editor, person editor, person detail, reminder editor, global search palette, notification inbox, journal, onboarding |

## 6. Component inventory

- `Button` — primary (accent fill, accent-dark ink), secondary (panel-raised), ghost (text only),
  danger (danger ink); all with a loading state.
- `IconButton` — 28–32px square, hairline border on hover only, always carries a label for a11y.
- `Avatar` — initials fallback, circular, deterministic hue from the name.
- `ProgressRing` — 120px, 7px stroke, `ring-track` background, accent sweep, slot for centre content.
- `AnimatedCheck` — path-drawn tick, spring, haptic on touch.
- `Toggle` — 12px knob in a pill track.
- `Dialog` — centred, 14px radius, max height `100dvh − 24px`, scrolls internally.
- `EmptyState` — icon, title, one line of copy, optional action.
- `PageIntro` / `SectionHeading` — eyebrow, display title, muted description, optional action link.
- `Confetti` — on completing the last intention of the day.
- `SaveHint` — "A little win, saved" vs "Everything is up to date".
- Tabs with count badges, toasts with an action slot, and a command-palette search.

## 7. Motion

- Enter/exit 240ms, micro-interactions 120–160ms, celebration 600–900ms; springs for anything
  dragged or checked.
- Transitions are fade + small translate (8–12px), never scale-heavy.
- Reduced-motion is respected: the web edition disables confetti and long animations.

## 8. Data parity

Seven tables map directly onto local tables:

| web table | holds |
|---|---|
| `kindred_tasks` | intentions, nested via parent id, priority, tags, area, recurrence, completion |
| `kindred_people` | name, relationship, photo, birthday, contact fields, facts |
| `kindred_interactions` | dated notes per person |
| `kindred_reminders` | title, due, recurrence, snooze state |
| `kindred_preferences` | theme, notification toggles, timer defaults, quote time, cadence |
| `kindred_focus_sessions` | phase, planned, actual, completion |
| `kindred_journal_entries` | quick-capture notes |

## 9. Bundled content

464 curated quotes across six categories — Motivation (185), Mindfulness (171), Love (47),
Stoicism (45), Discipline (11), Humor (5) — each with text, author, category. Portable as JSON and
imported into the local database on first run.

## 10. Porting notes

**Compose.** Palette replaces the current navy/amber tokens in `core/ui/theme`. Add a `sidebar`
role to the adaptive shell (already have compact/medium/expanded). `ProgressRing`, `AnimatedCheck`,
`Toggle`, `Dialog`, `EmptyState`, `PageIntro` map onto the existing component library with renamed
tokens and the 7/11/13/14dp radii.

**Flutter.** `ThemeData` + `ColorScheme` extensions for the 16 tokens, `google_fonts`-free bundled
variable TTFs, `NavigationRail` for the 224px sidebar collapsed to `NavigationBar` on phones, and a
`ThemeExtension` for `panel/raised/hairline`. Screens become six routed pages plus overlays.

Either way the six destinations, the component vocabulary and the palette are fixed by this
document; only the host stack changes.
