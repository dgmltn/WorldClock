package com.dgmltn.worldclock

import androidx.compose.ui.window.ComposeUIViewController
import com.dgmltn.worldclock.ui.WorldClockApp
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController {
    WorldClockApp()
}
