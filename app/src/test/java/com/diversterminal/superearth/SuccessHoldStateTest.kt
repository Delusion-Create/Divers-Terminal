package com.diversterminal.superearth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuccessHoldStateTest {
    @Test
    fun remainsVisibleUntilBothAnimationAndAuthorizationResponseFinish() {
        val state = SuccessHoldState()
        state.begin(now = 1_000L, minimumVisibleMs = 2_000L, awaitsAnimation = true)

        assertTrue(state.isActive(3_000L))
        state.authorizationResponseFinished()
        assertTrue(state.isActive(3_000L))
        state.animationFinished()
        assertTrue(state.isActive(2_999L))
        assertFalse(state.isActive(3_000L))
    }

    @Test
    fun shortAnimationRemainsVisibleForLateAuthorizationResponse() {
        val state = SuccessHoldState()
        state.begin(now = 1_000L, minimumVisibleMs = 1_200L, awaitsAnimation = false)

        assertTrue(state.isActive(9_000L))
        state.authorizationResponseFinished()
        assertFalse(state.isActive(9_000L))
    }

    @Test
    fun neverEndsAnAnimationAtItsManifestDurationBeforeWebViewReportsCompletion() {
        val state = SuccessHoldState()
        state.begin(now = 1_000L, minimumVisibleMs = 2_000L, awaitsAnimation = true)
        state.authorizationResponseFinished()

        assertTrue(state.isActive(30_000L))
        state.animationFinished()
        assertFalse(state.isActive(30_000L))
    }
}
