package io.github.warh3ll.workoutpad.ui

/** Search for the icon picker. Plain Kotlin, so it is unit tested. */
object IconSearch {
    private val nonWord = Regex("[^a-z0-9]+")

    fun words(text: String): List<String> = text.lowercase().split(nonWord).filter { it.isNotEmpty() }

    /**
     * The items matching every word of [query], best match first. Ties keep the original
     * order, and a blank query returns [items] unchanged.
     *
     * A query word scores 4 for a whole label word, 3 for the start of a label word,
     * 2 for the start of another search word, and 1 for appearing inside any word
     * (so "bell" still finds Kettlebell). An item missing any query word is left out.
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
            .map { it to score(q, labelWords(it), otherWords(it)) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    private fun score(query: List<String>, label: List<String>, other: List<String>): Int {
        var total = 0
        for (w in query) {
            total += when {
                label.any { it == w } -> 4
                label.any { it.startsWith(w) } -> 3
                other.any { it.startsWith(w) } -> 2
                label.any { w in it } || other.any { w in it } -> 1
                else -> return 0
            }
        }
        return total
    }
}
