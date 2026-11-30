package io.github.warh3ll.workoutpad.data

data class Workout(
    val id: String,
    val name: String,
    /** Phosphor icon name, e.g. "barbell". */
    val icon: String,
    /** Epoch millis of the last time it was tapped, or null if never. */
    val lastDone: Long? = null,
)
