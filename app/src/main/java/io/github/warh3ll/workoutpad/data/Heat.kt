package io.github.warh3ll.workoutpad.data

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

/**
 * The "heat" of a workout tile: its full colour right after doing it, fading linearly to black
 * over [FADE_DAYS] days. A workout that has never been done is black.
 *
 * Pure Kotlin (no Android types) so it can be unit tested on the JVM.
 */
object Heat {
    const val FADE_DAYS = 14
    private const val DAY_MS = 86_400_000L
    private const val FADE_MS = FADE_DAYS * DAY_MS

    /** 0f = just done, 1f = fully faded (14+ days ago, or never). */
    fun fraction(lastDone: Long?, now: Long): Float {
        if (lastDone == null) return 1f
        val elapsed = (now - lastDone).coerceAtLeast(0L)
        return (elapsed.toDouble() / FADE_MS).toFloat().coerceIn(0f, 1f)
    }

    /** Opaque ARGB colour for a fade [fraction]: the tile's [baseArgb] at 0, black at 1. */
    fun colorArgb(baseArgb: Int, fraction: Float): Int {
        val k = 1f - fraction.coerceIn(0f, 1f)
        val r = (((baseArgb shr 16) and 0xFF) * k).roundToInt()
        val g = (((baseArgb shr 8) and 0xFF) * k).roundToInt()
        val b = ((baseArgb and 0xFF) * k).roundToInt()
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    /**
     * True when dark text reads better than white on [argb]. The cut-off (relative luminance 0.3)
     * keeps white text on blue, red, pink and purple, and switches to dark on yellow, lime,
     * green, cyan, orange and white.
     */
    fun isLight(argb: Int): Boolean {
        fun linear(channel: Int): Double {
            val s = channel / 255.0
            return if (s <= 0.04045) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
        }
        val luminance = 0.2126 * linear((argb shr 16) and 0xFF) +
            0.7152 * linear((argb shr 8) and 0xFF) +
            0.0722 * linear(argb and 0xFF)
        return luminance > 0.3
    }

    /** Whole calendar days between the day of [lastDone] and the day of [now]. */
    fun daysAgo(lastDone: Long, now: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val last = Instant.ofEpochMilli(lastDone).atZone(zone).toLocalDate()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        return ChronoUnit.DAYS.between(last, today).coerceAtLeast(0L)
    }

    fun label(lastDone: Long?, now: Long, zone: ZoneId = ZoneId.systemDefault()): String {
        if (lastDone == null) return "Never"
        return when (val d = daysAgo(lastDone, now, zone)) {
            0L -> "Today"
            1L -> "1 day"
            else -> "$d days"
        }
    }
}
