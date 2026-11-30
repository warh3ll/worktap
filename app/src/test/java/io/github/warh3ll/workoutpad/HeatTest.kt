package io.github.warh3ll.workoutpad

import io.github.warh3ll.workoutpad.data.Heat
import io.github.warh3ll.workoutpad.data.Palette
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset

class HeatTest {
    private val day = 86_400_000L
    private val blue = Palette.swatch(Palette.DEFAULT).argb
    private val now = Instant.parse("2026-11-30T12:00:00Z").toEpochMilli()

    @Test
    fun justDoneIsBrightBlue() {
        assertEquals(0f, Heat.fraction(now, now), 0f)
        assertEquals(0xFF2F8BFF.toInt(), Heat.colorArgb(blue, 0f))
    }

    @Test
    fun twoWeeksAgoIsBlack() {
        assertEquals(1f, Heat.fraction(now - 14 * day, now), 0f)
        assertEquals(0xFF000000.toInt(), Heat.colorArgb(blue, 1f))
    }

    @Test
    fun olderThanTwoWeeksStaysBlack() {
        assertEquals(1f, Heat.fraction(now - 100 * day, now), 0f)
    }

    @Test
    fun neverDoneIsBlack() {
        assertEquals(1f, Heat.fraction(null, now), 0f)
        assertEquals("Never", Heat.label(null, now, ZoneOffset.UTC))
    }

    @Test
    fun oneWeekIsHalfwayDarker() {
        assertEquals(0.5f, Heat.fraction(now - 7 * day, now), 0.0001f)
        // 0x2F=47 -> 24, 0x8B=139 -> 70, 0xFF=255 -> 128 (rounded half up)
        assertEquals(0xFF184680.toInt(), Heat.colorArgb(blue, 0.5f))
    }

    @Test
    fun clockSkewIntoTheFutureDoesNotGoNegative() {
        assertEquals(0f, Heat.fraction(now + day, now), 0f)
    }

    @Test
    fun labelsUseCalendarDays() {
        val lateLastNight = Instant.parse("2026-11-29T23:59:00Z").toEpochMilli()
        val justAfterMidnight = Instant.parse("2026-11-30T00:01:00Z").toEpochMilli()
        assertEquals("1 day", Heat.label(lateLastNight, justAfterMidnight, ZoneOffset.UTC))
        assertEquals("Today", Heat.label(justAfterMidnight, now, ZoneOffset.UTC))
        assertEquals("5 days", Heat.label(now - 5 * day, now, ZoneOffset.UTC))
    }
}
