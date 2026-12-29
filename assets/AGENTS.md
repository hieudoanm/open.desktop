# AGENTS.md — assets/

Brand asset pipeline for OpenDesktop. Small, strict rules — read before editing.

## Source of truth

- `branding/svg/*.svg` is canonical. **Never edit files under `branding/png/`** — they are generated.
- `branding/licenses/` must contain the license for every third-party glyph/font used in an SVG (currently `phosphor-icons.txt` for the PiDesktop mark).

## Icon conventions

- `opendesktop-icon.svg`: 108×108 viewBox, black `#000` circle + white glyph. The glyph is the `PiDesktop` path from react-icons/pi at `translate(19.54 17.38) scale(0.26923)`.
- Keep SVGs self-contained: no external refs, fonts, or raster embeds.
- When the mark changes, mirror it into `packages/apps/native/mobile/android/app/src/main/res/drawable/ic_launcher.xml` (Android vector drawable port) — there is no automated sync yet.

## Commands

```bash
make assets                    # regenerate all PNGs (delegates to assets/sync-assets.sh)
./assets/svg-to-png.sh         # default sizes: 48 96 192 512 1024
./assets/svg-to-png.sh 256     # custom size list
```

- Renderer preference: `rsvg-convert`, fallback `magick`. Script fails loudly if neither exists.
- Output naming is fixed: `branding/png/<svg-basename>-<size>.png`. Adding a new SVG automatically produces its PNG set on next run.
- `assets/sync-assets.sh` is the stable entry point — `Makefile` and docs call it, not `svg-to-png.sh` directly.

## Checklist for a branding change

1. Edit/create the SVG in `branding/svg/`.
2. Add/update the license file if a new third-party mark is used.
3. `make assets` to regenerate PNGs.
4. Update `ic_launcher.xml` if the app icon changed.
5. Commit SVG + PNGs + license together.
