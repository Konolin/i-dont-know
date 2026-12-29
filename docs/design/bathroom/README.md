# The bathroom: approved mockups and decisions

Cata approved these screens on 29 December 2026, the bathroom first and then the stats, the settings and the poop types. They are what the bowel tracker (spec 001) has to look like.
**Build them as drawn.** Where a screen and its mockup differ, the mockup wins; where a mockup and the wording in the
[spec](../../specs/001-bowel-tracker/spec.md) differ, the spec wins for text and behaviour. If something can't be built as drawn, don't choose
a replacement alone: show Cata the mockup and the screen side by side.

![All screens](overview.png)

## Files

| File | What it is |
| --- | --- |
| `overview.png` | all screens on one page |
| `screens/*.png` | one screen each, 390 × 844 dp at double size: compare the built screen with this. A name with `-full` is the whole page without scrolling; `stats-tier-list-not-ranked` is scrolled to the end |
| `screens/*.html` | the same screen as a plain page with no scripts. One px is one dp: read sizes, positions, corners, colours and text sizes here |
| `ratings.png` | the roll at all eleven ratings, large and in the list, with the duck's line for each |
| `duck-lines.png` | what the duck says for every kind and every pair |
| `all-trophies.png`, `all-ducks.png` | every trophy and every duck with its name, text and condition |
| `art/*.svg` | the drawings: 18 trophies (64 × 64), 24 ducks (one common frame, eyes in the group `eyes`), three staff ducks (`staff_*`), the seven types (`type_*`), the toilet, the door and the gear |

