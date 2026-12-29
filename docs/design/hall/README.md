# The hall: approved mockups and decisions

Cata approved these screens on 29 December 2026, after one round of changes. They are what the leaving-home addon (spec 004) has to look like.
**Build them as drawn.** Where a screen and its mockup differ, the mockup wins; where a mockup and the wording in the
[spec](../../specs/004-leaving-home/spec.md) differ, the spec wins for text and behaviour. If something can't be built as drawn, don't choose
a replacement alone: show Cata the mockup and the screen side by side.

![All screens](overview.png)

## Files

| File | What it is |
| --- | --- |
| `overview.png` | all screens on one page |
| `screens/*.png` | one screen each, 390 × 844 dp at double size. A name with `-full` is the whole page without scrolling |
| `screens/*.html` | the same screen as a plain page with no scripts. One px is one dp: read sizes, positions, corners, colours and text sizes here |
| `all-stamps.png` | the 24 stamps |
| `built.png` | the drawings as the app paints them, light and dark (004 T2). Not a mockup: the screens stay what to build from |
| `art/item_*.svg` | the pictures of the collection, 64 × 64. `_before` is how it looks until it is ticked, `_ready` how it looks after; one without either is the same in both |
| `art/stamp_*.svg` | the stamps without their paper edge, 80 × 96 |

What has no file in `art/` (key rack, clock, door, table, house front, key and lock, the edge and the postmark of a stamp, the symbols) is an inline SVG in the HTML of its screen.
The mockups were made on [a canvas](https://claude.ai/artifact/GgGt8LteuHFGYDbAFQjnCC) that only Cata can open; the files here are the ones to build from.

## The screens

AC numbers are those of the spec.

| Mockup | Screen | ACs | What must not get lost |
| --- | --- | --- | --- |
| `hall` | The hall | AC-1 to AC-7 | keys on a rack are the lists, the wall clock is the reminder, the sign on the door starts a check, the table by the door holds what to take, the frame with stamps opens the earlier checks |
| `check`, `check-half`, `check-full` | The check | AC-37 to AC-42, AC-48 | the house with five windows on top and the key at the bottom are fixed, the list scrolls between them; a ticked picture changes: the oven goes dark, the window shuts |
| `check-skipped` | Something skipped | AC-45, AC-48 | the whole row is yellow, with an exclamation mark in a yellow circle; the last window stays dark |
| `check-someone-home` | Someone stays home, and what to take | AC-50, AC-37 | take items are tiles and not rows; they are pale until they are tapped |
| `check-all-ready` | The key on its way to the lock | AC-53 to AC-55 | the key follows the finger and turns in the lock |
| `check-leave-unchecked` | Leaving with things unchecked | AC-56 | going back is the green button |
| `item-sheet` | More about one item | AC-44 to AC-46 | |
| `camera-photo`, `camera-clip` | The camera | AC-69 to AC-73 | |
| `stamp` | The stamp of the day | AC-58 | the one loud screen: accent background, one large stamp with the postmark of the day |
| `summary` | After leaving | AC-60, AC-61 | the answer is the largest text; the hall behind it is dark |
| `list` | One list | AC-9 to AC-12 | |
| `collection`, `collection-full`, `collection-take` | The collection | AC-19 to AC-21 | a wooden chest with one drawer per group |
| `take` | What to take | AC-35 | every time and only today are apart |
| `item-new`, `item-temperature`, `item-temperature-full` | The item form | AC-23 to AC-31 | the dial shows one temperature only: the one to set |
| `reminder`, `reminder-full` | The reminder | AC-81 to AC-85 | the wedge on the clock is the time between the reminder and leaving |
| `reminder-exact` | Exact or late | AC-97 | |
| `notification` | On the lock screen | AC-87 | nothing but the title and three buttons; Android draws it |
| `history` | Earlier checks | AC-63, AC-64 | stamps on a sheet, each a little crooked |
| `settings` | Settings | AC-103, AC-104 | |

## Decided by Cata

1. A collection of ready-made things, and own ones with a name, a picture and a state; a reminder; photos or short clips as proof.
2. The check is **a list** where everything is visible at once (version A). Cata's comments were all about that one.
3. **No "it was still on" button.**
4. The thermostat shows **only the temperature to set**, never the present one.
5. **24 stamps.**
6. **Things to take with me** (wallet, phone, keys and so on) are a part of their own.
7. **Always five windows** that light up with the share that is done: one is up to 20%, four are 80%. Never one window per item.
8. **Leaving is a slide**: the key is dragged into the lock.
9. **Skipped is a yellow warning**, never the green tick.

## Tried and dropped

Don't bring these back: one window per item, windows that go dark one by one, a dial with the present temperature, "it was still on" and the list of good catches, keys as an
item to check. Doing a check one thing at a time (version B) was drawn and not picked.

## Decided by Claude, Cata can change them

All names and texts; which things are in the collection and in the starter lists; what the stamps show; that a skipped item keeps the fifth window dark; that each
list has its own things to take; the dark colours. The spec lists the ones about behaviour under Decisions.

## Where the app may differ from the pictures

- **The sign** also names the list when there are two or more (AC-4).
- **The list screen** has a button that starts its check and a menu in the top bar (AC-9).
- **The house** has no list of rooms: headings in the check are the rooms the user gave the items.
- **Other sizes.** On a narrower phone or with larger text, things wrap and the screen scrolls (AC-127). On a wide one the drawings keep their 390 dp and stand in the middle.
- **The sheet about late reminders** says "an hour late or more", because Android gives no limit while it saves battery (AC-97).
- **An opened stamp** in the earlier checks says "11 of 12 checked", like every other screen (AC-64).
- **The table** opens the things to take of the next list, and that screen lets you pick another one.
- **Dates, times and items** in the pictures are examples.

## What has no mockup

The first start, empty lists and an empty history, the dialogs, the weekly form, the item form of something to take, choosing a room, the full-screen photo, a check that was never finished, an earlier
check with its delete button, error texts, and everything in the dark theme.
Build them from the same parts and [direction.md](../direction.md), and show Cata a picture in the pull request before it is merged.

## How to check a screen

Render the built screen at 390 × 844 dp with the same example data, put it next to its PNG, and put that picture in the pull request together with a list of
every difference, also the small ones. A page with a grid is also checked at 360 dp wide.
