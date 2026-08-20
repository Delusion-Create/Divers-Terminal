package com.diversterminal.superearth.audio

import com.diversterminal.superearth.data.StratagemRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class StratagemAudioProfilesTest {
    private val itemsById = StratagemRepository.items.associateBy { it.id }

    @Test
    fun everyCatalogItemHasAHelldiverRequestProfile() {
        StratagemRepository.items.forEach { item ->
            assertNotNull(item.id, StratagemAudioProfiles.forStratagem(item).helldiver)
        }
    }

    @Test
    fun supportWeaponUsesWeaponRequestAndDispatcherResponse() {
        val profile = profile("ac_8_autocannon")
        assertEquals(HelldiverCallout.SUPPORT_WEAPON, profile.helldiver)
        assertEquals(DispatcherCallout.SUPPORT_WEAPON, profile.dispatcher)
    }

    @Test
    fun orbitalLaserUsesSpecificResponseAndMedia() {
        val profile = profile("orbital_laser")
        assertEquals(HelldiverCallout.ORBITAL, profile.helldiver)
        assertEquals(DispatcherCallout.ORBITAL_LASER, profile.dispatcher)
        assertEquals("orbital_laser", profile.effectKey)
    }

    @Test
    fun eagleStrafingUsesPilotBeforeUniqueMedia() {
        val profile = profile("eagle_strafing_run")
        assertEquals(HelldiverCallout.EAGLE, profile.helldiver)
        assertNull(profile.dispatcher)
        assertEquals(EaglePilotCallout.COMING_IN_HOT, profile.eaglePilot)
        assertEquals("eagle_strafing_run", profile.effectKey)
    }

    @Test
    fun allEagleItemsHavePilotAndUniqueEffectKeys() {
        val profiles = StratagemRepository.items
            .filter { it.id.startsWith("eagle_") && it.id != "eagle_rearm" }
            .map(StratagemAudioProfiles::forStratagem)

        assertEquals(7, profiles.size)
        assertEquals(7, profiles.mapNotNull { it.effectKey }.toSet().size)
        profiles.forEach { assertNotNull(it.eaglePilot) }
    }

    private fun profile(id: String): StratagemAudioProfile =
        StratagemAudioProfiles.forStratagem(requireNotNull(itemsById[id]))
}
