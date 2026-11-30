package io.github.warh3ll.workoutpad.data

data class Workout(
    val id: String,
    val name: String,
    /** Key of an icon in AppIcons, e.g. "barbell" or "uix:cable-machine". */
    val icon: String,
    /** Epoch millis of the last time it was tapped, or null if never. */
    val lastDone: Long? = null,
)
