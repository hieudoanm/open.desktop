# Testing strategy

## Test pyramid

1. **Pure JVM unit tests** for `core:common` logic.
2. **Android unit tests** for repositories that can be isolated behind interfaces.
3. **Compose/UI tests** for critical shell interaction once stable test tags are introduced.
4. **Emulator integration tests** for lifecycle and simulated display behaviour.
5. **Physical-device compatibility tests** for real external video, input and windowing.

## Current automated coverage

The `core:common` module tests:

- application search ranking;
- alphabetical sorting;
- grid wrapping;
- workspace assignment uniqueness;
- default shortcut conflict detection.

These tests are intentionally fast and emulator-independent:

```bash
./gradlew :core:common:test
```

## Required verification before feature claims

### Desktop shell

- Install and launch on a device.
- Discover installed launchable apps.
- Launch apps successfully.
- Search and sort apps.
- Favourite, pin and add apps to desktop.
- Drag desktop icons and verify positions survive process restart.
- Verify theme, taskbar and icon preferences survive process restart.

### External display

- Start with no external display.
- Connect a compatible display.
- Verify `DisplayManager` reports it.
- Verify presentation appears if the platform permits it.
- Rotate/change display configuration.
- Disconnect and reconnect without process crash or duplicate presentation.
- Repeat after process recreation.

### Input

- Hardware keyboard Escape, Meta and Ctrl+K.
- Hardware mouse primary, secondary, hover, wheel and drag.
- Touch long press fallback.
- Trackpad scrolling where hardware exposes it.

### File manager

- Grant a SAF tree.
- Browse nested folders.
- Create folder.
- Copy and paste a file.
- Cut/move a file and verify copy-then-delete behaviour.
- Rename file.
- Confirm-before-delete.
- Revoke permission and verify graceful error reporting.

### Notifications

- Verify disabled state without notification access.
- Enable listener access manually.
- Post test notifications.
- Verify list, timestamps and dismissal.
- Disable access and verify the UI returns to a clear permission state.

## Emulator limitations

An emulator can exercise some lifecycle and multi-display code paths, but it cannot prove physical USB-C DisplayPort Alternate Mode support or manufacturer desktop-window behaviour.

## Physical-device matrix

Every physical test must update `docs/architecture/compatibility-matrix.md` and include model, Android build, display hardware, observed behaviour and limitations.

## Performance measurement

Before optimisation, measure:

- cold startup;
- application scan duration;
- launcher search latency;
- frame rendering during scrolling/dragging;
- display connect/disconnect CPU behaviour;
- memory after repeated panel open/close cycles;
- battery impact while idle.

Use Android Studio Profiler, macrobenchmark or reproducible manual measurements. Do not optimise solely based on intuition.

## CI requirements

Mandatory pull-request checks should include:

```bash
./gradlew test
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
```

Instrumented and physical-device checks are complementary and must be recorded separately because they cannot run reliably in the default CI environment.
