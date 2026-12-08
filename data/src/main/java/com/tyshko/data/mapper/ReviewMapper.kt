package com.tyshko.data.mapper

import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.dto.CreateReviewRequest
import com.tyshko.data.remote.dto.ReviewDto
import com.tyshko.data.remote.dto.ReviewsResponse
import com.tyshko.domain.model.review.OrganizerReviews
import com.tyshko.domain.model.review.Review
import com.tyshko.domain.model.review.ReviewDraft

internal fun ReviewDto.toDomain(urls: ImageUrlResolver) = Review(
    id = id,
    eventId = eventId,
    eventTitle = eventTitle,
    rating = rating,
    comment = comment,
    createdAt = createdAt.toInstant(),
    reviewer = reviewer?.toDomain(urls)
)

internal fun ReviewsResponse.toDomain(urls: ImageUrlResolver) = OrganizerReviews(
    averageRating = averageRating,
    count = count,
    items = items.map { it.toDomain(urls) }
)

internal fun ReviewDraft.toRequest() = CreateReviewRequest(rating = rating, comment = comment)
