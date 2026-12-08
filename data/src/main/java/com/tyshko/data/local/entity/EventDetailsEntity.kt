package com.tyshko.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/** [payload] is the EventDetailsDto JSON, so nested photos and participants need no extra tables. */
@Entity(tableName = "event_details")
data class EventDetailsEntity(
    @PrimaryKey val id: Long,
    val payload: String,
    val cachedAt: Instant
)
