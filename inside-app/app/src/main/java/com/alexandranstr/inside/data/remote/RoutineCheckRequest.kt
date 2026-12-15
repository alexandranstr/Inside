package com.alexandranstr.inside.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class RoutineCheckRequest(
    val products: List<RoutineProduct>,
)
