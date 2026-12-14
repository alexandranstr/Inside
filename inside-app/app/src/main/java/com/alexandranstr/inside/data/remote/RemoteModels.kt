package com.alexandranstr.inside.data.remote

import com.alexandranstr.inside.model.Severity
import com.alexandranstr.inside.model.SkinType
import com.alexandranstr.inside.model.TimeOfDay
import com.alexandranstr.inside.model.Verdict
import kotlinx.serialization.Serializable

@Serializable
data class IngredientDto(
    val id: Int,
    val name: String,
    val aliases: List<String> = emptyList(),
    val category: String,
    val comedogenic: Int,
    val irritant: Boolean,
    val avoidFor: List<SkinType> = emptyList(),
    val eveningOnly: Boolean = false,
    val description: String,
)

@Serializable
data class AnalyzeRequestDto(
    val ingredients: List<String>,
    val skinType: SkinType,
)

@Serializable
data class IngredientResultDto(
    val input: String,
    val matched: IngredientDto?,
    val verdict: Verdict,
    val reason: String,
)

@Serializable
data class AnalyzeResponseDto(
    val results: List<IngredientResultDto>,
    val overall: Verdict,
)

@Serializable
data class RoutineProductDto(
    val name: String,
    val ingredients: List<String>,
    val timeOfDay: TimeOfDay,
)

@Serializable
data class RoutineCheckRequestDto(
    val products: List<RoutineProductDto>,
)

@Serializable
data class ConflictDto(
    val productA: String,
    val productB: String?,
    val timeOfDay: TimeOfDay,
    val severity: Severity,
    val message: String,
)

@Serializable
data class RoutineCheckResponseDto(
    val conflicts: List<ConflictDto>,
)

@Serializable
data class ErrorResponseDto(
    val message: String,
)
