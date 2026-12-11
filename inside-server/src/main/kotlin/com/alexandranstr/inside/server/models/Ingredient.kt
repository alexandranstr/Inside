package com.alexandranstr.inside.server.models

import kotlinx.serialization.Serializable

@Serializable
enum class SkinType { NORMAL, OILY, DRY, COMBINATION, SENSITIVE }

@Serializable
enum class Category {
    RETINOID,
    ADAPALENE,
    AHA,
    BHA,
    VITAMIN_C,
    BENZOYL_PEROXIDE,
    COPPER_PEPTIDE,
    NIACINAMIDE,
    FRAGRANCE,
    ALCOHOL,
    HUMECTANT,
    OIL,
    OTHER,
}

@Serializable
data class Ingredient(
    val id: Int = 0,
    val name: String,
    val aliases: List<String> = emptyList(),
    val category: Category,
    val comedogenic: Int,
    val irritant: Boolean,
    val avoidFor: List<SkinType> = emptyList(),
    val eveningOnly: Boolean = false,
    val description: String,
)
