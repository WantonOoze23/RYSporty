package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.getOrNull
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.repository.LocationRepository

/** Location is only used for the distance, so failing to get it is not an error. */
class GetEventDetailsUseCase(
    private val eventRepository: EventRepository,
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(eventId: Long, withDistance: Boolean = true): AppResult<EventDetails> {
        val location = if (withDistance) locationRepository.getCurrentLocation().getOrNull() else null
        return eventRepository.getEventDetails(eventId, location)
    }
}