What has no file in `art/` (shelf, mirror, towel, spare rolls, roll holder, cabinet, bath, rays) is an inline SVG or a box in the HTML of its screen.
The mockups were made on [a canvas](https://claude.ai/artifact/Je3p6rcKs4n1AQQCwyXi88) that only Cata can open; the files here are the ones to build from.

## Which screen belongs to which task

| Mockup | Screen | ACs | Task | What must not get lost |
| --- | --- | --- | --- | --- |
| `room` | The room | AC-54 to AC-59, AC-73, AC-96, AC-102 | T8, gear T12, mirror T13, shelf T9 | the big toilet on the left with the duck on its seat; the wall roll hanging over the tile line with its paper as the way to add; mirror with "Stats" on it, gear, shelf, towel, three spare rolls, wooden floor; the latest entry as a card on the floor |
| `room-after-saving` | The room, just after an entry | AC-59 | T8 | the duck's line is about the entry just saved |
| `room-another-duck` | The room with another duck | AC-59, AC-80 | T10 | a costume never moves the duck: same body, same seat |
| `form-good`, `form-bad`, `form-kinds` | Entry form | AC-12 to AC-22, AC-62, AC-70, AC-71, AC-91 | T19 (the duck), T5, then T11, T12, T18 | the drawing on top and one wide save button at the bottom, both fixed; between them rating, kinds, what came out, where, minutes, time and notes; the pale shape of a full roll behind the roll; the duck turned to the wall at a low rating |
| `form-full-at-work` | Entry form, scrolled out, at Work | AC-83 to AC-88, AC-94 | T11, place T12, earned T18 | the ducks queue towards the door; what was earned in a yellow box of its own; "New place" as the last, dashed chip |
| `form-what-came-out` | What came out | AC-89, AC-90 | T11 | a popover with an arrow to its button over the dimmed form, the waiter standing on its edge, a drawing for every type |
| `detail` | One entry | AC-7 to AC-11, AC-61, AC-84 | T4, T11, T18 | a torn sheet of paper with the duck and the roll on top; Edit and Delete below it |
| `settings`, `settings-full` | Settings of the bathroom | AC-96 to AC-99, AC-107 | T12, pay T18 | the accountant on the edge of the first card; the pay for a minute in a yellow box; that a change counts for new entries only |
| `stats-calendar`, `stats-calendar-full` | Stats, Calendar | AC-102 to AC-105 | T13 | tabs as towels on a rail; tiles that get darker with the number; below it every number as rolls, paper, ducks or food |
| `stats-company-time`, `stats-company-time-full` | Stats, Company time | AC-106, AC-109 to AC-111 | T14 | a receipt that hangs from the wall, torn at the bottom; no button for the pay, only the sentence |
| `stats-tier-list`, `stats-tier-list-not-ranked` | Stats, Tier list | AC-112, AC-113 | T15 | the judge above the list; a duck for each place whose face, or back, says how it was |
| `entries` | All entries | AC-1, AC-2, AC-6, AC-47 | T4 | one strip of paper hanging from a holder, tear lines between entries, the roll from the front on a tint tile with its number below |
| `trophies`, `trophies-locked` | Trophies | AC-64 to AC-67 | T9, drawings T16 | a cabinet with wooden shelves, three to a shelf, names on the shelf's edge, a base in the colour of the rarity; the card at the bottom |
| `ducks`, `ducks-locked` | Ducks | AC-76 to AC-79 | T10, drawings T17 | a bath full of water, three ducks to a row, in the middle of the screen; the picked one stands in a pale circle |
| `found-trophy` | A trophy was found | AC-74 | T9, its duck T10 | accent background with rays, one large drawing on its shelf, the rarity as a small label; the new duck sits beside it |
| `found-duck` | A duck moved in | AC-75 | T10 | the same screen with the duck in a small bath and two buttons |

## Decided by Cata

1. The addon is **one bathroom**, seen from the front. Its first screen is the room itself, not a list.
2. **No bath tub in the room.** The toilet is big and **the duck sits on the toilet**.
3. **Pulling the toilet paper adds an entry.** There is no Add button in the room or the list.
4. **A toilet roll is the rating, not stars.** 5 is a full roll and 0 an empty tube.
5. **Every rating has to be recognisable without its number.** One ring per full point. A half point shows half a torn sheet and is no wider than the
   full point below it. A 5 is not much larger than a 4 and has its paper folded to a point, like in a hotel.
6. **Always the roll from the front, in lists too.** Never the round side on its own.
7. **Kinds to tap**: easy, hard, long and more of that sort.
8. **The duck answers the combination of kinds**, not only the last tap: every pair has its own line.
9. **Trophies and ducks are two separate collections.** Trophies are detailed drawings with a rarity, not plain badges.
10. **Tapping the duck in the room opens the ducks.** Ducks are unlocked by trophies and by the number of entries, and the user picks which one sits on the toilet.
11. **Drawings stand in the middle of the screen.** A page of ducks or trophies that sits to one side is a bug.
12. **The whole mirror in the room opens the stats**, and the stats have **three tabs: Calendar, Company time, Tier list**. The calendar shows how many entries each day has.
13. **A gear in the room opens every setting, the pay included.** Company time only says that the pay is changed in Settings.
14. **The minutes are estimated** when logging, and at work the app says what they cost: any currency, pay per hour, or per month with the hours worked in a day.
15. **A changed pay counts for new entries only.** What was logged before keeps its pay and its amounts.
16. **What came out is optional** and picked in a popover that a button on the entry form opens.
17. **A tier list of the places**, and other numbers. All of it with ducks wherever one fits.
18. The humour is for someone of 20 to 25 who grew up on the internet: funny, never cringe ([direction.md](../direction.md) → Humour).

## Tried and dropped

Don't bring these back: a bath tub in the room, stars, the roll seen from its round side in lists, a much larger roll for 5, halves that only differ by a
little size, plain round trophy badges, ducks instead of trophies.
Drawn but not chosen for now: the stats as a shampoo label and a yearly recap.

## Decided by Claude, Cata can change them

The kinds beyond easy, hard and long; all names and lines; the condition and rarity of each trophy and which duck comes with it; the entry numbers 10, 25, 50, 100 and 250;
trophies and ducks follow the entries that exist, so deleting an entry can take one away (AC-68); the dark colours.
In the stats: the user's own places; the minutes each kind stands for (AC-86) and that the guess can be switched off; 5 days a week and 52 weeks a year (AC-98); 3 visits
before a place is ranked and the limits of the tiers (AC-112); one sum for each currency, never converted (AC-110); an entry that becomes Work when it is edited gets the pay of that moment (AC-100);
which other numbers are shown and the film, roll and duck comparisons (AC-105); the food names of the types.

## Where the app may differ from the pictures

- **Location.** The round pin on the form is Android's own "Use precise location" button on a line of its own, because Google Play requires it (ADR-0018).
- **The card on the trophies, ducks and tier list screens** stands below the scrolling part instead of floating over it, so it never covers something to tap.
- **Other sizes.** On a narrower phone or with larger text, things wrap and the screen scrolls (AC-60). On a wide one the drawing keeps its 480 dp in the middle.
- **Dates, times and entries** in the pictures are examples.

## What has no mockup

Editing, the form before a rating is picked, the room, the list and each stats tab without entries, the pay per hour, the list of currencies, the dialogs (a place, deleting, discarding),
error texts and everything in the dark theme.
Build them from the same parts and [direction.md](../direction.md), and show Cata a picture in the pull request before it is merged.

## How to check a screen

Render the built screen at 390 × 844 dp with the same example data, put it next to its PNG, and put that picture in the pull request together with a list of
every difference, also the small ones. A page with a grid is also checked at 360 dp wide.
