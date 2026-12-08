package com.tyshko.data.remote

import com.tyshko.data.BuildConfig
import kotlinx.serialization.json.Json

object NetworkConfig {
    val BASE_URL: String = BuildConfig.BASE_URL.trimEnd('/')
    val API_URL: String = "$BASE_URL/api/v1/"

    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 60L
}

object NetworkJson {
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }
}
