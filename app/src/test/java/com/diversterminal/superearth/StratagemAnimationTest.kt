package com.diversterminal.superearth

import com.diversterminal.superearth.data.StratagemRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StratagemAnimationTest {
    @Test
    fun everyAnimationMappingTargetsAnExistingStratagem() {
        val catalogIds = StratagemRepository.items.map { it.id }.toSet()
        assertEquals(50, StratagemAnimation.supportedIds().size)
        assertTrue(catalogIds.containsAll(StratagemAnimation.supportedIds()))
    }

    @Test
    fun mappedAnimationsHaveAValidPlaybackDuration() {
        StratagemAnimation.supportedIds().forEach { id ->
            assertTrue(StratagemAnimation.forStratagemId(id)!!.durationMs > 0L)
        }
    }
}
