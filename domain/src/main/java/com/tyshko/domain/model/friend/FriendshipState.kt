package com.tyshko.domain.model.friend

import com.tyshko.domain.model.enums.RelationStatus

data class FriendshipState(
    val userId: Long,
    val relation: RelationStatus,
    val friendshipId: Long?
)
