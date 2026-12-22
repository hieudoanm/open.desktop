# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html) once public releases begin.

## [Unreleased]

### Added

- Initial Android/OpenDesktop project structure with `:app` and pure Kotlin `:core:common` modules.
- Compose desktop shell with wallpapers, taskbar, workspaces, desktop shortcuts and draggable grid positioning.
- Installed-application discovery, icons, categories, local search, favourites, pinning and launching.
- DataStore-backed settings for appearance, taskbar, interaction, scaling, shortcuts, workspaces and desktop positions.
- Display discovery, display information panel and external-display `Presentation` foundation.
- Keyboard and pointer interaction foundation including Escape, Meta, Ctrl+K, secondary-click menus and drag positioning.
- Scoped-storage file manager with browsing, folder creation, open, rename, delete, copy, cut and paste.
- Notification listener foundation and desktop notification centre.
- Optional memory-only clipboard history with explicit user enablement.
- Global search across applications, settings and explicitly granted files.
- Pure JVM tests for search, grid, shortcut and workspace logic.
- Architecture, research, design, testing, compatibility, AOSP feasibility and roadmap documentation.
- Spotless + ktlint Kotlin lint/format verification and auto-formatting across source and Gradle scripts.
- macOS installer script for building and deploying the debug APK to a USB-connected Android device.
- Black circular OpenDesktop icon using the white PiDesktop mark from `react-icons/pi`, with SVG source and generated PNG assets.
- `org.open.desktop` application namespace, `org.open.desktop.core` shared namespace and Makefile targets for formatting, linting, testing, building and verification.
- GitHub Actions CI, contribution guidelines, security policy, code of conduct and issue templates.
- MIT License.

### Known limitations

- No physical-device validation has been recorded yet.
- External display presentation is not equivalent to platform desktop windowing.
- Arbitrary third-party application windows cannot be moved, resized, minimised or decorated by the ordinary app.
- Alt+Tab and system-wide shortcut interception are platform-owned and not implemented.
- Workspace assignment currently applies to OpenDesktop desktop shortcuts, not arbitrary application windows.
- File functionality is limited to user-granted Storage Access Framework trees.
- Accessibility, performance and hardware compatibility audits remain pending.
