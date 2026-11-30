package io.github.warh3ll.workoutpad.data

data class Workout(
    val id: String,
    val name: String,
    /** Key of an icon in AppIcons, e.g. "barbell" or "uix:cable-machine". */
    val icon: String,
    /** Key of a colour in [Palette]; the tile fades from it to black. */
    val color: String = Palette.DEFAULT,
    /** Epoch millis of the last time it was tapped, or null if never. */
    val lastDone: Long? = null,
)
