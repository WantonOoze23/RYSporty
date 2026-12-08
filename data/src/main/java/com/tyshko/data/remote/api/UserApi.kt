package com.tyshko.data.remote.api

import com.tyshko.data.remote.dto.PublicUserDto
import com.tyshko.data.remote.dto.UpdateProfileRequest
import com.tyshko.data.remote.dto.UserProfileDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface UserApi {
    @GET("users")
    suspend fun search(@Query("search") query: String): List<PublicUserDto>

    @GET("users/me")
    suspend fun getMe(): UserProfileDto

    @PUT("users/me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): UserProfileDto

    @Multipart
    @POST("users/me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): UserProfileDto

    @DELETE("users/me/avatar")
    suspend fun deleteAvatar(): UserProfileDto

    @GET("users/{id}")
    suspend fun getProfile(@Path("id") userId: Long): UserProfileDto
}
