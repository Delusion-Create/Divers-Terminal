package com.diversterminal.superearth.model

data class Stratagem(
    val id: String,
    val category: Category,
    val nameZh: String,
    val nameEn: String,
    val sequence: List<Direction>,
    val iconName: String
)

enum class Category(
    val titleZh: String,
    val titleEn: String,
    val color: Long
) {
    GENERAL("通用指令", "GENERAL", 0xFFFFD438),
    ORBITAL("轨道火力", "ORBITAL", 0xFFE37D70),
    EAGLE("飞鹰支援", "EAGLE", 0xFFE37D70),
    SUPPORT("支援装备", "SUPPORT", 0xFF72B9D9),
    DEFENSE("防御工事", "DEFENSE", 0xFF77C595),
    VEHICLE("载具", "VEHICLE", 0xFFA88BDC)
}
