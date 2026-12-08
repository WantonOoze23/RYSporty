package com.tyshko.data.remote.api

import com.tyshko.data.remote.dto.BookmarkResponse
import com.tyshko.data.remote.dto.EventCardDto
import com.tyshko.data.remote.dto.EventDetailsDto
import com.tyshko.data.remote.dto.EventMapPointDto
import com.tyshko.data.remote.dto.EventPhotoDto
import com.tyshko.data.remote.dto.EventRequest
import com.tyshko.data.remote.dto.MessageResponse
import com.tyshko.data.remote.dto.PagedResponse
import com.tyshko.data.remote.dto.ParticipationResponse
import com.tyshko.data.remote.dto.ReportRequest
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
import retrofit2.http.QueryMap

interface EventApi {
    @GET("events")
    suspend fun getEvents(
        @QueryMap filters: Map<String, String>,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): PagedResponse<EventCardDto>

    @GET("events/map")
    suspend fun getMapPoints(@QueryMap filters: Map<String, String>): List<EventMapPointDto>

    @GET("events/{id}")
    suspend fun getEvent(
        @Path("id") eventId: Long,
        @Query("lat") latitude: Double?,
        @Query("lng") longitude: Double?
    ): EventDetailsDto

    @POST("events")
    suspend fun createEvent(@Body body: EventRequest): EventDetailsDto

    @PUT("events/{id}")
    suspend fun updateEvent(@Path("id") eventId: Long, @Body body: EventRequest): EventDetailsDto

    @DELETE("events/{id}")
    suspend fun cancelEvent(@Path("id") eventId: Long): MessageResponse

    @POST("events/{id}/join")
    suspend fun join(@Path("id") eventId: Long): ParticipationResponse

    @DELETE("events/{id}/join")
    suspend fun leave(@Path("id") eventId: Long): ParticipationResponse

    @POST("events/{id}/bookmark")
    suspend fun addBookmark(@Path("id") eventId: Long): BookmarkResponse

    @DELETE("events/{id}/bookmark")
    suspend fun removeBookmark(@Path("id") eventId: Long): BookmarkResponse

    @Multipart
    @POST("events/{id}/photos")
    suspend fun uploadPhotos(
        @Path("id") eventId: Long,
        @Part photos: List<MultipartBody.Part>
    ): List<EventPhotoDto>

    @DELETE("events/{id}/photos/{photoId}")
    suspend fun deletePhoto(@Path("id") eventId: Long, @Path("photoId") photoId: Long): MessageResponse

    @POST("events/{id}/report")
    suspend fun report(@Path("id") eventId: Long, @Body body: ReportRequest): MessageResponse

    @GET("users/me/bookmarks")
    suspend fun getBookmarks(): List<EventCardDto>

    @GET("users/{id}/events")
    suspend fun getUserEvents(@Path("id") userId: Long, @Query("type") type: String): List<EventCardDto>
}
