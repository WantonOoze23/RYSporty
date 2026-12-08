package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.Page
import com.tyshko.domain.common.flatMap
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.repository.LocationRepository

class GetNearbyEventsUseCase(
    private val eventRepository: EventRepository,
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(
        filter: EventFilter = EventFilter(),
        page: Int = 0,
        pageSize: Int = DEFAULT_PAGE_SIZE
    ): AppResult<Page<EventCard>> =
        filter.normalized(locationRepository).flatMap { normalized ->
            eventRepository.getEvents(
                filter = normalized,
                page = page.coerceAtLeast(0),
                pageSize = pageSize.coerceIn(1, MAX_PAGE_SIZE)
            )
        }

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
        const val MAX_PAGE_SIZE = 50
    }
}
