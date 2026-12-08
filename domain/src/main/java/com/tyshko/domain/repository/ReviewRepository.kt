package com.tyshko.domain.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.review.OrganizerReviews
import com.tyshko.domain.model.review.Review
import com.tyshko.domain.model.review.ReviewDraft

interface ReviewRepository {
    suspend fun leaveReview(eventId: Long, draft: ReviewDraft): AppResult<Review>
    suspend fun getOrganizerReviews(userId: Long): AppResult<OrganizerReviews>
}
