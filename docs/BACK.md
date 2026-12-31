# BACK.md — where the back gesture goes

Android's back gesture is the one control nobody is taught and everybody uses. This file is the map:
for every place in the app, what a back does there, and why. If the app and this table disagree, the
app is wrong — a table is easier to keep honest than a habit.

The rule underneath all of it: **back undoes the last thing that happened, not the last screen that
appeared.** A panel that opened closes; a mode that turned on turns off; only when nothing is open
does back leave the screen.

## The five primary screens

| you are on | back goes to | how |
|---|---|---|
| Today | out of the app — the system takes over, and a second back leaves it | Today is the start destination, so there is nothing beneath it |
| Tasks | Today | the tab switch pops to the start destination and keeps the tab's state |
| Focus | Today | as above |
| People | Today | as above |
| Quotes | Today | as above |
| Reminders | Today | as above |

A tab never lands you on another tab: back is not "the previous tab I visited", it is "out of this
room, into the hallway". That is also why the bottom bar keeps every tab's scroll position — walking
back in finds the list where you left it.

## The screens that sit on top of a tab

| you are on | back goes to |
|---|---|
| A task's detail | Tasks |
| A person's detail | People |
| Settings | Today |
| Licences | Settings |

## What a back closes first, before any of the above

| open thing | where | what back does |
|---|---|---|
| any sheet — add a task, edit a task, manage the board, pick a day, edit a person, a new habit | the screen that opened it | closes the sheet, stays where you were (`ModalBottomSheet` answers back itself) |
| the moment composer on a person | person detail | closes the composer and keeps the person open, so the half-typed note is not swallowed by leaving the screen |
| picking rows for a bulk action on Tasks | the task board | leaves picking mode and clears the picks (`TasksIntent.ClearSelection`) |
| the tag field, the search field | Tasks, Quotes | the field closes on its own dismiss; the screen stays |

## What back deliberately does *not* do

- **It does not warn about unsaved work in a sheet.** The sheets apply as you type: closing one is
  not a loss, so a confirmation dialog would be noise on the most-used path in the app.
- **It does not exit from a tab in one press.** Back from a tab returns to Today first; only Today
  leaves. Someone who taps Reminders, reads, and presses back should not find themselves on the home
  screen of their phone.
- **It does not undo a deletion.** That is what the undo bar is for, and the bar is one tap away for
  a few seconds — the same few seconds in which a mistaken back could otherwise eat the only copy.

## How this is kept true

Three of the rows above are code, not convention: the composer's `BackHandler` in
`PersonDetailScreen`, the selection `BackHandler` in `TasksScreen`, and every tab's `popUpTo` in
`AppScaffold`. The rest is the nav graph's default behaviour, which is why the graph is flat: one
destination deep, never two, so back can never need a third rule.
