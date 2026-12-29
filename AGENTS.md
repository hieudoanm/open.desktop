# AGENTS.md — open.desktop

OpenDesktop: a free, open-source desktop environment for Android (external monitor + keyboard/mouse). Kotlin + Jetpack Compose, no root.

## Layout

- `packages/apps/native/mobile/android/app/` — Android application module (`org.open.desktop`), Compose Material 3 UI, registered as `HOME` launcher activity.
- `packages/apps/native/mobile/android/core/common/` — pure Kotlin/JVM module (`org.open.desktop.core`): domain models (`Models.kt`), `AppCatalogue` search/sort, `DesktopGrid` math, `Shortcuts`, `Workspaces`. **Must not depend on Android APIs.**
- `docs/development/` — authoritative specs: `master-development.md` (vision + workflow rules) and `phase-0.md`–`phase-6.md`. **Read the relevant phase doc before implementing; phases are sequential.**

## Commands

```bash
# from repo root — Gradle wrapper (JDK 21 + Android SDK required)
make format                  # auto-format Kotlin sources and Gradle scripts
make lint                    # Kotlin formatting checks and Android static analysis
make test                    # all unit tests
make build                   # debug APK
make verify                  # lint, test and build
cd packages/apps/native/mobile/android  # all Gradle commands run here
./gradlew :core:common:test  # fast pure-JVM core tests
make assets                  # regenerate branding PNG assets
./scripts/install.sh         # build and install on a connected Android device
```

Requirements: JDK 21, Android SDK (`sdk.dir` in `local.properties` or `ANDROID_HOME`).

## Rules

- Kotlin only. Packages: `org.open.desktop` (app), `org.open.desktop.core` (shared).
- `core/common` stays pure JVM — Android imports there are a design violation.
- All dependency versions in `gradle/libs.versions.toml` (version catalog); modules use `libs.*` aliases only.
- Prefer official Android APIs; anything needing privileged permissions / AOSP changes must be documented as such, not silently worked around. Base app must not require root.
- JUnit4 for tests (`org.junit`); keep `CoreLogicTest`-style pure-JVM tests for `core:common` logic.
- `local.properties`, `*.keystore`, `*.jks`, `signing.properties` are gitignored — never commit credentials.
- Commit messages: Conventional Commits.
