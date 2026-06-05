package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trails")
data class TrailEntity(
    @PrimaryKey val id: String,
    val name: String,
    val lengthKm: Double,
    val elevationGainMeters: Double,
    val baseElevationMeters: Double,
    val maxElevationMeters: Double,
    val difficulty: String, // "Easy", "Moderate", "Challenging"
    val terrainType: String, // "Rocky Ridge", "Forest Path", "Volcanic Ash", "Alpine Meadows"
    val approxDurationHours: Double,
    val coordinatesJson: String, // Cached polyline/coordinate list for offline maps
    val description: String,
    val isCachedOffline: Boolean = false
)

@Entity(tableName = "hike_records")
data class HikeRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trailId: String,
    val trailName: String,
    val dateMillis: Long,
    val durationMinutes: Double,
    val elevationGainMeters: Double,
    val avgHeartRate: Int,
    val avgCadence: Int,
    val weatherConditions: String,
    val paceMinPerKm: Double,
    val fitnessLevelAtHike: String,
    val notes: String
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "current_user",
    val name: String,
    val fitnessLevel: String, // "Beginner", "Intermediate", "Advanced"
    val weightKg: Double,
    val pairedWatchName: String, // e.g. "Pixel Watch 3", "Garmin Fenix 8", or empty
    val mockWatchConnected: Boolean = false
)
