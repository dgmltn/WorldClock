# Landscape Desk-Clock Mode Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** When the device rotates to landscape, the whole app becomes a full-screen two-pane desk clock (analog left, city/digital/country right, subtle worm indicator at bottom), with system bars hidden; portrait restores the tabbed UI.

**Architecture:** A `width > height` check on `LocalWindowInfo.containerSize` at the top of the stateless `WorldClockGlobalNav` branches between the existing portrait `Scaffold` and a new `DeskClockScreen`. The pager's current page is hoisted to `WorldClockGlobalNav` in a `rememberSaveable` so the selected city survives rotation. A `@Composable expect fun HideSystemBarsEffect()` hides system bars (Android: `WindowInsetsControllerCompat`; iOS: no-op — iPhone hides the status bar natively in landscape).

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform 1.11.1, Material3. Spec: `docs/superpowers/specs/2026-07-12-landscape-desk-clock-design.md`.

## Global Constraints

- Kotlin 2.4.0, CMP 1.11.1, AGP 9.2.1 — do not bump any versions.
- `@Preview` FQN is `androidx.compose.ui.tooling.preview.Preview` (the unified CMP annotation); preview functions are named `Preview_<Composable>[_State]` and live in the same file as the composable.
- Complex composables split stateful/stateless; reusable widgets take lean primitive parameters, not whole data classes, when they use only a few fields.
- Every composable that emits layout declares `modifier: Modifier = Modifier` applied first to its root.
- Commit messages start with a bracketed module tag, e.g. `[ui]`.
- All shared UI goes in `ui/src/commonMain`; platform code follows the existing `TimeFormat.kt` / `TimeFormat.android.kt` / `TimeFormat.ios.kt` expect/actual pattern in `ui/src/{androidMain,iosMain}/kotlin/com/dgmltn/worldclock/ui/util/`.
- Verification build commands: `./gradlew :app-android:assembleDebug` and `./gradlew :ui:compileKotlinIosSimulatorArm64` (expected: `BUILD SUCCESSFUL`). If a stated Gradle task name doesn't exist, list tasks with `./gradlew :ui:tasks` and use the matching one — do not skip verification.

---

### Task 1: `HideSystemBarsEffect` expect/actual

**Files:**
- Create: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.kt`
- Create: `ui/src/androidMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.android.kt`
- Create: `ui/src/iosMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.ios.kt`
- Modify: `ui/build.gradle.kts` (add `androidMain` dependencies block after the `commonMain.dependencies` block, ~line 46)

**Interfaces:**
- Consumes: nothing from other tasks.
- Produces: `@Composable expect fun HideSystemBarsEffect()` in package `com.dgmltn.worldclock.ui.util` — while it is in composition, system bars are hidden; on dispose they are restored. Task 2 calls it.

- [ ] **Step 1: Declare the expect function**

`ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.kt`:

```kotlin
package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable

/**
 * Hides the system bars (status + navigation) while this composable is in
 * composition and restores them when it leaves.
 */
@Composable
expect fun HideSystemBarsEffect()
```

- [ ] **Step 2: Add Android dependencies**

In `ui/build.gradle.kts`, immediately after the `commonMain.dependencies { ... }` block inside `sourceSets { ... }`, add:

```kotlin
androidMain.dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
}
```

Both aliases already exist in `gradle/libs.versions.toml` (`androidx-core-ktx` 1.19.0, `androidx-activity-compose` 1.13.0). Do not add catalog entries.

- [ ] **Step 3: Android actual**

`ui/src/androidMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.android.kt`:

```kotlin
package com.dgmltn.worldclock.ui.util

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

