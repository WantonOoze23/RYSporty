package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.event.Participation
import com.tyshko.domain.repository.EventRepository

/** Age, participant limit and status are checked by the server (403 / 409). */
class JoinEventUseCase(private val eventRepository: EventRepository) {
    suspend operator fun invoke(eventId: Long): AppResult<Participation> = eventRepository.joinEvent(eventId)
}
