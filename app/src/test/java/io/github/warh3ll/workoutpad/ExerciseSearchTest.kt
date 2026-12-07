package io.github.warh3ll.workoutpad

import io.github.warh3ll.workoutpad.ui.ExerciseSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExerciseSearchTest {
    // Unit tests run in the app module, so the bundled list is read straight from the assets folder.
    private val names = File("src/main/assets/exercises.txt").readLines().filter { it.isNotBlank() }

    private fun suggest(typed: String) = ExerciseSearch.suggest(names, typed)

    @Test
    fun bundledListIsThereAndUnique() {
        assertTrue(names.size > 500)
        assertEquals(names.size, names.map { it.lowercase() }.toSet().size)
    }

    @Test
    fun typedStartComesFirst() {
        assertTrue(suggest("bench").first().startsWith("Bench"))
        assertTrue(suggest("Barbell squ").first().startsWith("Barbell Squat"))
        assertTrue(suggest("dead").isNotEmpty())
    }

    @Test
    fun wordsMatchInAnyOrder() {
        assertTrue("Incline Dumbbell Press" in ExerciseSearch.suggest(names, "dumbbell incline", limit = 50))
        assertTrue(suggest("press bench").any { "Bench Press" in it })
    }

    @Test
    fun pluralsSpacesAndHyphensDontMatter() {
        assertTrue(suggest("squats").any { "Squat" in it })
        assertTrue(suggest("pullup").any { it.startsWith("Pull") })
        assertTrue(suggest("pull up").any { it.startsWith("Pull") })
    }

    @Test
    fun fewSuggestionsAndNoneForNoiseOrAFullName() {
        assertTrue(suggest("a").size <= 5)
        assertEquals(listOf<String>(), suggest(""))
        assertEquals(listOf<String>(), suggest("zzzz"))
        assertTrue("Ab Roller" !in suggest("ab roller"))
    }
}
