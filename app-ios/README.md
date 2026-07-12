# :app-ios

iOS entry point.

- Kotlin module producing the static `WorldClockKit` framework: `MainViewController()`
  (Compose UI host) and `initKoin()` (composition root wiring `dataModule` + `uiModule`).
- `project.yml` — XcodeGen spec (the `.xcodeproj` is gitignored).
- `iosApp/` — SwiftUI host app.

Build:

```sh
brew install xcodegen   # once
cd app-ios && xcodegen generate
open WorldClock.xcodeproj
```

The Xcode build runs `:app-ios:embedAndSignAppleFrameworkForXcode` as a pre-build script.
