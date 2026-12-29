# Design direction

Agreed with Cata on 2026-12-28; the house was brought back in line with the mockup on 2026-12-29. The `ui-design` skill says how to apply it. Change it with Cata, not in a screen.
Mockups: [six directions](https://claude.ai/artifact/D8AvEGq4uzP6rWJugLzTM6), then
[G2, the clean dollhouse, refined](https://claude.ai/artifact/RNyDs2PQm7ByuWnsiRGHhC) (private to Cata). Its Home screen is copied here, because a description loses
details: [home.png](home.png) is how the house looks, and this page only adds what a picture can't say.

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
  [000 plan](../specs/000-addon-platform/plan.md)).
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
These are not, so nobody builds them: calendar and patterns tabs, the zoomed-out whole-house view, adding empty or
named floors, and choosing what the bottom bar or quick add holds. On what the
app does, the spec wins over a mockup. On how it looks, the mockup wins: where a screen has to differ, tell Cata and write the
reason here.

Home differs from home.png in this: the title is 28 as on every screen (26 in the mockup), and a free room names its floor as the
menu does ("Floor 2", not "Attic floor").
