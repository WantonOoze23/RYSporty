package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.validation.EventValidator
import com.tyshko.domain.validation.ifValid

class UpdateEventUseCase(
    private val eventRepository: EventRepository,
    private val validator: EventValidator
) {
    suspend operator fun invoke(eventId: Long, draft: EventDraft): AppResult<EventDetails> {
        val normalized = draft.normalize()
        return validator.validate(normalized).ifValid { eventRepository.updateEvent(eventId, normalized) }
    }
}
