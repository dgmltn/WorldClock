package com.dgmltn.worldclock.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dgmltn.worldclock.design.WcPreview
import com.dgmltn.worldclock.domain.City
import com.dgmltn.worldclock.domain.FAVORITE_CITIES
import com.dgmltn.worldclock.domain.ThemeSetting
import com.dgmltn.worldclock.domain.TimeFormatSetting
import com.dgmltn.worldclock.ui.BottomTab.ClockTab
import com.dgmltn.worldclock.ui.BottomTab.ListTab
import com.dgmltn.worldclock.ui.BottomTab.SettingsTab
import com.dgmltn.worldclock.ui.resources.Clock
import com.dgmltn.worldclock.ui.resources.List
import com.dgmltn.worldclock.ui.resources.Res
import com.dgmltn.worldclock.ui.resources.Settings
import com.dgmltn.worldclock.ui.resources.ic_tab_clock
import com.dgmltn.worldclock.ui.resources.ic_tab_list
import com.dgmltn.worldclock.ui.resources.ic_tab_settings
import com.dgmltn.worldclock.ui.screen.citylist.CityListScreen
import com.dgmltn.worldclock.ui.screen.clock.ClockScreen
import com.dgmltn.worldclock.ui.screen.clock.DeskClockScreen
import com.dgmltn.worldclock.ui.screen.settings.SettingsScreen
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

sealed class BottomTab(
    val label: StringResource,
    val icon: DrawableResource,
) {
    data object ClockTab : BottomTab(Res.string.Clock, Res.drawable.ic_tab_clock)
    data object ListTab : BottomTab(Res.string.List, Res.drawable.ic_tab_list)
    data object SettingsTab : BottomTab(Res.string.Settings, Res.drawable.ic_tab_settings)
}

// Stateful: connects the tab scaffold to the shared MainViewModel.
@Composable
fun WorldClockGlobalNav(vm: MainViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()

    WorldClockGlobalNav(
        state = state,
        onQueryChange = vm::updateQuery,
        onAddCity = vm::addCity,
        onDeleteCity = vm::deleteCity,
        onTimeFormatChange = vm::setTimeFormat,
        onThemeChange = vm::setTheme,
    )
}

@Composable
fun WorldClockGlobalNav(
    state: MainUiState,
    onQueryChange: (String) -> Unit,
    onAddCity: (City) -> Unit,
    onDeleteCity: (City) -> Unit,
    onTimeFormatChange: (TimeFormatSetting) -> Unit,
    onThemeChange: (ThemeSetting) -> Unit,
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
                settings = state.settings,
                onTimeFormatChange = onTimeFormatChange,
                onThemeChange = onThemeChange,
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

@Preview
@Composable
private fun Preview_WorldClockGlobalNav() {
    WcPreview {
        WorldClockGlobalNav(
            state = MainUiState(cities = FAVORITE_CITIES),
            onQueryChange = {},
            onAddCity = {},
            onDeleteCity = {},
            onTimeFormatChange = {},
            onThemeChange = {},
        )
    }
}

@Preview
@Composable
private fun Preview_WorldClockGlobalNav_Empty() {
    WcPreview {
        WorldClockGlobalNav(
            state = MainUiState(cities = emptyList()),
            onQueryChange = {},
            onAddCity = {},
            onDeleteCity = {},
            onTimeFormatChange = {},
            onThemeChange = {},
        )
    }
}
