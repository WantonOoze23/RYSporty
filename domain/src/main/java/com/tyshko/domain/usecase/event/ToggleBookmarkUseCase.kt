package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.repository.EventRepository

/** [isBookmarked] is the current state; returns the new one. */
class ToggleBookmarkUseCase(private val eventRepository: EventRepository) {
    suspend operator fun invoke(eventId: Long, isBookmarked: Boolean): AppResult<Boolean> =
        eventRepository.setBookmark(eventId, bookmarked = !isBookmarked)
}
