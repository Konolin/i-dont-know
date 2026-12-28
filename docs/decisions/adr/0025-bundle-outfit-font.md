# ADR-0025: Bundle the Outfit font

- Status: Accepted
- Date: 2026-12-28
- Decided by: Claude; Cata chose the mockup that uses it ("G2") and accepts this by merging
- Model-sensitive: no

## Context

`docs/design/direction.md` needs a typeface. The app is offline (ADR-0011), so fonts are bundled, never downloaded.

## Options

1. **Do nothing:** the system fonts (Roboto, San Francisco). No files or notice, but the two platforms differ and
   the look loses much of its character.
2. **Bundle Outfit:** one geometric sans in four weights, the same on both platforms.

## Decision

Option 2. Outfit is under the SIL Open Font License 1.1 (checked 2026-12-28 in
[google/fonts `ofl/outfit/OFL.txt`](https://github.com/google/fonts/blob/main/ofl/outfit/OFL.txt)), which allows
bundling it in an app.

## Consequences

- 000 T4 adds the font files to `core/ui` as Compose resources, which work on Android and iOS without a network.
  It is a data file, not a library: no code and no calls.
- The app must ship the copyright line and licence text with the font; T4 adds `OFL.txt` beside the files, and it
  has to be reachable in the app before the first release.
- The app grows by the size of the font files.

## Revisit when

A language or script Outfit doesn't cover is wanted (ADR-0009).
