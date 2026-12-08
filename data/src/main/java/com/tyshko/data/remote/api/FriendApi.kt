package com.tyshko.data.remote.api

import com.tyshko.data.remote.dto.FriendRequestsResponse
import com.tyshko.data.remote.dto.FriendshipStateResponse
import com.tyshko.data.remote.dto.PublicUserDto
import com.tyshko.data.remote.dto.RespondFriendRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface FriendApi {
    @GET("friends")
    suspend fun getFriends(): List<PublicUserDto>

    @GET("friends/requests")
    suspend fun getRequests(): FriendRequestsResponse

    @POST("friends/request/{userId}")
    suspend fun sendRequest(@Path("userId") userId: Long): FriendshipStateResponse

    @POST("friends/respond/{requestId}")
    suspend fun respond(@Path("requestId") requestId: Long, @Body body: RespondFriendRequest): FriendshipStateResponse

    @DELETE("friends/{userId}")
    suspend fun remove(@Path("userId") userId: Long): FriendshipStateResponse
}
