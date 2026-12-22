# Requirements and installation

## Requirements

- Android 8.0 (API 26) or newer.
- A build of OpenDesktop installed as an APK.
- Optional: external monitor, USB-C/DisplayPort-compatible cable or dock,
  keyboard and mouse.

Android device support varies. Do not assume that USB-C charging implies
external video output — see [External displays](../guides/external-display.md).

## Installation

1. Obtain the APK from a trusted project release or build it locally
   (see [Build from source](#build-from-source)).
2. Install it using Android's package installer.
3. Open OpenDesktop.
4. Optionally select OpenDesktop as the home application when Android prompts
   you.

If you build locally, never install APKs or signing keys supplied through
untrusted channels.

## Build from source

```bash
git clone https://github.com/hieudoanm/open.desktop.git
cd open.desktop
make verify
./scripts/install.sh --launch
```

Requirements: JDK 21 and the Android SDK. The install script builds the debug
APK and pushes it to a USB-connected device with USB debugging enabled.

## First-use workflow

1. Open the launcher from the taskbar.
2. Use an application's menu to pin it or add it to the desktop.
3. Drag desktop icons to arrange them; they snap to the desktop grid.
4. Open settings to configure wallpaper, theme, icon size, taskbar position
   and scaling.
5. Choose a storage location before using the file manager.
6. Enable notification listener access manually if you want desktop
   notifications — see
   [Permissions and data access](../guides/permissions-and-data.md).
