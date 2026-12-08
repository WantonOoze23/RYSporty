package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.event.EventCreationResult
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.validation.EventValidator
import com.tyshko.domain.validation.ValidationResult

/**
 * Validates the form and photos, creates the event, then uploads the photos.
 * If the upload fails, the event still exists and is returned with the photo error.
 */
class CreateEventUseCase(
    private val eventRepository: EventRepository,
    private val validator: EventValidator
) {
    suspend operator fun invoke(
        draft: EventDraft,
        photos: List<ImageFile> = emptyList()
    ): AppResult<EventCreationResult> {
        val normalized = draft.normalize()
        val validation = validator.validate(normalized) +
            if (photos.isEmpty()) ValidationResult.Valid else validator.validatePhotos(photos)
        if (!validation.isValid) return AppResult.Failure(DomainError.Validation(validation.errors))

        val created = when (val result = eventRepository.createEvent(normalized)) {
            is AppResult.Success -> result.data
            is AppResult.Failure -> return AppResult.Failure(result.error)
        }
        if (photos.isEmpty()) return AppResult.Success(EventCreationResult(created))

        return when (val upload = eventRepository.addPhotos(created.id, photos)) {
            is AppResult.Success -> AppResult.Success(EventCreationResult(created.copy(photos = upload.data)))
            is AppResult.Failure -> AppResult.Success(EventCreationResult(created, photoUploadError = upload.error))
        }
    }
}

internal fun EventDraft.normalize(): EventDraft = copy(
    title = title.trim(),
    description = description.trim(),
    address = address?.trim()?.takeIf { it.isNotEmpty() }
)
