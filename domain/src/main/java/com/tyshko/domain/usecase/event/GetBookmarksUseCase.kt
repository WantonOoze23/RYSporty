package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.repository.EventRepository

class GetBookmarksUseCase(private val eventRepository: EventRepository) {
    suspend operator fun invoke(): AppResult<List<EventCard>> = eventRepository.getBookmarks()
}
