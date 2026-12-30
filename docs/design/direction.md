# Design direction

Agreed with Cata on 2026-12-28; the house was brought back in line with the mockup and the bathroom and the hall were added on 2026-12-29. The `ui-design` skill says how to apply it. Change it with Cata, not in a screen.
Mockups: [six directions](https://claude.ai/artifact/D8AvEGq4uzP6rWJugLzTM6), then
[G2, the clean dollhouse, refined](https://claude.ai/artifact/RNyDs2PQm7ByuWnsiRGHhC), and for the bowel tracker
[the bathroom](https://claude.ai/artifact/Je3p6rcKs4n1AQQCwyXi88) and for leaving home [the hall](https://claude.ai/artifact/GgGt8LteuHFGYDbAFQjnCC) (all private to Cata). The chosen screens are copied here, because a
description loses details: [home.png](home.png) is how the house looks, [bathroom/](bathroom/README.md) and [hall/](hall/README.md) how every screen of those rooms looks, with
what was decided about them, and this page only adds what a picture can't say.

## Subject

- **What:** a private, offline toolkit for everyday things (bathroom visits, meals, money, leaving home).
- **Who:** one person, often one-handed, sometimes with someone looking over their shoulder.
- **Main job of the home screen:** get into the right addon with one tap.
- **Metaphor:** your home. The app is a house seen cut open; each addon is a room; more addons add floors.

## Principles

1. **A room keeps its colour.** The colour of a room on Home is the colour of every screen inside that addon.
2. **The house is quiet.** It may show that something was done today (a tick, a lit window), never a value,
   a rating or an amount.
3. **Flat and calm.** Soft fills, no outlines, no gradients, no shadows on rooms. One illustration per screen.
4. **Colour is never the only clue.** A room always has its name and an icon or furniture.

## Colours

Shared by every screen:

| Name | Use | Light | Dark |
| --- | --- | --- | --- |
| Paper | screen background | `#F4F1EA` | `#141A20` |
| Surface | cards, bottom bar | `#FFFFFF` | `#1E262E` |
| Ink | text | `#24303A` | `#E9E6DE` |
| Muted | secondary text | `#55626C` | `#A7B2BC` |
| On accent | text on an accent button | `#FFFFFF` | `#141A20` |

Room colours. **Tint** fills the room and the addon's header; **accent** colours its buttons, selections and marks.

| Room colour | Used by | Tint, light | Accent, light | Tint, dark | Accent, dark |
| --- | --- | --- | --- | --- | --- |
| Slate | the app itself (Home, Addons, Settings) | `#E4E9ED` | `#3D5468` | `#25313C` | `#A9C3DA` |
| Teal | Bowel tracker (bathroom) | `#D3E6E6` | `#2F6B6E` | `#1E3B3D` | `#8FCFD1` |
| Lilac | Accounting (study) | `#E3DDEF` | `#5C4A85` | `#2E2843` | `#C3B2EC` |
| Amber | Meals (kitchen) | `#F6E3BC` | `#805209` | `#3F3117` | `#EBC374` |
| Sage | Leaving home (hall) | `#D9E5CC` | `#3F6336` | `#263420` | `#B2D19F` |
| Clay | free | `#F1D9D2` | `#99432F` | `#402822` | `#EDAA98` |
| Sky | free | `#DCE3F0` | `#3A5488` | `#222E47` | `#AFC2EE` |

Checked 2026-12-28 (WCAG contrast): ink on every tint, accent on paper, surface and its own tint, muted on paper
and surface, and "on accent" on every accent are all at least 4.5:1, light and dark.

## How a room colour is applied

- An addon **names** one room colour; it defines no colours of its own (`Addon.roomColor`, in the
  [000 plan](../specs/000-addon-platform/plan.md)). Only an addon that is drawn as a room has a table of drawing colours on this page, as
  the bathroom and the hall do. They colour the drawing and the few texts that are part of it (words on the paper, on a
  shelf or on a rarity colour), never buttons, cards or ordinary text.
- `core/ui` turns that name into a Material 3 colour scheme: `primary` = accent, `primaryContainer` = tint.
  The shell wraps the addon's screens in it, so screens keep using theme tokens only.
- Two added addons may share a colour once the free ones run out.
- The furniture is the exception: it has its own colours (below), the same in every room, light and dark.
- Dynamic (wallpaper) colour is off: it would break principle 1.

## The house

[home.png](home.png) is the reference; `core/ui` holds its colours (`HouseColors`). From top to bottom:

- **Roof:** a slate mansard with rounded tiles, a dark ridge and eaves that reach past the walls, a flag, a brick chimney and
  two dormer windows. The left window is lit, always: it is decoration and says nothing about the addons.
- **Walls:** warm beige, 6 dp around the rooms and 18 dp between floors. No lines between floors.
- **Rooms:** 150 dp high, more if the text needs it. The two rooms of a floor differ in width: small and large on the ground
  floor (42 : 58), large and small above it (62 : 38). With text larger than normal they are equal, so that names fit.
- **In a room:** name and room name at the top left, the tick at the top right in the house's slate (beside the room name where the
  name needs the width), a wooden floor along the
  bottom, and furniture standing on it.
- **A free place** is a dashed outline on a lighter wall. Without any addon the ground floor is one such place.
- **Ground:** grass as wide as the screen with a bush at each side. It touches the bottom bar, whose Add button reaches over it.
- On a wide screen the house stays 480 dp wide, in the middle.

| Part | Light | Dark |
| --- | --- | --- |
| Roof, tile edges, trim | `#3D5468`, `#56708A`, `#2F4254` | `#34495C`, `#486077`, `#4F687F` |
| Chimney, its joints | `#B96A55`, `#A0563F` | `#8A4E3F`, `#6E3B2E` |
| Window frame, lit, dark | `#F4F1EA`, `#F4C86A`, `#9FB3C2` | `#C9C2B4`, `#F4C86A`, `#3F5568` |
| Wall, under the eaves | `#E4D9C6`, `#C9C2B4` | `#3B362E`, `#2A2620` |
| Wooden floor | `#C7A785` | `#7A6149` |
| Free place, its outline | `#EEE9DD`, `#9A917E` | `#26231E`, `#8C8370` |
| Grass, bush | `#8FAE84`, `#6F9567` | `#34492F`, `#46613F` |

There was no mockup of the house at night; Claude chose the dark column. Ink and muted on a free place are at least 4.5:1.

**Furniture** (`Addon.roomArt`, drawn by each addon): up to 112 × 72 dp, standing on the lower edge of the drawing, flat shapes
without outlines, only in these colours: white `#FFFFFF`, metal `#6D7C86`, light wood `#B58A64`, dark wood `#8A5A3B`,
red `#C4604E`, lamp yellow `#F4C86A`, blue `#4F7690`, leaf `#5F8761`, clay pot `#A8664A`. The five rooms in home.png are the
examples: bath and toilet, desk and lamp, cooker and table, plant and door, bed and lamp.

## The bathroom

The bowel tracker is one room drawn large (spec 001). The [approved mockups](bathroom/README.md) are the reference for every screen, with the list of what
Cata decided and what was dropped. Exact sizes are in `bathroom/screens/*.html`.

- **The room** is the addon's start screen: tint wall above, tiles below, wooden floor, and the big toilet on the left with the duck sitting
  on its seat. The duck and the roll are the two things to look at, so nothing else moves or talks.
- **The roll** is the rating, always from the front ([ratings.png](bathroom/ratings.png)). Six sizes for the full points, one ring per full
  point. A half point is as large as the full point below it and has half a torn sheet hanging off, so it stands out without being wider. A full roll
  has its paper folded to a point, like in a hotel. On the form the shape of a full roll stays visible behind it; in lists it stands on a tint tile,
  because white paper doesn't show on a white row. The number is written next to it or below it, except on the small card in the room.
- **The duck** speaks in one bubble that points at it. It turns to the wall below 1.5, looks unimpressed below 3 and happy at 5. Costumes are
  drawn over the same body, so every duck sits in the same place and turns the same way.
- **The entry list** is one long strip of paper with a tear line between entries.
- **Trophies** stand in a cabinet of wooden shelves with their name on the edge; **ducks** swim in a bath. [all-trophies.png](bathroom/all-trophies.png)
  and [all-ducks.png](bathroom/all-ducks.png) have all of them, and [bathroom/art/](bathroom/art/) the drawings as SVG files. What isn't found yet is an
  outline in one flat colour.
- **The stats** hang on the same tiles: tabs are towels on a rail, company time is a receipt, and every chart is made of rolls, paper, ducks or food. Numbers are always written out too.
- **The staff** are three more ducks that can't be unlocked: the waiter asks what came out, the accountant counts the pay, the judge ranks the places. Each has
  one bubble on its screen.
- **Finding something** is the one loud screen: accent background, slow rays, one large drawing. The rays stand still when the phone is set to reduce motion.
- On a wide screen the drawing stays 480 dp wide, in the middle, like the house.
- The addon's own screens may be drawn like this; Home and Today keep showing only the room and the tick.

| Part | Light | Dark |
| --- | --- | --- |
| Tiles, grout, line above them | `#C3DBDB`, `#B1CECE`, `#FFFFFF` | `#24474A`, `#1A3436`, `#3B6669` |
| Toilet, paper | `#FFFFFF` | `#DCE4E4` |
| Their shaded side, seat | `#E4E9ED`, `#C9D3D8` | `#C3CED1`, `#A9B7BC` |
| Rings on the roll, a full roll behind it | `#8FAFB1`, `#BAD5D6` | `#6E9295`, `#2C5558` |
| Roll in a list: paper, dashed circle | `#6FA5A8`, `#8FB0B3` | `#8FCFD1`, `#5E8386` |
| Tube, its hole | `#B58A64`, `#6E4A2F` | the same |
| Duck, wing, beak, eye | `#F4C86A`, `#E5B24C`, `#C4604E`, `#24303A` | the same |
| Mirror glass, its frame and the roll holder | `#B9CDD6`, `#6D7C86` | `#3F5568`, `#6D7C86` |
| Wooden floor | `#C7A785` | `#7A6149` |
| Cabinet inside, its frame, shelves | `#C6D6DD`, `#6D7C86`, `#8A5A3B` | `#3F5568`, `#6D7C86`, `#8A5A3B` |
| Bath water | `#8DBBD3` | `#3E6478` |
| Calendar tile with 0, 1, 2, 3 or more | `#FFFFFF`, `#A9CDCD`, `#7DB0B2`, `#24575A` | `#1E262E`, `#2C5558`, `#4A8083`, `#8FCFD1` |
| Tiers S, A, B, C, D, F | `#EFA08F`, `#F4C86A`, `#F0E28A`, `#B7D3A4`, `#A9C6E0`, `#C9BCE6` | the same |
| Box with what was earned | `#F6E3BC` | `#3F3117` |
| Outline of what isn't found yet | black, 21% | white, 28% |
| Common, Rare, Epic, Legendary, Cursed | `#A9BFC8`, `#7FB0D0`, `#BBA5E3`, `#3D5468`, `#9CC08D` | the same |

Text on the paper keeps the light accent `#2F6B6E` in the dark theme too, because the paper stays light. Text on a rarity or a tier colour is the light ink, and white on Legendary.
Text on a calendar tile is ink, on the darkest one white in the light theme and `#141A20` in the dark one. Trophies and
ducks start from the furniture colours above and add their own; each is one drawing, the same in light and dark. There was no mockup of the bathroom at night; Claude chose the dark column, and task 001 T8 shows it to Cata.

Colours that aren't in the table (the towel, the floor's lines, a single trophy) are in the mockup's HTML or SVG file and are the same in light and dark.

## The hall

Leaving home is one room drawn large too (spec 004). The [approved mockups](hall/README.md) are the reference for every screen, with the list of what Cata
decided and what was dropped. Exact sizes are in `hall/screens/*.html`.

- **The hall** is the addon's start screen: tint wall, panelling, wooden floor and the front door. Every thing in it does something: keys on a rack are
  the lists, the clock is the reminder, the sign on the door starts a check, the table has what to take, the frame holds the last stamps.
- **The house front** on top of the check always has five windows. They light up with the share that is done, and the fifth only when everything is ticked.
- **The key** at the bottom is dragged into the lock to leave. It is the only gesture in the addon that has no button, and screen readers get an action for it.
- **Ticked** is green with a tick, **skipped** is yellow with an exclamation mark, on the whole row. The picture of a ticked thing changes: the oven goes dark, the window shuts.
- **The stamp** is the one loud screen: accent background and one large stamp. Earlier checks are a sheet of stamps, each a little crooked.
- It is calm, not funny: no jokes, no red warnings for things left unchecked, no streaks, no count of how often the user looked. Checking again and again
  [makes people less sure](https://www.treatmyocd.com/blog/why-repeated-checking-makes-you-less-sure), so after leaving there is one clear answer.
- On a wide screen the drawings stay 390 dp wide, in the middle.

| Part | Light | Dark |
| --- | --- | --- |
| Wall panels, their lines | `#C6D6B4`, `#B3C79E` | `#2E3D27`, `#3C4F33` |
| Wooden floor, its lines | `#C7A785`, `#B99775` | `#7A6149`, `#6B543E` |
| Door, its lower panel and the bar with the key | `#4F7690`, `#426479` | `#34566B`, `#2A4656` |
| The track of the key | `#35536A` | `#2A3B4A` |
| Key, lock, lit window | `#F4C86A` | the same |
| Window that isn't lit | `#6C8294` | `#3F5568` |
| House front and roof | as the house on Home | as the house on Home |
| Row that is ticked, its picture's tile | `#E6EEDC`, `#D3E0C5` | `#2E3D27`, `#3C4F33` |
| Row that is skipped, its picture's tile, its text | `#FBEBC4`, `#F4DBA0`, `#6B4507` | `#3F3117`, `#57441F`, `#EBC374` |
| Circle of a skipped row, the mark in it | `#F4C86A`, `#24303A` | the same |
| Chest of the collection, its drawers | `#8A5A3B`, `#B58A64` | the same |
| Clock and picture frame | `#8A5A3B`, `#FFFFFF` | `#8A5A3B`, `#DCE4E4` |
| Door frame, skirting | `#FFFFFF` | `#DCE4E4` |
| Card in the picture frame, strings of the sign | `#F4F1EA` | `#DCE4E4` |
| Dashed key of a new list | `#4B5862` | `#9FB3C2` |
| Tile behind a picture, and behind one that is chosen already | `#E6EEDC`, `#D3E0C5` | `#94A889`, `#7F9573` |
| The thermostat dial: ring, knob | `#C9D3D8`, `#4F7690` | `#3F5568`, `#4F7690` |

Text on these colours is at least 4.5:1, light and dark (checked 2026-12-29). Pictures of the collection and stamps start from the furniture colours above and add their own; each is
one drawing, the same in light and dark. There was no mockup of the hall at night; Claude chose the dark column, and the task that builds the hall shows it to Cata.

## Humour

Only the bowel tracker is funny, and only inside its own screens (spec 001). For someone who grew up on the internet, it has to be:

- **Deadpan.** The duck is unimpressed and says it in one short sentence. No exclamation marks, no emoji, no "oops", no puns on every noun.
- **Rare.** One joke per screen. Buttons, labels and titles say what they do; "Flush and save" still says save.
- **Never where it hurts.** Errors, deleting, the location texts and the medical note are plain.
- **Never pushy.** No streaks, no goals, no reminders to go, no praise for going more, and nothing about weight or health. The calendar and the stats
  count what was logged and leave it at that: Cata asked for them. Ducks for the total number of
  entries are fine: Cata asked for them, and they can't be lost by going less.
- **Private.** Home, Today, the export screens and anything another person may see stay neutral.

## Type

One typeface: **Outfit** (SIL Open Font License 1.1, bundled as a Compose resource, weights 400, 500, 600, 700;
[ADR-0025](../decisions/adr/0025-bundle-outfit-font.md)).

| Style | Size / weight | Use |
| --- | --- | --- |
| Title | 28 / 600 | screen and room names |
| Section | 20 / 600 | headings inside a screen |
| Body | 16 / 400 | text, rows (700 for the row's first line) |
| Label | 14 / 500 | buttons use 18 / 600 |
| Small | 13 / 400 | secondary lines |

Sizes are `sp` and must survive 200% font scale: rooms grow downwards and the house scrolls.

## Shape and space

- Corners: room 8, row or card 14, button 16, bottom sheet 28 (dp).
- Spacing steps: 4, 8, 12, 16, 20, 24. Screen edge 20. Touch targets at least 48 dp.
- The Add button is raised: it reaches 18 dp above the bottom bar, with a ring of paper around it.

## Shown in the mockups, not specified

The house, the menu, the bottom bar, Today and quick add are in [spec 000](../specs/000-addon-platform/spec.md).
These are not, so nobody builds them: calendar and patterns tabs for the whole app (the bowel tracker has its own calendar), the zoomed-out whole-house view, adding empty or
named floors, and choosing what the bottom bar or quick add holds. On what the
app does, the spec wins over a mockup. On how it looks, the mockup wins: where a screen has to differ, tell Cata and write the
reason here.

Home differs from home.png in this: the title is 28 as on every screen (26 in the mockup), and a free room names its floor as the
menu does ("Floor 2", not "Attic floor").
