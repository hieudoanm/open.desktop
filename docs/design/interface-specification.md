# Interface specification

## Desktop

### Structure

```text
┌──────────────────────────────────────────────────────────────────┐
│ workspace chips                                             +    │
│                                                                  │
│  [icon]       [icon]                                             │
│  label        label                                              │
│                                                                  │
│                                                                  │
│                                                                  │
├──────────────────────────────────────────────────────────────────┤
│ launcher search  pinned apps        status  files settings clock │
└──────────────────────────────────────────────────────────────────┘
```

The taskbar may alternatively be placed at the top.

### Behaviour

- Desktop shortcuts are user-selected applications.
- Icons snap to a grid after dragging.
- Selection is visually distinct but subtle.
- A right-click/long-press menu exposes open, favourite, pin and desktop actions.
- Empty desktops explain how to add applications.

## Application launcher

### Structure

- Title and close control.
- Search field at the top.
- Category filter row.
- Alphabetical/search-ranked application list.
- Per-application overflow/context menu.

### Required behaviour

- Application scanning occurs in a repository, not during recomposition.
- Search is local and immediate.
- Recently launched applications are prioritised when the query is empty.
- Applications can be opened, favourited, pinned or added to desktop.
- Missing/unavailable launch activities produce clear errors.

## Taskbar

### Contents

- Launcher button.
- Search button.
- Pinned application icons.
- External display indicator when Android reports one.
- Network indicator when available.
- Battery percentage when available.
- Notifications, files and settings buttons.
- Clock/date when enabled.

### Constraints

System indicators must reflect only information available through supported APIs. They are status surfaces, not privileged system toggles.

## Settings

Settings are grouped into cards:

1. Appearance — theme, wallpaper, accent, icon size and spacing.
2. Taskbar — visibility, clock and position.
3. Desktop interaction — icons, double-click and reduced animations.
4. System — display, files, notifications, limitations, reset and version.

Reset requires confirmation because it removes OpenDesktop preferences and shortcuts.

## Display panel

Shows every display visible to Android:

- name and ID;
- resolution;
- refresh rate;
- density;
- state;
- primary/external classification.

The scaling preference applies to OpenDesktop's own UI. The panel explicitly discloses that ordinary applications cannot change physical monitor resolution.

## File manager

### Initial state

The user must choose a storage tree through the system picker. This is intentional: it makes scoped access and user consent explicit.

### Browser state

- Breadcrumb-style current path.
- Up navigation.
- Folder creation.
- List of directories before files.
- Name, type, size and modification date.

### Operations

Implemented operations:

- open;
- copy;
- cut/move through copy-then-delete after successful copy;
- paste;
- rename;
- delete after confirmation;
- create folder.

Drag-and-drop import/export and multi-selection are roadmap items, not advertised as complete.

## Notification centre

- Explains the special notification-access requirement.
- Links to Android's notification listener settings.
- Lists application, title, text and timestamp when access is active.
- Supports local clearing and listener-mediated dismissal where Android permits it.

## Global search

Searches:

- installed applications;
- OpenDesktop settings destinations;
- file names inside the explicitly granted storage tree.

The empty state explains the scoped-file limitation. Search must not scan the filesystem continuously in the background.

## External display presentation

When a secondary display is visible, OpenDesktop attempts to show its shell using Android `Presentation`. The presentation is not represented as a universal multi-window desktop environment.

## Accessibility

- Interactive controls have content descriptions or visible labels.
- Keyboard focus must remain discoverable.
- Colour is not the sole carrier of state.
- Text must remain readable when system font scaling changes.
