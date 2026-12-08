package com.tyshko.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

/** Single row with the own profile; [payload] is the UserProfileDto JSON. */
@Entity(tableName = "my_profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val payload: String,
    val cachedAt: Instant
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}
