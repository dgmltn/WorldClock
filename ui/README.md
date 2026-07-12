# :ui

All screens and screen logic (tiny-app exception: one UI module instead of per-feature modules).

- `WorldClockApp` — root composable (theme + Coil image loader), hosted by both app targets.
- `WorldClockGlobalNav` — bottom-tab scaffold: Clock / List / Settings.
- Screens: clock pager, city list with search + swipe-to-delete, settings placeholder.
- `MainViewModel` — single `MainUiState` StateFlow shared by all tabs.
- String and icon resources (compose resources), `rememberIs24HourFormat` expect/actual.

Depends on: `:domain`, `:design`. Never on `:data` — the app modules wire implementations in.

Tests: `./gradlew :ui:testAndroidHostTest` — ViewModel tests with fakes.
