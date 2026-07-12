package com.dgmltn.worldclock.ui.util

import androidx.compose.runtime.Composable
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

/**
 * Formats [LocalTime] as localized time. For example, "8:00 AM" or "13:45"
 */
@Composable
fun LocalTime.formatWithSystemDefault(): String {
    return if (rememberIs24HourFormat()) {
        formatHourMinute24Hour()
    } else {
        formatHourMinuteAmPm(stringResource(Res.string.AM), stringResource(Res.string.PM))
    }
}
