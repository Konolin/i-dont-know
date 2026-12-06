# 0011 – The app is fully offline: no data leaves the device

- Status: Accepted
- Date: 2026-12-06
- Deciders: Cata

## Context and problem

The app holds health and financial data. The strongest guarantee is that it can't send anything.

## Options considered

1. **Fully offline** – no INTERNET permission, no network code, no SDKs that phone home; the OS enforces it on Android.
2. **Online with consent** – enables sync and crash reports; large GDPR scope.

## Decision

Fully offline. No `INTERNET` permission on Android, no network code on iOS, no backend, no networking/analytics/crash/ads SDKs. Location uses on-device GPS only (`LocationManager.GPS_PROVIDER`, not Play services' fused provider).

## Consequences

- Good: strongest privacy guarantee, small GDPR scope.
- Bad: no sync, no remote crash reports, slower GPS fixes without fused location.
- Enforcement: `scripts/check-offline.sh` in CI fails if the INTERNET permission or a networking library appears; the merged-manifest check is added once the Gradle project exists.

## Privacy impact

iOS Core Location may still use Apple's own OS-level services, which the app can't control. Dev tooling (GitHub, CI, Claude Code) is out of scope: it never touches app data.
