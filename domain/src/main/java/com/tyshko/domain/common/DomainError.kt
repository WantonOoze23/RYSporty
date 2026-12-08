package com.tyshko.domain.common

import com.tyshko.domain.validation.ValidationError

/**
 * Typed errors independent of Retrofit/Ktor/Room; :data maps HTTP codes and exceptions to them.
 * [message] is the server's "error" text, if any, usable as a UI fallback.
 */
sealed interface DomainError {
    val message: String? get() = null

    data object Network : DomainError

    /** 401: the session has expired (refresh token is invalid), the user must log in again. */
    data object Unauthorized : DomainError

    /** 403, e.g. someone else's event or an age restriction. */
    data class Forbidden(override val message: String? = null) : DomainError

    data class NotFound(override val message: String? = null) : DomainError

    /** 409, e.g. already joined, no free spots, nickname taken. */
    data class Conflict(override val message: String? = null) : DomainError

    data class BadRequest(override val message: String? = null) : DomainError

    /** Client-side form validation errors, detected before any request. */
    data class Validation(val errors: List<ValidationError>) : DomainError

    /** No location permission or location services are disabled. */
    data object LocationUnavailable : DomainError

    /** 5xx or an unexpected response. */
    data class Server(override val message: String? = null) : DomainError

    data class Unknown(val cause: Throwable? = null) : DomainError {
        override val message: String? get() = cause?.message
    }
}
