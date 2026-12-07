# 0018 – One-shot device location for addons that ask for it

- Status: Proposed
- Date: 2026-12-07
- Deciders: Cata
- Supersedes: the "no location permission at all in v1" line of ADR-0011 (the rest of ADR-0011 stands)

## Context and problem

ADR-0011 ruled out location in v1 because location *triggers* (geofencing for the leaving-home
checklist) need Google's or Apple's network location services. The bowel tracker (spec 001) needs
something much smaller: when the user taps a button, save the phone's current position with one entry.
A GPS fix works without a network connection, so this does not break the offline rule.

## Options considered

1. **No location in v1** – simplest; the user can only pick a tag (Home, Work, …).
2. **One-shot foreground location, platform APIs only** – the user taps "Use my location"; the app asks
   for "while in use" permission and reads one position. No background access, no geofencing, no maps.
3. **Map with a pin** – needs map tiles stored on the device (a large download or bundle) and a map
   library; deferred.

## Decision

Option 2, for any addon whose spec asks for it.

- A `core/location` service exposes one call: get the current position once (latitude, longitude,
  accuracy), with a timeout, or a clear "denied" / "unavailable" result. Fakes in `core/testing`.
- Android: platform `android.location.LocationManager` (`getCurrentLocation` on API 30+,
  `requestSingleUpdate` on API 29). Not Google Play services: `com.google.android.gms` stays forbidden
  by `scripts/check-offline.sh`. Permissions `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`; never
  `ACCESS_BACKGROUND_LOCATION`.
- iOS: Core Location, `requestWhenInUseAuthorization` and `requestLocation()`. No "Always" authorization.
- Permission is asked only when the user taps the button, never at launch or when adding an addon.
- No location triggers, geofencing or background location in v1: ADR-0011's reasoning for those holds.

## Consequences

- Good: entries can record where they happened, fully offline; stored coordinates can be shown on a
  map later without a data change.
- Bad: GPS indoors can be slow or inaccurate, so the UI always allows saving without a position. Adds
  one platform service and a permission to review on both platforms.
- Follow-ups: rules that said "no location in v1" (CLAUDE.md, `.claude/rules/core.md`,
  `.claude/rules/ios.md`, privacy and spec reviewers, security guidance) now say "foreground one-shot
  only (ADR-0018)". `check-offline.sh` is unchanged.

## Privacy impact

Coordinates are location data, a special category in the constitution: never logged, never in
notifications or file names, covered by the addon's export and delete, and requested only by an explicit
tap. Approximate-only grants are respected.
