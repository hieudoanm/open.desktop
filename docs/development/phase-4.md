# Phase 4 — Productivity and Desktop Applications

## Objective

Implement the core productivity features required to make OpenDesktop useful as a desktop computing environment.

## 4.1 File manager

Build a native file manager using Android storage APIs.

Features:

### Navigation
- Home.
- Recent files.
- Downloads.
- Documents.
- Images.
- Videos.
- Audio.
- External storage where accessible.

### File operations
- Open.
- Copy.
- Move.
- Rename.
- Delete.
- Create folder.
- Search.
- Sort.
- Filter.
- Multi-selection.

### Presentation
- Grid view.
- List view.
- File details.
- File size.
- Modification date.
- File type.
- File previews where supported.

### Interaction
- Right-click context menu.
- Drag and drop where supported.
- Keyboard navigation.
- Multi-file selection.
- Copy and paste.

Respect Android storage restrictions and permission boundaries.

Do not promise unrestricted filesystem access.

## 4.2 Clipboard manager

Implement clipboard integration using Android clipboard APIs.

Features:
- Copy.
- Paste.
- Cut where supported.
- Clipboard text history where permitted.
- Clipboard preview.
- Clear clipboard history.

Respect Android background clipboard restrictions.

Do not secretly monitor clipboard contents.

## 4.3 Notification centre

Implement desktop notification presentation.

Features:
- Notification list.
- Notification grouping.
- Notification dismissal where permitted.
- Notification timestamps.
- Application identification.
- Notification preferences.

Investigate NotificationListenerService.

Request notification access explicitly from the user where necessary.

## 4.4 System status

Improve system tray information.

Include:
- Battery.
- Network.
- Wi-Fi.
- Bluetooth.
- Display connection.
- Date.
- Time.

Use supported Android APIs.

For settings that require privileged system access, provide a link to the appropriate Android settings screen rather than pretending to control them.

## 4.5 Desktop settings expansion

Add:

### Display
- Display information.
- Scaling preferences.
- Layout preferences.

### Input
- Keyboard shortcuts.
- Pointer preferences.
- Mouse sensitivity where available.

### Personalisation
- Wallpaper.
- Theme.
- Accent colour.
- Taskbar layout.
- Desktop icons.

### Applications
- Pinned applications.
- Application categories.
- Launcher preferences.

### System
- Diagnostics.
- Permissions.
- About.
- Version information.

## 4.6 Search

Implement a global desktop search experience.

Search:
- Installed applications.
- Desktop shortcuts.
- Indexed accessible files.
- Settings.

Features:
- Keyboard-first interaction.
- Search ranking.
- Recent searches.
- Search categories.
- Fast results.

Avoid expensive filesystem scanning during normal search interactions.

Implement indexing carefully with user consent and appropriate storage permissions.

## 4.7 Application utilities

Evaluate additional desktop utilities:

- Calculator.
- Text editor.
- Image viewer.
- PDF viewer integration.
- Archive manager integration.
- Terminal integration where practical.

Do not implement unnecessary applications simply to increase the feature count.

Prioritise utilities that make a phone useful as a desktop computer.

## 4.8 Desktop productivity experience

Implement:
- Recent items.
- Quick access.
- Favourite locations.
- Desktop shortcuts.
- File drag-and-drop where supported.
- Application quick actions.
- Window restoration where possible.

## 4.9 Testing

Test:
- File operations.
- Storage permission handling.
- External storage.
- Clipboard.
- Notification access.
- Search.
- Settings.
- Desktop utility integration.

## Deliverables

- Functional file manager.
- Clipboard integration.
- Notification centre.
- Enhanced system tray.
- Global search.
- Expanded settings.
- Productivity utilities where justified.

## Acceptance criteria

A user should be able to perform common desktop productivity tasks without constantly returning to the standard Android phone interface.

File and notification functionality must respect Android's permissions and lifecycle restrictions.