# 0014 – DataStore KMP, Kermit, Coil 3 (local only), own camera wrappers

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

Settings storage, logging, image loading and camera need a choice.

## Options considered

1. **DataStore KMP** for settings vs multiplatform-settings.
2. **Kermit** for logging vs Napier.
3. **Coil 3** for images vs hand-rolled decoding.
4. **Own thin camera wrappers** over CameraX / AVFoundation vs a third-party KMP camera library.

## Decision

DataStore KMP (settings), Kermit (logging, to the local log), Coil 3 (local images only, without its network module), and our own thin camera wrappers over CameraX / AVFoundation in `core/media`. Each sits behind a core service interface so it can be swapped by ADR.

## Consequences

- Good: all free, widely used on KMP and fully offline.
- Bad: the camera wrappers are our code to maintain.
- Enforcement: `coil-network-*` artifacts are on the forbidden list in `scripts/check-offline.sh`.

## Privacy impact

None of these send data; Coil is used without networking.
