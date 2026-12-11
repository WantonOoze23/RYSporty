package com.tyshko.domain.model.user

import com.tyshko.domain.model.enums.RelationStatus
import java.time.Instant
import java.time.LocalDate

/** [email] is returned only for your own profile, [phone] for your own and friends' profiles. */
data class UserProfile(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val nickname: String,
    /** Computed by the server from the birth date. */
    val age: Int,
    /** Returned only for your own profile. */
    val birthDate: LocalDate?,
    val avatarUrl: String?,
    val email: String?,
    val phone: String?,
    val registeredAt: Instant,
    val createdEventsCount: Int,
    val participatedEventsCount: Int,
    val friendsCount: Int,
    val averageRating: Double?,
    val reviewsCount: Int,
    val relation: RelationStatus,
    val friendshipId: Long?
) {
    val fullName: String get() = "$firstName $lastName"
    val isMe: Boolean get() = relation == RelationStatus.SELF
    val isFriend: Boolean get() = relation == RelationStatus.FRIENDS

    fun toShort() = UserShort(id, firstName, lastName, nickname, avatarUrl)
}
