# OpenDesktop

A free and open-source desktop environment for Android smartphones — turn a compatible phone into a desktop computer when connected to an external monitor, keyboard and mouse.

The goal is a Samsung DeX / Motorola Smart Connect–class experience, built on open-source principles: manufacturer independence, modern desktop UX, low resource consumption, modular architecture and local-first operation.

> **Status:** early development — application-level foundations across Phases 1–4 exist, with system integration and production release still incomplete. See `docs/roadmap.md` and `docs/development/` for exact status.


## Screenshots

| Home | Downloads |
| --- | --- |
| ![OpenDesktop landing — desktop environment for Android](packages/landing/screenshots/00-home.png) | ![Downloads](packages/landing/screenshots/01-downloads.png) |

## Current capabilities

Implemented application-level foundations include:

- desktop home screen with draggable, grid-snapped application shortcuts;
- installed-application discovery, icons, categories, search, favourites and pinning;
- configurable top/bottom taskbar with status indicators and clock;
- workspace-aware desktop shortcuts;
- persisted appearance, interaction, taskbar, scaling and icon-position settings;
- external display detection and a `Presentation`-based shell session where Android exposes a suitable display;
- keyboard/pointer interaction including Escape, Meta, Ctrl+K, secondary-click menus and drag interactions;
- scoped-storage file manager with browse/open/create/rename/delete/copy/cut/paste;
- notification centre foundation using Android's explicit notification-listener permission;
- global search across applications, settings and explicitly shared files;
- optional memory-only clipboard history with transparent user control.

## Important limitations

OpenDesktop is a real application-level desktop shell, not a replacement for Android's privileged window manager.

- It cannot arbitrarily move, resize, minimise or decorate third-party application windows.
- External monitor support depends on hardware, Android version and manufacturer behaviour.
- `Presentation` support is not equivalent to Samsung DeX-style multi-windowing.
- No universal device compatibility is claimed without physical validation.
- Storage access is intentionally scoped to user-granted locations.

See `docs/research/system-integration-gap-analysis.md`, `docs/architecture/compatibility-matrix.md` and `docs/user/permissions.md` for details.

## Architecture

| Layer | Module | Purpose |
| --- | --- | --- |
| OpenDesktop Shell | `:app` | Android application — desktop UI, sessions, file manager, launcher |
| OpenDesktop Core | `:core:common` | Pure Kotlin/JVM domain logic — models, grid math, search, shortcuts, workspaces |
| OpenDesktop System | *(future)* | Optional deeper AOSP integration — only where the app sandbox cannot reach |

The shell (`:app`) is a standard Android app using Jetpack Compose and Material 3. It registers as a `HOME` activity so it can replace the launcher, and works without root.

## Project structure

```
app/                  # Android application (org.open.desktop)
  src/main/           # Manifest, Compose UI, resources
core/common/          # Pure Kotlin/JVM module (org.open.desktop.core)
  src/main/kotlin/    # Domain models + logic (no Android dependencies)
  src/test/kotlin/    # JUnit4 unit tests
docs/development/     # Phase specs — read before implementing
  master-development.md
  phase-0.md … phase-6.md
docs/architecture/      # Architecture, technology and compatibility
docs/research/          # Platform and competitive research
docs/design/            # Design principles and interface specification
docs/testing/           # Testing strategy
docs/user/              # Installation, external display and troubleshooting
assets/branding/        # Brand icon source and generated PNG assets
gradle/libs.versions.toml  # Version catalog — all dependency versions live here
```

## Requirements

- JDK 21
- Android SDK (API 37 compile, minSdk 26, targetSdk 37)
- Gradle wrapper (`packages/apps/native/mobile/android/gradlew`, Gradle 9.9.4) — no system install needed

Set `sdk.dir` in `local.properties` (gitignored) or via `ANDROID_HOME`.

## Build & test

```bash
# Auto-format Kotlin sources and Gradle scripts
make format

# Kotlin formatting checks plus Android static analysis
make lint

# All unit tests
make test

# Debug APK
make build

# Lint, test and build together
make verify

# Unit tests for core logic only (pure JVM — fast, no emulator)
cd packages/apps/native/mobile/android
./gradlew :core:common:test

# Regenerate branding PNG assets
make assets

# Build and install on a connected Android device from macOS
./scripts/install.sh

# Build, install and launch
./scripts/install.sh --launch
```

## Conventions

- **Kotlin only**, `org.open.desktop.*` package namespace (`org.open.desktop` for the app, `org.open.desktop.core` for shared logic).
- **`:core:common` must stay Android-free** — plain Kotlin/JVM so it unit-tests without an emulator. Android APIs belong in `:app`.
- **All dependency versions live in `gradle/libs.versions.toml`** — never hardcode versions in module `build.gradle.kts` files.
- Kotlin style is enforced with Spotless + ktlint; run `./gradlew spotlessApply` from `packages/apps/native/mobile/android` before committing and verify with `./gradlew spotlessCheck`.
- Compose UI uses Material 3 + the version catalog BOM; keep UI state in the app layer, domain rules in `core:common`.
- No root, no privileged APIs in the base app — anything requiring them is documented per `docs/development/master-development.md`.

## Development workflow

Work follows the phase specs in `docs/development/` — read `master-development.md` first, then the relevant `phase-N.md`. Each phase is implemented sequentially; do not skip milestones or silently combine them.

## License

MIT License. See `LICENSE`.
