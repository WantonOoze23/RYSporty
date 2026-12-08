package com.tyshko.domain.model.review

data class OrganizerReviews(
    val averageRating: Double?,
    val count: Int,
    val items: List<Review>
)
