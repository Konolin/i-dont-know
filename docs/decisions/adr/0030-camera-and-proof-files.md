# 0030 – Proof is taken with CameraX in `core/media` and stored as private files

- Status: Proposed (accepted by merging)
- Date: 2026-12-29
- Decided by: Claude; CameraX was already chosen in ADR-0014
- Model-sensitive: no
- Revisit when: clips need sound or longer than 10 seconds; an addon keeps photos for good; CameraX raises its minimum above Android 10

## Context and problem

ADR-0014 chose own wrappers over CameraX but not its parts, how clips are recorded and played, or how files are kept.

## Options considered

1. **CameraX `core`, `camera2`, `lifecycle`, `video`, `compose`; playback with Android's `VideoView`** – the only new libraries are CameraX.
2. **The same with Media3 for playback** – a second large library for a 10-second clip without sound.
3. **The phone's camera app** – no permission and no library. Cons: it has the last word on length, sound and location, and may save to the gallery, which spec 004 forbids.

## Decision

Option 1, CameraX 1.7.0 (Apache-2.0; `camera-core` also lists BSD-3; checked 2026-12-29 on Google's Maven: minSdk 24; released 18 November 2026).

- A clip is recorded without `withAudioEnabled()`, so it needs no `RECORD_AUDIO`, with `setDurationLimitMillis(10_000)` and no location.
- A photo is scaled to at most 1,920 pixels and written again from the decoded picture, so no position or phone details remain.
- Small pictures are made when the file is stored (for a clip from one frame) and shown with Coil 3 without its network module (ADR-0014).
- Files sit under `ProtectedFiles` in a directory of the addon, with a random id as name. `core/storage` gives that directory.
- The two services CameraX adds to the manifest are disabled and not exported.

## Consequences

- Good: no sound, location or gallery access by construction.
- Bad / accepted trade-offs: `camera-video` brings Guava and Media3's muxer, which makes the app larger; the wrappers are ours to keep up.
- Follow-ups: the version goes to `libs.versions.toml` with the first proof task, after a build confirms it works with our Compose version; `CAMERA` permission; iOS in `ios-later.md`.

## Privacy impact

Photos and clips of the home are stored only in app-private files, in no backup and no export (ADR-0028), and deleted after 1, 7 or 30 days.
