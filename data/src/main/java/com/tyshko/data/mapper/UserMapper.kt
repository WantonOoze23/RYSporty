package com.tyshko.data.mapper

import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.dto.PublicUserDto
import com.tyshko.data.remote.dto.UpdateProfileRequest
import com.tyshko.data.remote.dto.UserProfileDto
import com.tyshko.domain.model.user.ProfileUpdate
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.model.user.UserShort
import java.time.LocalDate

internal fun PublicUserDto.toDomain(urls: ImageUrlResolver) = UserShort(
    id = id,
    firstName = firstName,
    lastName = lastName,
    nickname = nickname,
    avatarUrl = urls.resolve(avatarUrl)
)

internal fun UserProfileDto.toDomain(urls: ImageUrlResolver) = UserProfile(
    id = id,
    firstName = firstName,
    lastName = lastName,
    nickname = nickname,
    age = age,
    birthDate = birthDate?.let(LocalDate::parse),
    avatarUrl = urls.resolve(avatarUrl),
    email = email,
    phone = phone,
    registeredAt = createdAt.toInstant(),
    createdEventsCount = createdEventsCount,
    participatedEventsCount = participatedEventsCount,
    friendsCount = friendsCount,
    averageRating = averageRating,
    reviewsCount = reviewsCount,
    relation = relation,
    friendshipId = friendshipId
)

internal fun ProfileUpdate.toRequest() = UpdateProfileRequest(
    firstName = firstName,
    lastName = lastName,
    nickname = nickname,
    phone = phone,
    birthDate = birthDate.toString()
)
