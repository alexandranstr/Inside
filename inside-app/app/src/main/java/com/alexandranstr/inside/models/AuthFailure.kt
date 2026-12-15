package com.alexandranstr.inside.models

enum class AuthFailure {
    INVALID_CREDENTIALS,
    EMAIL_IN_USE,
    WEAK_PASSWORD,
    NETWORK,
    TOO_MANY_REQUESTS,
    UNKNOWN,
}
