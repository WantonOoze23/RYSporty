package com.tyshko.domain.usecase.review

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.review.OrganizerReviews
import com.tyshko.domain.repository.ReviewRepository

class GetOrganizerReviewsUseCase(private val reviewRepository: ReviewRepository) {
    suspend operator fun invoke(userId: Long): AppResult<OrganizerReviews> = reviewRepository.getOrganizerReviews(userId)
}
