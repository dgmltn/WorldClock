# Settings Screen Revamp Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the stub Settings screen with a persisted time-format + theme settings screen topped by an About header (icon, app name, version/author, GitHub link).

**Architecture:** New `SettingsRepository` contract in `:domain`, DataStore Preferences implementation in `:data` (platform paths via the existing `platformDataModule` pattern), settings joined into the shared `MainUiState`. Theme is applied at the `WorldClockApp` root; time format flows through a new `LocalTimeFormatSetting` CompositionLocal consumed by the existing `formatWithSystemDefault()` (renamed `formatWithSettings()`).

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform 1.11.1, androidx DataStore Preferences 1.2.1 (KMP `createWithPath`), Koin, Room-style module layout.

**Spec:** `docs/superpowers/specs/2026-07-12-settings-revamp-design.md`

## Global Constraints

- Dependency versions live ONLY in `gradle/libs.versions.toml`; DataStore version is `1.2.1` (verified latest stable on Google Maven 2026-07-12).
- Settings library is **androidx DataStore Preferences** — NOT russhwolf multiplatform-settings.
- Enums: `TimeFormatSetting { TWELVE_HOUR, TWENTY_FOUR_HOUR, SYSTEM }`, `ThemeSetting { LIGHT, DARK, SYSTEM }`; every fallback/default is `SYSTEM`.
- UI copy: captions "12 hour" / "24 hour" / "System"; theme captions "Light" / "Dark" / "System"; author line "Version {version} · Doug Melton"; GitHub URL `https://github.com/dgmltn/WorldClock`.
- Compose conventions: stateful/stateless split; previews named `Preview_*`, wrapped in `WcPreview`; preview import is `androidx.compose.ui.tooling.preview.Preview`.
- Commit messages start with a bracketed one-word topic, e.g. `[settings]`, and end with the Claude co-author trailer.
- `:ui` feature code depends on `:domain` contracts only, never `:data`.
- Test commands: `./gradlew :data:jvmTest`, `./gradlew :ui:testAndroidHostTest`. Await flow conditions with `withTimeout(5_000) { flow.first { ... } }` — never virtual-time `advanceUntilIdle`.

---

### Task 1: Domain contract — `AppSettings` + `SettingsRepository`

**Files:**
- Create: `domain/src/commonMain/kotlin/com/dgmltn/worldclock/domain/AppSettings.kt`
- Create: `domain/src/commonMain/kotlin/com/dgmltn/worldclock/domain/SettingsRepository.kt`

**Interfaces:**
- Consumes: nothing new.
- Produces (later tasks depend on these exact names):
  - `enum class TimeFormatSetting { TWELVE_HOUR, TWENTY_FOUR_HOUR, SYSTEM }`
  - `enum class ThemeSetting { LIGHT, DARK, SYSTEM }`
  - `data class AppSettings(val timeFormat: TimeFormatSetting = TimeFormatSetting.SYSTEM, val theme: ThemeSetting = ThemeSetting.SYSTEM)`
  - `interface SettingsRepository { val settings: Flow<AppSettings>; suspend fun setTimeFormat(value: TimeFormatSetting); suspend fun setTheme(value: ThemeSetting) }`

Pure declarations — no test cycle; compile check + commit.

- [ ] **Step 1: Create `AppSettings.kt`**

```kotlin
package com.dgmltn.worldclock.domain

/** User preference for how clock times are rendered. */
enum class TimeFormatSetting { TWELVE_HOUR, TWENTY_FOUR_HOUR, SYSTEM }

/** User preference for the app-wide color theme. */
enum class ThemeSetting { LIGHT, DARK, SYSTEM }

data class AppSettings(
    val timeFormat: TimeFormatSetting = TimeFormatSetting.SYSTEM,
    val theme: ThemeSetting = ThemeSetting.SYSTEM,
)
```

- [ ] **Step 2: Create `SettingsRepository.kt`**

```kotlin
package com.dgmltn.worldclock.domain

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    /** Emits the current settings, starting with defaults when nothing is persisted. */
    val settings: Flow<AppSettings>
    suspend fun setTimeFormat(value: TimeFormatSetting)
    suspend fun setTheme(value: ThemeSetting)
}
```

- [ ] **Step 3: Compile check**

Run: `./gradlew :domain:compileKotlinJvm`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add domain/src/commonMain/kotlin/com/dgmltn/worldclock/domain/AppSettings.kt domain/src/commonMain/kotlin/com/dgmltn/worldclock/domain/SettingsRepository.kt
git commit -m "[domain] Add AppSettings model and SettingsRepository contract

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 2: DataStore-backed `SettingsRepositoryImplDataStore` (TDD)

