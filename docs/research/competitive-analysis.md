# Competitive and adjacent-project analysis

Research date: 22 December 2026. Maintenance status changes quickly; repository links and licence fields should be re-verified before making release claims.

## Proprietary platform experiences

| Product | Architecture and capabilities | Strengths | Limitations for OpenDesktop users |
| --- | --- | --- | --- |
| Samsung DeX | Deeply integrated manufacturer desktop mode with platform/window-manager access | Polished multi-window experience, strong display/input integration, broad Samsung device testing | Manufacturer-dependent, proprietary, limited user control over implementation and availability |
| Motorola Smart Connect / Ready For | Manufacturer desktop/connectivity suite | Integrated phone/PC workflows and vendor-tuned external display behaviour | Manufacturer-dependent, proprietary, feature availability varies by model |
| Android native desktop mode | Platform capability under active evolution | Potentially vendor-independent and upstream-aligned | Configuration and exposure vary by Android version/device; ordinary applications do not control all behaviour |
| Huawei Desktop Mode | Manufacturer integrated desktop mode | Polished on supported devices | Manufacturer-dependent and proprietary |

## Desktop-environment references

| Product | Relevant lessons |
| --- | --- |
| KDE Plasma | Highly configurable taskbar, workspaces, keyboard interaction, coherent system settings, explicit window-management model |
| GNOME | Strong search-centric workflow, restrained visual hierarchy, accessibility emphasis |
| macOS | Consistent spacing, high-quality window controls, predictable menu/context behaviour |
| Linear/Raycast | Keyboard-first command surfaces, focused search UI, restrained modern visual language |

These are UX references, not source-code dependencies.

## Open-source and adjacent Android projects

| Project | Current public information | Relevance to OpenDesktop |
| --- | --- | --- |
| `Genymobile/scrcpy` | Actively maintained screen mirroring/control tool; Apache License 2.0 | Demonstrates high-quality input/video integration over adb, but its architecture is host-driven mirroring rather than an on-device desktop shell. |
| `dotnetdreamer/open-android-dex` | Public GitHub project reported as GPL-3.0, active in 2026; combines phone-side launcher, PC desktop integration, windowing claims and Linux environment components | Very close product vision. Its PC/adb-mediated capabilities must not be confused with what a standalone ordinary Android app can do. |
| `NarYuki/Dextop` | Public GitHub project reported as GPL-3.0, active in 2026; uses virtual displays and a privileged-access runtime for app launching, placement and input | Demonstrates what becomes possible with privileged/system integration, but that architecture differs from OpenDesktop's no-root baseline. |
| `Lordof21/OpenDex` | Public GitHub project reported as GPL-3.0, created in 2026; Windows host, adb/scrcpy-based, one window per phone app | Useful evidence for host-side virtual display/window separation; not an independent Android shell. |
| Older `nathaneltitane/dextop` Linux-on-Android project | GPL-3.0 shell-script/Linux workstation project | Different product category: Linux environment bootstrapping rather than Android desktop shell. |

## Strategic conclusions

1. **The no-root shell remains valuable.** Many users cannot or do not want to install a custom ROM or use adb-mediated privileged runtimes.
2. **Do not imitate privileged projects' claims.** Features that require adb, Shizuku-like privileged access, system signatures or AOSP changes must be labelled accordingly.
3. **Differentiate on local-first architecture.** OpenDesktop should not require a PC, account, cloud service or telemetry.
4. **Prefer upstream alignment.** If Android's native desktop windowing becomes broadly available, OpenDesktop should integrate with it rather than maintain unnecessary window-management hacks.
5. **Compatibility is a hardware matrix problem.** Manufacturer independence cannot be claimed without physical validation across devices.

## Feature comparison

| Capability | Samsung/Motorola modes | Host/scrcpy-based projects | Privileged virtual-display projects | OpenDesktop standard app |
| --- | --- | --- | --- | --- |
| Runs without PC | yes | usually no | yes | yes |
| Runs without root/system privileges | yes | yes on phone side, depending on setup | often no | yes |
| Controls real third-party windows | yes | host windows yes, Android windows indirectly | yes/partial | no general capability |
| Manufacturer independent | no | often yes | partial | goal, not yet physically verified |
| Local-first | mostly | mostly | mostly | yes |
| Open-source | no | often yes | yes | yes |

