package com.example.cholo___bangladesh_ghuri.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        TripEntity::class,
        ActivityItemEntity::class,
        SavedPlaceEntity::class,
        PackingItemEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class CholoDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun activityItemDao(): ActivityItemDao
    abstract fun savedPlaceDao(): SavedPlaceDao
    abstract fun packingItemDao(): PackingItemDao
}