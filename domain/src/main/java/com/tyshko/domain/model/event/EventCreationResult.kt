package com.tyshko.domain.model.event

import com.tyshko.domain.common.DomainError

/**
 * The event exists even if the photo upload failed ([photoUploadError] != null),
 * so the UI can retry adding photos without creating a duplicate.
 */
data class EventCreationResult(
    val event: EventDetails,
    val photoUploadError: DomainError? = null
)
