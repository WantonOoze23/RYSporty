package com.tyshko.domain.usecase.review

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.review.Review
import com.tyshko.domain.model.review.ReviewDraft
import com.tyshko.domain.repository.ReviewRepository
import com.tyshko.domain.validation.EventValidator
import com.tyshko.domain.validation.ifValid

/** Only participants can review, and only after the event is completed (checked by the server). */
class LeaveReviewUseCase(
    private val reviewRepository: ReviewRepository,
    private val validator: EventValidator
) {
    suspend operator fun invoke(eventId: Long, draft: ReviewDraft): AppResult<Review> {
        val normalized = draft.copy(comment = draft.comment?.trim()?.takeIf { it.isNotEmpty() })
        return validator.validateReview(normalized).ifValid { reviewRepository.leaveReview(eventId, normalized) }
    }
}
