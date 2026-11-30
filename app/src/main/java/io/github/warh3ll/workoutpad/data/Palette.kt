package io.github.warh3ll.workoutpad.data

/**
 * The tile colours a workout can have. Each fades to black over [Heat.FADE_DAYS] days.
 * A workout stores the key, so never rename one; order is the picker order.
 */
object Palette {
    class Swatch(val key: String, val name: String, val argb: Int)

    /** Blue, the colour every workout had before colours were added. */
    const val DEFAULT = "blue"

    val all: List<Swatch> = listOf(
        Swatch("red", "Red", 0xFFFF3B3B.toInt()),
        Swatch("orange", "Orange", 0xFFFF7A1A.toInt()),
        Swatch("amber", "Amber", 0xFFFFB300.toInt()),
        Swatch("yellow", "Yellow", 0xFFFFE433.toInt()),
        Swatch("lime", "Lime", 0xFF9BE22E.toInt()),
        Swatch("green", "Green", 0xFF22C55E.toInt()),
        Swatch("mint", "Mint", 0xFF1DE9B6.toInt()),
        Swatch("cyan", "Cyan", 0xFF22CCEE.toInt()),
        Swatch("blue", "Blue", 0xFF2F8BFF.toInt()),
        Swatch("indigo", "Indigo", 0xFF5B5FFF.toInt()),
        Swatch("violet", "Violet", 0xFF8E5CFF.toInt()),
        Swatch("purple", "Purple", 0xFFC04DFF.toInt()),
        Swatch("magenta", "Magenta", 0xFFF03CD0.toInt()),
        Swatch("pink", "Pink", 0xFFFF4F9A.toInt()),
        Swatch("coral", "Coral", 0xFFFF7F6B.toInt()),
        Swatch("white", "White", 0xFFF2F2F2.toInt()),
    )

    private val byKey = all.associateBy { it.key }

    /** The swatch for [key], or blue for an unknown key. */
    fun swatch(key: String): Swatch = byKey[key] ?: byKey.getValue(DEFAULT)
}
