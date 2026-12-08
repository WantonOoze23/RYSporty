package com.tyshko.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tyshko.data.local.dao.EventDao
import com.tyshko.data.local.dao.ProfileDao
import com.tyshko.data.local.entity.EventCardEntity
import com.tyshko.data.local.entity.EventDetailsEntity
import com.tyshko.data.local.entity.FeedEntryEntity
import com.tyshko.data.local.entity.ProfileEntity

@Database(
    entities = [
        EventCardEntity::class,
        FeedEntryEntity::class,
        EventDetailsEntity::class,
        ProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun profileDao(): ProfileDao

    companion object {
        private const val NAME = "rysporty.db"

        // The database is only a cache, so it is safe to drop it on schema changes
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
