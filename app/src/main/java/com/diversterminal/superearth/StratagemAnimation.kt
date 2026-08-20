package com.diversterminal.superearth

/**
 * Maps the locally packaged animated emblems to their strategic-equipment IDs.
 * Durations match each source animation's authored single playback timeline.
 */
data class StratagemAnimation(
    val assetFileName: String,
    val durationMs: Long
) {
    companion object {
        private val animations = mapOf(
            "ac_8_autocannon" to StratagemAnimation("ac_8_autocannon.html", 1_800L),
            "nux_223_hellbomb" to StratagemAnimation("nux_223_hellbomb.html", 1_800L),
            "las_98_laser_cannon" to StratagemAnimation("las_98_laser_cannon.html", 2_400L),
            "lift_182_warp_pack" to StratagemAnimation("lift_182_warp_pack.html", 1_200L),
            "eagle_strafing_run" to StratagemAnimation("eagle_strafing_run.html", 1_850L),
            "eagle_500kg_bomb" to StratagemAnimation("eagle_500kg_bomb.html", 7_160L),
            "a_mg_43_machine_gun_sentry" to StratagemAnimation("a_mg_43_machine_gun_sentry.html", 1_600L),
            "orbital_laser" to StratagemAnimation("orbital_laser.html", 3_000L),
            "orbital_precision_strike" to StratagemAnimation("orbital_precision_strike.html", 3_600L),
            "reinforce" to StratagemAnimation("reinforce.html", 2_000L)
        )

        fun forStratagemId(id: String): StratagemAnimation? = animations[id]

        fun supportedIds(): Set<String> = animations.keys
    }
}