**Files:**
- Modify: `gradle/libs.versions.toml` (add datastore version + library)
- Modify: `data/build.gradle.kts` (commonMain dependency)
- Modify: `scripts/latest-versions.sh` (add datastore line next to the other androidx entries, around line 56)
- Create: `data/src/commonMain/kotlin/com/dgmltn/worldclock/data/SettingsRepositoryImplDataStore.kt`
- Test: `data/src/jvmTest/kotlin/com/dgmltn/worldclock/data/SettingsRepositoryImplDataStoreTest.kt`

**Interfaces:**
- Consumes: Task 1's `SettingsRepository`, `AppSettings`, `TimeFormatSetting`, `ThemeSetting`.
- Produces: `class SettingsRepositoryImplDataStore(private val dataStore: DataStore<Preferences>) : SettingsRepository` — constructor takes `androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>`.

- [ ] **Step 1: Add DataStore to the version catalog**

In `gradle/libs.versions.toml` `[versions]`, after the `room3`/`sqlite` block (line ~35):

```toml
# https://developer.android.com/jetpack/androidx/releases/datastore
datastore = "1.2.1"
```

In `[libraries]`, after the Room block (line ~76):

```toml
# DataStore Preferences (KMP)
datastore-preferences = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
```

- [ ] **Step 2: Add the dependency to `data/build.gradle.kts`**

In `commonMain.dependencies`, after `implementation(libs.sqlite.bundled)`:

```kotlin
            implementation(libs.datastore.preferences)
```

- [ ] **Step 3: Add datastore to `scripts/latest-versions.sh`**

After the `androidx.sqlite` line (~line 56):

```bash
google "androidx.datastore" "datastore-preferences" "datastore"
```

- [ ] **Step 4: Write the failing test**

`data/src/jvmTest/kotlin/com/dgmltn/worldclock/data/SettingsRepositoryImplDataStoreTest.kt`:

```kotlin
package com.dgmltn.worldclock.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsRepositoryImplDataStoreTest {

    private lateinit var scope: CoroutineScope
    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var repository: SettingsRepositoryImplDataStore

    @BeforeTest
    fun setUp() {
        @Suppress("OPT_IN_USAGE")
        scope = CoroutineScope(UnconfinedTestDispatcher() + SupervisorJob())
        val file = File.createTempFile("settings-test", ".preferences_pb")
        file.delete() // DataStore wants to create the file itself
        dataStore = PreferenceDataStoreFactory.createWithPath(scope = scope) {
            file.absolutePath.toPath()
        }
        repository = SettingsRepositoryImplDataStore(dataStore)
    }

    @AfterTest
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun `defaults to SYSTEM when nothing is persisted`() = runTest {
        assertEquals(AppSettings(), repository.settings.first())
    }

    @Test
    fun `setTimeFormat round-trips`() = runTest {
        repository.setTimeFormat(TimeFormatSetting.TWENTY_FOUR_HOUR)
        assertEquals(
            TimeFormatSetting.TWENTY_FOUR_HOUR,
            repository.settings.first().timeFormat,
        )
    }

    @Test
    fun `setTheme round-trips`() = runTest {
        repository.setTheme(ThemeSetting.DARK)
        assertEquals(ThemeSetting.DARK, repository.settings.first().theme)
    }

    @Test
    fun `settings are independent`() = runTest {
        repository.setTimeFormat(TimeFormatSetting.TWELVE_HOUR)
        repository.setTheme(ThemeSetting.LIGHT)
        assertEquals(
            AppSettings(timeFormat = TimeFormatSetting.TWELVE_HOUR, theme = ThemeSetting.LIGHT),
            repository.settings.first(),
        )
    }

    @Test
    fun `garbage persisted value falls back to SYSTEM`() = runTest {
        dataStore.edit { it[stringPreferencesKey("time_format")] = "BOGUS" }
        dataStore.edit { it[stringPreferencesKey("theme")] = "BOGUS" }
        assertEquals(AppSettings(), repository.settings.first())
    }
}
```

- [ ] **Step 5: Run the test to verify it fails**

