package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.repository.EventRepository

class CancelEventUseCase(private val eventRepository: EventRepository) {
    suspend operator fun invoke(eventId: Long): AppResult<Unit> = eventRepository.cancelEvent(eventId)
}
