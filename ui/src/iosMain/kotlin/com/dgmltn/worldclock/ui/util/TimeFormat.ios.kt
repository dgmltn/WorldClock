package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale

@Composable
actual fun rememberIs24HourFormat(): Boolean = remember {
    // "j" resolves to the locale's preferred hour cycle; an "a" in the result means 12-hour.
    val format = NSDateFormatter.dateFormatFromTemplate("j", 0u, NSLocale.currentLocale)
    format?.contains("a") != true
}
