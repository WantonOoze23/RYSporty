package com.tyshko.data.remote

/** The server returns relative paths (/uploads/...); the UI needs absolute URLs. */
class ImageUrlResolver(private val baseUrl: String) {
    fun resolve(path: String?): String? = when {
        path.isNullOrBlank() -> null
        path.startsWith("http://") || path.startsWith("https://") -> path
        else -> "${baseUrl.trimEnd('/')}/${path.trimStart('/')}"
    }
}
