package com.tyshko.domain.model.comment

import com.tyshko.domain.model.user.UserShort
import java.time.Instant

data class Comment(
    val id: Long,
    val content: String,
    val createdAt: Instant,
    val author: UserShort,
    /** True for the comment author and the event organizer. */
    val canDelete: Boolean
)
