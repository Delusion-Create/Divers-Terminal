package com.diversterminal.superearth.audio

import com.diversterminal.superearth.model.Category
import com.diversterminal.superearth.model.Stratagem

enum class HelldiverCallout(val resourceKey: String) {
    SENTRY("sentry"),
    SUPPORT_WEAPON("support_weapon"),
    VEHICLE("vehicle"),
    WALKER("walker"),
    EQUIPMENT("equipment"),
    FORTIFICATIONS("fortifications"),
    SUPPLIES("supplies"),
    HELLBOMB("hellbomb"),
    EAGLE("eagle"),
    ORBITAL("orbital"),
    REINFORCEMENTS("reinforcements"),
    SOS("sos"),
    STRATAGEM_SELECTED("stratagem_selected")
}

enum class DispatcherCallout(val resourceKey: String) {
    SENTRY("sentry"),
    SUPPORT_WEAPON("support_weapon"),
    EQUIPMENT("equipment"),
    FORTIFICATION("fortification"),
    WEAPON_EMPLACEMENT("weapon_emplacement"),
    MINEFIELD("minefield"),
    SUPPORT_STATION("support_station"),
    REINFORCEMENTS("reinforcements"),
    ORBITAL_STRIKE("orbital_strike"),
    ORBITAL_BARRAGE("orbital_barrage"),
    ORBITAL_LASER("orbital_laser"),
    SMOKE_SCREEN("smoke_screen"),
    GAS_STRIKE("gas_strike"),
    ILLUMINATION_FLARE("illumination_flare"),
    NON_LETHAL_PAYLOAD("non_lethal_payload"),
    HELLBOMB("hellbomb")
}

enum class EaglePilotCallout(val resourceKey: String) {
    ATTACK_UNDERWAY("attack_underway"),
    DELIVERING_PAYLOAD("delivering_payload"),
    DEMOCRACY_ON_ITS_WAY("democracy_on_its_way"),
    UNLEASHING_DEMOCRACY("unleashing_democracy"),
    ADMINISTERING_FREEDOM("administering_freedom"),
    COMING_IN_HOT("coming_in_hot"),
    REARMING("rearming")
}

data class StratagemAudioProfile(
    val helldiver: HelldiverCallout,
    val dispatcher: DispatcherCallout?,
    val eaglePilot: EaglePilotCallout? = null,
    val effectKey: String? = null
)

/**
 * 将目录项目映射为原作的“潜兵请求 → 调度回应 → 专属媒体”音频层。
 * 只使用已通过声音库关系和英文离线转写确认过语义的角色台词。轨道激光
 * 使用同名声音库中的持续光束媒体；播放器会在安全时限前淡出该长循环片段。
 */
object StratagemAudioProfiles {
    private val equipmentIds = setOf(
        "ax_ar_23_guard_dog",
        "ax_arc_3_k_9",
        "ax_flam_75_hot_dog",
        "ax_las_5_rover",
        "ax_tx_13_dog_breath",
        "b_1_supply_pack",
        "b_flam_80_cremator",
        "b_md_c4_pack",
        "lift_182_warp_pack",
        "lift_850_jump_pack",
        "lift_860_hover_pack",
        "sh_20_ballistic_shield_backpack",
        "sh_32_shield_generator_pack",
        "sh_51_directional_shield"
    )

