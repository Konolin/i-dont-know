---
name: ui-design
description: How screens in this app should look and read so the UI doesn't feel generic or AI-made - the design direction, the Material 3 theme tokens in core/ui, layout and motion rules, UI copy rules, and the self-critique loop with previews and screenshots. Use when designing or changing a screen, a component or the theme, when writing the User-facing text of a spec, and when reviewing UI code.
---

# UI design

Adapted from the `frontend-design` plugin for a Compose Multiplatform app; where the two disagree, this file wins. The aim: a private,
offline toolkit that feels made on purpose for this person, not the default Material 3 sample app.
Structure (Screen/Content split, UiState, naming) is in the `architecture` skill; this file is the look
and the words.

## Direction first, then tokens

- The direction lives in `docs/design/direction.md`. If it doesn't exist yet, the first UI task
  (000 T4, `core/ui` theme) writes it **with Cata** before any theme code: subject, audience, the
  screen's main job, then 4–6 named colours (hex, light and dark), one or two typefaces with their
  roles, a type scale, a shape scale, and two or three principles that make this app recognisable.
  Don't invent it alone; propose two contrasting options and let Cata pick.
- Ground it in the subject: a personal log of private things (health, money, home). Calm, discreet,
  quick to use one-handed; nothing on screen should embarrass the user if someone glances at the phone.
- Review the proposal before building: if a choice is what you'd produce for any app, change it and
  say why. Common defaults to avoid unless the direction asks for them: the stock M3 purple baseline or
  a dynamic-colour-only theme; every block in an identical rounded card with the same shadow;
  gradient washes; emoji as icons; ALL-CAPS labels above every section; `A · B · C` meta strings;
  numbered 01/02/03 markers on content that isn't a sequence.
- Tokens go in `core/ui` as one `MaterialTheme` (`ColorScheme`, `Typography`, `Shapes`) plus small
  extra tokens (spacing, elevation) as a `CompositionLocal`. Screens use tokens only: no hex colours,
  `sp`/`dp` magic numbers or font files outside `core/ui`. Only the drawing colours that direction.md lists for an addon
  drawn as a room stand in one file of that addon (`.claude/rules/ui.md`).
- Fonts are bundled as Compose resources (offline, ADR-0011): never downloadable Google Fonts.
  Check the font's licence (OFL is fine) and note it in `docs/design/direction.md`.

## Screens

- One memorable element per screen (the entry's rating, the day's list), everything else quiet.
  Before finishing, remove one decoration that doesn't help the user do the screen's job.
- Hierarchy through type size, weight and spacing first; colour and containers only when they carry
  meaning. Shapes vary with hierarchy (a sheet is not a chip), not one radius everywhere.
- Structure is information: dividers, numbers and labels only where the content has that shape.
- Motion answers the user's action (expand, confirm, delete-undo) and shows what changed. No ambient
  or entrance animations on every item. Respect the system's reduced-motion / animator scale setting.
- Quality floor, always: 48 dp touch targets, content descriptions on icons, text scales to 200%
  without clipping, contrast 4.5:1 for text, light and dark both designed, works in one hand.

## Words on screen

Copy is design. The spec's **User-facing text** table holds the exact wording; write it with these rules.
- Name things in the user's words, not the system's: "Entries", not "Records"; "Remove addon", not
  "Uninstall module".
- Buttons say what happens: "Save entry", not "Submit". The same action keeps its name through the
  flow: "Delete" → "Entry deleted" → "Undo".
- Errors say what went wrong and what to do next, in the app's voice: no apology, no vague "Something
  went wrong" unless the cause must stay hidden (import, ADR-0012), and then still the next step.
- Empty states invite the first action ("No entries yet. Add one with +").
- Sentence case, plain verbs, no filler, no exclamation marks. One job per piece of text.
- Never show health or money values in notifications or anywhere visible while the content is meant
  to be private (constitution; `kmp-conventions` → Logging).

## Check your work

- Every state in `<Screen>UiState` has a `@Preview` of its `<Screen>Content` (loading, empty, one,
  many, error), light and dark, and at font scale 2.0 for the main state.
- Look at the result before calling it done: Roborazzi screenshots on JVM once they're set up, and the
  Maestro `takeScreenshot` images from `ios.yml` for iOS. Compare against the direction doc, then fix
  the biggest mismatch first.
- Note what you tried and rejected in the task's `/learn` entry, so the next screen starts from it.
