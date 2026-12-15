package com.alexandranstr.inside.models

data class Product(
    val id: Long = 0,
    val name: String,
    val ingredients: List<String>,
    val timeOfDay: TimeOfDay,
    val verdict: Verdict,
    val results: List<IngredientResult> = emptyList(),
    val createdAt: Long,
    val openedAt: Long? = null,
    val paoMonths: Int? = null,
)
