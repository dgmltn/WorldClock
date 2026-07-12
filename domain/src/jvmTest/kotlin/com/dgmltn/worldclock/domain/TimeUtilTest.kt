package com.dgmltn.worldclock.domain

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class TimeUtilTest {

    // 2026-07-11T03:00:00Z: Tokyo is already on July 11 evening, LA is still on July 10.
    private val atTime = Instant.parse("2026-07-11T03:00:00Z")
    private val tokyo = TimeZone.of("Asia/Tokyo")
    private val losAngeles = TimeZone.of("America/Los_Angeles")
    private val london = TimeZone.of("Europe/London")

    @Test
    fun `same day is Today`() {
        assertEquals(RelativeDay.Today, relativeDay(london, london, atTime))
    }

    @Test
    fun `timezone ahead of reference is Tomorrow`() {
        assertEquals(RelativeDay.Tomorrow, relativeDay(tokyo, losAngeles, atTime))
    }

    @Test
    fun `timezone behind reference is Yesterday`() {
        assertEquals(RelativeDay.Yesterday, relativeDay(losAngeles, tokyo, atTime))
    }

    @Test
    fun `formats am pm`() {
        assertEquals("08:05 AM", LocalTime(8, 5).formatHourMinuteAmPm("AM", "PM"))
        assertEquals("01:45 PM", LocalTime(13, 45).formatHourMinuteAmPm("AM", "PM"))
        assertEquals("12:00 AM", LocalTime(0, 0).formatHourMinuteAmPm("AM", "PM"))
    }

    @Test
    fun `formats 24 hour`() {
        assertEquals("08:05", LocalTime(8, 5).formatHourMinute24Hour())
        assertEquals("13:45", LocalTime(13, 45).formatHourMinute24Hour())
    }
}
