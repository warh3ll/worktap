package io.github.warh3ll.workoutpad

import io.github.warh3ll.workoutpad.data.Heat
import io.github.warh3ll.workoutpad.data.Palette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletteTest {
    private fun argb(key: String) = Palette.swatch(key).argb

    @Test
    fun sixteenUniqueColours() {
        assertEquals(16, Palette.all.size)
        assertEquals(16, Palette.all.map { it.key }.toSet().size)
        assertEquals(16, Palette.all.map { it.argb }.toSet().size)
    }

    @Test
    fun defaultIsTheOriginalBlue() {
        // Workouts saved before colours existed load as the default and must look unchanged.
        assertEquals(0xFF2F8BFF.toInt(), argb(Palette.DEFAULT))
        assertEquals(argb(Palette.DEFAULT), argb("no-such-colour"))
    }

    @Test
    fun everyColourFadesToBlack() {
        for (s in Palette.all) {
            assertEquals(s.key, s.argb, Heat.colorArgb(s.argb, 0f))
            assertEquals(s.key, 0xFF000000.toInt(), Heat.colorArgb(s.argb, 1f))
        }
        // Halfway, each channel is halved: yellow FFE433 -> 80721A (rounded half up).
        assertEquals(0xFF80721A.toInt(), Heat.colorArgb(argb("yellow"), 0.5f))
    }

    @Test
    fun brightTilesGetDarkText() {
        for (key in listOf("yellow", "lime", "green", "mint", "cyan", "orange", "amber", "coral", "white")) {
            assertTrue(key, Heat.isLight(argb(key)))
        }
        // Blue keeps the white text it always had, and so do the deeper colours.
        for (key in listOf("blue", "red", "indigo", "violet", "purple", "magenta", "pink")) {
            assertFalse(key, Heat.isLight(argb(key)))
        }
        assertFalse(Heat.isLight(0xFF000000.toInt()))
    }
}
