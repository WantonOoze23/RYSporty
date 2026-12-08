package com.tyshko.domain.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.common.GeoPoint

/** Returns DomainError.LocationUnavailable without permission or with location services disabled. */
interface LocationRepository {
    suspend fun getCurrentLocation(): AppResult<GeoPoint>
}
