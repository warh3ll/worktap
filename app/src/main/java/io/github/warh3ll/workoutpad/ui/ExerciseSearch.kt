package io.github.warh3ll.workoutpad.ui

import android.content.Context

/**
 * Exercise names suggested while typing a workout name. The list is `assets/exercises.txt`,
 * made from free-exercise-db (public domain) by `tools/gen_exercises.py`.
 */
object ExerciseSearch {
    @Volatile private var cached: List<String>? = null

    /** The bundled exercise names, read once. */
    fun names(context: Context): List<String> = cached ?: synchronized(this) {
        cached ?: context.assets.open("exercises.txt").bufferedReader().useLines { lines ->
            lines.map { it.trim() }.filter { it.isNotEmpty() }.toList()
        }.also { cached = it }
    }

    /**
     * Up to [limit] of [names] that fit what has been typed so far, best first. Every typed word
     * must start a word of the name, in any order ("bench inc" finds Incline Bench Press), and a
     * plural also tries its singular ("squats" finds Squat). Spaces and hyphens don't matter
     * ("pullup" finds Pull-Up). Names that start with what was typed come first, then names whose
     * first word matches, then shorter names. A name typed out in full is not suggested again.
     */
    fun suggest(names: List<String>, typed: String, limit: Int = 5): List<String> {
        val q = IconSearch.words(typed)
        if (q.isEmpty()) return emptyList()
        val joinedQuery = q.joinToString("")
        return names
            .mapNotNull { name ->
                val w = IconSearch.words(name)
                val joined = w.joinToString("")
                if (joined == joinedQuery) return@mapNotNull null
                val score = when {
                    joined.startsWith(joinedQuery) -> 3
                    q.all { qw -> w.any { it.startsWith(qw) || it.startsWith(singular(qw)) } } ->
                        if (w.first().startsWith(q.first()) || w.first().startsWith(singular(q.first()))) 2 else 1
                    else -> 0
                }
                if (score == 0) null else Triple(name, score, name.length)
            }
            .sortedWith(compareByDescending<Triple<String, Int, Int>> { it.second }.thenBy { it.third })
            .take(limit)
            .map { it.first }
    }

    private fun singular(w: String) = if (w.length > 3 && w.endsWith('s')) w.dropLast(1) else w
}
