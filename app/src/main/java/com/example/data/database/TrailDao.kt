package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TrailDao {

    // --- Trails ---
    @Query("SELECT * FROM trails ORDER BY name ASC")
    fun getAllTrails(): Flow<List<TrailEntity>>

    @Query("SELECT * FROM trails WHERE id = :id LIMIT 1")
    fun getTrailByIdFlow(id: String): Flow<TrailEntity?>

    @Query("SELECT * FROM trails WHERE id = :id LIMIT 1")
    suspend fun getTrailById(id: String): TrailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrails(trails: List<TrailEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrail(trail: TrailEntity)

    @Query("UPDATE trails SET isCachedOffline = :isCached WHERE id = :trailId")
    suspend fun updateOfflineStatus(trailId: String, isCached: Boolean)

    // --- Completed Hikes ---
    @Query("SELECT * FROM hike_records ORDER BY dateMillis DESC")
    fun getAllHikeRecords(): Flow<List<HikeRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHikeRecord(record: HikeRecordEntity)

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    fun getUserProfileFlow(id: String = "current_user"): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = :id LIMIT 1")
    suspend fun getUserProfile(id: String = "current_user"): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfileEntity)
}
