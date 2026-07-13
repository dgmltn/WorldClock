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
