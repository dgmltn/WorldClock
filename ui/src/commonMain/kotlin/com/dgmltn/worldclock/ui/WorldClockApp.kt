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
