package com.tyshko.data.remote.api

import com.tyshko.data.remote.dto.CreateReviewRequest
import com.tyshko.data.remote.dto.ReviewDto
import com.tyshko.data.remote.dto.ReviewsResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ReviewApi {
    @POST("events/{id}/reviews")
    suspend fun createReview(@Path("id") eventId: Long, @Body body: CreateReviewRequest): ReviewDto

    @GET("users/{id}/reviews")
    suspend fun getReviews(@Path("id") userId: Long): ReviewsResponse
}
