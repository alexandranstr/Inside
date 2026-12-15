package com.alexandranstr.inside.models

import androidx.annotation.StringRes

data class FormMessage(
    @StringRes val text: Int,
    val isError: Boolean,
    val canRetry: Boolean = false,
    val argument: String? = null,
)
