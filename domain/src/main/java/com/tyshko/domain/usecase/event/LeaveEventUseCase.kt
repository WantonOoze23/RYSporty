package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.event.Participation
import com.tyshko.domain.repository.EventRepository

class LeaveEventUseCase(private val eventRepository: EventRepository) {
    suspend operator fun invoke(eventId: Long): AppResult<Participation> = eventRepository.leaveEvent(eventId)
}
