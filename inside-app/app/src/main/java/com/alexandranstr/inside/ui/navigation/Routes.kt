package com.alexandranstr.inside.ui.navigation

import com.alexandranstr.inside.model.TimeOfDay
import kotlinx.serialization.Serializable

@Serializable
object Login

@Serializable
object Register

@Serializable
object Routine

@Serializable
data class AddProduct(val timeOfDay: TimeOfDay)

@Serializable
data class ProductDetail(val productId: Long)
