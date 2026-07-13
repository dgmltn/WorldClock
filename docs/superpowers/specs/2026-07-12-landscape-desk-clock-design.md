# Landscape Desk-Clock Mode — Design

Date: 2026-07-12
Status: Approved

## Goal

When the device rotates to landscape, the entire app becomes a full-screen "desk clock":
no status bar, no navigation bar, no bottom tab bar. Two equal panes fill the screen — the
analog clock on the left, the city name / digital time / country stack on the right. The
`WormPagerIndicator` sits at the bottom center, rendered subtly so the clocks remain the
focus. Rotating back to portrait restores the normal tabbed UI on the previously selected
tab. Applies to both KMP targets (Android and iOS).

## Orientation detection

Pure `commonMain`: compare window container width to height (`LocalWindowInfo`) at the top
of the stateless `WorldClockGlobalNav`. Strictly `width > height` → landscape desk clock;
otherwise the existing portrait `Scaffold`, untouched. No new dependencies; no platform
orientation APIs; no material3-adaptive `WindowSizeClass` (it distinguishes phone/tablet,
not orientation).

Tab selection moves to `rememberSaveable` so the selected tab survives rotation and
Android activity recreation.

## DeskClockScreen

New file `ui/src/commonMain/.../ui/screen/clock/DeskClockScreen.kt`:

- `HorizontalPager` over the user's cities fills the screen edge-to-edge.
- Each page: a `Row` of two equal-weight panes.
  - Left: existing `AnalogClock`, square, sized to fit the pane, centered.
  - Right: vertically centered `Column` — city name (`headlineLarge`, primary color),
    `DigitalClock` (`displayLarge`), country (`labelLarge`, gray) — mirroring the portrait
    `CityPage` styling.
- `WormPagerIndicator` overlaid bottom-center at reduced alpha (≈0.08 unselected / 0.35
  selected vs portrait's 0.25 / 1.0).
- Calls `HideSystemBarsEffect()`.

## Page sync across rotation

Current page index hoisted to `WorldClockGlobalNav` in a `rememberSaveable`, passed to
both `ClockScreen` and `DeskClockScreen` as `initialPage: Int` + `onPageChanged: (Int) ->
Unit`. Rotating keeps the same city selected in either direction.

## Full-screen effect

`@Composable expect fun HideSystemBarsEffect()` in `ui` `commonMain`, called only from
`DeskClockScreen`.

- **Android actual**: `WindowInsetsControllerCompat` hides status + navigation bars with
  `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`; `DisposableEffect` restores bars on dispose.
- **iOS actual**: no-op with explanatory comment — iPhone hides the status bar natively in
  landscape; home-indicator control isn't reachable without subclassing the Compose view
  controller (out of scope).

The `ui` module already has `androidMain`/`iosMain` source sets (see `TimeFormat.*`).

## Edge cases

- Empty city list: empty pager + zero-dot indicator, same as portrait today.
- Square-ish windows (foldables): strict `width > height` means landscape only when truly
  wider.
- Multi-window/split-screen landscape-aspect windows will show the desk clock; acceptable.

## Testing

- `Preview_DeskClockScreen` (populated) and `Preview_DeskClockScreen_Empty` previews in
  the new file, per Compose conventions (stateless composables, `Preview_` naming).
- No ViewModel changes; existing tests unaffected.
- Manual verification: rotate device/emulator both directions on the Clock, List, and
  Settings tabs.
