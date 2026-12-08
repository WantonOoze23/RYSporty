package com.tyshko.domain.usecase.user

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.enums.UserEventsType
import com.tyshko.domain.model.event.EventCard
import com.tyshko.domain.repository.EventRepository

class GetUserEventsUseCase(private val eventRepository: EventRepository) {
    suspend operator fun invoke(userId: Long, type: UserEventsType): AppResult<List<EventCard>> =
        eventRepository.getUserEvents(userId, type)
}
