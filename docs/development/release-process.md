# Release process

OpenDesktop is not yet ready for a public stable release. This process defines the required gate before release claims are made.

## Pre-release gate

1. All mandatory CI checks pass.
2. Unit tests pass.
3. Android lint passes.
4. Debug and release builds complete.
5. No private signing material is present in the repository.
6. User, developer and compatibility documentation are current.
7. Known limitations are disclosed.
8. Accessibility review is complete.
9. Performance measurements are recorded.
10. At least the initial physical-device compatibility matrix is populated.

## Versioning

- Pre-release versions may use `0.x.y`.
- Breaking behaviour and major platform expectations must be recorded in `CHANGELOG.md`.
- Version code and version name are updated together.

## Build outputs

For each release prepare:

- release APK;
- Android App Bundle if distribution requires it;
- SHA-256 checksums;
- release notes;
- source tag;
- dependency/security review notes.

Signing configuration must come from local or CI secrets. Never commit keystores, passwords or signing properties.

## F-Droid evaluation

Before submitting to F-Droid, verify:

- reproducible build expectations;
- no proprietary dependencies or hidden network services;
- licence compliance;
- metadata and fastlane structure;
- deterministic version information.

## Release announcement requirements

The announcement must distinguish:

- verified features;
- experimental features;
- physical devices actually tested;
- theoretical compatibility;
- known limitations;
- installation and rollback instructions.

Do not advertise universal Android compatibility.
