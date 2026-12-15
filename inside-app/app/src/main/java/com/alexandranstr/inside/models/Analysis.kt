package com.alexandranstr.inside.models

import kotlinx.serialization.Serializable

@Serializable
data class Analysis(
    val results: List<IngredientResult>,
    val overall: Verdict,
)
