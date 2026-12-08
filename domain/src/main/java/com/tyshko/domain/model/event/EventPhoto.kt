package com.tyshko.domain.model.event

/** [imageUrl] is a server-relative path (/uploads/...); :data builds the full URL. */
data class EventPhoto(
    val id: Long,
    val imageUrl: String,
    val sortOrder: Int
)
