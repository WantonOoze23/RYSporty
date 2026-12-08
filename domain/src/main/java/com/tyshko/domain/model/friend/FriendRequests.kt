package com.tyshko.domain.model.friend

data class FriendRequests(
    val incoming: List<FriendRequest>,
    val outgoing: List<FriendRequest>
)
