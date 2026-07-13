package com.dgmltn.worldclock.ui

import androidx.compose.runtime.Composable
import com.dgmltn.worldclock.design.WorldClockTheme

/**
 * Application root: theme + global navigation.
 * Hosted by MainActivity on Android and MainViewController on iOS.
 */
@Composable
fun WorldClockApp() {
    WorldClockTheme {
        WorldClockGlobalNav()
    }
}
