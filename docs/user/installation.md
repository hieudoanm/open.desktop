# Installation and initial setup

## Requirements

- Android 8.0 (API 26) or newer.
- A build of OpenDesktop installed as an APK.
- Optional: external monitor, USB-C/DisplayPort-compatible cable or dock, keyboard and mouse.

Android device support varies. Do not assume that USB-C charging implies external video output.

## Installation

1. Obtain the APK from a trusted project release or build it locally.
2. Install it using Android's package installer.
3. Open OpenDesktop.
4. Optionally select OpenDesktop as the home application when Android prompts you.

If you build locally, never install APKs or signing keys supplied through untrusted channels.

## First-use workflow

1. Open the launcher from the taskbar.
2. Use an application's menu to pin it or add it to the desktop.
3. Drag desktop icons to arrange them; they snap to the desktop grid.
4. Open settings to configure wallpaper, theme, icon size, taskbar position and scaling.
5. Choose a storage location before using the file manager.
6. Enable notification listener access manually if you want desktop notifications.

## Keyboard and mouse

Within the OpenDesktop shell:

- Meta opens the application launcher.
- Ctrl+K opens global search.
- Escape closes menus and panels.
- Primary click selects or activates.
- Secondary click opens contextual actions where supported.
- Dragging moves desktop icons.

Android, the focused application or the manufacturer desktop environment may own other shortcuts.

## Storage access

OpenDesktop uses Android's Storage Access Framework. You must explicitly choose a folder before file browsing is available. This is a privacy-preserving platform boundary, not an arbitrary product restriction.

## Notification access

Android requires notification listener access to be enabled manually. OpenDesktop links to the appropriate system settings screen and does not attempt to bypass the permission flow.
