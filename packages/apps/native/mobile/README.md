# packages/apps/native/mobile — OpenDesktop Android app

OpenDesktop: a free, open-source desktop environment for Android (external
monitor + keyboard/mouse), installed as a HOME launcher — no root required.
Pure Kotlin + Jetpack Compose; the only mobile package in this repo.

## Layout

- `android/` — Gradle project (JDK 21 + Android SDK):
  - `app/` — `org.open.desktop` application module: Compose Material 3 UI,
    registered as the `HOME` launcher activity
  - `core/common/` — pure Kotlin/JVM module (`org.open.desktop.core`):
    domain models, `AppCatalogue` search/sort, `DesktopGrid` math,
    `Shortcuts`, `Workspaces` — must not depend on Android APIs
  - `gradle/libs.versions.toml` — version catalog; all dependency versions
    live here
  - `gradlew` — wrapper; all Gradle commands run from `android/`

## Commands

Run from `packages/apps/native/mobile/android` (or repo root `make` targets):

```bash
./gradlew :app:assembleDebug        # debug APK
./gradlew :core:common:test         # fast pure-JVM core tests
./gradlew test                      # all unit tests
./gradlew lint                      # Android static analysis
../../scripts/install.sh            # build + install on a connected device
```

Requires JDK 21 and the Android SDK (`sdk.dir` in `local.properties` or
`ANDROID_HOME`).

## Conventions

- Kotlin only; packages `org.open.desktop` (app) and
  `org.open.desktop.core` (shared).
- `core/common` stays pure JVM — Android imports there are a design
  violation.
- All dependency versions in `gradle/libs.versions.toml`; modules use
  `libs.*` aliases only.
- Prefer official Android APIs; privileged-permission/AOSP requirements must
  be documented — the base app must not require root.
- JUnit4 for tests (`org.junit`); keep `CoreLogicTest`-style pure-JVM tests
  for `core:common` logic.
- `local.properties`, `*.keystore`, `*.jks`, `signing.properties` are
  gitignored — never commit credentials.
- Commit messages: Conventional Commits.
