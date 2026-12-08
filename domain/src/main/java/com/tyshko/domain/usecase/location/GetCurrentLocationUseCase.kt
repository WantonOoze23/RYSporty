package com.tyshko.domain.usecase.location

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.repository.LocationRepository

class GetCurrentLocationUseCase(private val locationRepository: LocationRepository) {
    suspend operator fun invoke(): AppResult<GeoPoint> = locationRepository.getCurrentLocation()
}
