# Settings Screen Revamp — Design

Date: 2026-07-12
Status: Approved (icon: use the full-color splash/launcher artwork, not the monochrome variant)

## Goal

Replace the stub Settings screen with a real one:

1. Remove the unused "User: John Doe" row, the dead "Clock Type" / "Date Format" labels, the
   hardcoded 24-hour switch, and the "Remove Ads" button.
2. **Clock time format** setting: "12 hour" / "24 hour" / "System", persisted, with the current
   time rendered underneath each caption as a live example (e.g. "2:37 PM" / "14:37").
3. **Theme** setting: "Light" / "Dark" / "System", persisted, applied to the whole app
   immediately on tap.
4. **About header** at the top, modeled on HackerNews-KMP's `AboutScreen`: launcher icon
   centered, app name centered, "Version x.y.zz · Doug Melton", and a link to the GitHub repo.
   Settings groups go below it.

## Architecture

New pieces follow the existing `:domain` contract / `:data` implementation / `:ui` consumer
shape. Settings persistence is **androidx DataStore Preferences 1.2.1** (KMP artifact,
`createWithPath`) — pinned from live Google Maven metadata; add `datastore-preferences` to the
version catalog and `scripts/latest-versions.sh`.

### :domain

```kotlin
enum class TimeFormatSetting { TWELVE_HOUR, TWENTY_FOUR_HOUR, SYSTEM }
enum class ThemeSetting { LIGHT, DARK, SYSTEM }

data class AppSettings(
    val timeFormat: TimeFormatSetting = TimeFormatSetting.SYSTEM,
    val theme: ThemeSetting = ThemeSetting.SYSTEM,
)

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setTimeFormat(value: TimeFormatSetting)
    suspend fun setTheme(value: ThemeSetting)
}
```

### :data

- `SettingsRepositoryImplDataStore(dataStore: DataStore<Preferences>)` — string keys
  `time_format` / `theme`, enum names as values; unknown/missing values fall back to `SYSTEM`.
- Each platform's existing `platformDataModule` gains a `DataStore<Preferences>` single created
  with `PreferenceDataStoreFactory.createWithPath`:
  - Android: `context.filesDir/worldclock.preferences_pb`
  - iOS: `NSDocumentDirectory/worldclock.preferences_pb`
  - JVM (tests): temp/working dir path
- `dataModule` binds `SettingsRepository` to the impl.

### :ui — state plumbing

- `MainViewModel` takes `SettingsRepository`; `MainUiState` gains
  `settings: AppSettings = AppSettings()`. New functions `setTimeFormat(...)` / `setTheme(...)`
  delegate to the repository. The settings flow joins the existing `combine`.
- **Theme:** `WorldClockApp` becomes the stateful root — it obtains the shared `MainViewModel`
  (same Activity/ViewModelStoreOwner-scoped instance the nav already uses), collects settings,
  computes `darkTheme` (`LIGHT` → false, `DARK` → true, `SYSTEM` → `isSystemInDarkTheme()`),
  and passes it to `WorldClockTheme`. Everything under the theme recomposes, so the choice
  applies instantly.
- **Time format:** new `LocalTimeFormatSetting` CompositionLocal (default `SYSTEM`) provided by
  `WorldClockApp`. `formatWithSystemDefault()` in `TimeFormat.kt` consults it: `TWELVE_HOUR` /
  `TWENTY_FOUR_HOUR` force the format; `SYSTEM` keeps the current `rememberIs24HourFormat()`
  behavior. `DigitalClock` and both clock screens need no signature changes.

### :ui — version + icon

- `AppVersion.kt` expect/actual in `:ui`, following the `rememberIs24HourFormat()` pattern
  (`@Composable expect fun rememberAppVersionName(): String`):
  - Android: `LocalContext.current` → `PackageManager.getPackageInfo(packageName, 0).versionName`.
  - iOS: `NSBundle.mainBundle` `CFBundleShortVersionString`.
- Launcher artwork: port `app-android/src/main/res/drawable/ic_launcher_foreground.xml` (the
  full-color globe + pink clock hands the user sees on the splash screen) into
  `ui/src/commonMain/composeResources/drawable/ic_launcher_art.xml`. Rendered on a white circle
  (matching `ic_launcher_background` #FFFFFF), ~108dp, like the splash/launcher presentation.
  Colors stay as authored (#ccc globe, #D81F72 hands) in both themes.

### :ui — SettingsScreen

Stateful/stateless split per Compose conventions:

- `SettingsScreen(vm)` (stateful): collects state, wires `setTimeFormat` / `setTheme`.
- `SettingsContent(settings, versionName, onTimeFormatChange, onThemeChange)` (stateless,
  scrollable Column):
  1. **Header**: icon on white circle, "World Clock" (`headlineMedium`), "Version 1.0 ·
     Doug Melton" (`titleMedium`), `TextButton` opening
     `https://github.com/dgmltn/WorldClock` via `LocalUriHandler`.
  2. **Clock** group label + row of three `SettingsOptionCard`s: caption ("12 hour" / "24 hour"
     / "System") with the current time formatted that way underneath, ticking via the existing
     `TimeTicker`. The System card shows whichever format the platform picks.
  3. **Theme** group label + row of three `SettingsOptionCard`s: "Light" / "Dark" / "System"
     (no example line).
- `SettingsOptionCard(caption, example?, selected, onClick)`: selectable card; selected state
  uses the theme's primary (Red) accent — border/tint consistent with the design system.
- New strings in `strings.xml`: captions, group labels, author line format, content
  descriptions. Author name and GitHub URL are constants in the file (matching the HN
  reference's `AUTHOR` / `GITHUB_URL` approach).
- Previews (`Preview_` prefix): header, option card (selected/unselected/with example),
  full content in light and dark.

## Rejected alternatives

- **In-memory settings** — no persistence across launches; pointless.
- **Segmented buttons** — can't fit the example time under each caption.
- **Separate SettingsViewModel** — ARCHITECTURE.md commits to a single shared `MainUiState`.
- **Monochrome icon in header** (per review) — use the full-color splash artwork instead.

## Error handling

- DataStore read errors: `catch` → emit defaults (`SYSTEM`/`SYSTEM`); writes are fire-and-forget
  from the ViewModel scope.
- Unknown persisted enum values (future migration safety): fall back to `SYSTEM`.
- Version lookup failure (shouldn't happen): return empty string; header omits the line rather
  than crashing.

## Tests

- `:data` jvmTest: `SettingsRepositoryImplDataStore` round-trips both settings against a
  temp-file DataStore; defaults when file absent; garbage value falls back to `SYSTEM`.
- `:ui` Android host tests: `MainViewModel` exposes defaults, `setTimeFormat`/`setTheme` update
  state (await conditions, no virtual time).
- Screens: compile-verified + previews.

## Out of scope

- Open-source-libraries list from the HN reference screen.
- iOS launch-screen changes; versionName bump strategy.
