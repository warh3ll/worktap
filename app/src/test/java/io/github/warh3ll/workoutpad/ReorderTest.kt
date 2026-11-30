package io.github.warh3ll.workoutpad

import io.github.warh3ll.workoutpad.data.moved
import org.junit.Assert.assertEquals
import org.junit.Test

class ReorderTest {
    private val list = listOf("a", "b", "c", "d")

    @Test
    fun movesForwardAndBack() {
        assertEquals(listOf("b", "c", "a", "d"), list.moved(0, 2))
        assertEquals(listOf("d", "a", "b", "c"), list.moved(3, 0))
        assertEquals(listOf("a", "c", "b", "d"), list.moved(1, 2))
    }

    @Test
    fun outOfRangeOrSamePositionLeavesListAlone() {
        assertEquals(list, list.moved(1, 1))
        assertEquals(list, list.moved(-1, 2))
        assertEquals(list, list.moved(0, 4))
    }
}
