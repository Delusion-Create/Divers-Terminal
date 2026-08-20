package com.diversterminal.superearth.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StratagemMatcherTest {
    private val eagle = Stratagem(
        "eagle_airstrike",
        Category.EAGLE,
        "飞鹰空袭",
        "Eagle Airstrike",
        listOf(Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.RIGHT),
        "eagle_airstrike"
    )

    @Test
    fun prefixMatchesUntilFirstWrongDirection() {
        assertTrue(StratagemMatcher.matchesPrefix(eagle, listOf(Direction.UP, Direction.RIGHT)))
        assertFalse(StratagemMatcher.matchesPrefix(eagle, listOf(Direction.UP, Direction.LEFT)))
    }

    @Test
    fun exactMatchRequiresWholeCode() {
        assertEquals(eagle, StratagemMatcher.exact(listOf(eagle), eagle.sequence))
        assertEquals(null, StratagemMatcher.exact(listOf(eagle), eagle.sequence.dropLast(1)))
    }
}
