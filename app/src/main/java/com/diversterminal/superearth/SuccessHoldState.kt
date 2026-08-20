package com.diversterminal.superearth

/**
 * Keeps the authorization page visible until its minimum visual feedback time,
 * the real WebView animation, and the command-side response have all completed.
 */
class SuccessHoldState {
    private var minimumVisibleUntil = 0L
    private var animationFinished = true
    private var authorizationResponseFinished = false

    fun begin(now: Long, minimumVisibleMs: Long, awaitsAnimation: Boolean) {
        minimumVisibleUntil = now + minimumVisibleMs
        animationFinished = !awaitsAnimation
        authorizationResponseFinished = false
    }

    fun animationFinished() {
        animationFinished = true
    }

    fun authorizationResponseFinished() {
        authorizationResponseFinished = true
    }

    fun isActive(now: Long): Boolean =
        !animationFinished || !authorizationResponseFinished || now < minimumVisibleUntil

    fun reset() {
        minimumVisibleUntil = 0L
        animationFinished = true
        authorizationResponseFinished = true
    }
}
