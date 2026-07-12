# Architecture

World Clock is a Kotlin Multiplatform + Compose Multiplatform app targeting Android and iOS.

This is a small (3-screen) app, so it takes the tiny-app exception: all screens live in a single
`:ui` module rather than one module per feature. The `:domain` / `:data` / `:design` split and the
thin `app-*` entry points are the standard shape.

## Modules

| Module | Purpose |
|---|---|
| `:domain` | App-wide domain models (`City`) + repository contracts. Pure Kotlin (android/ios/jvm). |
| `:data` | Implementations of `:domain` contracts: Room 3 persistence, Open-Meteo geocoding via Ktor, Mapbox static-map URLs. Koin `dataModule`. |
| `:design` | Design system: theme, `ColorPalette`, Aileron typography, canvas primitives (analog clocks, worm pager indicator, shadows, fades). |
| `:ui` | All screens (clock pager, city list + search, settings), `MainViewModel`, string/icon resources. Koin `uiModule`. |
| `:app-android` | Android entry point: `MainActivity`, `Application` + Koin composition root. |
| `:app-ios` | iOS entry point: Kotlin framework (`WorldClockKit`) exposing `MainViewController` + `initKoin`, XcodeGen project + SwiftUI host. |

## Dependency graph

### Android app

```mermaid
graph TD
    APP[app-android] --> UI[ui]
    APP --> DATA[data]
    UI --> DESIGN[design]
    UI --> DOMAIN[domain]
    DATA --> DOMAIN
```

### iOS app

```mermaid
graph TD
    IOS[app-ios] --> UI[ui]
    IOS --> DATA[data]
    UI --> DESIGN[design]
    UI --> DOMAIN[domain]
    DATA --> DOMAIN
```

Feature code (`:ui`) depends on `:domain` contracts only — never on `:data` directly. The app-*
modules are the DI composition roots that wire `dataModule` + `uiModule` together via Koin.

## Key decisions

- **DI**: Koin. Platform specifics (Room database builder, Ktor engine) are provided by an
  `expect val platformDataModule` in `:data` (OkHttp on Android, Darwin on iOS, Java on JVM).
- **Persistence**: Room 3 (`androidx.room3`) with the bundled SQLite driver on all platforms.
  The timezone column stores the IANA id as TEXT (schema-compatible with the 2.x database).
- **ViewModel**: androidx lifecycle ViewModel (KMP) with a single `MainUiState` StateFlow,
  shared by all three tabs.
- **Secrets**: the Mapbox token comes from the `MAPBOX_ACCESS_TOKEN` Gradle property and is
  code-generated into `:data` at build time (`generateMapboxConfig`).
- **Versions**: pinned to latest stable from live registry metadata via
  `scripts/latest-versions.sh`; project-wide config (SDK levels, JDK) lives in
  `gradle.properties`, not the version catalog.

## Tests

- `:domain` and `:data`: `jvmTest` (`./gradlew :domain:jvmTest :data:jvmTest`) using real
  collaborators — in-memory Room with the bundled driver, Ktor `MockEngine`.
- `:ui`: ViewModel tests in the Android host-test source set
  (`./gradlew :ui:testAndroidHostTest`) with hand-written fakes; state assertions await
  conditions rather than relying on virtual time.
