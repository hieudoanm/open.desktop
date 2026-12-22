# Phase 2 — External Display and Desktop Sessions

## Objective

Implement external display detection, display configuration and desktop session management.

The objective is to transition from a phone launcher into a monitor-oriented desktop experience.

## 2.1 Display discovery

Implement DisplayManager integration.

Features:
- Detect available displays.
- Identify the primary display.
- Identify external displays.
- Detect display connection.
- Detect display disconnection.
- Detect display changes.
- Track display IDs.
- Retrieve display dimensions.
- Retrieve density.
- Retrieve refresh rate where available.
- Retrieve supported display modes where exposed.

Do not assume every secondary display is an external monitor.

## 2.2 Display lifecycle

Create a display lifecycle manager.

Handle:
- Initial connection.
- New display connection.
- Display removal.
- Display configuration changes.
- Rotation changes.
- Density changes.
- Application recreation.
- Process lifecycle changes.

Prevent duplicate display sessions.

Clean up listeners and resources appropriately.

## 2.3 Desktop session

Introduce a DesktopSession abstraction.

A session should represent the desktop experience associated with a particular display.

Responsibilities:
- Display identification.
- Desktop layout.
- Session state.
- Display configuration.
- Session lifecycle.
- User preferences.

Do not assume multiple displays can independently host arbitrary applications through a regular Android application.

## 2.4 External desktop interface

Create an external-display-specific interface.

The external display should use:
- Desktop navigation.
- Desktop taskbar.
- Desktop launcher.
- Larger application icons.
- Desktop context menus.
- Appropriate scaling.
- Desktop-oriented spacing.

The phone should remain usable.

Where Android permits it, the phone can retain its normal interface while the external display presents the desktop shell.

## 2.5 Resolution and scaling

Implement responsive display handling.

Support:
- Different resolutions.
- Different aspect ratios.
- Different densities.
- Landscape and portrait displays.
- Display configuration changes.

Provide user-facing scaling preferences only where the platform allows meaningful control.

Do not promise that an ordinary application can change physical monitor resolution.

## 2.6 Display settings

Implement:
- Current display information.
- Display identification.
- Connection status.
- Desktop scaling preference.
- Layout preference.
- Display-specific configuration where supported.

## 2.7 Session transitions

Define behaviour for:

### Monitor connected
- Detect the display.
- Create or activate the desktop session.
- Display the desktop interface.

### Monitor disconnected
- Close or suspend the external desktop session.
- Release display resources.
- Preserve user configuration.
- Avoid crashing the application.

### Display configuration changed
- Recalculate the layout.
- Update scaling.
- Preserve session state.

## 2.8 Compatibility

Implement graceful fallback.

If the device lacks native external video output, clearly communicate that hardware limitation.

If a device exposes a secondary display but lacks desktop windowing, support the available display presentation features without claiming full DeX functionality.

## 2.9 Testing

Test:
- Display detection.
- Display removal.
- Reconnection.
- Multiple display configurations where supported.
- Different resolutions.
- Rotation.
- Density changes.
- Lifecycle interruptions.

Use an emulator for simulated display testing and physical devices for actual video-output validation.

## Deliverables

- Display manager.
- Desktop session manager.
- External display interface.
- Display configuration settings.
- Compatibility handling.
- Integration tests.

## Acceptance criteria

On a compatible Android device, connecting an external display should allow OpenDesktop to establish a monitor-oriented desktop session.

Disconnecting the display must not crash or corrupt the application state.

Document the limitations of each tested device.