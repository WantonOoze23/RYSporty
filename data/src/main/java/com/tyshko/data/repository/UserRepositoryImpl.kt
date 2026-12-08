package com.tyshko.data.repository

import com.tyshko.data.local.dao.ProfileDao
import com.tyshko.data.local.entity.ProfileEntity
import com.tyshko.data.mapper.toDomain
import com.tyshko.data.mapper.toRequest
import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.MultipartFactory
import com.tyshko.data.remote.api.UserApi
import com.tyshko.data.remote.dto.UserProfileDto
import com.tyshko.data.remote.safeApiCall
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.user.ProfileUpdate
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.model.user.UserShort
import com.tyshko.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.time.Instant

class UserRepositoryImpl(
    private val userApi: UserApi,
    private val profileDao: ProfileDao,
    private val urls: ImageUrlResolver,
    private val json: Json
) : UserRepository {

    override fun observeMyProfile(): Flow<UserProfile?> =
        profileDao.observe().map { entity -> entity?.let { decode(it.payload)?.toDomain(urls) } }

    override suspend fun getMyProfile(): AppResult<UserProfile> =
        loadOwnProfile { userApi.getMe() }
            .orCached { profileDao.get()?.let { decode(it.payload)?.toDomain(urls) } }

    override suspend fun getProfile(userId: Long): AppResult<UserProfile> =
        safeApiCall { userApi.getProfile(userId).toDomain(urls) }

    override suspend fun updateProfile(update: ProfileUpdate): AppResult<UserProfile> =
        loadOwnProfile { userApi.updateMe(update.toRequest()) }

    override suspend fun uploadAvatar(image: ImageFile): AppResult<UserProfile> =
        loadOwnProfile { userApi.uploadAvatar(MultipartFactory.imagePart(image)) }

    override suspend fun deleteAvatar(): AppResult<UserProfile> =
        loadOwnProfile { userApi.deleteAvatar() }

    override suspend fun searchUsers(query: String): AppResult<List<UserShort>> =
        safeApiCall { userApi.search(query).map { it.toDomain(urls) } }

    /** Every response with the own profile also refreshes the cache. */
    private suspend fun loadOwnProfile(call: suspend () -> UserProfileDto): AppResult<UserProfile> =
        safeApiCall {
            val dto = call()
            profileDao.upsert(
                ProfileEntity(payload = json.encodeToString(UserProfileDto.serializer(), dto), cachedAt = Instant.now())
            )
            dto.toDomain(urls)
        }

    private fun decode(payload: String): UserProfileDto? =
        runCatching { json.decodeFromString(UserProfileDto.serializer(), payload) }.getOrNull()
}
