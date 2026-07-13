package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import platform.Foundation.NSCurrentLocaleDidChangeNotification
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.Foundation.currentLocale

private fun currentIs24HourFormat(): Boolean {
    // "j" resolves to the locale's preferred hour cycle; an "a" in the result means 12-hour.
    val format = NSDateFormatter.dateFormatFromTemplate("j", 0u, NSLocale.currentLocale)
    return format?.contains("a") != true
}

@Composable
actual fun rememberIs24HourFormat(): Boolean {
    var is24Hour by remember { mutableStateOf(currentIs24HourFormat()) }
    // The 24-hour toggle is part of the locale; the system posts a locale-change
    // notification when the user flips it in Settings.
    DisposableEffect(Unit) {
        val observer = NSNotificationCenter.defaultCenter.addObserverForName(
            name = NSCurrentLocaleDidChangeNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) { _ ->
            is24Hour = currentIs24HourFormat()
        }
        onDispose { NSNotificationCenter.defaultCenter.removeObserver(observer) }
    }
    return is24Hour
}
