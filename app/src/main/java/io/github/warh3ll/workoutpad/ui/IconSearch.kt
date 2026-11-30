package io.github.warh3ll.workoutpad.ui

/** Search and suggestions for the icon picker. Plain Kotlin, so it is unit tested. */
object IconSearch {
    private val nonWord = Regex("[^a-z0-9]+")

    /** Words in a workout name that say nothing about which icon fits ("Leg day", "Back session"). */
    private val fillerWords = setOf(
        "day", "days", "workout", "workouts", "session", "sessions", "training", "routine",
        "and", "with", "the", "a", "an", "of", "for", "on", "in", "at", "my", "to", "or",
    )

    fun words(text: String): List<String> = text.lowercase().split(nonWord).filter { it.isNotEmpty() }

    /**
     * The items matching every word of [query], best match first. Ties keep the original
     * order, and a blank query returns [items] unchanged. Used by the search box.
     */
    fun <T> filter(
        items: List<T>,
        query: String,
        labelWords: (T) -> List<String>,
        otherWords: (T) -> List<String>,
    ): List<T> {
        val q = words(query)
        if (q.isEmpty()) return items
        return items
            .map { item ->
                val label = labelWords(item)
                val other = otherWords(item)
                val scores = q.map { wordScore(it, label, other) }
                item to if (scores.any { it == 0 }) 0 else scores.sum()
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    /**
     * Up to [limit] items that fit a workout [name], best first. Unlike [filter], any word of
     * the name may match ("Leg day" still finds Leg curl), filler words are skipped, a plural
     * also tries its singular ("Swings" finds swing), a longer word matches its stem
     * ("Running" finds Run), and matches only found inside a word are ignored so the
     * suggestions stay relevant.
     */
    fun <T> suggest(
        items: List<T>,
        name: String,
        labelWords: (T) -> List<String>,
        otherWords: (T) -> List<String>,
        limit: Int = 5,
    ): List<T> {
        val q = words(name).filter { it !in fillerWords }
        if (q.isEmpty()) return emptyList()
        return items
            .map { item ->
                val label = labelWords(item)
                val other = otherWords(item)
                item to q.sumOf { w ->
                    val singular = if (w.length > 3 && w.endsWith('s')) w.dropLast(1) else w
                    val best = maxOf(
                        wordScore(w, label, other),
                        wordScore(singular, label, other),
                        stemScore(w, label, other),
                    )
                    if (best >= 2) best else 0
                }
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }

    /**
     * A whole name word that starts with an icon's word ("running" -> Run, "spinning" -> spin):
     * 3 for a label word, 2 for another search word. Short words are left out so "up" or "kb"
     * don't match everything that starts with them.
     */
    private fun stemScore(w: String, label: List<String>, other: List<String>): Int = when {
        label.any { it.length >= 3 && w.startsWith(it) } -> 3
        other.any { it.length >= 4 && w.startsWith(it) } -> 2
        else -> 0
    }

    /**
     * How well one query word [w] matches an item: 4 for a whole label word, 3 for the start
     * of a label word, 2 for the start of another search word, 1 for appearing inside any word
     * (so "bell" still finds Kettlebell), 0 for no match.
     */
    private fun wordScore(w: String, label: List<String>, other: List<String>): Int = when {
        label.any { it == w } -> 4
        label.any { it.startsWith(w) } -> 3
        other.any { it.startsWith(w) } -> 2
        label.any { w in it } || other.any { w in it } -> 1
        else -> 0
    }
}
