# Assets

Canonical source for OpenDesktop brand assets. Everything under `branding/` is
generated or derived — edit the SVG, never the PNGs.

## Layout

```
assets/
├── branding/
│   ├── svg/
│   │   └── opendesktop-icon.svg      # canonical 108×108 app icon (source of truth)
│   ├── png/
│   │   └── opendesktop-icon-{48,96,192,512,1024}.png   # generated rasters
│   └── licenses/
│       └── phosphor-icons.txt        # MIT license for the Phosphor glyph
├── svg-to-png.sh                     # SVG → PNG renderer (all sizes)
└── sync-assets.sh                    # entry point used by `make assets`
```

## The icon

`opendesktop-icon.svg` is a black circle (`#000`) carrying a white `PiDesktop`
glyph — the desktop-monitor mark from
[react-icons/pi](https://github.com/react-icons/react-icons) (Phosphor Icons,
MIT License; see `branding/licenses/phosphor-icons.txt`).

Rules:

- **SVG is the only editable source.** PNGs are build artifacts — regenerate,
  don't hand-edit.
- Keep the glyph as a single filled path scaled into the 108×108 viewBox
  (`translate(19.54 17.38) scale(0.26923)`); the circle stays `#000`.
- Any new glyph must come with its license file under `branding/licenses/`.
- The Android launcher icon
  (`packages/apps/native/mobile/android/app/src/main/res/drawable/ic_launcher.xml`)
  is a vector port of this SVG — keep it in sync when the mark changes.

## Regenerating

```bash
make assets          # or: ./assets/sync-assets.sh
./assets/svg-to-png.sh 512 1024   # custom sizes only
```

Requires `rsvg-convert` (librsvg) or ImageMagick `magick` on PATH. Every SVG in
`branding/svg/` is rendered at each requested size into `branding/png/` as
`<name>-<size>.png`.
