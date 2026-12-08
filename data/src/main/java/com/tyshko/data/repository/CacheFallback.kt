package com.tyshko.data.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError

/** Offline fallback: on a network error returns cached data if there is any. */
internal suspend fun <T> AppResult<T>.orCached(loadCached: suspend () -> T?): AppResult<T> {
    if (this !is AppResult.Failure || error != DomainError.Network) return this
    return loadCached()?.let { AppResult.Success(it) } ?: this
}
