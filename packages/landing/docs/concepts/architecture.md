# OpenDesktop system architecture

## Status

This document describes the implemented architecture and the boundary between application-level functionality and future system-level integration. It is intentionally explicit about what a normal Android application can and cannot control.

## Architectural layers

```text
┌────────────────────────────────────────────────────────────────────┐
│ OpenDesktop Shell                                                     │
│ Android application (`:app`)                                      │
│                                                                    │
│ Compose desktop UI · launcher · taskbar · workspaces · settings   │
│ file manager · notification centre · display presentation         │
└───────────────────────────────┬────────────────────────────────────┘
                                │ uses immutable domain models and pure logic
┌───────────────────────────────▼────────────────────────────────────┐
│ OpenDesktop Core                                                      │
│ Pure Kotlin module (`:core:common`)                               │
│                                                                    │
│ application search · grid placement · shortcut model · workspace  │
│ state transitions · platform-independent settings and status types│
└───────────────────────────────┬────────────────────────────────────┘
                                │ official Android platform APIs
┌───────────────────────────────▼────────────────────────────────────┐
│ Android platform                                                   │
│ PackageManager · DisplayManager · Presentation · DataStore        │
│ Storage Access Framework · NotificationListenerService            │
│ ConnectivityManager · BatteryManager                              │
└────────────────────────────────────────────────────────────────────┘
```

A third layer, **OpenDesktop System**, is reserved for optional privileged or AOSP integration. It does not currently exist. It must not become a dependency of the standard application.

## Module responsibilities

### `:app`

The Android application module owns all platform interaction:

- Android lifecycle and process integration.
- Jetpack Compose rendering.
- `PackageManager` application discovery and launching.
- `DisplayManager` display observation.
- `Presentation`-based external display sessions.
- DataStore persistence.
- Storage Access Framework file operations.
- Notification listener integration.
- Battery, network and display status collection.

### `:core:common`

The pure Kotlin module owns deterministic behaviour that can be tested without Android:

- Desktop application and settings models.
- Search ranking and sorting.
- Desktop grid geometry and collision-aware placement.
- Keyboard shortcut representation and conflict detection.
- Workspace creation, renaming and assignment rules.

The module must remain free of Android dependencies. This keeps important logic fast to test and reusable in future system components.

## Runtime architecture

```text
MainActivity
   │
   ├─ OpenDesktopApplication
   │     └─ AppContainer
   │           ├─ SettingsRepository          ── DataStore
   │           ├─ InstalledAppsRepository     ── PackageManager
   │           ├─ DisplayRepository           ── DisplayManager
   │           ├─ SystemStatusRepository      ── Battery/connectivity/display state
   │           ├─ FileRepository              ── DocumentFile/SAF
   │           └─ NotificationRepository      ── NotificationCenter/service
   │
   └─ DesktopViewModel
          ├─ combines repository streams into DesktopUiState
          ├─ applies persisted favourites, pins, recents and workspaces
          ├─ performs launching, file and settings operations
          └─ exposes one immutable state flow to Compose
```

Manual construction through `AppContainer` is deliberate. The project currently has no need for a dependency-injection framework.

## Desktop session model

A display snapshot is represented by `DisplaySnapshot`. The application distinguishes the primary display from other displays but does not assume that every non-primary display is a monitor suitable for desktop use.

When Android reports a secondary display, `ExternalDisplaySessionEffect` attempts to create a `Presentation` containing the OpenDesktop shell. The presentation is dismissed when the display disappears or when the composition is disposed.

Important constraints:

- `Presentation` is not the same thing as Android desktop windowing.
- A normal application cannot place arbitrary third-party applications inside that presentation.
- Platform-managed desktop windows depend on the Android version, device configuration and manufacturer behaviour.
- The phone display and external display currently render coordinated instances of the same shell state rather than fully independent user sessions.

## Window-management boundary

OpenDesktop does not draw fake windows around third-party application content.

Application launching uses regular Android intents. If the device or manufacturer environment opens those activities in freeform/desktop windows, OpenDesktop benefits from that platform behaviour. If it does not, activities open according to normal Android rules.

Moving, resizing, minimising or closing arbitrary third-party windows is classified as system-level functionality. It is not represented as implemented application-level functionality.

## Persistence model

Simple preferences and desktop state are stored in Preferences DataStore:

- theme, wallpaper, accent colour and scaling preference;
- taskbar position and visibility;
- favourites, pinned applications and desktop shortcuts;
- recent launch timestamps;
- workspace names and shortcut assignments;
- snapped desktop icon positions;
- the user-selected storage tree URI.

SQLite is intentionally not used yet because the current persistence shape is simple and key-oriented.

## Input model

The shell supports keyboard and pointer interaction within its own UI:

- Escape closes overlays.
- Meta opens the application launcher.
- Ctrl+K opens global search.
- Primary click, double-click, long press and secondary click are supported where Compose exposes them.
- Desktop icons can be dragged and snapped to grid positions.

System-wide shortcut interception is not claimed. Android or the focused application may own shortcuts such as Alt+Tab, clipboard operations and window-management combinations.

## Security and privacy posture

- No root requirement.
- No custom accessibility service.
- No hidden clipboard monitoring.
- No telemetry.
- Storage access is scoped to a tree explicitly selected by the user.
- Notification access is disabled until the user enables it in Android settings.
- Network access is not required for application functionality.

## Evolution path

1. Keep the standard Android application useful without privileged access.
2. Validate external display and desktop-windowing behaviour on physical hardware.
3. Identify gaps that are impossible at application level.
4. Prototype privileged integration only where the benefit is material.
5. Keep any future OpenDesktop System layer optional, isolated and reproducible.
