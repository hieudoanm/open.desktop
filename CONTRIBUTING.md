# Contributing to OpenDesktop

Thank you for helping build an open, manufacturer-independent Android desktop environment.

## Before starting

Read:

1. `docs/development/master-development.md`
2. the relevant phase document in `docs/development/`
3. `docs/architecture/system-architecture.md`
4. `docs/roadmap.md`

The phase documents are the product and engineering contract. Do not silently skip acceptance criteria or present platform-dependent functionality as universally supported.

## Development setup

Requirements:

- JDK 21;
- Android SDK with API 37 and build tools;
- Gradle wrapper included in this repository.

Build and test:

```bash
cd packages/apps/native/mobile/android
./gradlew spotlessApply
./gradlew spotlessCheck
./gradlew :core:common:test
./gradlew test
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

## Architectural rules

- Keep `:core:common` free of Android dependencies.
- Keep Android platform integration in `:app`.
- Pin all dependency versions in `gradle/libs.versions.toml`.
- Prefer official Android APIs.
- Do not add root requirements to the standard application.
- Do not simulate privileged functionality as if it were implemented.
- Do not commit signing keys, credentials or local environment files.

## Code expectations

- Kotlin for Android and shared logic.
- Jetpack Compose for UI.
- Compact, readable implementation following existing patterns.
- Meaningful errors visible to users where action is required.
- Unit tests for important deterministic logic.
- Documentation updates when architecture or limitations change.

## Hardware behaviour claims

A feature is not hardware-compatible merely because it works in an emulator or on one device. Physical device reports must include model, Android version/build, observed behaviour and limitations.

## Pull requests

- Keep changes focused.
- Explain user-visible behaviour and platform limitations.
- Include test evidence.
- Update `CHANGELOG.md` and `docs/roadmap.md` when appropriate.
- Do not introduce unrelated refactors.

## Security reports

Do not open a public issue for a vulnerability. Follow `SECURITY.md`.
