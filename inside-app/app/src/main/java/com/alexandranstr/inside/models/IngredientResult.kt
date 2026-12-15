package com.alexandranstr.inside.models

import kotlinx.serialization.Serializable

@Serializable
data class IngredientResult(
    val input: String,
    val matched: Ingredient?,
    val verdict: Verdict,
    val reason: String,
)
