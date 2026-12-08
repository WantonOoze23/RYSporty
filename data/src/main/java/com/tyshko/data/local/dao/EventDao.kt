package com.tyshko.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.tyshko.data.local.entity.EventCardEntity
import com.tyshko.data.local.entity.EventDetailsEntity
import com.tyshko.data.local.entity.FeedEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class EventDao {

    // Feed

    @Query(
        """
        SELECT c.* FROM event_cards c
        INNER JOIN feed_entries f ON f.eventId = c.id
        ORDER BY f.position
        """
    )
    abstract fun observeFeed(): Flow<List<EventCardEntity>>

    @Upsert
    abstract suspend fun upsertCards(cards: List<EventCardEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertFeedEntries(entries: List<FeedEntryEntity>)

    @Query("DELETE FROM feed_entries")
    abstract suspend fun clearFeed()

    /** First page replaces the feed, next pages are appended. */
    @Transaction
    open suspend fun saveFeedPage(cards: List<EventCardEntity>, firstPosition: Int, replace: Boolean) {
        if (replace) clearFeed()
        upsertCards(cards)
        insertFeedEntries(cards.mapIndexed { index, card -> FeedEntryEntity(card.id, firstPosition + index) })
    }

    // Bookmarks

    @Query("SELECT * FROM event_cards WHERE isBookmarked = 1 ORDER BY startTime")
    abstract fun observeBookmarks(): Flow<List<EventCardEntity>>

    @Query("UPDATE event_cards SET isBookmarked = 0 WHERE isBookmarked = 1")
    abstract suspend fun clearBookmarkFlags()

    @Transaction
    open suspend fun replaceBookmarks(cards: List<EventCardEntity>) {
        clearBookmarkFlags()
        upsertCards(cards)
    }

    @Query("UPDATE event_cards SET isBookmarked = :isBookmarked WHERE id = :eventId")
    abstract suspend fun updateBookmark(eventId: Long, isBookmarked: Boolean)

    // Card state changes

    @Query(
        """
        UPDATE event_cards
        SET isJoined = :isJoined, participantsCount = :participantsCount, status = :status
        WHERE id = :eventId
        """
    )
    abstract suspend fun updateParticipation(eventId: Long, isJoined: Boolean, participantsCount: Int, status: String)

    @Query("UPDATE event_cards SET status = :status WHERE id = :eventId")
    abstract suspend fun updateStatus(eventId: Long, status: String)

    // Details

    @Query("SELECT * FROM event_details WHERE id = :eventId")
    abstract suspend fun getDetails(eventId: Long): EventDetailsEntity?

    @Upsert
    abstract suspend fun upsertDetails(details: EventDetailsEntity)
}