Run: `./gradlew :data:jvmTest --tests "com.dgmltn.worldclock.data.SettingsRepositoryImplDataStoreTest"`
Expected: FAIL — `Unresolved reference: SettingsRepositoryImplDataStore` (compile error is the failing state for a class that doesn't exist yet).

- [ ] **Step 6: Write the implementation**

`data/src/commonMain/kotlin/com/dgmltn/worldclock/data/SettingsRepositoryImplDataStore.kt`:

```kotlin
package com.dgmltn.worldclock.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.SettingsRepository
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException

private val TIME_FORMAT_KEY = stringPreferencesKey("time_format")
private val THEME_KEY = stringPreferencesKey("theme")

class SettingsRepositoryImplDataStore(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs ->
            AppSettings(
                timeFormat = prefs[TIME_FORMAT_KEY].toEnumOrDefault(TimeFormatSetting.SYSTEM),
                theme = prefs[THEME_KEY].toEnumOrDefault(ThemeSetting.SYSTEM),
            )
        }

    override suspend fun setTimeFormat(value: TimeFormatSetting) {
        dataStore.edit { it[TIME_FORMAT_KEY] = value.name }
    }

    override suspend fun setTheme(value: ThemeSetting) {
        dataStore.edit { it[THEME_KEY] = value.name }
    }
}

/** Unknown or missing persisted names (e.g. from a future version) fall back to [default]. */
private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T =
    this?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: default
```

- [ ] **Step 7: Run the test to verify it passes**

Run: `./gradlew :data:jvmTest --tests "com.dgmltn.worldclock.data.SettingsRepositoryImplDataStoreTest"`
Expected: PASS (5 tests)

- [ ] **Step 8: Commit**

```bash
git add gradle/libs.versions.toml data/build.gradle.kts scripts/latest-versions.sh data/src/commonMain/kotlin/com/dgmltn/worldclock/data/SettingsRepositoryImplDataStore.kt data/src/jvmTest/kotlin/com/dgmltn/worldclock/data/SettingsRepositoryImplDataStoreTest.kt
git commit -m "[data] Add DataStore-backed SettingsRepository implementation

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 3: Koin wiring — platform `DataStore<Preferences>` providers

**Files:**
- Modify: `data/src/commonMain/kotlin/com/dgmltn/worldclock/data/di/DataModule.kt`
- Modify: `data/src/androidMain/kotlin/com/dgmltn/worldclock/data/di/DataModule.android.kt`
- Modify: `data/src/iosMain/kotlin/com/dgmltn/worldclock/data/di/DataModule.ios.kt`
- Modify: `data/src/jvmMain/kotlin/com/dgmltn/worldclock/data/di/DataModule.jvm.kt`

**Interfaces:**
- Consumes: Task 2's `SettingsRepositoryImplDataStore`.
- Produces: Koin graph provides `DataStore<Preferences>` (single, per platform) and binds `SettingsRepository` → `SettingsRepositoryImplDataStore`. `MainViewModel` (Task 4) can then take a `SettingsRepository` constructor param with no further wiring.

- [ ] **Step 1: Bind the repository in `DataModule.kt`**

In `dataModule`, after `single<CityRepository> { CityRepositoryImplRoom(get()) }`:

```kotlin
    single<SettingsRepository> { SettingsRepositoryImplDataStore(get()) }
```

Add imports:

```kotlin
import com.dgmltn.worldclock.data.SettingsRepositoryImplDataStore
import com.dgmltn.worldclock.domain.SettingsRepository
```

- [ ] **Step 2: Android provider**

In `DataModule.android.kt`'s `platformDataModule` module block, after the `HttpClientEngine` single:

```kotlin
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath {
            androidContext().filesDir.resolve("worldclock.preferences_pb").absolutePath.toPath()
        }
    }
```

Add imports:

```kotlin
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath
```

- [ ] **Step 3: iOS provider**

In `DataModule.ios.kt`'s module block (the file already has a `documentDirectoryPath()` helper — reuse it):

```kotlin
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath {
            (documentDirectoryPath() + "/worldclock.preferences_pb").toPath()
        }
    }
```

Add imports:

```kotlin
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath
```

- [ ] **Step 4: JVM provider**

In `DataModule.jvm.kt`'s module block (mirrors the Room temp-dir pattern already there):

```kotlin
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath {
            File(System.getProperty("java.io.tmpdir"), "worldclock.preferences_pb")
                .absolutePath.toPath()
        }
    }
