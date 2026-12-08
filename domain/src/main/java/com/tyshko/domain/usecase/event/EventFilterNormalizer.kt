package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.enums.EventSort
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.repository.LocationRepository

/**
 * Fills in the current location if missing, clamps the radius and drops a blank search.
 * Without a location events are still loaded (no distance), except when sorting by distance.
 */
internal suspend fun EventFilter.normalized(locationRepository: LocationRepository): AppResult<EventFilter> {
    val base = copy(
        radiusKm = radiusKm.coerceIn(MIN_RADIUS_KM, EventFilter.MAX_RADIUS_KM),
        search = search?.trim()?.takeIf { it.isNotEmpty() }
    )
    if (base.location != null) return AppResult.Success(base)

    return when (val location = locationRepository.getCurrentLocation()) {
        is AppResult.Success -> AppResult.Success(base.copy(location = location.data))
        is AppResult.Failure ->
            if (base.sort == EventSort.DISTANCE) AppResult.Failure(location.error) else AppResult.Success(base)
    }
}

private const val MIN_RADIUS_KM = 0.5
