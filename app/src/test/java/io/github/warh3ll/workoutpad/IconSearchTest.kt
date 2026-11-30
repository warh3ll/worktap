package io.github.warh3ll.workoutpad

import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import io.github.warh3ll.workoutpad.ui.AppIcon
import io.github.warh3ll.workoutpad.ui.AppIcons
import io.github.warh3ll.workoutpad.ui.IconSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconSearchTest {
    private fun search(query: String): List<String> =
        IconSearch.filter(AppIcons.workout, query, AppIcon::labelWords, AppIcon::searchWords).map { it.key }

    @Test
    fun blankQueryShowsEverythingInOrder() {
        assertEquals(AppIcons.workout.map { it.key }, search(""))
        assertEquals(AppIcons.workout.map { it.key }, search("  - "))
    }

    @Test
    fun labelMatchesComeFirst() {
        assertEquals("uix:dumbbell", search("dumb").first())
        assertEquals("mdi:kettlebell", search("kettle").first())
        assertEquals("uix:lat-pulldown", search("lat").first())
        assertEquals("uix:cable-machine", search("Cable").first())
        assertEquals("uix:chin-up", search("pull up").first())
    }

    @Test
    fun keywordsAndSynonymsMatch() {
        assertEquals("uix:air-bike", search("assault").first())
        assertTrue("uix:leg-curl" in search("hamstring"))
        assertTrue("uix:core-muscles" in search("abs"))
        assertTrue("mdi:kettlebell" in search("bell"))
    }

    private fun suggest(name: String): List<String> =
        IconSearch.suggest(AppIcons.workout, name, AppIcon::labelWords, AppIcon::searchWords).map { it.key }

    @Test
    fun workoutNamesSuggestIcons() {
        assertEquals("uix:leg-curl", suggest("Leg day").first())
        assertEquals("uix:leg-curl", suggest("Legs").first())
        assertEquals("mdi:kettlebell", suggest("Kettlebell swings").first())
        assertEquals("uix:squat-lift", suggest("Squats").first())
        assertEquals("person-simple-run", suggest("Running").first())
        assertEquals("person-simple-bike", suggest("Spinning").first())
        assertEquals("uix:cable-crossover", suggest("Cable flyes").first())
        assertTrue(suggest("Chest").contains("uix:bench-press"))
    }

    @Test
    fun suggestionsAreFewAndSkipFillerWords() {
        assertTrue(suggest("Leg day").size <= 5)
        assertEquals(listOf<String>(), suggest(""))
        assertEquals(listOf<String>(), suggest("My day"))
        assertEquals(listOf<String>(), suggest("zzzz"))
    }

    @Test
    fun everyQueryWordMustMatch() {
        assertEquals(listOf<String>(), search("zzzz"))
        assertEquals(listOf<String>(), search("cable zzzz"))
    }

    @Test
    fun savedKeysStillResolve() {
        // Keys workouts were saved with before UIX/MDI icons were added must keep their icon.
        val old = listOf(
            "barbell", "person-simple-run", "person-simple-walk", "person-simple-hike", "person-simple-bike",
            "bicycle", "person-simple-swim", "swimming-pool", "person-simple-tai-chi", "yin-yang",
            "boxing-glove", "hand-fist", "heartbeat", "heart-straight", "timer", "mountains", "waves",
            "sneaker-move", "sneaker", "basketball", "soccer-ball", "tennis-ball", "volleyball", "football",
            "baseball", "golf", "disc", "racquet", "person-simple-ski", "person-simple-snowboard",
            "person-simple-throw", "stairs", "footprints", "flame", "lightning", "target", "trophy",
            "medal", "horse", "boat", "person-arms-spread", "bowling-ball",
        )
        for (key in old) assertEquals(key, AppIcons.workoutIcon(key).key)
        assertEquals("barbell", AppIcons.workoutIcon("no-such-icon").key)
    }

    @Test
    fun keysAreUnique() {
        val keys = AppIcons.workout.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun compactPathNumbersParse() {
        // ".5-.5.25.75" is four numbers: a new number starts at a sign or a second decimal point.
        assertEquals(
            listOf(PathNode.MoveTo(1f, 2f), PathNode.RelativeQuadTo(0.5f, -0.5f, 0.25f, 0.75f)),
            PathParser().parsePathString("M1 2q.5-.5.25.75").toNodes(),
        )
    }

    @Test
    fun everyPathParses() {
        // UIX paths use compact SVG syntax ("q.074 0 .146-.014"), so check the parser reads them all.
        for (icon in AppIcons.workout) assertTrue(icon.key, icon.nodes.size > 1)
    }
}
