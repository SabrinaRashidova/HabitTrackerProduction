package com.sabrina.habittrackerproduction.domain.model

/** Technology-independent authentication error categories for presentation mapping. */
enum class AuthenticationFailure { INVALID_EMAIL, EMAIL_IN_USE, WEAK_PASSWORD, INVALID_CREDENTIALS, REQUIRES_RECENT_LOGIN, NETWORK, RATE_LIMITED, UNKNOWN }

class AuthenticationException(
    val failure: AuthenticationFailure,
    cause: Throwable? = null
) : Exception(cause)