    private val effectKeys = mapOf(
        "b_100_portable_hellbomb" to "bomb_backpack",
        "b_md_c4_pack" to "c4_backpack",
        "lift_182_warp_pack" to "displacement_pack",
        "lift_850_jump_pack" to "jump_pack",
        "lift_860_hover_pack" to "hoverpack",
        "sh_20_ballistic_shield_backpack" to "ballistic_shield_pack",
        "sh_32_shield_generator_pack" to "shield_generator_pack",
        "sh_51_directional_shield" to "directional_energy_shield",
        "b_1_supply_pack" to "supply_pack",
        "ax_ar_23_guard_dog" to "guard_dog",
        "ax_las_5_rover" to "guard_dog",
        "ax_arc_3_k_9" to "guard_dog_stun",
        "ax_flam_75_hot_dog" to "guard_dog_flamethrower",
        "ax_tx_13_dog_breath" to "guard_dog_gas_projector",
        "ms_11_solo_silo" to "mini_silo",
        "eagle_110mm_rocket_pods" to "eagle_110mm_rockets",
        "eagle_500kg_bomb" to "eagle_500kg_bomb",
        "eagle_airstrike" to "eagle_airstrike",
        "eagle_cluster_bomb" to "eagle_cluster_bombs",
        "eagle_napalm_airstrike" to "eagle_napalm_strike",
        "eagle_smoke_strike" to "eagle_airstrike_smoke",
        "eagle_strafing_run" to "eagle_strafing_run",
        "orbital_120mm_he_barrage" to "orbital_380mm_he",
        "orbital_380mm_he_barrage" to "orbital_380mm_he",
        "orbital_airburst_strike" to "orbital_airburst_strike",
        "orbital_ems_strike" to "orbital_ems_strike",
        "orbital_gas_strike" to "orbital_gas_strike",
        "orbital_gatling_barrage" to "orbital_gatling_barrage",
        "orbital_laser" to "orbital_laser",
        "orbital_napalm_barrage" to "orbital_napalm_barrage",
        "orbital_railcannon_strike" to "orbital_rail_cannon",
        "orbital_smoke_strike" to "orbital_smoke_barrier",
        "orbital_walking_barrage" to "orbital_380mm_he",
        "e_at_12_anti_tank_emplacement" to "anti_tank_emplacement",
        "e_gl_21_grenadier_battlement" to "defense_wall",
        "fx_12_shield_generator_relay" to "shield_generator_relay",
        "md_17_anti_tank_mines" to "anti_tank_mine",
        "md_6_anti_personnel_minefield" to "anti_personnel_mine",
        "md_8_gas_mines" to "gas_mine",
        "md_i4_incendiary_mines" to "incendiary_mine",
        "a_ac_8_autocannon_sentry" to "sentry_auto_cannon",
        "a_arc_3_tesla_tower" to "tesla_tower",
        "a_flam_40_flame_sentry" to "sentry_flamethrower",
        "a_g_16_gatling_sentry" to "sentry_gatling",
        "a_gm_17_gas_mortar_sentry" to "sentry_mortar_gas",
        "a_las_98_laser_sentry" to "sentry_laser_cannon",
        "a_m_12_mortar_sentry" to "sentry_mortar",
        "a_m_23_ems_mortar_sentry" to "sentry_static_field",
        "a_mg_43_machine_gun_sentry" to "sentry_machine_gun",
        "a_mls_4x_rocket_sentry" to "sentry_rocket"
    )

    fun forStratagem(stratagem: Stratagem): StratagemAudioProfile {
        val base = when (stratagem.category) {
            Category.GENERAL -> generalProfile(stratagem.id)
            Category.ORBITAL -> orbitalProfile(stratagem.id)
            Category.EAGLE -> eagleProfile(stratagem.id)
            Category.SUPPORT -> supportProfile(stratagem.id)
            Category.DEFENSE -> defenseProfile(stratagem.id)
            Category.VEHICLE -> vehicleProfile(stratagem.id)
        }
        return base.copy(effectKey = effectKeys[stratagem.id])
    }

