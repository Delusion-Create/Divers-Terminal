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
            "eagle_110mm_rocket_pods" to StratagemAnimation("eagle_110mm_rocket_pods.html", 1_600L),
            "eagle_airstrike" to StratagemAnimation("eagle_airstrike.html", 1_800L),
            "eagle_cluster_bomb" to StratagemAnimation("eagle_cluster_bomb.html", 1_800L),
            "eagle_napalm_airstrike" to StratagemAnimation("eagle_napalm_airstrike.html", 1_600L),
            "eagle_smoke_strike" to StratagemAnimation("eagle_smoke_strike.html", 1_600L),
            "md_8_gas_mines" to StratagemAnimation("md_8_gas_mines.html", 2_400L),
            "nux_223_hellbomb" to StratagemAnimation("nux_223_hellbomb.html", 1_800L),
            "e_at_12_anti_tank_emplacement" to StratagemAnimation("e_at_12_anti_tank_emplacement.html", 2_100L),
            "e_mg_101_hmg_emplacement" to StratagemAnimation("e_mg_101_hmg_emplacement.html", 2_200L),
            "b_md_c4_pack" to StratagemAnimation("b_md_c4_pack.html", 1_800L),
            "cqc_1_one_true_flag" to StratagemAnimation("cqc_1_one_true_flag.html", 1_800L),
            "cqc_9_defoliation_tool" to StratagemAnimation("cqc_9_defoliation_tool.html", 1_900L),
            "las_98_laser_cannon" to StratagemAnimation("las_98_laser_cannon.html", 2_400L),
            "lift_182_warp_pack" to StratagemAnimation("lift_182_warp_pack.html", 1_200L),
            "lift_860_hover_pack" to StratagemAnimation("lift_860_hover_pack.html", 1_800L),
            "eagle_strafing_run" to StratagemAnimation("eagle_strafing_run.html", 1_850L),
            "eagle_500kg_bomb" to StratagemAnimation("eagle_500kg_bomb.html", 7_160L),
            "a_mg_43_machine_gun_sentry" to StratagemAnimation("a_mg_43_machine_gun_sentry.html", 1_600L),
            "orbital_laser" to StratagemAnimation("orbital_laser.html", 3_000L),
            "orbital_precision_strike" to StratagemAnimation("orbital_precision_strike.html", 3_600L),
            "eat_17_expendable_anti_tank" to StratagemAnimation("eat_17_expendable_anti_tank.html", 1_800L),
            "exo_45_patriot_exosuit" to StratagemAnimation("exo_45_patriot_exosuit.html", 1_800L),
            "exo_49_emancipator_exosuit" to StratagemAnimation("exo_49_emancipator_exosuit.html", 1_800L),
            "gl_21_grenade_launcher" to StratagemAnimation("gl_21_grenade_launcher.html", 2_400L),
            "m_103_supply_frv" to StratagemAnimation("m_103_supply_frv.html", 1_800L),
            "orbital_380mm_he_barrage" to StratagemAnimation("orbital_380mm_he_barrage.html", 1_600L),
            "orbital_ems_strike" to StratagemAnimation("orbital_ems_strike.html", 1_500L),
            "orbital_gas_strike" to StratagemAnimation("orbital_gas_strike.html", 1_500L),
            "orbital_gatling_barrage" to StratagemAnimation("orbital_gatling_barrage.html", 1_400L),
            "orbital_napalm_barrage" to StratagemAnimation("orbital_napalm_barrage.html", 1_500L),
            "a_m_23_ems_mortar_sentry" to StratagemAnimation("a_m_23_ems_mortar_sentry.html", 1_800L),
            "a_mls_4x_rocket_sentry" to StratagemAnimation("a_mls_4x_rocket_sentry.html", 2_400L),
            "arc_3_arc_thrower" to StratagemAnimation("arc_3_arc_thrower.html", 1_800L),
            "a_las_98_laser_sentry" to StratagemAnimation("a_las_98_laser_sentry.html", 1_600L),
            "a_m_12_mortar_sentry" to StratagemAnimation("a_m_12_mortar_sentry.html", 1_700L),
            "a_ac_8_autocannon_sentry" to StratagemAnimation("a_ac_8_autocannon_sentry.html", 2_100L),
            "a_arc_3_tesla_tower" to StratagemAnimation("a_arc_3_tesla_tower.html", 1_800L),
            "a_flam_40_flame_sentry" to StratagemAnimation("a_flam_40_flame_sentry.html", 1_800L),
            "a_gm_17_gas_mortar_sentry" to StratagemAnimation("a_gm_17_gas_mortar_sentry.html", 1_900L),
            "a_g_16_gatling_sentry" to StratagemAnimation("a_g_16_gatling_sentry.html", 1_800L),
            "eagle_rearm" to StratagemAnimation("eagle_rearm.html", 1_600L),
            "resupply" to StratagemAnimation("resupply.html", 1_500L),
            "sos_beacon" to StratagemAnimation("sos_beacon.html", 1_600L),
            "super_earth_flag" to StratagemAnimation("super_earth_flag.html", 1_700L),
            "upload_data" to StratagemAnimation("upload_data.html", 1_600L),
            "plas_45_epoch" to StratagemAnimation("plas_45_epoch.html", 1_600L),
            "las_99_quasar_cannon" to StratagemAnimation("las_99_quasar_cannon.html", 2_400L),
            "td_220_bastion_mk_xvi" to StratagemAnimation("td_220_bastion_mk_xvi.html", 2_000L),
            "reinforce" to StratagemAnimation("reinforce.html", 2_000L)
        )

        fun forStratagemId(id: String): StratagemAnimation? = animations[id]

        fun supportedIds(): Set<String> = animations.keys
    }
}
