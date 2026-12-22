package com.rifttracker.loltracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [RecentSearchEntity::class], version = 3)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recentSearchDao(): RecentSearchDao
}
