# packages/apps — open.desktop applications

The desktop environment itself — a free, open-source Android launcher with taskbar, workspaces, file manager and notifications.

## Platforms

| Path | App | Status |
| ---- | --- | ------ |
| [`mobile/android`](mobile/android/) | Native Android launcher — the product itself | active |

Future platforms slot in as sibling directories — `apps/mobile/…`,
`apps/desktop/<toolkit>/` — without touching shared logic.

## Conventions

- Shared logic lives outside the apps layer — clients are thin shells that wire UI events to it, never reimplement domain behavior.
- Desktop packaging artifacts (`.app` bundles, DMGs, installers) are built per-app and published through the repo's release automation.
- Branding comes from the canonical sources in [`assets/branding/`](../../../assets/branding/) — never hand-edit generated icons or hand-draw replacements.
- No telemetry or analytics in any client.

## See also

- [`packages/landing/`](../landing/) — the product landing site
