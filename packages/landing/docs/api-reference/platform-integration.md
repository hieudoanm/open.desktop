# Platform integration

The Android APIs OpenDesktop builds on — and the hard boundaries of what a
normal (unprivileged, non-root) application can do.

## APIs used

| Android API | Used for |
| --- | --- |
| `PackageManager` | Discovering launchable applications, labels and icons |
| `DisplayManager` | External display detection and display metadata |
| `Presentation` | Rendering the desktop shell on an external display |
| `NotificationListenerService` | Notification centre (user-granted special access) |
| Storage Access Framework | User-scoped file browsing and file operations |
| `DataStore` (Preferences) | Persisting settings, shortcuts and positions |
| `Input` / key events | Keyboard shortcuts and desktop interaction |
| `ConnectivityManager` | Network status indicator (`ACCESS_NETWORK_STATE`) |

## Declared permission

`android.permission.ACCESS_NETWORK_STATE` — install-time, normal protection
level. No runtime permissions are requested.

## Special access (user-granted, not manifest permissions)

- **Notification listener** — enabled manually in Android settings.
- **Storage trees** — granted per-folder through the SAF picker.

## What the platform does not allow

These require privileged integration (AOSP, system apps, root, or
manufacturer desktop modes) and are **not** implemented — they are documented
limitations, not missing features:

- Moving, resizing, minimising or decorating third-party application windows.
- Replacing or overlaying Android System UI.
- Assigning arbitrary apps to displays or workspaces.
- System-wide keyboard shortcut interception (Alt+Tab, Meta chords).
- Universal external-display control independent of hardware support.

Where a capability genuinely requires system integration, it is tracked in the
repository's
[system-integration gap analysis](https://github.com/hieudoanm/open.desktop/blob/master/docs/research/system-integration-gap-analysis.md).
