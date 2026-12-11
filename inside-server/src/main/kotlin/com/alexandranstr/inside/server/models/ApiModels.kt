package com.alexandranstr.inside.server.models

import kotlinx.serialization.Serializable

@Serializable
enum class Verdict { GOOD, CAUTION, AVOID, UNKNOWN }

@Serializable
enum class TimeOfDay { MORNING, EVENING }

@Serializable
data class AnalyzeRequest(
    val ingredients: List<String>,
    val skinType: SkinType,
)

@Serializable
data class IngredientResult(
    val input: String,
    val matched: Ingredient?,
    val verdict: Verdict,
    val reason: String,
)

@Serializable
data class AnalyzeResponse(
    val results: List<IngredientResult>,
    val overall: Verdict,
)

@Serializable
data class RoutineProduct(
    val name: String,
    val ingredients: List<String>,
    val timeOfDay: TimeOfDay,
)

@Serializable
data class RoutineCheckRequest(
    val products: List<RoutineProduct>,
)

@Serializable
data class Conflict(
    val productA: String,
    val productB: String?,
    val timeOfDay: TimeOfDay,
    val severity: Severity,
    val message: String,
)

@Serializable
data class RoutineCheckResponse(
    val conflicts: List<Conflict>,
)

@Serializable
data class ErrorResponse(val message: String)
