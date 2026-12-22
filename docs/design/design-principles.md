# OpenDesktop design principles

## Product principles

1. **Desktop first, not stretched mobile.** Layouts are designed for landscape displays, pointer precision, keyboard focus and dense information.
2. **Honest capability.** The interface never presents simulated window control or system control as real functionality.
3. **Local-first.** No account, cloud dependency or telemetry is required.
4. **Low visual noise.** Borders, spacing and typography carry hierarchy; heavy shadows and decorative gradients are avoided.
5. **Keyboard and mouse are first-class.** Touch remains supported, but desktop interaction is not an afterthought.
6. **Configurable without chaos.** Important preferences are exposed; obscure combinations are constrained to preserve predictability.
7. **Accessibility is part of the baseline.** Controls need labels, focus behaviour, readable contrast and scalable text.

## Visual language

Design references: Linear, macOS, KDE Plasma, Raycast and contemporary Linux desktop environments.

### Characteristics

- Clean sans-serif platform typography.
- Compact desktop spacing.
- Restrained translucency.
- Subtle one-pixel-style borders and tonal separation.
- Small, precise control targets rather than oversized mobile navigation.
- Calm accent colour used sparingly.
- Dark and light themes with equivalent hierarchy.

### Avoid

- Excessive rounded cards.
- Large phone-style bottom navigation.
- Unnecessary gradients in controls.
- Dense shadows.
- Decorative animation that delays input.
- Marketing-style empty states inside productivity surfaces.

## Interaction principles

- Escape closes the current transient surface.
- Meta opens the launcher and Ctrl+K opens search within the shell.
- Right-click/secondary click opens contextual actions where exposed by Compose input.
- Long press remains the touch fallback for context menus.
- Double-click opens desktop icons by default; single-click opening is configurable.
- Desktop icons can be dragged and snapped to grid positions.
- Destructive file operations require explicit confirmation.

## Layout principles

- The taskbar is compact and may be positioned at the top or bottom.
- Panels are side-anchored desktop surfaces rather than full-screen mobile pages.
- Launcher and search are keyboard-oriented transient surfaces.
- Desktop content adapts to display dimensions instead of using hardcoded monitor resolution.
- Icon size, spacing and shell scaling are user configurable.

## Motion principles

Motion should communicate spatial continuity. It must be short, interruptible and reduced when the user selects reduced animation. No animation is required for core state correctness.
