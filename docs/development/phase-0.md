# Phase 0 — Research, Feasibility and Architecture

## Objective

Conduct comprehensive technical research and establish the engineering foundation for OpenDesktop.

Do not implement the complete desktop application in this phase.

## 0.1 Repository audit

Inspect the existing repository.

Determine:
- Existing source files.
- Existing Gradle configuration.
- Android SDK configuration.
- Kotlin and Gradle versions.
- Existing dependencies.
- Existing application implementation.
- Current test infrastructure.
- Existing documentation.
- CI/CD configuration.

If the repository is empty, establish the initial Android project.

Do not overwrite or remove existing functionality without justification.

## 0.2 Android platform investigation

Investigate the Android platform in detail.

Research:

### Display APIs
- DisplayManager.
- DisplayListener.
- Display.
- Presentation.
- DisplayMetrics.
- Configuration.
- ActivityOptions.
- Display-specific contexts.

### Window management
- WindowManager.
- Multi-window mode.
- Freeform windowing.
- Resizable activities.
- Desktop windowing.
- Activity embedding.
- Task management.
- Window focus and lifecycle.

### Input
- InputDevice.
- KeyEvent.
- MotionEvent.
- PointerIcon.
- Pointer capture.
- Keyboard shortcuts.
- Mouse and trackpad support.

### Application integration
- PackageManager.
- LauncherApps.
- ResolveInfo.
- ApplicationInfo.
- ShortcutManager.
- Application launching.
- Installed application discovery.

### Storage
- Storage Access Framework.
- MediaStore.
- DocumentFile.
- Storage permissions.
- External storage.
- USB storage.

For every important capability, classify it:

A. Available to ordinary applications.
B. Available only under specific Android configurations.
C. Requires privileged permissions.
D. Requires AOSP modifications.
E. Requires manufacturer-specific functionality.

Provide official documentation references.

## 0.3 Competitive research

Investigate:

- Samsung DeX.
- Motorola Smart Connect.
- Android desktop mode.
- Huawei Desktop Mode.
- KDE Plasma.
- GNOME.
- scrcpy.
- Open Android DeX.
- OpenDeX.
- Dextop.

Evaluate:
- Architecture.
- Feature coverage.
- Compatibility.
- Window management.
- External display support.
- Input integration.
- Development activity.
- Licensing.
- Limitations.

Verify repositories, current maintenance status and licences.

## 0.4 Hardware compatibility investigation

Create a compatibility matrix for:

- Google Pixel.
- Samsung Galaxy.
- Motorola.
- Nothing Phone.
- Xiaomi.
- Other relevant Android devices.

Investigate:
- Android version.
- USB-C display output.
- DisplayPort Alternate Mode.
- Native desktop mode.
- Freeform windowing.
- External display support.
- Manufacturer restrictions.

Clearly separate hardware capabilities from software capabilities.

Do not claim that USB-C connector availability guarantees external video output.

## 0.5 Architecture design

Evaluate:

A. Standalone desktop launcher.
B. Desktop shell using Android native desktop capabilities.
C. Custom AOSP desktop environment.

Recommend the initial approach.

The architecture should separate:

- Desktop UI.
- Desktop session.
- Display management.
- Application discovery.
- Taskbar.
- Window integration.
- Input handling.
- File management.
- Configuration.
- Notifications.
- Native services.

Produce architecture diagrams.

## 0.6 Technology decisions

Evaluate:

- Kotlin.
- Jetpack Compose.
- Android SDK.
- Material 3.
- Rust.
- JNI or UniFFI.
- SQLite.
- DataStore.
- Gradle.
- GitHub Actions.

Explain where each technology should be used.

Avoid unnecessary complexity.

## 0.7 UX specification

Define the desktop visual language.

Specify:
- Desktop dimensions and responsive behaviour.
- Typography.
- Iconography.
- Spacing.
- Colours.
- Window styling.
- Taskbar styling.
- Launcher styling.
- Context menus.
- Animations.
- Light and dark themes.

Create wireframes for:
1. Desktop.
2. Application launcher.
3. Taskbar.
4. Settings.
5. File manager.
6. Display configuration.

## 0.8 Deliverables

Create:

- docs/research/android-platform-capabilities.md
- docs/research/competitive-analysis.md
- docs/architecture/system-architecture.md
- docs/architecture/technology-decisions.md
- docs/architecture/compatibility-matrix.md
- docs/design/design-principles.md
- docs/design/interface-specification.md
- docs/testing/testing-strategy.md
- docs/roadmap.md

## Acceptance criteria

- Platform capabilities are documented.
- Architectural approach is selected.
- Technology stack is justified.
- Compatibility risks are documented.
- Core modules are defined.
- Initial interface specifications exist.
- Implementation milestones are prioritised.

Do not proceed to Phase 1 until the architecture is sufficiently clear.