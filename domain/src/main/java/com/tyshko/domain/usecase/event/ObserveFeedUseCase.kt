package com.tyshko.domain.usecase.event

import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow

/** The feed screen observes this and calls GetNearbyEventsUseCase to refresh or load more. */
class ObserveFeedUseCase(private val eventRepository: EventRepository) {
    operator fun invoke(): Flow<List<EventCard>> = eventRepository.observeFeed()
}
