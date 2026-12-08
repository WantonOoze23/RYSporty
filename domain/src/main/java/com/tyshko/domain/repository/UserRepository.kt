package com.tyshko.domain.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.user.ProfileUpdate
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.model.user.UserShort
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    /** Cached own profile; null until it is loaded for the first time. */
    fun observeMyProfile(): Flow<UserProfile?>

    suspend fun getMyProfile(): AppResult<UserProfile>
    suspend fun getProfile(userId: Long): AppResult<UserProfile>
    suspend fun updateProfile(update: ProfileUpdate): AppResult<UserProfile>
    suspend fun uploadAvatar(image: ImageFile): AppResult<UserProfile>
    suspend fun deleteAvatar(): AppResult<UserProfile>
    suspend fun searchUsers(query: String): AppResult<List<UserShort>>
}
