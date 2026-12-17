package com.example.cholo___bangladesh_ghuri.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Query("SELECT * FROM trips ORDER BY startDateEpochDay ASC")
    fun observeAllTrips(): Flow<List<TripEntity>>

    @Query("SELECT * FROM trips WHERE id = :tripId")
    suspend fun getTripById(tripId: Long): TripEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripEntity): Long

    @Update
    suspend fun updateTrip(trip: TripEntity)

    @Delete
    suspend fun deleteTrip(trip: TripEntity)
}

@Dao
interface ActivityItemDao {
    @Query("SELECT * FROM activity_items WHERE tripId = :tripId ORDER BY dayNumber ASC, startMinuteOfDay ASC")
    fun observeActivitiesForTrip(tripId: Long): Flow<List<ActivityItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(item: ActivityItemEntity): Long

    @Update
    suspend fun updateActivity(item: ActivityItemEntity)

    @Delete
    suspend fun deleteActivity(item: ActivityItemEntity)
}

@Dao
interface SavedPlaceDao {
    @Query("SELECT * FROM saved_places ORDER BY name ASC")
    fun observeAllSavedPlaces(): Flow<List<SavedPlaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlace(place: SavedPlaceEntity): Long

    @Delete
    suspend fun deletePlace(place: SavedPlaceEntity)
}

@Dao
interface PackingItemDao {
    @Query("SELECT * FROM packing_items WHERE tripId = :tripId ORDER BY category ASC, name ASC")
    fun observePackingItemsForTrip(tripId: Long): Flow<List<PackingItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackingItem(item: PackingItemEntity): Long

    @Update
    suspend fun updatePackingItem(item: PackingItemEntity)

    @Delete
    suspend fun deletePackingItem(item: PackingItemEntity)
}