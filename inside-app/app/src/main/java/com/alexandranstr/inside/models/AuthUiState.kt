package com.alexandranstr.inside.models

import androidx.annotation.StringRes

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val skinType: SkinType? = null,
    val isLoading: Boolean = false,
    val formMessage: FormMessage? = null,
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val confirmPasswordError: Int? = null,
    @StringRes val skinTypeError: Int? = null,
    val emailInUse: Boolean = false,
    val validationAttempt: Int = 0,
    val isSuccess: Boolean = false,
)
