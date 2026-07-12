# :domain

App-wide domain models and repository contracts. Pure Kotlin Multiplatform (android/ios/jvm) —
no UI, no persistence, no network.

Contains `City` (+ `isDay` sun-position logic via Kastro), the `CityRepository` /
`GeocoderRepository` / `StaticMapUrlProvider` contracts, and time utilities
(`relativeDay`, hour/minute formatting).

Depends on: kotlinx-coroutines, kotlinx-datetime, Kastro. No project dependencies.
