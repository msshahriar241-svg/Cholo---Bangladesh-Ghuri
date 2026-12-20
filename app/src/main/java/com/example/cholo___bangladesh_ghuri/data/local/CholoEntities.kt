package com.example.cholo___bangladesh_ghuri.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val destination: String,
    val startDateEpochDay: Long,
    val endDateEpochDay: Long,
    val notes: String = "",
)

@Entity(
    tableName = "activity_items",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tripId"])],
)
data class ActivityItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tripId: Long,
    val dayNumber: Int,
    val title: String,
    val locationName: String,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
    val isPrayerSensitive: Boolean = true,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val district: String,
    val latitude: Double,
    val longitude: Double,
    val category: String,
    val notes: String = "",
)

@Entity(
    tableName = "packing_items",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tripId"])],
)
data class PackingItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tripId: Long,
    val name: String,
    val category: String,
    val isPacked: Boolean = false,
)