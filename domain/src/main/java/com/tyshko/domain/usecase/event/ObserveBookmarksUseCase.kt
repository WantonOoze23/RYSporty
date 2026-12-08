package com.tyshko.domain.usecase.event

import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow

class ObserveBookmarksUseCase(private val eventRepository: EventRepository) {
    operator fun invoke(): Flow<List<EventCard>> = eventRepository.observeBookmarks()
}
