# AOSP integration feasibility assessment

## Current decision

OpenDesktop should **not** create an AOSP fork at this stage.

The application layer is still being validated, no physical-device compatibility matrix exists, and the exact upstream desktop-windowing gaps are not yet measured. Forking Android now would create a large maintenance burden before proving that the additional capabilities are necessary.

## AOSP components relevant to a future system layer

| Component | Relevance |
| --- | --- |
| SystemUI | System taskbar, status area, notification presentation, desktop overview |
| WindowManagerService | Real window placement, resizing, focus, snapping and z-order |
| ActivityTaskManagerService | Tasks, activities, display assignment and multi-window lifecycle |
| DisplayManagerService | Physical/virtual display topology and display power/state |
| InputManagerService | Global input routing, pointer capture and keyboard/mouse behaviour |
| Shell transitions | Modern transition/window-animation integration |

## Potential OpenDesktop System responsibilities

If justified later, an optional system layer could provide:

- a privileged desktop session service;
- system-owned taskbar/window controls;
- third-party window assignment to displays and workspaces;
- window snapping and focus integration;
- accurate task/window state for the application switcher;
- desktop-oriented notification presentation;
- controlled IPC back to the unprivileged shell.

## Security constraints

- Privileged APIs must not be exposed broadly to unprivileged third-party applications.
- IPC endpoints need explicit permission checks and narrow schemas.
- Notification and clipboard data require minimisation and user visibility.
- SystemUI/window-manager changes must be small enough to audit.
- A proof of concept must not weaken application sandboxing.

## Proof-of-concept prerequisites

Before selecting a development device, document:

1. unlockable bootloader and reproducible device tree;
2. kernel/source availability;
3. vendor image availability;
4. display/output driver support;
5. input, audio, Wi-Fi and Bluetooth support;
6. recovery path if the build fails;
7. upstream AOSP version alignment;
8. patch size and maintenance cost.

## Distribution strategy

Two distributions may eventually coexist:

### Standard Android application

- no root;
- no privileged permissions;
- useful desktop shell;
- installable on ordinary devices;
- primary public distribution.

### Optional system-integrated build

- device-specific;
- reproducible;
- explicitly documented hardware support;
- security-reviewed;
- only for capabilities impossible in the standard app.

The standard application must remain useful independently. OpenDesktop must not silently abandon it after creating a system prototype.
