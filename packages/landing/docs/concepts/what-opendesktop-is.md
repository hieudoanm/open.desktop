# What OpenDesktop is

OpenDesktop is an Android **application** that provides a desktop shell: a home
screen, launcher, taskbar, workspaces, file manager, notifications and global
search — presented either on the phone or on an external display.

It is deliberately *not*:

- a custom ROM or AOSP build;
- a replacement for Android System UI;
- a privileged window manager.

## The three layers

The project is organised around three architectural layers:

1. **OpenDesktop Shell** — the desktop user interface (`:app`, Jetpack
   Compose).
2. **OpenDesktop Core** — desktop services and integration (`:core:common`,
   pure Kotlin/JVM domain logic).
3. **OpenDesktop System** — optional deeper AOSP integration, only where the
   application sandbox cannot reach. Not required for the base app.

## Local-first

Core functionality works entirely on-device. No account, no telemetry, no
analytics. The only declared Android permission is
`ACCESS_NETWORK_STATE`, used for the tray's network indicator — see
[Permissions and data access](../guides/permissions-and-data.md).

## Honest scope

A normal Android app cannot control other applications' windows. OpenDesktop
therefore implements everything the platform allows and documents the rest —
see [Platform integration](../api-reference/platform-integration.md) for the
exact API surface.
