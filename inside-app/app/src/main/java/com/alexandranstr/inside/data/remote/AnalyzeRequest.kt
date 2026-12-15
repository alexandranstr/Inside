package com.alexandranstr.inside.data.remote

import com.alexandranstr.inside.models.SkinType
import kotlinx.serialization.Serializable

@Serializable
data class AnalyzeRequest(
    val ingredients: List<String>,
    val skinType: SkinType,
)
