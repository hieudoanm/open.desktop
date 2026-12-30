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

## License

MIT License. See `LICENSE`.
