---
paths:
  - "**/ui/**"
  - "core/ui/**"
  - "docs/design/**"
---
# Rules for UI code

- Follow the `ui-design` skill: tokens from the `core/ui` theme only (no hex colours, raw `sp`/`dp`
  values or font files in screens), bundled fonts only. Exception: the drawing colours that direction.md lists for an addon drawn
  as a room stand in one file of that addon (`ui/drawing/BathroomColors.kt`), as `HouseColors.kt` does in `core/ui`; one memorable element per screen.
- The direction in `docs/design/direction.md` wins over personal taste; change it with Cata, not in a screen.
- Every `<Screen>Content` state has a `@Preview` (light, dark, font scale 2.0 for the main state).
- Text comes from Compose resources with the wording in the spec's User-facing text table.
