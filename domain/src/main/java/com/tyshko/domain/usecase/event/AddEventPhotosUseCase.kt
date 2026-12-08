package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.event.EventPhoto
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.validation.EventValidator
import com.tyshko.domain.validation.ifValid

class AddEventPhotosUseCase(
    private val eventRepository: EventRepository,
    private val validator: EventValidator
) {
    /** [existingCount] is the number of photos the event already has. */
    suspend operator fun invoke(eventId: Long, photos: List<ImageFile>, existingCount: Int): AppResult<List<EventPhoto>> =
        validator.validatePhotos(photos, existingCount).ifValid { eventRepository.addPhotos(eventId, photos) }
}