```

Add imports:

```kotlin
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath
```

- [ ] **Step 5: Compile all targets of :data**

Run: `./gradlew :data:compileKotlinJvm :data:compileAndroidMain :data:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL (if `compileAndroidMain` isn't a task name, use `:data:compileDebugKotlinAndroid`; check with `./gradlew :data:tasks --all | grep -i compile`)

If `okio.Path.Companion.toPath` doesn't resolve (okio arrives transitively via datastore-core-okio), add to the catalog `okio = { module = "com.squareup.okio:okio", version = "3.16.4" }` (verify latest stable via `curl -s https://repo1.maven.org/maven2/com/squareup/okio/okio/maven-metadata.xml | grep '<release>'`) and `implementation(libs.okio)` to `data/build.gradle.kts` commonMain.

- [ ] **Step 6: Commit**

```bash
git add data/src
git commit -m "[data] Provide DataStore<Preferences> per platform and bind SettingsRepository

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 4: `MainViewModel` exposes settings (TDD)

**Files:**
- Modify: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/MainViewModel.kt`
- Test: `ui/src/androidHostTest/kotlin/com/dgmltn/worldclock/ui/MainViewModelTest.kt`

**Interfaces:**
- Consumes: Task 1's `SettingsRepository`, `AppSettings`, enums.
- Produces:
  - `MainViewModel(geocoder: GeocoderRepository, cityRepository: CityRepository, settingsRepository: SettingsRepository)` — note the **third constructor param**; Koin's `viewModelOf(::MainViewModel)` in `UiModule.kt` resolves it automatically, no DI change needed.
  - `MainUiState.settings: AppSettings` (default `AppSettings()`)
  - `fun setTimeFormat(value: TimeFormatSetting)` / `fun setTheme(value: ThemeSetting)` on the ViewModel.

- [ ] **Step 1: Add a fake + failing tests**

In `MainViewModelTest.kt`, add after `FakeGeocoderRepository`:

```kotlin
private class FakeSettingsRepository : SettingsRepository {
    val stored = MutableStateFlow(AppSettings())

    override val settings = stored

    override suspend fun setTimeFormat(value: TimeFormatSetting) {
        stored.update { it.copy(timeFormat = value) }
    }

    override suspend fun setTheme(value: ThemeSetting) {
        stored.update { it.copy(theme = value) }
    }
}
```

Update the fixture (the `viewModel()` helper and add a field):

```kotlin
    private val repository = FakeCityRepository()
    private val settingsRepository = FakeSettingsRepository()

    private fun viewModel() = MainViewModel(FakeGeocoderRepository(), repository, settingsRepository)
```

Add tests at the bottom of the class:

```kotlin
    @Test
    fun `settings default to SYSTEM`() = runTest {
        val vm = viewModel()
        val settings = withTimeout(5_000) {
            vm.state.first { it.cities.isNotEmpty() }.settings
        }
        assertEquals(AppSettings(), settings)
    }

    @Test
    fun `setTimeFormat updates state`() = runTest {
        val vm = viewModel()
        withTimeout(5_000) { vm.state.first { it.cities.isNotEmpty() } }

        vm.setTimeFormat(TimeFormatSetting.TWENTY_FOUR_HOUR)

        val settings = withTimeout(5_000) {
            vm.state.first { it.settings.timeFormat == TimeFormatSetting.TWENTY_FOUR_HOUR }.settings
        }
        assertEquals(TimeFormatSetting.TWENTY_FOUR_HOUR, settings.timeFormat)
    }

    @Test
    fun `setTheme updates state`() = runTest {
        val vm = viewModel()
        withTimeout(5_000) { vm.state.first { it.cities.isNotEmpty() } }

        vm.setTheme(ThemeSetting.DARK)

        val settings = withTimeout(5_000) {
            vm.state.first { it.settings.theme == ThemeSetting.DARK }.settings
        }
        assertEquals(ThemeSetting.DARK, settings.theme)
    }
```

Add imports:

```kotlin
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.SettingsRepository
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew :ui:testAndroidHostTest --tests "com.dgmltn.worldclock.ui.MainViewModelTest"`
Expected: FAIL — compile error, `MainViewModel` has no 3-arg constructor.

- [ ] **Step 3: Implement in `MainViewModel.kt`**

Change the state class and constructor, and join the settings flow:

```kotlin
data class MainUiState(
    val cities: List<City> = emptyList(),
    val suggestions: List<City> = ALL_CITIES,
    val settings: AppSettings = AppSettings(),
)

@OptIn(ExperimentalTime::class, FlowPreview::class)
class MainViewModel(
    private val geocoder: GeocoderRepository,
    private val cityRepository: CityRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
```

Replace the `combine` with a 3-flow combine:

```kotlin
    val state: StateFlow<MainUiState> =
        combine(cities, suggestions, settingsRepository.settings) { cities, suggestions, settings ->
            MainUiState(cities = cities, suggestions = suggestions, settings = settings)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), MainUiState())
```

Add setter functions next to `addCity`/`deleteCity`:

```kotlin
    fun setTimeFormat(value: TimeFormatSetting) {
        viewModelScope.launch {
            settingsRepository.setTimeFormat(value)
        }
    }

    fun setTheme(value: ThemeSetting) {
        viewModelScope.launch {
            settingsRepository.setTheme(value)
        }
    }
```

Add imports:

```kotlin
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.SettingsRepository
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :ui:testAndroidHostTest --tests "com.dgmltn.worldclock.ui.MainViewModelTest"`
Expected: PASS (6 tests — 3 existing + 3 new)

- [ ] **Step 5: Commit**

```bash
git add ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/MainViewModel.kt ui/src/androidHostTest/kotlin/com/dgmltn/worldclock/ui/MainViewModelTest.kt
git commit -m "[ui] Join AppSettings into MainUiState with setter functions

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 5: Time-format plumbing — `LocalTimeFormatSetting` + `formatWithSettings()`

**Files:**
- Modify: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/util/TimeFormat.kt`
- Modify: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/component/DigitalClock.kt` (rename call site)

**Interfaces:**
- Consumes: Task 1's `TimeFormatSetting`; existing `rememberIs24HourFormat()` expect/actual (unchanged).
- Produces:
  - `val LocalTimeFormatSetting: androidx.compose.runtime.ProvidableCompositionLocal<TimeFormatSetting>` (default `SYSTEM`)
  - `@Composable fun LocalTime.formatWithSetting(setting: TimeFormatSetting): String`
  - `@Composable fun LocalTime.formatWithSettings(): String` (replaces `formatWithSystemDefault()`)

No host-test infra for composables — compile + existing tests are the check.

- [ ] **Step 1: Rewrite `TimeFormat.kt`**

```kotlin
package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import com.dgmltn.worldclock.domain.TimeFormatSetting
import com.dgmltn.worldclock.domain.formatHourMinute24Hour
import com.dgmltn.worldclock.domain.formatHourMinuteAmPm
import com.dgmltn.worldclock.ui.resources.AM
import com.dgmltn.worldclock.ui.resources.PM
import com.dgmltn.worldclock.ui.resources.Res
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

/** True when the platform's clock preference is 24-hour time. */
@Composable
expect fun rememberIs24HourFormat(): Boolean

/** The user's persisted time-format preference, provided at the app root. */
val LocalTimeFormatSetting = compositionLocalOf { TimeFormatSetting.SYSTEM }

/**
 * Formats [LocalTime] according to [setting]. For example, "8:00 AM" or "13:45";
 * [TimeFormatSetting.SYSTEM] follows the platform's clock preference.
 */
@Composable
fun LocalTime.formatWithSetting(setting: TimeFormatSetting): String {
    val is24Hour = when (setting) {
        TimeFormatSetting.TWELVE_HOUR -> false
        TimeFormatSetting.TWENTY_FOUR_HOUR -> true
        TimeFormatSetting.SYSTEM -> rememberIs24HourFormat()
    }
    return if (is24Hour) {
        formatHourMinute24Hour()
    } else {
        formatHourMinuteAmPm(stringResource(Res.string.AM), stringResource(Res.string.PM))
    }
}

/** Formats [LocalTime] according to the user's [LocalTimeFormatSetting] preference. */
@Composable
fun LocalTime.formatWithSettings(): String = formatWithSetting(LocalTimeFormatSetting.current)
```

- [ ] **Step 2: Update the call site in `DigitalClock.kt`**

Change the import `com.dgmltn.worldclock.ui.util.formatWithSystemDefault` → `com.dgmltn.worldclock.ui.util.formatWithSettings`, and in the stateless `DigitalClock`:

```kotlin
        text = localTime.formatWithSettings(),
```

- [ ] **Step 3: Verify no other callers remain**

Run: `grep -rn "formatWithSystemDefault" --include="*.kt" ui design domain data app-android app-ios | grep -v build/`
Expected: no output.

- [ ] **Step 4: Compile + existing tests**

Run: `./gradlew :ui:compileDebugKotlinAndroid :ui:testAndroidHostTest`
Expected: BUILD SUCCESSFUL, tests PASS. (If the Android compile task name differs, find it via `./gradlew :ui:tasks --all | grep -i compile`.)

- [ ] **Step 5: Commit**

```bash
git add ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/util/TimeFormat.kt ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/component/DigitalClock.kt
git commit -m "[ui] Route time formatting through LocalTimeFormatSetting

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 6: `rememberAppVersionName()` expect/actual

**Files:**
- Create: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.kt`
- Create: `ui/src/androidMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.android.kt`
- Create: `ui/src/iosMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.ios.kt`

**Interfaces:**
- Produces: `@Composable fun rememberAppVersionName(): String` — returns e.g. `"1.0"`, or `""` on failure (callers omit the line rather than crash).

- [ ] **Step 1: Common expect**

`ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.kt`:

```kotlin
package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable

/** The host app's marketing version, e.g. "1.0". Empty string if unavailable. */
@Composable
expect fun rememberAppVersionName(): String
```

- [ ] **Step 2: Android actual**

`ui/src/androidMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.android.kt` (mirrors `TimeFormat.android.kt`):

```kotlin
package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberAppVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
    }
}
```

- [ ] **Step 3: iOS actual**

`ui/src/iosMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.ios.kt`:

```kotlin
package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSBundle

