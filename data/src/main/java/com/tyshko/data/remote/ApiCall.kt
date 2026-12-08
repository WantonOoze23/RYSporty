package com.tyshko.data.remote

import com.tyshko.data.remote.dto.ErrorResponse
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Runs a network call and converts every failure into [DomainError].
 * Mapping DTOs to domain models should happen inside [call] so parsing errors are caught too.
 */
suspend fun <T> safeApiCall(call: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        AppResult.Failure(e.toDomainError())
    } catch (e: IOException) {
        AppResult.Failure(DomainError.Network)
    } catch (e: SerializationException) {
        AppResult.Failure(DomainError.Server("Unexpected server response"))
    } catch (e: Exception) {
        AppResult.Failure(DomainError.Unknown(e))
    }

internal fun HttpException.toDomainError(): DomainError {
    val message = response()?.errorBody()?.string()?.let { body ->
        runCatching { NetworkJson.json.decodeFromString(ErrorResponse.serializer(), body).error }.getOrNull()
    }
    return when (code()) {
        400 -> DomainError.BadRequest(message)
        401 -> DomainError.Unauthorized
        403 -> DomainError.Forbidden(message)
        404 -> DomainError.NotFound(message)
        409 -> DomainError.Conflict(message)
        in 500..599 -> DomainError.Server(message)
        else -> DomainError.Unknown(this)
    }
}
