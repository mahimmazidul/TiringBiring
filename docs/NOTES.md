# Writing things down, and reading a routine back

Two features that live on the edges of the app rather than in the bar: **Notes**, which you reach
from Today, and **Paste a list**, which sits on the Tasks board.

## Notes

Open Today, press the Notes card at the bottom of the page. The card carries the last line you wrote
today — or says that you have not written one — so you can tell at a glance whether you need to.

**A note is a line and an hour.** There is no title, no folder, no colour, no tag. The field at the
top of the screen writes a new line against today; the time is stamped when you press Add, in the
phone's own zone.

**Days stack, newest line first.** Today's lines come first, then Yesterday, then dates. Every line
shows its hour on the left in the fixed-width face, and the words beside it. A day header is only
drawn when there is something under it, and an empty screen says so rather than showing a blank card.

**Everything is editable, including the past.** Tap the words and the line becomes a field; Enter or
the tick saves, Escape or the cross puts it back. Nothing about an older day is locked — a note you
misremembered on Monday is still wrong on Thursday.

**The bin is per line, clearing is per scope.** The bin beside a line deletes that line and nothing
else. The menu in the header offers two different verbs:

| Verb | What it takes |
| --- | --- |
| Clear previous days | Every line written before today. Today's are untouched. |
| Clear everything | Every line, today's included. |

Both ask first, and both name the number — *"This deletes 14 notes. There is no undo."* There is no
undo: a clear is a delete, not a hidden shelf you can pull things back off. Editing and single
deletes have no undo either, for the same reason the app has never had one anywhere else.

Notes are part of the export file (backup version 4). Importing a file from an older version works;
it simply contains no notes.

## Paste a list

The Tasks board has two quiet pills under the header: **Select**, and **Paste a list**. Pasting is
offered even when the board is empty, because a term's worth of papers is exactly what you want to
add when there is nothing there yet.

Paste a routine into the box. Every line is read as it is typed and shown back to you as a row —
subject, day, hour — with a box to leave that row out. **Nothing is written until you press Add**,
which is the point of the preview: a photographed or copied table wraps and misaligns, so the app
shows you what it understood and lets you fix the text before the board fills up with rubbish.

### What the sheet turns into

Each included row becomes one task, due at the hour on its line, at `Priority.P2`:

| Pasted line | Task |
| --- | --- |
| `12/01/2027  Physics 1st Paper  10:00 AM` | *Physics 1st Paper*, due 12 Jan 2027 10:00, reminder 09:00 |
| `১৮ জানুয়ারি ২০২৭  রসায়ন ১ম পত্র  দুপুর ২টা` | *রসায়ন ১ম পত্র*, due 18 Jan 14:00, reminder 13:00 |
| `18 Jan  Chemistry` | *Chemistry*, due 18 Jan 09:00, no reminder for a time that is not real |

The reminder is one hour before the paper and is created only when that moment is still in the
future: a paper whose hour has already gone by is added as a task and simply gets no reminder for a
time that has passed.

### What it reads

Dates: `12/01/2027`, `20-01-2027`, `12.1.27`, `18 Jan 2027`, `January 24, 2027`, `১২/০১/২০২৭`,
`১৮ জানুয়ারি ২০২৭`. Day-first, because that is what a routine prints — `12/01` is the twelfth of
January, not the first of December. A missing year is the current one, or next year when today is in
December.

Hours: `10:00 AM`, `2:00pm`, `10.30`, `সকাল ১০টা`, `দুপুর ২টা`. A bare hour of seven or less with no
am/pm is read as the afternoon, which is what a school routine means by "2".

Subjects: whatever is left on the line once the date, the weekday and the clock are cut out, so
`Tuesday` and a stray `Page 1 of 2` do not end up in the task title.

**Lines with no date are dropped.** That is what makes the feature usable on a real sheet: the
header, the centre code, the page numbers and the "continued on next page" break all fall out by
themselves.

### Why a paste box and not a camera

No on-device text recogniser reads Bengali. ML Kit's recogniser covers Latin, Chinese, Devanagari,
Japanese and Korean — Devanagari is not Bengali, and a Bengali routine is the common case here. A
photographed table is also the worst possible input even where recognition works: columns wrap, rows
merge, and the columns are usually the only thing telling the subject apart from the date. Pasting
what you already have on screen skips both problems and works in both languages.

The parser is `core/domain/.../routine/ExamRoutineParser.kt`, covered by
`ExamRoutineParserTest.kt`. `/home/user/prototype/parser_mirror.py` is a line-faithful Python mirror
used to check the same fixtures outside the build.
