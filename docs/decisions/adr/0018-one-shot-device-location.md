# 0018 – One-shot device location for addons that ask for it

- Status: Accepted
- Date: 2026-12-07
- Deciders: Claude, at Cata's request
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

## Amendment 2026-12-22 (Claude, at Cata's request): location button and provider

Google Play's [minimum scope policy](https://support.google.com/googleplay/android-developer/answer/17033915) (announced
April 2026) changes the Android side:

- Apps targeting Android 17 (API 37) or higher must use the system **location button** for one-time precise location. Every
  app that requests `ACCESS_FINE_LOCATION` must complete a declaration in the Play Console; this is mandatory from
  27 January 2027.
- Options: (1) coarse location only: no button and no declaration, but the position is accurate to a neighbourhood, which
  makes a later map pointless; (2) the location button. **Option 2.** Permissions are `ACCESS_COARSE_LOCATION`,
  `ACCESS_FINE_LOCATION` with `android:usesPermissionFlags="onlyForLocationButton"`, and `USE_LOCATION_BUTTON`.
- This accepts the library `androidx.core.locationbutton`
  ([docs](https://developer.android.com/guide/topics/permissions/private-alternatives/location-button)), still
  1.0.0-alpha01. On Android 16 and lower it shows the normal prompt. The button's text comes from a fixed list, so the
  explanation sits next to it. Location is the last task of spec 001, so the alpha blocks nothing else.
- Provider: `fused` when it exists (API 31+) and is enabled, otherwise `network` and `gps` together, first valid fix wins. GPS
  alone usually fails indoors.

Added privacy impact: the app itself still sends nothing, but to compute a position the phone's own location service may
use the network, as it does for every app. Place names and maps stay out: Android's `Geocoder` and Apple's `CLGeocoder` send
coordinates to a server, and `scripts/check-offline.sh` blocks both.
