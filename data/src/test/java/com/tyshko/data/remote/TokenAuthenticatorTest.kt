package com.tyshko.data.remote

import com.tyshko.data.local.datastore.TokenStore
import com.tyshko.data.local.datastore.Tokens
import com.tyshko.data.remote.auth.TokenAuthenticator
import com.tyshko.data.remote.auth.TokenRefreshApi
import com.tyshko.data.remote.dto.AuthResponse
import com.tyshko.data.remote.dto.RefreshTokenRequest
import com.tyshko.data.remote.dto.UserSummaryDto
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Call
import retrofit2.mock.Calls

class TokenAuthenticatorTest {

    private class FakeTokenStore(var tokens: Tokens?) : TokenStore {
        override fun currentTokens() = tokens
        override fun updateTokensBlocking(tokens: Tokens) { this.tokens = tokens }
        override fun clearBlocking() { tokens = null }
    }

    private class FakeRefreshApi(private val result: () -> Call<AuthResponse>) : TokenRefreshApi {
        var calls = 0
        override fun refresh(body: RefreshTokenRequest): Call<AuthResponse> {
            calls++
            return result()
        }
    }

    private val user = UserSummaryDto(1, "A", "B", "nick", "a@b.com", null, 20, null)

    private fun unauthorized(token: String): Response {
        val request = Request.Builder()
            .url("http://localhost/api/v1/users/me")
            .header("Authorization", "Bearer $token")
            .build()
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("".toResponseBody())
            .build()
    }

    @Test
    fun `expired token is refreshed and request retried`() {
        val store = FakeTokenStore(Tokens("old-access", "refresh"))
        val api = FakeRefreshApi { Calls.response(AuthResponse("new-access", "new-refresh", user)) }

        val retried = TokenAuthenticator(store, api).authenticate(null, unauthorized("old-access"))

        assertEquals("Bearer new-access", retried?.header("Authorization"))
        assertEquals(Tokens("new-access", "new-refresh"), store.tokens)
    }

    @Test
    fun `token already refreshed by another request is reused`() {
        val store = FakeTokenStore(Tokens("fresh-access", "refresh"))
        val api = FakeRefreshApi { error("must not be called") }

        val retried = TokenAuthenticator(store, api).authenticate(null, unauthorized("old-access"))

        assertEquals("Bearer fresh-access", retried?.header("Authorization"))
        assertEquals(0, api.calls)
    }

    @Test
    fun `rejected refresh token clears the session`() {
        val store = FakeTokenStore(Tokens("old-access", "expired-refresh"))
        val api = FakeRefreshApi {
            Calls.response(retrofit2.Response.error<AuthResponse>(401, "".toResponseBody()))
        }

        val retried = TokenAuthenticator(store, api).authenticate(null, unauthorized("old-access"))

        assertNull(retried)
        assertNull(store.tokens)
    }
}
