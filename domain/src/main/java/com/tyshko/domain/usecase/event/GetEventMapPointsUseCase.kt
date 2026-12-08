package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.flatMap
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.model.event.EventMapPoint
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.repository.LocationRepository

/** When the map moves, the UI passes the camera center as location and the visible radius. */
class GetEventMapPointsUseCase(
    private val eventRepository: EventRepository,
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(
        filter: EventFilter = EventFilter(radiusKm = EventFilter.DEFAULT_MAP_RADIUS_KM)
    ): AppResult<List<EventMapPoint>> =
        filter.normalized(locationRepository).flatMap { eventRepository.getMapPoints(it) }
}
