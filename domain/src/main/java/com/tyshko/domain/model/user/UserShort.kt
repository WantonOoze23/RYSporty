package com.tyshko.domain.model.user

data class UserShort(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val nickname: String,
    val avatarUrl: String?
) {
    val fullName: String get() = "$firstName $lastName"
}