@Composable
actual fun HideSystemBarsEffect() {
    val activity = LocalActivity.current
    val view = LocalView.current
    DisposableEffect(activity, view) {
        val window = activity?.window ?: return@DisposableEffect onDispose {}
        val controller = WindowInsetsControllerCompat(window, view)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
```

`activity` is null in previews/tests — the effect then does nothing, which is correct.

- [ ] **Step 4: iOS actual**

`ui/src/iosMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.ios.kt`:

```kotlin
package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable

// No-op: iPhone hides the status bar automatically in landscape, and the home
// indicator can't be controlled without subclassing the Compose view controller.
@Composable
actual fun HideSystemBarsEffect() {
}
```

- [ ] **Step 5: Verify both targets compile**

Run: `./gradlew :app-android:assembleDebug :ui:compileKotlinIosSimulatorArm64`
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 6: Commit**

```bash
git add ui/build.gradle.kts ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.kt ui/src/androidMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.android.kt ui/src/iosMain/kotlin/com/dgmltn/worldclock/ui/util/SystemBars.ios.kt
git commit -m "[ui] Add HideSystemBarsEffect expect/actual"
```

---

### Task 2: `DeskClockScreen`

**Files:**
- Create: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/screen/clock/DeskClockScreen.kt`

**Interfaces:**
- Consumes: `HideSystemBarsEffect()` from Task 1; existing `AnalogClock(timeZone: TimeZone, modifier: Modifier)`, `DigitalClock(timeZone: TimeZone, modifier: Modifier, style: TextStyle)`, `WormPagerIndicator(count, currentPage, pageOffset, modifier, ..., color, selectedColor)`, `City` (fields `name: String`, `country: String`, `timeZone: TimeZone`), `FAVORITE_CITIES`, `WcPreview`.
- Produces: `@Composable fun DeskClockScreen(cities: List<City>, modifier: Modifier = Modifier, initialPage: Int = 0, onPageChanged: (Int) -> Unit = {})` in package `com.dgmltn.worldclock.ui.screen.clock`. Task 4 calls it.

- [ ] **Step 1: Write the composable with previews**

`ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/screen/clock/DeskClockScreen.kt`:

```kotlin
package com.dgmltn.worldclock.ui.screen.clock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.design.component.AnalogClock
import com.dgmltn.worldclock.design.component.WormPagerIndicator
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.FAVORITE_CITIES
import com.dgmltn.worldclock.ui.component.DigitalClock
import com.dgmltn.worldclock.ui.util.HideSystemBarsEffect
import kotlinx.datetime.TimeZone

/**
 * Full-screen landscape "desk clock": a pager of two-pane city clocks with a
 * subtle worm indicator at the bottom. Hides the system bars while visible.
 */
@Composable
fun DeskClockScreen(
    cities: List<City>,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    onPageChanged: (Int) -> Unit = {},
) {
    HideSystemBarsEffect()

    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, (cities.size - 1).coerceAtLeast(0)),
        pageCount = { cities.size },
    )

    val latestOnPageChanged by rememberUpdatedState(onPageChanged)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { latestOnPageChanged(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val city = cities[page]
            DeskClockPage(
                name = city.name,
                country = city.country,
                timeZone = city.timeZone,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Subtle by design: the clocks are the focus.
        WormPagerIndicator(
            count = pagerState.pageCount,
            currentPage = pagerState.currentPage,
            pageOffset = pagerState.currentPageOffsetFraction,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
            selectedColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.35f),
            modifier = Modifier
                .align(BottomCenter)
                .padding(bottom = 16.dp),
        )
    }
}

@Composable
fun DeskClockPage(
    name: String,
    country: String,
    timeZone: TimeZone,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            AnalogClock(
                timeZone = timeZone,
                modifier = Modifier.aspectRatio(1f),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = CenterHorizontally,
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            DigitalClock(
                timeZone = timeZone,
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Text(
                text = country,
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
            )
        }
    }
}

@Preview(widthDp = 800, heightDp = 360)
@Composable
private fun Preview_DeskClockScreen() {
    WcPreview {
        DeskClockScreen(cities = FAVORITE_CITIES)
    }
}

@Preview(widthDp = 800, heightDp = 360)
@Composable
private fun Preview_DeskClockScreen_Empty() {
    WcPreview {
        DeskClockScreen(cities = emptyList())
    }
}

@Preview(widthDp = 800, heightDp = 360)
@Composable
private fun Preview_DeskClockPage() {
    WcPreview {
        DeskClockPage(
            name = "Tokyo",
            country = "Japan",
            timeZone = TimeZone.of("Asia/Tokyo"),
        )
    }
}
```

Note: if `widthDp`/`heightDp` don't exist on the unified `@Preview` at CMP 1.11.1, drop the arguments (plain `@Preview`) rather than switching annotation FQN.

- [ ] **Step 2: Verify both targets compile**

Run: `./gradlew :app-android:assembleDebug :ui:compileKotlinIosSimulatorArm64`
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/screen/clock/DeskClockScreen.kt
git commit -m "[ui] Add DeskClockScreen two-pane landscape layout"
```

---

### Task 3: Hoistable page index on `ClockScreen`

**Files:**
- Modify: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/screen/clock/ClockScreen.kt:28-53`

**Interfaces:**
- Consumes: nothing new.
- Produces: `ClockScreen(cities: List<City>, modifier: Modifier = Modifier, initialPage: Int = 0, onPageChanged: (Int) -> Unit = {})` — same page-reporting contract as `DeskClockScreen`. Task 4 relies on these two parameters existing on both screens. Existing callers/previews compile unchanged (new params are defaulted).

- [ ] **Step 1: Add the parameters and page reporting**

In `ClockScreen.kt`, replace the `ClockScreen` function with:

```kotlin
@Composable
fun ClockScreen(
    cities: List<City>,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    onPageChanged: (Int) -> Unit = {},
) {
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, (cities.size - 1).coerceAtLeast(0)),
        pageCount = { cities.size },
    )

    val latestOnPageChanged by rememberUpdatedState(onPageChanged)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { latestOnPageChanged(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(verticalArrangement = spacedBy(24.dp)) {
            WormPagerIndicator(
                count = pagerState.pageCount,
                currentPage = pagerState.currentPage,
                pageOffset = pagerState.currentPageOffsetFraction,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f),
                selectedColor = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .align(CenterHorizontally)
                    .height(40.dp)
            )
            HorizontalPager(state = pagerState) { page ->
                val city = cities[page]
                CityPage(city = city)
            }
        }
    }
}
```

Add these imports:

```kotlin
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
```

- [ ] **Step 2: Verify compile + existing tests**

Run: `./gradlew :app-android:assembleDebug :ui:check`
Expected: `BUILD SUCCESSFUL`, existing `MainViewModelTest` passes.

- [ ] **Step 3: Commit**

```bash
git add ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/screen/clock/ClockScreen.kt
git commit -m "[ui] Let ClockScreen report and restore its pager page"
```

---

### Task 4: Orientation branch in `WorldClockGlobalNav`

**Files:**
- Modify: `ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/WorldClockGlobalNav.kt:67-132`

**Interfaces:**
- Consumes: `DeskClockScreen(cities, modifier, initialPage, onPageChanged)` (Task 2), `ClockScreen(cities, modifier, initialPage, onPageChanged)` (Task 3).
- Produces: no new API; the stateless `WorldClockGlobalNav(state, onQueryChange, onAddCity, onDeleteCity)` signature is unchanged.

- [ ] **Step 1: Add the branch and hoisted state**

In `WorldClockGlobalNav.kt`, replace the body of the stateless `WorldClockGlobalNav` (the one taking `state: MainUiState`) with:

```kotlin
@Composable
fun WorldClockGlobalNav(
    state: MainUiState,
    onQueryChange: (String) -> Unit,
    onAddCity: (City) -> Unit,
    onDeleteCity: (City) -> Unit,
) {
    val tabs = listOf(ClockTab, ListTab, SettingsTab)
    var selectedTabIndex by rememberSaveable { mutableStateOf(0) }
    var clockPage by rememberSaveable { mutableStateOf(0) }

    val containerSize = LocalWindowInfo.current.containerSize
    val isLandscape = containerSize.width > containerSize.height

    if (isLandscape) {
        // Full-screen desk clock: no Scaffold, no tab bar; system bars are
        // hidden by DeskClockScreen itself.
        DeskClockScreen(
            cities = state.cities,
            initialPage = clockPage,
            onPageChanged = { clockPage = it },
            modifier = Modifier.fillMaxSize(),
        )
        return
    }

    Scaffold(
        bottomBar = {
            BottomAppBar(
                containerColor = Color.Transparent,
            ) {
                tabs.forEach { tab ->
                    val isSelected = tabs[selectedTabIndex] == tab
                    NavigationBarItem(
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent,
                            selectedIconColor = MaterialTheme.colorScheme.onBackground,
                            unselectedIconColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f),
                            selectedTextColor = MaterialTheme.colorScheme.onBackground,
                            unselectedTextColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f),
                        ),
                        icon = {
                            Icon(
                                painter = painterResource(tab.icon),
                                contentDescription = stringResource(tab.label),
                                modifier = Modifier.size(40.dp),
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(tab.label).uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        selected = isSelected,
                        onClick = { selectedTabIndex = tabs.indexOf(tab) }
                    )
                }
            }
        }
    ) { contentPadding ->
        when (tabs[selectedTabIndex]) {
            ListTab -> CityListScreen(
                cities = state.cities,
                suggestions = state.suggestions,
                onClickSuggestion = onAddCity,
                onQueryChange = onQueryChange,
                onDeleteCity = onDeleteCity,
                contentPadding = contentPadding,
            )
            SettingsTab -> SettingsScreen(
                modifier = Modifier
                    .padding(contentPadding)
            )
            else -> ClockScreen(
                cities = state.cities,
                initialPage = clockPage,
                onPageChanged = { clockPage = it },
                modifier = Modifier
                    .padding(contentPadding)
            )
        }
    }
}
```

Import changes:
- Add: `androidx.compose.foundation.layout.fillMaxSize`, `androidx.compose.runtime.saveable.rememberSaveable`, `androidx.compose.ui.platform.LocalWindowInfo`, `com.dgmltn.worldclock.ui.screen.clock.DeskClockScreen`.
- Remove: `androidx.compose.runtime.remember` (no longer used; `mutableStateOf`, `getValue`, `setValue` stay).

Note the tab-state change: `remember { mutableStateOf<BottomTab>(ClockTab) }` becomes `rememberSaveable` with an `Int` index, because `BottomTab` objects aren't `Saveable` and the selected tab must survive the activity recreation that rotation triggers.

Fallback: if `LocalWindowInfo.current.containerSize` is unavailable or requires an experimental opt-in at CMP 1.11.1, wrap the function body in `BoxWithConstraints { ... }` and use `maxWidth > maxHeight` instead — do not add `@OptIn(ExperimentalComposeUiApi::class)`.

- [ ] **Step 2: Verify compile + tests**

Run: `./gradlew :app-android:assembleDebug :ui:check :ui:compileKotlinIosSimulatorArm64`
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Manual verification on Android emulator (landscape-capable)**

1. Install and launch: `./gradlew :app-android:installDebug`, open the app.
2. Rotate to landscape on the Clock tab → full-screen desk clock, two panes, no status/nav bars, no tab bar, subtle indicator at bottom.
3. Swipe to another city in landscape, rotate back to portrait → same city selected, Clock tab active, system bars restored.
4. Switch to List tab, rotate to landscape → desk clock; rotate back → List tab still selected.

- [ ] **Step 4: Commit**

```bash
git add ui/src/commonMain/kotlin/com/dgmltn/worldclock/ui/WorldClockGlobalNav.kt
git commit -m "[ui] Show full-screen desk clock in landscape"
```
