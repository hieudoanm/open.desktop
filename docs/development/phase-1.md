# Phase 1 — Desktop Shell MVP

## Objective

Implement the first functional OpenDesktop desktop shell.

The desktop shell should provide a complete desktop-like home screen using ordinary Android application capabilities.

Do not attempt privileged window-manager modifications in this phase.

## 1.1 Application foundation

Implement:

- Android application entry point.
- Application lifecycle.
- Navigation architecture.
- Dependency injection where justified.
- Configuration management.
- Theme management.
- Error handling.
- Logging.
- Persistent settings.

Use Kotlin and Jetpack Compose.

Establish consistent UI components.

## 1.2 Desktop home screen

Implement the main desktop interface.

Features:

- Desktop background.
- Desktop icon layout.
- Application shortcuts.
- Icon selection.
- Double-click or configurable launch interaction.
- Desktop context menu.
- Right-click support where available.
- Desktop refresh.
- Wallpaper configuration.
- Grid-based icon positioning.

Support multiple display sizes and densities.

Desktop layouts must not be hardcoded to one resolution.

## 1.3 Application launcher

Implement a complete application launcher.

Features:

- Discover installed launchable applications.
- Display application icons.
- Display application names.
- Application search.
- Alphabetical sorting.
- Recently launched applications.
- Favourite applications.
- Application categories.
- Launch applications.
- Handle unavailable launch activities.
- Handle application uninstall or update.

Search should be fast and local.

Do not repeatedly scan installed applications on every UI recomposition.

## 1.4 Taskbar

Implement a desktop taskbar.

Features:

- Application launcher button.
- Pinned applications.
- Application shortcuts.
- Clock.
- Date.
- System indicators.
- Desktop navigation.
- Taskbar visibility settings.
- Configurable positioning.

Provide taskbar positions:
- Bottom.
- Top.

Design a component architecture that can support additional taskbar layouts later.

## 1.5 System tray

Implement the initial system tray.

Display:
- Time.
- Date.
- Battery status where available.
- Network status where available.
- Display connection status.
- Settings shortcut.

Only show information that can be retrieved reliably through supported Android APIs.

## 1.6 Desktop settings

Implement a settings interface.

Categories:

### Appearance
- Wallpaper.
- Light theme.
- Dark theme.
- System theme.
- Icon size.
- Desktop spacing.

### Taskbar
- Position.
- Visibility.
- Pinned applications.
- Clock visibility.

### Desktop
- Icon visibility.
- Default interaction.
- Desktop context menu.

### General
- About.
- Application version.
- Diagnostics.
- Reset configuration.

## 1.7 Configuration persistence

Persist:
- Wallpaper.
- Theme.
- Taskbar configuration.
- Pinned applications.
- Desktop icon positions.
- User preferences.

Use DataStore for simple preferences.

Use SQLite only where structured persistence becomes necessary.

## 1.8 Interaction quality

Support:
- Touch.
- Mouse click.
- Right-click.
- Keyboard navigation.
- Escape key.
- Enter key.
- Basic shortcuts.

Ensure interactions have sensible accessibility semantics.

## 1.9 Testing

Test:
- Application discovery.
- Application launching.
- Search.
- Sorting.
- Settings persistence.
- Theme switching.
- Taskbar configuration.
- Different screen sizes.
- Application lifecycle.

## Deliverables

Implement:
- Desktop home screen.
- Application launcher.
- Taskbar.
- System tray foundation.
- Settings.
- Persistent configuration.
- Automated tests.

Update screenshots and documentation.

## Acceptance criteria

A user can install OpenDesktop, open it, view a desktop-like home screen, discover installed applications, launch applications and customise the desktop.

The interface must work without external monitor hardware.

Do not claim that real multi-window desktop functionality is complete in this phase.