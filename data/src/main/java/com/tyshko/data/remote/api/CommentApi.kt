package com.tyshko.data.remote.api

import com.tyshko.data.remote.dto.CommentDto
import com.tyshko.data.remote.dto.CreateCommentRequest
import com.tyshko.data.remote.dto.MessageResponse
import com.tyshko.data.remote.dto.PagedResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CommentApi {
    @GET("events/{id}/comments")
    suspend fun getComments(
        @Path("id") eventId: Long,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): PagedResponse<CommentDto>

    @POST("events/{id}/comments")
    suspend fun addComment(@Path("id") eventId: Long, @Body body: CreateCommentRequest): CommentDto

    @DELETE("events/{id}/comments/{commentId}")
    suspend fun deleteComment(@Path("id") eventId: Long, @Path("commentId") commentId: Long): MessageResponse
}
