# Phase 5 — Advanced System Integration and AOSP

## Objective

Investigate the limitations of the ordinary OpenDesktop application and determine which capabilities require deeper integration with Android.

This phase should not automatically turn the project into a custom Android ROM.

Evaluate the cost and benefit of every system-level modification.

## 5.1 System integration assessment

Review all functionality implemented in Phases 1–4.

Classify each feature:

- Fully supported by ordinary Android applications.
- Partially supported.
- Dependent on Android desktop mode.
- Dependent on manufacturer-specific capabilities.
- Requires privileged permissions.
- Requires AOSP modifications.

Produce a system integration gap analysis.

## 5.2 AOSP investigation

Study the relevant Android Open Source Project components.

Investigate:

- SystemUI.
- WindowManagerService.
- ActivityTaskManagerService.
- DisplayManagerService.
- InputManagerService.
- Shell transitions.
- Desktop windowing implementation.
- Task management.
- Display management.
- Multi-window behaviour.

Use source code and official platform documentation.

Document the boundaries of the Android system components.

## 5.3 Desktop System UI

Evaluate whether OpenDesktop should provide a custom SystemUI implementation.

Potential features:
- System taskbar.
- Desktop status area.
- Window controls.
- Desktop notification presentation.
- Desktop overview.
- System-level display switching.

Determine which features can be implemented as separate modules and which require privileged system integration.

## 5.4 Advanced window manager integration

Investigate the possibility of implementing deeper support for:

- Freeform windows.
- Window positioning.
- Window resizing.
- Window snapping.
- Multi-window layouts.
- Desktop workspaces.
- Application focus.
- Task switching.

Prefer upstream-compatible AOSP modifications.

Avoid unnecessarily maintaining a large fork of Android.

## 5.5 Custom Android build

Create a feasibility assessment for building a custom AOSP image.

Investigate:
- Supported development devices.
- Bootloader unlocking.
- Device trees.
- Vendor images.
- Kernel compatibility.
- Hardware abstraction layers.
- Graphics drivers.
- Display output.
- Audio.
- Connectivity.
- OTA updates.

Choose one development device for a proof of concept only if the required source and hardware support are available.

Do not claim compatibility with other devices based on a successful build for one model.

## 5.6 OpenDesktop System architecture

If justified, design an additional system integration layer.

Responsibilities:
- Privileged desktop services.
- Window manager integration.
- System UI integration.
- Display management.
- Desktop session lifecycle.

Keep OpenDesktop Shell and OpenDesktop Core reusable across ordinary Android installations.

## 5.7 Security

Review:
- Privileged permissions.
- Application isolation.
- System services.
- IPC.
- File access.
- Notification access.
- Clipboard handling.
- User consent.

Avoid exposing privileged interfaces to untrusted applications.

## 5.8 Performance

Measure:
- Memory consumption.
- CPU utilisation.
- Startup time.
- Display rendering.
- Input latency.
- Battery consumption.
- Thermal behaviour.

Test on actual hardware.

## 5.9 Distribution strategy

Evaluate two distributions:

### Standard Android application
For supported features that do not require system privileges.

### Custom AOSP build
For devices and users requiring deeper integration.

Keep the standard application useful independently.

## Deliverables

- AOSP feasibility report.
- System integration gap analysis.
- Advanced architecture proposal.
- Privileged API security assessment.
- Hardware proof-of-concept plan.
- Optional custom system implementation.

## Acceptance criteria

The project must have a clear distinction between application-level and system-level functionality.

Any AOSP integration must have a reproducible build process, documented hardware requirements, security review and physical device validation.

Do not introduce an AOSP fork unless it provides meaningful capabilities that cannot reasonably be achieved otherwise.