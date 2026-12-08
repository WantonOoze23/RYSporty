package com.tyshko.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Order of cards in the cached feed; card data itself lives in event_cards. */
@Entity(tableName = "feed_entries")
data class FeedEntryEntity(
    @PrimaryKey val eventId: Long,
    val position: Int
)