@Composable
actual fun rememberAppVersionName(): String = remember {
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""
}
```

- [ ] **Step 4: Compile both targets**

Run: `./gradlew :ui:compileDebugKotlinAndroid :ui:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.kt ui/src/androidMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.android.kt ui/src/iosMain/kotlin/com/dgmltn/worldclock/ui/util/AppVersion.ios.kt
git commit -m "[ui] Add rememberAppVersionName expect/actual

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 7: Port the splash/launcher artwork to common resources

**Files:**
- Create: `ui/src/commonMain/composeResources/drawable/ic_launcher_art.xml` (copied from `app-android/src/main/res/drawable/ic_launcher_foreground.xml`)

**Interfaces:**
- Produces: `Res.drawable.ic_launcher_art` in `com.dgmltn.worldclock.ui.resources` — the FULL-COLOR globe (#ccc) + pink clock hands (#D81F72) the user sees on the splash screen. NOT the monochrome variant.

- [ ] **Step 1: Copy the vector**

```bash
cp app-android/src/main/res/drawable/ic_launcher_foreground.xml ui/src/commonMain/composeResources/drawable/ic_launcher_art.xml
```

Compose resources accept Android vector-drawable XML as-is (including `<group>` scale/translate); no edits needed.

- [ ] **Step 2: Regenerate the resource accessors + compile**

Run: `./gradlew :ui:compileDebugKotlinAndroid`
Expected: BUILD SUCCESSFUL; `Res.drawable.ic_launcher_art` now exists.

- [ ] **Step 3: Commit**

```bash
git add ui/src/commonMain/composeResources/drawable/ic_launcher_art.xml
git commit -m "[ui] Bundle launcher artwork as a common compose resource

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 8: SettingsScreen revamp

**Files:**
- Modify: `ui/src/commonMain/composeResources/values/strings.xml`
- Rewrite: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/screen/settings/SettingsScreen.kt`
- Modify: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/WorldClockGlobalNav.kt` (thread settings + callbacks)

**Interfaces:**
- Consumes: `AppSettings`/enums (Task 1), `MainViewModel.setTimeFormat`/`setTheme` via nav callbacks (Task 4), `formatWithSetting` (Task 5), `rememberAppVersionName()` (Task 6), `Res.drawable.ic_launcher_art` (Task 7), `currentLocalTime()` from `:domain`.
- Produces:
  - `@Composable fun SettingsScreen(settings: AppSettings, onTimeFormatChange: (TimeFormatSetting) -> Unit, onThemeChange: (ThemeSetting) -> Unit, modifier: Modifier = Modifier)`
  - Stateless `SettingsContent(...)` + `SettingsOptionCard(...)` used by previews.

- [ ] **Step 1: Add strings**

In `ui/src/commonMain/composeResources/values/strings.xml`, before `</resources>`:

```xml
    <string name="Twelve_hour">12 hour</string>
    <string name="Twenty_four_hour">24 hour</string>
    <string name="System">System</string>
    <string name="Theme">Theme</string>
    <string name="Light">Light</string>
    <string name="Dark">Dark</string>
    <string name="Version_author">Version %1$s · %2$s</string>
    <string name="App_icon">App icon</string>
```

(`app_name` and `Clock` already exist and are reused.)

- [ ] **Step 2: Rewrite `SettingsScreen.kt`**

```kotlin
package com.dgmltn.worldclock.ui.screen.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.domain.AppSettings
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import com.dgmltn.worldclock.domain.currentLocalTime
import com.dgmltn.worldclock.ui.resources.App_icon
import com.dgmltn.worldclock.ui.resources.Clock
import com.dgmltn.worldclock.ui.resources.Dark
import com.dgmltn.worldclock.ui.resources.Light
import com.dgmltn.worldclock.ui.resources.Res
import com.dgmltn.worldclock.ui.resources.System
import com.dgmltn.worldclock.ui.resources.Theme
import com.dgmltn.worldclock.ui.resources.Twelve_hour
import com.dgmltn.worldclock.ui.resources.Twenty_four_hour
import com.dgmltn.worldclock.ui.resources.Version_author
import com.dgmltn.worldclock.ui.resources.app_name
import com.dgmltn.worldclock.ui.resources.ic_launcher_art
import com.dgmltn.worldclock.ui.util.formatWithSetting
import com.dgmltn.worldclock.ui.util.rememberAppVersionName
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val AUTHOR = "Doug Melton"
private const val GITHUB_URL = "https://github.com/dgmltn/WorldClock"

// Stateful: ticks the example times along with the wall clock.
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onTimeFormatChange: (TimeFormatSetting) -> Unit,
    onThemeChange: (ThemeSetting) -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeZone = TimeZone.currentSystemDefault()
    var now by remember { mutableStateOf(timeZone.currentLocalTime()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = timeZone.currentLocalTime()
            delay(1000)
        }
    }

    SettingsContent(
        settings = settings,
        now = now,
        versionName = rememberAppVersionName(),
        onTimeFormatChange = onTimeFormatChange,
        onThemeChange = onThemeChange,
        modifier = modifier,
    )
}

