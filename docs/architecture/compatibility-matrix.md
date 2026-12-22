# Hardware compatibility matrix

## Important interpretation rules

- A USB-C connector does **not** imply DisplayPort Alternate Mode or external video output.
- External video output does **not** imply Android desktop windowing.
- Manufacturer desktop modes are not interchangeable with AOSP behaviour.
- Entries marked *theoretical* are not verified compatibility claims.
- Physical-device validation is required before a device can be described as supported.

## Current verification status

No physical device results have been recorded for this rebuild. The table below is a research matrix, not a support promise.

| Manufacturer / device family | External video capability | Native desktop or freeform capability | Expected OpenDesktop application behaviour | Verification status |
| --- | --- | --- | --- | --- |
| Google Pixel 8 and later (selected models) | DisplayPort Alternate Mode is available on selected hardware | Android desktop windowing support varies by Android version/configuration | Display discovery and Presentation may work; third-party window control remains platform-dependent | Theoretical — requires device testing |
| Samsung Galaxy S/Tab DeX devices | Generally available on DeX-capable models | Samsung DeX provides manufacturer desktop windowing | OpenDesktop can act as a shell/launcher; real application windows are managed by Samsung/platform behaviour | Theoretical — requires device testing |
| Motorola Smart Connect / Ready For devices | Available on supported models | Manufacturer desktop mode varies by model | OpenDesktop can complement but not replace manufacturer window management | Theoretical — requires device testing |
| Nothing Phone | Hardware capability varies by generation/model | No universal assumption | Must be tested per model | Unverified |
| Xiaomi/Redmi/Poco | Hardware capability varies substantially; many models lack video output | Manufacturer-specific | External display features may be unavailable even though USB-C is present | Unverified |
| Emulator with simulated secondary display | Simulated | Depends on image/configuration | Useful for lifecycle and layout testing only | Not physical evidence |

## Physical test record template

Every validated device must be recorded with actual observations:

| Field | Value |
| --- | --- |
| Device model |  |
| Build fingerprint |  |
| Android version / security patch |  |
| USB-C DisplayPort Alternate Mode | yes / no / unknown |
| External display detected | yes / no |
| Presentation displayed | yes / no |
| Native desktop/freeform windows | yes / no / partial |
| Keyboard shortcuts | verified behaviour |
| Mouse and right-click | verified behaviour |
| Display disconnect/reconnect | verified behaviour |
| Known limitations |  |
| Tester/date |  |

## Initial test priorities

1. A Pixel device with documented DisplayPort Alternate Mode.
2. A Samsung DeX device.
3. A Motorola Smart Connect/Ready For device.
4. A device with USB-C but no video output, as a negative compatibility test.
5. An emulator with a simulated secondary display for lifecycle regression testing.

## Graceful fallback requirements

When hardware support is absent, OpenDesktop must:

- continue operating as an on-device desktop shell;
- clearly report that Android cannot see an external display;
- avoid claiming that a monitor session exists;
- preserve settings and avoid crashes during connection changes.
