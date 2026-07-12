package com.dgmltn.worldclock.design.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
internal fun TimeZone.currentLocalTime(): LocalTime =
    Clock.System.now().toLocalDateTime(this).time

/** The current wall-clock time in [timeZone], recomposing once per second on the second. */
@Composable
internal fun rememberTickingLocalTime(timeZone: TimeZone): State<LocalTime> {
    val time = remember(timeZone) { mutableStateOf(timeZone.currentLocalTime()) }
    LaunchedEffect(timeZone) {
        while (true) {
            time.value = timeZone.currentLocalTime()
            val nextDelay = 1000 - (time.value.toMillisecondOfDay() % 1000)
            delay(nextDelay.milliseconds)
        }
    }
    return time
}

/** Times used by component previews to cover a range of hand positions. */
val PreviewClockTimes = listOf(
    LocalTime(3, 9),
    LocalTime(5, 31),
    LocalTime(10, 49),
    LocalTime(15, 3),
    LocalTime(21, 31),
    LocalTime(23, 40)
)
