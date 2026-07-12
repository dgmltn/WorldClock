package com.dgmltn.worldclock.domain

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** Which calendar day another timezone is on, relative to the reference timezone's "today". */
enum class RelativeDay { Yesterday, Today, Tomorrow }

@OptIn(ExperimentalTime::class)
fun TimeZone.currentLocalTime(): LocalTime {
    return Clock.System.now()
        .toLocalDateTime()
        .time
}

/** Formats as e.g. "8:00 AM" using the given meridiem markers. */
fun LocalTime.formatHourMinuteAmPm(am: String, pm: String): String {
    val customFormat = LocalTime.Format {
        amPmHour(); char(':'); minute(); char(' '); amPmMarker(am, pm)
    }
    return format(customFormat)
}

/** Formats as e.g. "13:45". */
fun LocalTime.formatHourMinute24Hour(): String {
    val customFormat = LocalTime.Format {
        hour(); char(':'); minute()
    }
    return format(customFormat)
}

/**
 * Compares the date and timezone to determine if the date in the timezone is today. It could be
 * yesterday or tomorrow depending on the timezone.
 */
@OptIn(ExperimentalTime::class)
fun relativeDay(
    otherTimeZone: TimeZone,
    thisTimeZone: TimeZone = TimeZone.currentSystemDefault(),
    atTime: Instant = Clock.System.now(),
): RelativeDay {
    val dayOfTodayInThisTimeZone = atTime.toLocalDateTime(thisTimeZone).date
    val dayOfTodayInOtherTimeZone = atTime.toLocalDateTime(otherTimeZone).date
    val comparison = dayOfTodayInThisTimeZone.compareTo(dayOfTodayInOtherTimeZone)
    return when {
        comparison > 0 -> RelativeDay.Yesterday
        comparison < 0 -> RelativeDay.Tomorrow
        else -> RelativeDay.Today
    }
}
