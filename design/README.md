# :design

The design system: foundational Compose Multiplatform primitives, no app logic.

- `WorldClockTheme` / `WcPreview`, M3 color schemes + the custom `ColorPalette`
  (day/night) exposed via `LocalColorPalette`.
- Aileron typography (fonts bundled as compose resources).
- Canvas primitives: `AnalogClock`, `AnalogClockMini`, `WormPagerIndicator`,
  `drawCircleShadow`, `Modifier.fadeInOut`.

Depends on: Compose Multiplatform, kotlinx-datetime. No project dependencies.
