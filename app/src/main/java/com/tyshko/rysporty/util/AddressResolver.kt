package com.tyshko.rysporty.util

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.tyshko.domain.model.common.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

/** Reverse geocoding: map point → short human-readable address. */
class AddressResolver(context: Context) {

    private val geocoder = Geocoder(context.applicationContext, Locale.forLanguageTag("uk"))

    suspend fun resolve(point: GeoPoint): String? {
        if (!Geocoder.isPresent()) return null
        return withTimeoutOrNull(TIMEOUT_MS) {
            runCatching { findAddress(point)?.toShortText() }.getOrNull()
        }
    }

    private suspend fun findAddress(point: GeoPoint): Address? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocation(point.latitude, point.longitude, 1) { addresses ->
                    continuation.resume(addresses.firstOrNull())
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(point.latitude, point.longitude, 1)?.firstOrNull()
            }
        }

    private fun Address.toShortText(): String? {
        val street = listOfNotNull(thoroughfare, subThoroughfare).joinToString(" ")
        val parts = listOf(street, locality.orEmpty()).filter { it.isNotBlank() }
        return parts.joinToString(", ").ifBlank { getAddressLine(0) }
    }

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}
