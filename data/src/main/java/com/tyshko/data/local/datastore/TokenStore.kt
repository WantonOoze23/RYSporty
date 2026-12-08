package com.tyshko.data.local.datastore

data class Tokens(
    val accessToken: String,
    val refreshToken: String
)

/**
 * Blocking token access for OkHttp interceptors and authenticators,
 * which run on OkHttp threads outside of coroutines.
 */
interface TokenStore {
    fun currentTokens(): Tokens?
    fun updateTokensBlocking(tokens: Tokens)
    fun clearBlocking()
}
