package com.example.data.repository

import com.example.data.database.HikeRecordEntity
import com.example.data.database.TrailDao
import com.example.data.database.TrailEntity
import com.example.data.database.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class TrailRepository(private val trailDao: TrailDao) {

    val allTrails: Flow<List<TrailEntity>> = trailDao.getAllTrails()

    val allHikeRecords: Flow<List<HikeRecordEntity>> = trailDao.getAllHikeRecords()

    val userProfile: Flow<UserProfileEntity?> = trailDao.getUserProfileFlow()

    fun getTrailByIdFlow(id: String): Flow<TrailEntity?> = trailDao.getTrailByIdFlow(id)

    suspend fun getTrailById(id: String): TrailEntity? = trailDao.getTrailById(id)

    suspend fun insertHikeRecord(record: HikeRecordEntity) = trailDao.insertHikeRecord(record)

    suspend fun saveUserProfile(profile: UserProfileEntity) = trailDao.insertUserProfile(profile)

    suspend fun toggleTrailOfflineCache(trailId: String, isCached: Boolean) {
        trailDao.updateOfflineStatus(trailId, isCached)
    }

    suspend fun prePopulateIfEmpty() {
        // Pre-populate Trails if empty
        val existingTrails = allTrails.firstOrNull()
        if (existingTrails.isNullOrEmpty()) {
            val defaultTrails = listOf(
                TrailEntity(
                    id = "yosemite_half_dome",
                    name = "Half Dome Trail",
                    lengthKm = 22.5,
                    elevationGainMeters = 1460.0,
                    baseElevationMeters = 1200.0,
                    maxElevationMeters = 2660.0,
                    difficulty = "Challenging",
                    terrainType = "Rocky Ridge",
                    approxDurationHours = 11.5,
                    description = "A bucket-list Yosemite trek passing Vernal & Nevada Falls, scaling sub-dome steps, and concluding with a cable ascent up steep granite faces to expansive valley vistas.",
                    coordinatesJson = """
                        [
                          {"lat":37.7275,"lng":-119.5442,"alt":1210},
                          {"lat":37.7258,"lng":-119.5330,"alt":1350},
                          {"lat":37.7250,"lng":-119.5120,"alt":1540},
                          {"lat":37.7262,"lng":-119.4975,"alt":1800},
                          {"lat":37.7298,"lng":-119.4810,"alt":2100},
                          {"lat":37.7410,"lng":-119.4750,"alt":2450},
                          {"lat":37.7460,"lng":-119.4693,"alt":2660}
                        ]
                    """.trimIndent(),
                    isCachedOffline = true // default pre-cached
                ),
                TrailEntity(
                    id = "patagonia_fitz_roy",
                    name = "Laguna de los Tres (Fitz Roy)",
                    lengthKm = 21.0,
                    elevationGainMeters = 850.0,
                    baseElevationMeters = 400.0,
                    maxElevationMeters = 1250.0,
                    difficulty = "Moderate",
                    terrainType = "Alpine Meadows",
                    approxDurationHours = 8.0,
                    description = "Wind-swept loop trekking through southern beech forests, rocky moraines, and glacier valleys to reach the breathtaking turquoise lagoon at the foot of Mount Fitz Roy.",
                    coordinatesJson = """
                        [
                          {"lat":-49.3312,"lng":-72.8805,"alt":400},
                          {"lat":-49.3245,"lng":-72.8820,"alt":450},
                          {"lat":-49.3080,"lng":-72.9050,"alt":550},
                          {"lat":-49.2890,"lng":-72.9210,"alt":700},
                          {"lat":-49.2820,"lng":-72.9550,"alt":1150},
                          {"lat":-49.2805,"lng":-72.9640,"alt":1250}
                        ]
                    """.trimIndent(),
                    isCachedOffline = false
                ),
                TrailEntity(
                    id = "colorado_maroon_bells",
                    name = "Maroon Peak Trail",
                    lengthKm = 14.2,
                    elevationGainMeters = 880.0,
                    baseElevationMeters = 2900.0,
                    maxElevationMeters = 3780.0,
                    difficulty = "Challenging",
                    terrainType = "Rocky Ridge",
                    approxDurationHours = 6.5,
                    description = "A steep climb into Colorado's Elk Mountains, crossing vast boulder fields, gravel ridges, and subalpine meadows beneath towering striped peaks.",
                    coordinatesJson = """
                        [
                          {"lat":39.0984,"lng":-106.9405,"alt":2900},
                          {"lat":39.0910,"lng":-106.9430,"alt":3100},
                          {"lat":39.0820,"lng":-106.9500,"alt":3350},
                          {"lat":39.0735,"lng":-106.9550,"alt":3580},
                          {"lat":39.0701,"lng":-106.9622,"alt":3780}
                        ]
                    """.trimIndent(),
                    isCachedOffline = false
                ),
                TrailEntity(
                    id = "alpine_tour_mont_blanc",
                    name = "Mont Blanc Trail Section",
                    lengthKm = 13.5,
                    elevationGainMeters = 600.0,
                    baseElevationMeters = 1000.0,
                    maxElevationMeters = 1600.0,
                    difficulty = "Moderate",
                    terrainType = "Forest Path",
                    approxDurationHours = 4.5,
                    description = "A magnificent segment of the TMB in Chamonix, tracing valleys through pinewoods and climbing to high-altitude cattle pastures overlooking massive glaciers.",
                    coordinatesJson = """
                        [
                          {"lat":45.9227,"lng":6.8685,"alt":1000},
                          {"lat":45.9180,"lng":6.8790,"alt":1120},
                          {"lat":45.9040,"lng":6.8850,"alt":1300},
                          {"lat":45.8910,"lng":6.8920,"alt":1480},
                          {"lat":45.8850,"lng":6.9030,"alt":1600}
                        ]
                    """.trimIndent(),
                    isCachedOffline = true
                ),
                TrailEntity(
                    id = "vancouver_grind",
                    name = "Grouse Mountain Grind",
                    lengthKm = 2.9,
                    elevationGainMeters = 853.0,
                    baseElevationMeters = 290.0,
                    maxElevationMeters = 1143.0,
                    difficulty = "Challenging",
                    terrainType = "Forest Path",
                    approxDurationHours = 2.0,
                    description = "Famous as 'Mother Nature's Stairmaster,' this near-vertical climb features 2,830 wooden steps built straight into dense pine forestry with extreme gradient sweeps.",
                    coordinatesJson = """
                        [
                          {"lat":49.3732,"lng":-123.0825,"alt":290},
                          {"lat":49.3750,"lng":-123.0810,"alt":500},
                          {"lat":49.3770,"lng":-123.0795,"alt":750},
                          {"lat":49.3792,"lng":-123.0781,"alt":1000},
                          {"lat":49.3805,"lng":-123.0772,"alt":1143}
                        ]
                    """.trimIndent(),
                    isCachedOffline = false
                )
            )
            trailDao.insertTrails(defaultTrails)
        }

        // Pre-populate Profile if empty
        val existingProfile = userProfile.firstOrNull()
        if (existingProfile == null) {
            val defaultProfile = UserProfileEntity(
                id = "current_user",
                name = "Trailblazer John",
                fitnessLevel = "Intermediate",
                weightKg = 78.0,
                pairedWatchName = "Garmin Fenix 8",
                mockWatchConnected = true
            )
            trailDao.insertUserProfile(defaultProfile)

            // Also populate some hiking logs to start with some history data
            val pastHikes = listOf(
                HikeRecordEntity(
                    trailId = "alpine_tour_mont_blanc",
                    trailName = "Mont Blanc Trail Section",
                    dateMillis = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L, // 7 days ago
                    durationMinutes = 260.0,
                    elevationGainMeters = 600.0,
                    avgHeartRate = 138,
                    avgCadence = 74,
                    weatherConditions = "Sunny",
                    paceMinPerKm = 19.2,
                    fitnessLevelAtHike = "Intermediate",
                    notes = "Excellent pace up Mont Blanc section. Felt strong. Watch paired successfully."
                ),
                HikeRecordEntity(
                    trailId = "vancouver_grind",
                    trailName = "Grouse Mountain Grind",
                    dateMillis = System.currentTimeMillis() - 14 * 24 * 60 * 60 * 1000L, // 14 days ago
                    durationMinutes = 98.0,
                    elevationGainMeters = 853.0,
                    avgHeartRate = 155,
                    avgCadence = 68,
                    weatherConditions = "Cloudy & Windy",
                    paceMinPerKm = 33.7,
                    fitnessLevelAtHike = "Intermediate",
                    notes = "Very steep ascent, legs burning! Pace was steady but slow compared to elite runners."
                )
            )
            for (hike in pastHikes) {
                trailDao.insertHikeRecord(hike)
            }
        }
    }
}
