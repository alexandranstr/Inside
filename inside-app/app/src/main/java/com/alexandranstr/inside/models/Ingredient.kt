package com.alexandranstr.inside.models

import kotlinx.serialization.Serializable

@Serializable
data class Ingredient(
    val name: String,
    val description: String,
)
