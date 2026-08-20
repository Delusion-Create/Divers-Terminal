package com.diversterminal.superearth.data

import com.diversterminal.superearth.model.Direction
import com.diversterminal.superearth.model.Category
import com.diversterminal.superearth.model.StratagemMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StratagemRepositoryTest {
    @Test
    fun archiveContainsFullCurrentCatalog() {
        val items = StratagemRepository.items
        assertEquals(108, items.size)
        assertEquals(items.size, items.map { it.id }.distinct().size)
        assertTrue(items.all { it.sequence.isNotEmpty() })
        assertEquals(
            mapOf(
                Category.GENERAL to 18,
                Category.ORBITAL to 12,
                Category.EAGLE to 7,
                Category.SUPPORT to 45,
                Category.DEFENSE to 18,
                Category.VEHICLE to 8
            ),
            items.groupingBy { it.category }.eachCount()
        )
    }

    @Test
    fun eaglePrefixNarrowsToAllSevenEagleCalls() {
        val candidates = StratagemMatcher.candidates(
            StratagemRepository.items,
            listOf(Direction.UP, Direction.RIGHT)
        )
        assertEquals(7, candidates.size)
        assertTrue(candidates.all { it.category == Category.EAGLE })
    }
}
