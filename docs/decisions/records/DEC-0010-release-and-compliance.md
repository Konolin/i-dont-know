# DEC-0010 – How the app reaches the stores

- Type: release
- Status: Accepted
- Date: 2026-12-17
- Decided by: Claude, at Cata's request
- Model-sensitive: no
- Revisit when: before the first store submission; when store policies change (check yearly: Play
  target SDK each August, Apple minimum Xcode/SDK each spring)

## Context

Store rules checked 2026-12-16: both stores require a privacy policy URL even when no data is
collected; Play needs a Data safety form and a Health apps declaration from every app, API 36 as
target since 2026-08-31, and for personal accounts created after 2023-11-13 a closed test with 12
testers opted in for 14 days; Apple needs a privacy manifest (Compose Multiplatform uses APIs needing
reasons `0A2A.1` and `35F9.1`; our own database and settings files may need `C617.1`, to be confirmed on the first upload), an in-app privacy policy link, an EU DSA trader declaration, and 99 USD
a year. A free, local-only health app is likely outside GDPR under the household exemption (CNIL 2025,
persuasive in Romania, not binding) only while nothing leaves the device.

## Decision and justification

- Store accounts, declarations, the privacy policy page and the DSA status are Cata's (issue #8).
  Declare "no data collected or shared" on both stores: data stays on the device, and saving an export is an action the user
  starts, which Play [exempts](https://support.google.com/googleplay/android-developer/answer/10787469).
- Before paying for a Play account, confirm that a personal account may publish a "Health and fitness" tracker; medical and
  financial-service apps need an organization account with a D-U-N-S number. Never declare "Medical".
- Complete Play's precise-location declaration before the first release (ADR-0018).
- No medical claims; the bowel tracker shows a "not medical advice" line (App Review 1.4.1, EU MDR).
- iOS ships from GitHub macOS runners with a Team App Store Connect API key and fastlane; Android from
  CI with Play App Signing. Signing secrets live only in a `release` GitHub environment with Cata as
  required reviewer, used only by tag-triggered release workflows, never by PR or Claude jobs.
- Start recruiting the 12 closed testers before the app is feature-complete.

## Consequences

- Follow-ups: tracked in the release-readiness issue.
