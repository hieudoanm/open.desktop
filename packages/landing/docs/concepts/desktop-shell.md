# The desktop shell model

How OpenDesktop turns a phone into a desktop without privileged access.

## One process, two surfaces

OpenDesktop is a single Android application registered as a `HOME` activity.
The same Compose UI renders on the phone display and, when Android reports a
suitable external display, inside an Android `Presentation` on that display.

## What lives where

| Concern | Implementation |
| --- | --- |
| Desktop canvas, icons, drag/grid | Compose UI in `:app` |
| Domain rules (search, grid math, shortcuts, workspaces) | `:core:common`, pure Kotlin/JVM |
| Settings persistence | Android DataStore (app-private) |
| Installed apps | `PackageManager` queries for launchable activities |
| App icons | `PackageManager` `loadIcon` bitmaps |
| Files | Storage Access Framework (`ACTION_OPEN_DOCUMENT_TREE`) |
| Notifications | `NotificationListenerService` (user-granted) |
| External display | `DisplayManager` + `Presentation` |

## Why not a real window manager

Android does not expose an API for a third-party app to move, resize, minimise
or decorate other applications' windows. Samsung DeX and similar products use
privileged system integration. OpenDesktop stays inside the ordinary app
sandbox — everything it shows is its own UI, and third-party apps still run in
their own windows managed by Android.

The consequence: OpenDesktop can *present* a desktop shell on an external
monitor, but it cannot place arbitrary apps on it. Where a manufacturer
exposes desktop-windowing APIs, OpenDesktop can adopt them; see the
[compatibility matrix](https://github.com/hieudoanm/open.desktop/blob/master/docs/architecture/compatibility-matrix.md)
in the repository docs.
