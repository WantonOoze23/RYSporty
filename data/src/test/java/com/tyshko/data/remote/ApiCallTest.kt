package com.tyshko.data.remote

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ApiCallTest {

    private fun httpError(code: Int, body: String = """{"error":"Server message"}"""): HttpException =
        HttpException(Response.error<Any>(code, body.toResponseBody("application/json".toMediaType())))

    @Test
    fun `success is wrapped`() = runTest {
        assertEquals(AppResult.Success(42), safeApiCall { 42 })
    }

    @Test
    fun `io exception becomes Network`() = runTest {
        val result = safeApiCall<Int> { throw IOException("offline") }
        assertEquals(AppResult.Failure(DomainError.Network), result)
    }

    @Test
    fun `409 keeps server message`() = runTest {
        val result = safeApiCall<Int> { throw httpError(409) }
        assertEquals(AppResult.Failure(DomainError.Conflict("Server message")), result)
    }

    @Test
    fun `http codes are mapped to domain errors`() {
        assertEquals(DomainError.BadRequest("Server message"), httpError(400).toDomainError())
        assertEquals(DomainError.Unauthorized, httpError(401).toDomainError())
        assertEquals(DomainError.Forbidden("Server message"), httpError(403).toDomainError())
        assertEquals(DomainError.NotFound("Server message"), httpError(404).toDomainError())
        assertEquals(DomainError.Server("Server message"), httpError(500).toDomainError())
    }

    @Test
    fun `non json error body gives null message`() {
        assertEquals(DomainError.Conflict(null), httpError(409, "oops").toDomainError())
    }

    @Test
    fun `unexpected exception becomes Unknown`() = runTest {
        val result = safeApiCall<Int> { throw IllegalStateException() }
        assertTrue((result as AppResult.Failure).error is DomainError.Unknown)
    }
}
