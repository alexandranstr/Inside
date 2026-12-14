package com.alexandranstr.inside.model

import kotlinx.serialization.Serializable

@Serializable
enum class SkinType { NORMAL, OILY, DRY, COMBINATION, SENSITIVE }

@Serializable
enum class TimeOfDay { MORNING, EVENING }

@Serializable
enum class Verdict { GOOD, CAUTION, AVOID, UNKNOWN }

@Serializable
enum class Severity { AVOID, CAUTION }

@Serializable
data class IngredientResult(
    val input: String,
    val matchedName: String?,
    val description: String?,
    val verdict: Verdict,
    val reason: String,
)

data class Analysis(
    val results: List<IngredientResult>,
    val overall: Verdict,
)

data class Product(
    val id: Long = 0,
    val name: String,
    val ingredients: List<String>,
    val timeOfDay: TimeOfDay,
    val verdict: Verdict,
    val results: List<IngredientResult> = emptyList(),
    val createdAt: Long,
    val openedAt: Long? = null,
    val paoMonths: Int? = null,
)

data class Conflict(
    val productA: String,
    val productB: String?,
    val timeOfDay: TimeOfDay,
    val severity: Severity,
    val message: String,
)
