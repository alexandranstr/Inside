package com.alexandranstr.inside.data.remote

import com.alexandranstr.inside.models.TimeOfDay
import kotlinx.serialization.Serializable

@Serializable
data class RoutineProduct(
    val name: String,
    val ingredients: List<String>,
    val timeOfDay: TimeOfDay,
)