// Stateless: pure inputs → UI.
@Composable
fun SettingsContent(
    settings: AppSettings,
    now: LocalTime,
    versionName: String,
    onTimeFormatChange: (TimeFormatSetting) -> Unit,
    onThemeChange: (ThemeSetting) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        AboutHeader(versionName = versionName)
        Spacer(Modifier.height(32.dp))

        SettingsGroup(label = stringResource(Res.string.Clock)) {
            TimeFormatSetting.entries.forEach { option ->
                SettingsOptionCard(
                    caption = stringResource(option.caption()),
                    example = now.formatWithSetting(option),
                    selected = settings.timeFormat == option,
                    onClick = { onTimeFormatChange(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        SettingsGroup(label = stringResource(Res.string.Theme)) {
            ThemeSetting.entries.forEach { option ->
                SettingsOptionCard(
                    caption = stringResource(option.caption()),
                    example = null,
                    selected = settings.theme == option,
                    onClick = { onThemeChange(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun TimeFormatSetting.caption() = when (this) {
    TimeFormatSetting.TWELVE_HOUR -> Res.string.Twelve_hour
    TimeFormatSetting.TWENTY_FOUR_HOUR -> Res.string.Twenty_four_hour
    TimeFormatSetting.SYSTEM -> Res.string.System
}

private fun ThemeSetting.caption() = when (this) {
    ThemeSetting.LIGHT -> Res.string.Light
    ThemeSetting.DARK -> Res.string.Dark
    ThemeSetting.SYSTEM -> Res.string.System
}

@Composable
private fun AboutHeader(
    versionName: String,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The splash/launcher presentation: full-color artwork on a white circle.
        Box(
            modifier = Modifier
                .size(108.dp)
                .clip(CircleShape)
                .background(Color.White),
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_launcher_art),
                contentDescription = stringResource(Res.string.App_icon),
                modifier = Modifier
                    .fillMaxSize()
                    // The adaptive-icon safe zone padding is baked into the vector;
                    // scale up so the globe fills the circle like the masked launcher icon.
                    .scale(1.4f),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        if (versionName.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.Version_author, versionName, AUTHOR),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
        TextButton(onClick = { uriHandler.openUri(GITHUB_URL) }) {
            Text(text = GITHUB_URL)
        }
    }
}

@Composable
private fun SettingsGroup(
    label: String,
    modifier: Modifier = Modifier,
    // RowScope receiver so callers can use Modifier.weight() on the option cards.
    content: @Composable RowScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
fun SettingsOptionCard(
    caption: String,
    example: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
    }
    Column(
        modifier = modifier
            .clip(shape)
            .border(width = if (selected) 2.dp else 1.dp, color = borderColor, shape = shape)
            .selectable(selected = selected, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = caption,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
        if (example != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = example,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            )
        }
    }
}

@Preview
@Composable
private fun Preview_SettingsOptionCard_Selected() {
    WcPreview {
        SettingsOptionCard(
            caption = "12 hour",
            example = "2:37 PM",
            selected = true,
            onClick = {},
        )
    }
}

@Preview
@Composable
private fun Preview_SettingsOptionCard_Unselected_NoExample() {
    WcPreview {
        SettingsOptionCard(
            caption = "Dark",
            example = null,
            selected = false,
            onClick = {},
        )
    }
}

@Preview
@Composable
private fun Preview_SettingsContent() {
    WcPreview {
        SettingsContent(
            settings = AppSettings(),
            now = LocalTime(14, 37),
            versionName = "1.0",
            onTimeFormatChange = {},
            onThemeChange = {},
        )
    }
}

@Preview
@Composable
private fun Preview_SettingsContent_Dark() {
    WcPreview(darkTheme = true) {
        SettingsContent(
            settings = AppSettings(
                timeFormat = TimeFormatSetting.TWENTY_FOUR_HOUR,
                theme = ThemeSetting.DARK,
            ),
            now = LocalTime(14, 37),
            versionName = "1.0",
            onTimeFormatChange = {},
            onThemeChange = {},
        )
    }
}
```

Note: `SettingsContent` previews cover populated/default and dark/selected variants; there is no loading/empty/error state — settings always have values.

- [ ] **Step 3: Thread callbacks through `WorldClockGlobalNav.kt`**

Stateful overload — add the two callbacks:

```kotlin
    WorldClockGlobalNav(
        state = state,
        onQueryChange = vm::updateQuery,
        onAddCity = vm::addCity,
        onDeleteCity = vm::deleteCity,
        onTimeFormatChange = vm::setTimeFormat,
        onThemeChange = vm::setTheme,
    )
```

Stateless overload — add parameters:

```kotlin
fun WorldClockGlobalNav(
    state: MainUiState,
    onQueryChange: (String) -> Unit,
    onAddCity: (City) -> Unit,
    onDeleteCity: (City) -> Unit,
    onTimeFormatChange: (TimeFormatSetting) -> Unit,
    onThemeChange: (ThemeSetting) -> Unit,
) {
```

Update the `SettingsTab` branch:

```kotlin
            SettingsTab -> SettingsScreen(
                settings = state.settings,
                onTimeFormatChange = onTimeFormatChange,
                onThemeChange = onThemeChange,
                modifier = Modifier
                    .padding(contentPadding)
            )
```

Update BOTH existing previews (`Preview_WorldClockGlobalNav`, `Preview_WorldClockGlobalNav_Empty`) to pass `onTimeFormatChange = {}, onThemeChange = {},`. Add imports:

```kotlin
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
```

- [ ] **Step 4: Compile + tests**

Run: `./gradlew :ui:compileDebugKotlinAndroid :ui:testAndroidHostTest`
Expected: BUILD SUCCESSFUL, tests PASS.

- [ ] **Step 5: Commit**

```bash
git add ui/src/commonMain/composeResources/values/strings.xml ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/screen/settings/SettingsScreen.kt ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/WorldClockGlobalNav.kt
git commit -m "[settings] Revamp settings screen: about header + time-format and theme options

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 9: Apply theme + time format at the app root

**Files:**
- Modify: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/WorldClockApp.kt`

**Interfaces:**
- Consumes: `MainViewModel.state` (Task 4), `LocalTimeFormatSetting` (Task 5), `ThemeSetting` (Task 1).
- Produces: nothing new — `WorldClockApp()` keeps its zero-arg public signature for the Android/iOS hosts.

- [ ] **Step 1: Rewrite `WorldClockApp.kt`**

```kotlin
package com.dgmltn.worldclock.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dgmltn.worldclock.design.WorldClockTheme
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.ui.util.LocalTimeFormatSetting
import org.koin.compose.viewmodel.koinViewModel

/**
 * Application root: settings-driven theme + global navigation.
 * Hosted by MainActivity on Android and MainViewController on iOS.
 */
@Composable
fun WorldClockApp() {
    // Same Activity/host-scoped instance WorldClockGlobalNav resolves.
    val vm: MainViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()

    val darkTheme = when (state.settings.theme) {
        ThemeSetting.LIGHT -> false
        ThemeSetting.DARK -> true
        ThemeSetting.SYSTEM -> isSystemInDarkTheme()
    }

    CompositionLocalProvider(LocalTimeFormatSetting provides state.settings.timeFormat) {
        WorldClockTheme(darkTheme = darkTheme) {
            WorldClockGlobalNav()
        }
    }
}
```

- [ ] **Step 2: Compile + tests**

Run: `./gradlew :ui:compileDebugKotlinAndroid :ui:testAndroidHostTest`
Expected: BUILD SUCCESSFUL, tests PASS.

- [ ] **Step 3: Commit**

```bash
git add ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/WorldClockApp.kt
git commit -m "[ui] Apply persisted theme and time format at the app root

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```

---

### Task 10: Full verification

**Files:** none (verification only).

- [ ] **Step 1: All tests**

Run: `./gradlew :domain:jvmTest :data:jvmTest :ui:testAndroidHostTest`
Expected: BUILD SUCCESSFUL, all pass.

- [ ] **Step 2: Full Android app assembles**

Run: `./gradlew :app-android:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 3: iOS framework compiles**

Run: `./gradlew :app-ios:compileKotlinIosSimulatorArm64`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Run the app and verify behavior (use the `verify` skill / launch on device or emulator)**

Manual checklist:
- Settings tab shows: icon on white circle, "World Clock", "Version 1.0 · Doug Melton", GitHub link.
- No username row, no "Remove Ads" button, no dead labels.
- Clock group: three cards, each with a live example time underneath (12h e.g. "2:37 PM", 24h "14:37", System matching the platform).
- Tapping "24 hour" immediately changes clock rendering everywhere (Clock tab too).
- Theme group: tapping Dark/Light/System restyles the whole app instantly.
- Kill + relaunch the app: both choices are remembered.
- Tapping the GitHub link opens the browser.

- [ ] **Step 5: Update ARCHITECTURE.md**

In the module table, `:data` row — append "DataStore-backed settings" to the purpose; Key decisions section — add a line:

```markdown
- **Settings**: androidx DataStore Preferences (KMP) behind a `SettingsRepository` contract;
  time format and theme are joined into the shared `MainUiState` and applied at the app root.
```

Commit:

```bash
git add ARCHITECTURE.md
git commit -m "[architecture] Document DataStore-backed settings

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>"
```
