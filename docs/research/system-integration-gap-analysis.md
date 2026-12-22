# System integration gap analysis

## Purpose

This assessment separates what the standard OpenDesktop application can implement from functionality that would require privileged permissions, manufacturer cooperation or AOSP modification.

## Feature classification

| Feature | Current implementation status | Classification | Gap |
| --- | --- | --- | --- |
| Desktop home screen | Implemented | Ordinary app | None for shell-owned UI |
| Application discovery and launching | Implemented | Ordinary app | Android package visibility and lifecycle restrictions still apply |
| Search installed applications | Implemented | Ordinary app | None significant |
| Favourites, pinning and desktop shortcuts | Implemented | Ordinary app | None significant |
| Taskbar and shell settings | Implemented | Ordinary app | Cannot replace system status/navigation bars globally |
| Desktop icon grid positioning | Implemented | Ordinary app | Touch/mouse dragging needs physical validation |
| Workspaces for shell shortcuts | Implemented foundation | Ordinary app | Cannot assign arbitrary third-party windows to workspaces |
| External display detection | Implemented | Ordinary app | Hardware/monitor exposure is device-dependent |
| External display Presentation | Implemented foundation | Configuration dependent | Presentation is not full desktop windowing |
| Independent monitor session | Partial | Configuration/system dependent | Ordinary apps cannot host arbitrary apps independently per display |
| Keyboard/pointer interaction inside shell | Implemented foundation | Ordinary app | System-wide interception not available |
| Alt+Tab/window switching | Not implemented | Privileged/platform | Requires platform task/window-manager access |
| Move/resize/minimise third-party windows | Not implemented | Privileged/AOSP/manufacturer | Not available to ordinary app |
| Real window decorations for third-party apps | Not implemented | Privileged/AOSP/manufacturer | Would require window-manager integration |
| File manager in user-granted tree | Implemented foundation | Ordinary app | Provider capabilities vary; unrestricted filesystem intentionally unavailable |
| Clipboard copy/paste in foreground | Not yet exposed as a dedicated shell utility | Ordinary app | Background monitoring intentionally restricted |
| Notification centre | Implemented foundation | Special user-granted listener access | Requires explicit activation; dismissal is platform-dependent |
| Wi-Fi/Bluetooth control | Not implemented | Privileged/platform settings | App should deep-link to Android settings rather than pretend control |
| System-wide status bar replacement | Not implemented | Privileged/AOSP | Requires SystemUI integration |
| Multi-display input routing | Not implemented | Manufacturer/AOSP | Input focus/routing is platform controlled |

## Interpretation

The largest product gap is not the shell UI. It is reliable, manufacturer-independent control of real application windows. That capability is fundamentally platform-owned.

OpenDesktop should therefore maintain two truths simultaneously:

1. The standard app can provide a useful launcher, desktop workspace, external display shell, file manager and notification centre.
2. A DeX-class universal window manager cannot be honestly delivered as a regular Android application.

## Decision rule for future system work

A privileged or AOSP feature is justified only when:

- the user-visible benefit is substantial;
- no official application-level API can reasonably provide it;
- the implementation can be isolated in an optional layer;
- security implications are documented;
- a reproducible build/test path exists;
- at least one physical device validates it.
