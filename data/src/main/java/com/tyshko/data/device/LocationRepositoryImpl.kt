package com.tyshko.data.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.repository.LocationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

/** The runtime permission itself is requested by the UI; here it is only checked. */
class LocationRepositoryImpl(context: Context) : LocationRepository {

    private val appContext = context.applicationContext
    private val client = LocationServices.getFusedLocationProviderClient(appContext)

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): AppResult<GeoPoint> {
        val hasFine = isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
        val hasCoarse = isGranted(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (!hasFine && !hasCoarse) return AppResult.Failure(DomainError.LocationUnavailable)

        return try {
            val recent = client.lastLocation.await()?.takeIf { it.ageMillis() <= MAX_LAST_LOCATION_AGE_MS }
            val location = recent ?: requestFreshLocation(hasFine) ?: client.lastLocation.await()
            location?.let { AppResult.Success(GeoPoint(it.latitude, it.longitude)) }
                ?: AppResult.Failure(DomainError.LocationUnavailable)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppResult.Failure(DomainError.LocationUnavailable)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocation(highAccuracy: Boolean): Location? {
        val priority = if (highAccuracy) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
        val cancellation = CancellationTokenSource()
        return try {
            withTimeoutOrNull(FRESH_LOCATION_TIMEOUT_MS) {
                client.getCurrentLocation(priority, cancellation.token).await()
            }
        } finally {
            cancellation.cancel()
        }
    }

    private fun isGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(appContext, permission) == PackageManager.PERMISSION_GRANTED

    private fun Location.ageMillis(): Long =
        TimeUnit.NANOSECONDS.toMillis(SystemClock.elapsedRealtimeNanos() - elapsedRealtimeNanos)

    private companion object {
        const val MAX_LAST_LOCATION_AGE_MS = 2 * 60 * 1000L
        const val FRESH_LOCATION_TIMEOUT_MS = 10_000L
    }
}
