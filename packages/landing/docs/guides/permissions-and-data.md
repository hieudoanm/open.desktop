# Permissions and data access

OpenDesktop requests the minimum access required for its visible features.

## Declared Android permission

| Permission | Type | Purpose |
| --- | --- | --- |
| `android.permission.ACCESS_NETWORK_STATE` | Install-time, normal | Reads network connectivity type and updates the system-tray network indicator. It does not grant access to network traffic. |

## Special access controlled by Android

| Capability | How it is enabled | What OpenDesktop does with it |
| --- | --- | --- |
| Notification listener access | Explicitly enabled by the user in Android settings | Reads notification app, title, text and timestamp for the desktop notification centre. Dismissal uses the platform listener API where supported. |
| Storage trees | User picks a folder in the file manager (SAF) | Browse, open, create, rename, delete, copy and paste files inside the granted tree only. |

## Data stored locally

OpenDesktop stores the following in application-private DataStore preferences:

- appearance, taskbar, interaction and scaling preferences;
- favourite, pinned and desktop application package names;
- recent launch timestamps;
- workspace names and shortcut assignments;
- desktop icon grid positions;
- the URI of the user-selected storage tree.

Clipboard history is memory-only, disabled by default, limited to 20 entries
and cleared when the process ends or the user clears it. It is not persisted.

## Network behaviour

Core functionality is local-first. The application does not require telemetry
or an account. Dependency/build tools may access the network during
development, but that is separate from runtime application behaviour.

## Data not intentionally collected

- Contacts.
- Precise location.
- Microphone or camera input.
- Advertising identifiers.
- Analytics or telemetry.
- Background clipboard contents.
