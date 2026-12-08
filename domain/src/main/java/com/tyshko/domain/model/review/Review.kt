package com.tyshko.domain.model.review

import com.tyshko.domain.model.user.UserShort
import java.time.Instant

data class Review(
    val id: Long,
    val eventId: Long,
    val eventTitle: String?,
    val rating: Int,
    val comment: String?,
    val createdAt: Instant,
    val reviewer: UserShort?
)
