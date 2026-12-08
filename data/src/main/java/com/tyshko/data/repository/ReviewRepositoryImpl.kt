package com.tyshko.data.repository

import com.tyshko.data.mapper.toDomain
import com.tyshko.data.mapper.toRequest
import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.api.ReviewApi
import com.tyshko.data.remote.safeApiCall
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.review.OrganizerReviews
import com.tyshko.domain.model.review.Review
import com.tyshko.domain.model.review.ReviewDraft
import com.tyshko.domain.repository.ReviewRepository

class ReviewRepositoryImpl(
    private val reviewApi: ReviewApi,
    private val urls: ImageUrlResolver
) : ReviewRepository {

    override suspend fun leaveReview(eventId: Long, draft: ReviewDraft): AppResult<Review> =
        safeApiCall { reviewApi.createReview(eventId, draft.toRequest()).toDomain(urls) }

    override suspend fun getOrganizerReviews(userId: Long): AppResult<OrganizerReviews> =
        safeApiCall { reviewApi.getReviews(userId).toDomain(urls) }
}
