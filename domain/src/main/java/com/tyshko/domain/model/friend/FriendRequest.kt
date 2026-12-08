package com.tyshko.domain.model.friend

import com.tyshko.domain.model.enums.FriendRequestDirection
import com.tyshko.domain.model.user.UserShort
import java.time.Instant

data class FriendRequest(
    val id: Long,
    /** The other user: sender for incoming, recipient for outgoing requests. */
    val user: UserShort,
    val direction: FriendRequestDirection,
    val createdAt: Instant
)
