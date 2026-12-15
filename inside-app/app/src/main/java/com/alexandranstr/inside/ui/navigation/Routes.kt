package com.alexandranstr.inside.ui.navigation

import com.alexandranstr.inside.models.TimeOfDay
import kotlinx.serialization.Serializable

@Serializable
object Welcome

@Serializable
data class Login(val email: String = "")

@Serializable
object Register

@Serializable
object Routine

@Serializable
data class AddProduct(val timeOfDay: TimeOfDay)

@Serializable
data class ProductDetail(val productId: Long)
