# 0019 – Export file encryption

- Status: Accepted
- Date: 2026-12-28
- Decided by: Claude, at Cata's request; accepted by Cata 2026-12-28
- Model-sensitive: no
- Revisit when: the library has no release for a year or breaks with a Kotlin upgrade; OWASP raises its PBKDF2 number;
  the first photo addon needs exports over 20 MB

## Context and problem

An export file (ADR-0012) must open on any phone with the passphrase alone (spec 000 AC-42), years later. Android has
AES-GCM and PBKDF2 in `javax.crypto`. On iOS, AES-GCM is public only in CryptoKit, a Swift API that Kotlin can't call, and
PBKDF2 only in CommonCrypto.

## Options considered

1. **`dev.whyoleg.cryptography`** – one Kotlin API over the systems' own cryptography. Pros: the same code and tests on JVM
   and iOS. Cons: a dependency kept mostly by one person, still 0.x; iOS needs two of its providers.
2. **Our own Swift bridge** in `iosApp` plus `javax.crypto`. Pros: no dependency. Cons: Swift code that only CI can build,
   two implementations to keep equal, and `iosApp` is meant to stay a thin wrapper.
3. **AES-CTR plus HMAC, both in CommonCrypto.** Pros: no dependency, no Swift. Cons: we would combine the parts ourselves,
   which is where cryptography mistakes are made.
4. **Argon2id** instead of PBKDF2. Better against guessing, but no option above has it, so it needs one more library.

## Decision

Option 1, version 0.6.0 (2 April 2026, Apache-2.0): `cryptography-core`, `-provider-jdk` (Android and JVM), and on iOS
`-provider-apple` for PBKDF2 and `-provider-cryptokit` for AES-GCM. Only `core/security` may use it, behind `ExportCipher`.
The file format doesn't depend on the library, so it can be replaced without losing old files.

- **Format:** version 1, as in the [000 plan](../../specs/000-addon-platform/plan.md#export-and-delete): header length,
  JSON header, 12-byte nonce, AES-256-GCM ciphertext with a 16-byte tag. The header bytes as written are the associated data.
- **Key:** PBKDF2-HMAC-SHA256, 600,000 iterations (OWASP's number, checked 2026-12-28), a random 16-byte salt, 32-byte
  key. Import accepts 600,000 to 2,000,000 iterations and a 16-byte salt only.
- **Passphrase:** normalised to Unicode NFC, then UTF-8.
- **Randomness:** the salt from the library's secure generator; the nonce from its `encrypt`, which makes a new one per call and
  puts it in front of the ciphertext, as the format does. Nonces are never passed in by app code.

Fixed test vector, which JVM and iOS must both decrypt (hex unless quoted):

| Part | Value |
| --- | --- |
| Passphrase | `"café și apă rece"`, given once composed and once decomposed |
| Salt | `000102030405060708090a0b0c0d0e0f` |
| Header (139 bytes) | `{"fileFormatVersion":1,"addonId":"bowel-tracker","kdf":{"name":"PBKDF2-HMAC-SHA256","iterations":600000,"salt":"AAECAwQFBgcICQoLDA0ODw=="}}` |
| Key | `1b736204fabe0d20252f81e9ffd37ad3df9f5b3342bc884911d00af3a3c241a3` |
| Nonce | `a0a1a2a3a4a5a6a7a8a9aaab` |
| Plaintext | `{"formatVersion":1,"entries":[]}` |
| Ciphertext and tag | `232a3db237230e8d124486c7337a88445d164a5c3bb00dca9bd021b3bd8df6bb165212b19ebe51a7c35e063837d6df3f` |

## Consequences

- Good: checked in a throwaway project on 2026-12-28 with Kotlin 2.5.0. The JVM produced this vector, Python's `hashlib` and
  `cryptography` produced the same bytes, and a changed header, a cut-off file and a wrong key all failed.
- Bad / accepted trade-offs: PBKDF2 is easier to attack with graphics cards than Argon2id, which is why the passphrase
  needs 15 characters. The passphrase becomes a `String`, which can't be wiped from memory; it is only dropped.
- Not checked yet: the iOS code was type-checked, not run. The vector runs on iOS with release 1 (DEC-0014). Android's own PBKDF2 and the
  time it takes are checked on a phone in 000 T10, before the first release.
- Follow-ups: 000 T7 adds the first two artifacts to `libs.versions.toml`; the two for iOS wait for release 1 (DEC-0014).

## Privacy impact

Makes the only way data leaves the phone unreadable without the passphrase. The library only calls the systems'
cryptography; `check-offline.sh --classpath` checks its dependencies for network libraries when it is added.
