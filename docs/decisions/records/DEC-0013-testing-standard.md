# DEC-0013 – Tests must be able to fail: flow tests on the real app, fakes only at the edge of the phone

- Type: process
- Status: Accepted
- Date: 2026-12-28
- Decided by: Cata, from Claude's research and proposal
- Model-sensitive: yes – assumes the model, left alone, writes tests that run code without checking much
- Revisit when: feature 001 ships; flow tests become slow or flaky; `mutationTest` finds nothing for a whole feature

## Context

Cata asked for integration tests that are "real tests, not tests that are just used to take test coverage up". The rules
until then covered unit tests with fakes, UI tests per screen and Maestro on iOS. Nothing tested a screen, its ViewModel and its
database together, nothing automated ran on Android, and the only quality number was 60% line coverage.

- Coverage has a low to moderate link with finding faults once suite size is accounted for
  ([Inozemtseva and Holmes 2014](https://cs.ubc.ca/~rtholmes/papers/icse_2014_inozemtseva.pdf)).
- 80.2% of 86,156 test changes by coding agents had weak checks or none ([2026](https://arxiv.org/html/2606.18168v1)).
- Agents add mocks in 36% of their test commits, others in 26% ([2026](https://arxiv.org/html/2602.00409v1)).
- Google prefers the real implementation where it is fast, deterministic and simple, then a fake
  ([Software Engineering at Google](https://abseil.io/resources/swe-book/html/ch13.html)).
- Trial on this skeleton, 2026-12-28: two suites with 100% line coverage caught 7 and 44 of 55 planted faults. Two flow tests
  on a real database file caught four wiring faults that all domain tests missed, in about 3 seconds.

## Options considered

1. **Keep the rules, raise the coverage floor** – no work; rewards the tests Cata doesn't want.
2. **Mostly end-to-end tests on devices** – most realistic; slow, flaky, and iOS runs only on CI.
3. **Flow tests on the JVM with real parts, few device tests, and a check that tests can fail** – fast and close to the real
   app; can't see permissions, the manifest or iOS file protection, so a small device level stays.

## Decision and justification

Option 3. The `testing-kmp` skill holds the levels, what may be faked and the tests not to write. Enforced by the checks below; the PR right after
this one adds `check-tests.sh` and the emulator run (`android-smoke.yml`) to CI:

- `scripts/check-tests.sh`: tests with no real check, mocking libraries, real waiting, ignored tests without a reason;
- `./gradlew mutationTest` (ADR-0026): lists the breaks in domain code that no test noticed. A report without a pass mark,
  because a mark would be gamed like coverage;
- Maestro smoke flows on an Android emulator, weekly and when Android code changes. Not a required check until it proves stable.

The 60% coverage floor stays as an alarm for untested code.

## Consequences

- Good: wiring faults between parts are caught before a phone is needed; a green suite means more.
- Bad / accepted trade-offs: flow tests need a shared helper (000 T3); `check-tests.sh` reads text, so a determined author can
  dodge it; the emulator run adds a job that can be flaky.
- Follow-ups: the coverage floor is written down but not wired into the build yet (000 T3).
