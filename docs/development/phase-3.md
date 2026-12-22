# Phase 3 — Desktop Interaction and Window Management

## Objective

Turn the desktop shell into a practical desktop interaction environment.

Prioritise native Android desktop-windowing integration where supported.

## 3.1 Keyboard support

Implement a keyboard input system.

Support:
- Key event handling.
- Modifier keys.
- Keyboard shortcuts.
- Shortcut registration.
- Shortcut conflict detection.
- Shortcut customisation.

Initial shortcuts:

- Super/Meta: Open application launcher.
- Alt + Tab: Switch applications where permitted.
- Ctrl + C: Copy where supported.
- Ctrl + V: Paste where supported.
- Ctrl + X: Cut where supported.
- Ctrl + A: Select all where supported.
- Escape: Close menus and dialogs.
- Alt + F4: Close focused application window where supported.

Do not intercept shortcuts unnecessarily when an application should receive them.

## 3.2 Mouse support

Implement:
- Primary click.
- Secondary click.
- Double-click.
- Pointer movement.
- Scroll wheel.
- Hover states.
- Drag interactions.
- Pointer icon feedback.
- Focus interactions.

Support right-click context menus throughout the desktop shell.

## 3.3 Trackpad support

Investigate Android's exposed trackpad gestures.

Implement where supported:
- Pointer movement.
- Scrolling.
- Two-finger scrolling.
- Gesture handling.
- Cursor acceleration or sensitivity preferences where exposed.

Do not invent unsupported system-wide gesture capabilities.

## 3.4 Desktop application window integration

Investigate and integrate Android's native desktop windowing support.

The objective is to allow applications to appear as independent desktop windows when the platform supports it.

Investigate:
- Freeform windowing.
- Multi-window mode.
- ActivityOptions.
- Resizable activity configuration.
- Window focus.
- Task management.
- Application lifecycle.

Clearly distinguish between:
- Native Android-managed windows.
- Windows belonging to OpenDesktop itself.
- Windows that require privileged system integration.

Do not create fake window representations that cannot interact with real application content.

## 3.5 Window interaction

Where platform capabilities permit, implement:

- Window focus tracking.
- Window state tracking.
- Minimise and restore integration.
- Window switching.
- Window positioning.
- Window resizing.
- Full-screen integration.
- Application closing.

Do not claim that a regular application can independently move or resize arbitrary third-party application windows.

## 3.6 Window decorations

Design desktop-style window decorations where appropriate.

Include:
- Window title.
- Application icon.
- Close control.
- Minimise control.
- Maximise/restore control.
- Window border.
- Resize affordances.

Avoid drawing duplicate title bars around applications that already have native system-managed desktop decorations.

## 3.7 Window snapping

Implement snapping for windows that OpenDesktop controls or for which the platform provides integration.

Layouts:
- Left half.
- Right half.
- Top half.
- Bottom half.
- Four quadrants.
- Full screen.

Support drag-to-edge interactions where feasible.

## 3.8 Application switching

Implement an application switcher.

Features:
- Application identity.
- Available running-task information.
- Keyboard navigation.
- Mouse selection.
- Current application indication.

Only display running-state information that can actually be observed through supported APIs.

## 3.9 Workspaces

Implement workspace concepts for OpenDesktop-controlled desktop content.

Features:
- Multiple workspaces.
- Workspace creation.
- Workspace switching.
- Workspace naming.
- Workspace persistence.

Clearly document whether third-party Android application windows can be independently assigned to workspaces on the target platform.

## 3.10 Performance

Ensure:
- Low input latency.
- Smooth pointer movement.
- Efficient recomposition.
- Minimal background work.
- No unnecessary polling.
- Correct event lifecycle handling.

## 3.11 Testing

Test:
- Keyboard input.
- Shortcut behaviour.
- Mouse interactions.
- Trackpad behaviour.
- Window lifecycle.
- Application switching.
- Window focus.
- Snapping.
- Workspaces.
- Device compatibility.

## Deliverables

- Input manager.
- Keyboard shortcut system.
- Mouse interaction system.
- Trackpad support where exposed.
- Native desktop windowing integration.
- Window decorations where applicable.
- Application switcher.
- Workspace foundation.

## Acceptance criteria

The desktop shell must provide reliable keyboard and pointer interactions.

On compatible Android desktop environments, real application windows should integrate with the desktop experience.

Unsupported window-management operations must have documented limitations and must not be simulated as completed functionality.