    private fun generalProfile(id: String): StratagemAudioProfile = when (id) {
        "reinforce", "reinforcement_pods" ->
            profile(HelldiverCallout.REINFORCEMENTS, DispatcherCallout.REINFORCEMENTS)
        "resupply" -> profile(HelldiverCallout.SUPPLIES, DispatcherCallout.SUPPORT_STATION)
        "sos_beacon" -> profile(HelldiverCallout.SOS, DispatcherCallout.REINFORCEMENTS)
        "nux_223_hellbomb" -> profile(HelldiverCallout.HELLBOMB, DispatcherCallout.HELLBOMB)
        "orbital_illumination_flare" ->
            profile(HelldiverCallout.ORBITAL, DispatcherCallout.ILLUMINATION_FLARE)
        "eagle_rearm" -> StratagemAudioProfile(
            helldiver = HelldiverCallout.EAGLE,
            dispatcher = null,
            eaglePilot = EaglePilotCallout.REARMING
        )
        "call_in_super_destroyer" ->
            profile(HelldiverCallout.STRATAGEM_SELECTED, DispatcherCallout.EQUIPMENT)
        else -> profile(HelldiverCallout.EQUIPMENT, DispatcherCallout.EQUIPMENT)
    }

    private fun orbitalProfile(id: String): StratagemAudioProfile {
        val dispatcher = when (id) {
            "orbital_laser" -> DispatcherCallout.ORBITAL_LASER
            "orbital_smoke_strike" -> DispatcherCallout.SMOKE_SCREEN
            "orbital_gas_strike" -> DispatcherCallout.GAS_STRIKE
            "orbital_ems_strike" -> DispatcherCallout.NON_LETHAL_PAYLOAD
            "orbital_120mm_he_barrage",
            "orbital_380mm_he_barrage",
            "orbital_gatling_barrage",
            "orbital_napalm_barrage",
            "orbital_walking_barrage" -> DispatcherCallout.ORBITAL_BARRAGE
            else -> DispatcherCallout.ORBITAL_STRIKE
        }
        return profile(HelldiverCallout.ORBITAL, dispatcher)
    }

    private fun eagleProfile(id: String): StratagemAudioProfile {
        val pilot = when (id) {
            "eagle_110mm_rocket_pods" -> EaglePilotCallout.DEMOCRACY_ON_ITS_WAY
            "eagle_500kg_bomb" -> EaglePilotCallout.UNLEASHING_DEMOCRACY
            "eagle_airstrike" -> EaglePilotCallout.ATTACK_UNDERWAY
            "eagle_cluster_bomb" -> EaglePilotCallout.DELIVERING_PAYLOAD
            "eagle_napalm_airstrike" -> EaglePilotCallout.ADMINISTERING_FREEDOM
            else -> EaglePilotCallout.COMING_IN_HOT
        }
        return StratagemAudioProfile(HelldiverCallout.EAGLE, null, pilot)
    }

    private fun supportProfile(id: String): StratagemAudioProfile = when {
        id == "b_100_portable_hellbomb" ->
            profile(HelldiverCallout.HELLBOMB, DispatcherCallout.HELLBOMB)
        id in equipmentIds -> profile(HelldiverCallout.EQUIPMENT, DispatcherCallout.EQUIPMENT)
        else -> profile(HelldiverCallout.SUPPORT_WEAPON, DispatcherCallout.SUPPORT_WEAPON)
    }

    private fun defenseProfile(id: String): StratagemAudioProfile = when {
        id.startsWith("a_") ->
            profile(HelldiverCallout.SENTRY, DispatcherCallout.SENTRY)
        id.startsWith("md_") ->
            profile(HelldiverCallout.FORTIFICATIONS, DispatcherCallout.MINEFIELD)
        id.startsWith("e_") ->
            profile(HelldiverCallout.FORTIFICATIONS, DispatcherCallout.WEAPON_EMPLACEMENT)
        else -> profile(HelldiverCallout.FORTIFICATIONS, DispatcherCallout.FORTIFICATION)
    }

    private fun vehicleProfile(id: String): StratagemAudioProfile =
        if (id.startsWith("exo_")) {
            profile(HelldiverCallout.WALKER, DispatcherCallout.EQUIPMENT)
        } else {
            profile(HelldiverCallout.VEHICLE, DispatcherCallout.EQUIPMENT)
        }

    private fun profile(
        helldiver: HelldiverCallout,
        dispatcher: DispatcherCallout
    ) = StratagemAudioProfile(helldiver, dispatcher)
}
