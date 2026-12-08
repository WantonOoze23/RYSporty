package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.repository.EventRepository

class DeleteEventPhotoUseCase(private val eventRepository: EventRepository) {
    suspend operator fun invoke(eventId: Long, photoId: Long): AppResult<Unit> =
        eventRepository.deletePhoto(eventId, photoId)
}
