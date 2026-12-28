# Design direction

Agreed with Cata on 2026-12-28. The `ui-design` skill says how to apply it. Change it with Cata, not in a screen.
Mockups: [six directions](https://claude.ai/artifact/D8AvEGq4uzP6rWJugLzTM6), then
[G2, the clean dollhouse, refined](https://claude.ai/artifact/RNyDs2PQm7ByuWnsiRGHhC) (private to Cata).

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
- Dynamic (wallpaper) colour is off: it would break principle 1.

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
- Roof: a slate mansard with two dormer windows. Floors are drawn as bands under it; an empty place is a dashed
  room.

## Shown in the mockups, not yet specified

These need a spec change before anyone builds them. Where a mockup and a spec differ, the spec wins.

| Idea | Today's spec |
| --- | --- |
| Home drawn as a house with floors, rearranging rooms | 000 AC-7: one card per added addon, in the order added |
| Burger menu (floors, back up, restore, privacy) | no such menu |
| Bottom bar: Home, Today, Add, Addons, Settings | 000 AC-2: Settings, Home, Addons |
| Today list, quick add, calendar and patterns tabs, whole-house view | not specified |
