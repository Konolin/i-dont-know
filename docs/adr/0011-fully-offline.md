# 0011 – The app is fully offline: no data leaves the device

- Status: Accepted (location permission line superseded by ADR-0018)
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

The app holds health and financial data. The strongest guarantee is that it can't send anything.

## Options considered

1. **Fully offline** – no INTERNET permission, no network code, no SDKs that phone home; the OS enforces it on Android.
2. **Online with consent** – enables sync and crash reports; large GDPR scope.

## Decision

Fully offline. No `INTERNET` permission on Android, no network code on iOS, no backend, no networking/analytics/crash/ads SDKs. No location triggers in v1: the leaving-home checklist is opened by hand or by a time-based local reminder. Raw GPS is slow and unreliable indoors, and reliable geofencing relies on Google's or Apple's Wi-Fi/cell location services.

## Consequences

- Good: strongest privacy guarantee, small GDPR scope.
- Bad: no sync, no remote crash reports, no location-based reminders.
- Enforcement: `scripts/check-offline.sh` in CI fails if the INTERNET permission or a networking library appears; the merged-manifest check is added once the Gradle project exists.

## Privacy impact

No location permission is requested at all in v1. Superseded by ADR-0018: one-shot foreground location on an explicit tap is allowed; triggers and background location are still out. Dev tooling (GitHub, CI, Claude Code) is out of scope: it never touches app data.
