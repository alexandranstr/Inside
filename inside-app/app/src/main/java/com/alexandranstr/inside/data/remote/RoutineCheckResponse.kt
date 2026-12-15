package com.alexandranstr.inside.data.remote

import com.alexandranstr.inside.models.Conflict
import kotlinx.serialization.Serializable

@Serializable
data class RoutineCheckResponse(
    val conflicts: List<Conflict>,
)
