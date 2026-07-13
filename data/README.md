# :data

Implementations of the `:domain` contracts, plus the Koin `dataModule`.

- `CityRepositoryImplRoom` — Room 3 (`androidx.room3`) with the bundled SQLite driver on every
  platform. The database file keeps the legacy name (`config`) and schema.
- `GeocoderRepositoryImplOpenMeteo` — city search via the Open-Meteo geocoding API (Ktor).
- `platformDataModule` (expect/actual) — Room database builder + Ktor engine per platform
  (OkHttp on Android, Darwin on iOS, Java on JVM).

Depends on: `:domain`.

Tests: `./gradlew :data:jvmTest` — in-memory Room, Ktor MockEngine.
