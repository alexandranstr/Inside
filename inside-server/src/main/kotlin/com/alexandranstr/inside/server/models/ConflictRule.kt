package com.alexandranstr.inside.server.models

import kotlinx.serialization.Serializable

@Serializable
enum class Severity { AVOID, CAUTION }

@Serializable
data class ConflictRule(
    val categoryA: Category,
    val categoryB: Category,
    val severity: Severity,
    val message: String,
)
