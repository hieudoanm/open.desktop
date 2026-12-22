# Android platform capability assessment

## Classification key

- **A — ordinary application:** available through public Android SDK APIs without special privileges.
- **B — configuration dependent:** public API exists, but behaviour depends on Android version, device configuration or manufacturer policy.
- **C — privileged permission:** requires a platform/signature/privileged permission or special user grant outside normal installation.
- **D — AOSP modification:** requires platform source changes.
- **E — manufacturer-specific:** depends on vendor behaviour or proprietary desktop modes.

## Display APIs

| Capability | Classification | Notes and official API surface |
| --- | --- | --- |
| Enumerate displays with `DisplayManager` | A | `DisplayManager.getDisplays()` exposes display IDs and display objects. |
| Listen for display add/remove/change | A | `DisplayManager.DisplayListener` is public. |
| Read size, density and refresh information | A/B | `Display`, `Display.Mode` and `DisplayMetrics` expose useful information, but exact mode control is limited. |
| Render application content on a secondary display using `Presentation` | A/B | Public API, but only where Android exposes a suitable presentation display. It does not create a full desktop window manager. |
| Independently host arbitrary third-party activities on a selected display | B/C/D/E | Ordinary applications cannot assume this. Behaviour depends on desktop windowing, activity embedding, vendor implementations or privileged platform integration. |
| Change physical monitor resolution | C/D/E | Not a general application capability. A scaling preference can only affect OpenDesktop's own UI. |
| Preserve independent desktop sessions per display | B/D/E | Android does not expose a universal multi-session desktop model to regular applications. |

References:
- <https://developer.android.com/reference/android/hardware/display/DisplayManager>
- <https://developer.android.com/reference/android/app/Presentation>
- <https://developer.android.com/reference/android/view/Display>

## Window management

| Capability | Classification | Notes |
| --- | --- | --- |
| Mark OpenDesktop activities resizable | A | `android:resizeableActivity` and configuration-change handling are available to applications. |
| Launch another application | A | Public intent/launcher APIs are available. |
| Freeform window behaviour | B/E | Depends on Android version, device configuration, developer options and vendor desktop modes. |
| Move/resize arbitrary third-party windows | C/D/E | A normal application is not the system window manager. |
| Track detailed running task/window state | C/B | Recent-task APIs are intentionally restricted and do not expose complete window state. |
| Alt+Tab system-wide task switching | C/D/E | Platform/window-manager owned. OpenDesktop must not fake it. |
| Draw decorations around real third-party windows | C/D/E | Requires window-manager integration or vendor platform support. |
| Snap windows into halves/quadrants | C/D/E for third-party windows; A for OpenDesktop-owned UI only | The shell can arrange its own UI, not arbitrary application windows. |

References:
- <https://developer.android.com/guide/topics/ui/multi-window>
- <https://developer.android.com/reference/android/app/ActivityOptions>
- <https://developer.android.com/reference/android/view/WindowManager>

## Input

| Capability | Classification | Notes |
| --- | --- | --- |
| Receive keyboard events inside OpenDesktop | A | Compose key-event handling is available when the shell has focus. |
| Receive mouse primary/secondary clicks inside OpenDesktop | A | Compose pointer input exposes pointer button state. |
| Hover, scroll and drag inside OpenDesktop | A | Compose pointer input supports these interactions. |
| Pointer icons inside OpenDesktop | A/B | `PointerIcon` and view pointer APIs exist, with platform-dependent fidelity. |
| Capture all shortcuts system-wide | C/D | Not appropriate or generally available to ordinary applications. |
| Trackpad gestures | A/B | Motion events and scrolling are available; system-wide gesture semantics remain platform-owned. |

References:
- <https://developer.android.com/reference/android/view/InputDevice>
- <https://developer.android.com/reference/android/view/KeyEvent>
- <https://developer.android.com/reference/android/view/MotionEvent>

## Application integration

| Capability | Classification | Notes |
| --- | --- | --- |
| Discover launchable applications | A with visibility constraints | `PackageManager.queryIntentActivities` with a launcher intent and matching `<queries>` declaration. |
| Display names and icons | A | `ResolveInfo`, `ApplicationInfo` and package-manager icon APIs. |
| Launch applications | A | Public launch intents. Android may apply background/foreground lifecycle restrictions. |
| Detect package install/update/removal | A | Package broadcast receivers, subject to modern receiver registration rules. |
| Observe precise foreground task state | B/C | Ordinary applications do not receive complete window-manager state. |

References:
- <https://developer.android.com/reference/android/content/pm/PackageManager>
- <https://developer.android.com/reference/android/content/pm/LauncherApps>

## Storage

| Capability | Classification | Notes |
| --- | --- | --- |
| User-selected folder access | A | Storage Access Framework tree grants. |
| Browse/open/rename/delete/create within a granted tree | A/B | `DocumentFile` supports common operations, but provider behaviour varies. |
| Copy/move files within granted storage | A/B | Implemented through streams; reliability depends on provider capabilities. |
| Unrestricted filesystem access | C/E | Not available to ordinary apps and not an OpenDesktop objective. |
| Indexed global file search | A with consent/B | Possible only for user-granted trees; indexing must be explicit, incremental and permission-aware. |
| USB storage visibility | B | Depends on device, provider and SAF exposure. |

References:
- <https://developer.android.com/guide/topics/providers/document-provider>
- <https://developer.android.com/reference/androidx/documentfile/provider/DocumentFile>
- <https://developer.android.com/reference/android/provider/MediaStore>

## Notifications and clipboard

| Capability | Classification | Notes |
| --- | --- | --- |
| Present notifications after listener access is enabled | C (special user grant) | `NotificationListenerService` requires explicit user activation in Android settings. |
| Dismiss notifications | C/B | Possible through the listener service where the platform permits it. |
| Clipboard copy/paste while foregrounded | A | Normal clipboard APIs. |
| Background clipboard monitoring | Restricted | Android intentionally limits this; OpenDesktop must not secretly monitor clipboard contents. |

## Conclusion

The correct initial product is a **standard Android desktop shell** that uses public APIs, adapts to external displays and remains honest about platform-owned window management. Deeper window control should only be designed after physical-device evidence demonstrates a meaningful gap.
