package com.alexandranstr.inside.models

import kotlinx.serialization.Serializable

@Serializable
data class Conflict(
    val productA: String,
    val productB: String?,
    val timeOfDay: TimeOfDay,
    val severity: Severity,
    val message: String,
)
