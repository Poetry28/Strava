package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeminiAdvisorService {

    private const val TAG = "GeminiAdvisorService"

    /**
     * Determines the estimated duration for a hike online using Gemini's logic or custom offline algorithms.
     */
    suspend fun predictTrailDuration(
        trailName: String,
        distanceKm: Double,
        elevationGainM: Double,
        difficulty: String,
        terrainType: String,
        userFitnessLevel: String,
        currentWeather: String,
        userAvgPaceMinPerKm: Double,
        isOfflineMode: Boolean
    ): PredictionResult = withContext(Dispatchers.IO) {
        
        // Let's first build the Local Deterministic Prediction (Naismith's Rule style)
        val localPaceMinPerKm = when (userFitnessLevel.lowercase()) {
            "beginner" -> if (userAvgPaceMinPerKm > 0.0) userAvgPaceMinPerKm else 18.0
            "intermediate" -> if (userAvgPaceMinPerKm > 0.0) userAvgPaceMinPerKm else 13.0
            "advanced" -> if (userAvgPaceMinPerKm > 0.0) userAvgPaceMinPerKm else 9.0
            else -> 13.0
        }

        // Base walking time (Minutes = distance * pace)
        val baseWalkTimeMinutes = distanceKm * localPaceMinPerKm

        // Ascent climbing penalty (Allow 10 minutes extra time per 100 meters climbed)
        val climbAddOnMinutes = (elevationGainM / 100.0) * 10.0

        // Terrain & weather scaling factor
        val terrainScale = when (terrainType.lowercase()) {
            "rocky ridge" -> 1.3
            "volcanic ash" -> 1.5
            "alpine meadows" -> 1.0
            "forest path" -> 1.1
            else -> 1.2
        }

        val weatherScale = when (currentWeather.lowercase()) {
            "sunny", "clear" -> 1.0
            "rainy", "muddy" -> 1.25
            "stormy", "severe" -> 1.6
            "cloudy", "windy" -> 1.05
            else -> 1.1
        }

        val difficultyScale = when (difficulty.lowercase()) {
            "easy" -> 1.0
            "moderate" -> 1.2
            "challenging" -> 1.45
            else -> 1.2
        }

        val localPredictedMinutes = (baseWalkTimeMinutes + climbAddOnMinutes) * terrainScale * weatherScale * difficultyScale
        val localHours = (localPredictedMinutes / 60.0)

        // Safety Warnings deterministically computed
        val deterministicWarnings = mutableListOf<String>()
        if (currentWeather.lowercase() in listOf("stormy", "severe")) {
            deterministicWarnings.add("⛈️ WEATHER ALERT: Severe thunderstorm warning! Lightning strikes on open ridges are highly dangerous. Seek low cover.")
        } else if (currentWeather.lowercase() == "rainy" && terrainType.lowercase() == "rocky ridge") {
            deterministicWarnings.add("⚠️ TRAIL ALERT: Slick rocks expected on rocky ridges. Reduce pace and use trekking poles.")
        }
        if (elevationGainM > 600) {
            deterministicWarnings.add("🏔️ ALTITUDE NOTICE: Significant elevation gain. Stay hydrated to limit altitude sickness.")
        }

        if (isOfflineMode || BuildConfig.GEMINI_API_KEY.isEmpty() || BuildConfig.GEMINI_API_KEY == "MY_GEMINI_API_KEY") {
            // Offline Mode or Key not set -> return deterministic model results immediately
            return@withContext PredictionResult(
                predictedHours = localHours,
                predictedPaceMinPerKm = localPredictedMinutes / distanceKm,
                modelSource = if (isOfflineMode) "Offline Device Model (Naismith's Hybrid)" else "Device Model (Key Missing)",
                safetyAdvice = "Hike safely! Keep your offline map package loaded.\n\n" +
                        if (deterministicWarnings.isNotEmpty()) {
                            "Safety Alerts:\n" + deterministicWarnings.joinToString("\n")
                        } else {
                            "No immediate weather alerts. Terrain is stable under sunny forecasts."
                        }
            )
        }

        // Online mode -> invoke Gemini
        val systemMessage = "You are TrailPace, an expert wilderness guide and trail endurance coach. Give concise, extremely practical answers with short formatting."
        val prompt = """
            Perform hiking endurance prediction and safety assessment based on the dataset below.
            
            TRAIL SPEC SHEET:
            - Name: $trailName
            - Distance: $distanceKm km
            - Total Ascent: $elevationGainM meters
            - Technical Difficulty: $difficulty
            - Terrain: $terrainType
            
            HIKER METRICS & METEOROLOGY:
            - Registered Athletic Rank: $userFitnessLevel
            - Logged Average Trail Pace: $userAvgPaceMinPerKm min/km
            - Current Trail Weather Condition: $currentWeather
            
            TASKS:
            1. Predict expected completion time in hours. Be realistic, accounting for the terrain and weather.
            2. Write weather safety alerts or equipment recommendations specifically tailored to this trail's terrain ($terrainType) and the weather ($currentWeather). Keep it to 2-3 essential lines.
            
            Respond strictly in this template (Markdown):
            [PREDICTED_TIME]: X hours (approx Y min/km pace)
            [SAFETY_ADVICE]: (Write your specific weather safety warnings, terrain cautions, or dress tips here)
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemMessage)))
        )

        try {
            val response = RetrofitClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            val fullText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (fullText != null) {
                // Parse predicted time
                var parsedHours = localHours
                val timeMatcher = Regex("\\[PREDICTED_TIME\\]:\\s*([0-9.]+)\\s*hours").find(fullText)
                if (timeMatcher != null) {
                    parsedHours = timeMatcher.groupValues[1].toDoubleOrNull() ?: localHours
                }

                val advisory = fullText.substringAfter("[SAFETY_ADVICE]:").trim()

                return@withContext PredictionResult(
                    predictedHours = parsedHours,
                    predictedPaceMinPerKm = (parsedHours * 60) / distanceKm,
                    modelSource = "Gemini Flash AI Model Online",
                    safetyAdvice = advisory.ifEmpty { "No immediate weather hazards reported. Maintain stable foot holds on cliffs." }
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini call failed, falling back to local formulas", e)
        }

        // Fallback in case of networking issues
        return@withContext PredictionResult(
            predictedHours = localHours,
            predictedPaceMinPerKm = localPredictedMinutes / distanceKm,
            modelSource = "Offline Backup Model",
            safetyAdvice = "Internet connectivity lost. Static rules activated:\n\n" +
                    deterministicWarnings.joinToString("\n")
        )
    }

    /**
     * Obtains specialized hiking training recommendations and preparation advice based on fitness level and weather.
     */
    suspend fun getTrainingSuggestions(
        fitnessLevel: String,
        localWeather: String,
        isOfflineMode: Boolean
    ): String = withContext(Dispatchers.IO) {
        val offlineAdvice = """
            🏕️ OFFLINE TRAINING RECOMMENDATION:
            
            Your current athletic rank is: $fitnessLevel.
            Current offline weather is recorded as: $localWeather.
            
            Workout focus:
            1. Cardiorespiratory Conditioning: Aim for a 45-minute brisk walk or run on variable terrain with a heart rate of 120-145 BPM.
            2. High Ascent Readiness: Perform 3 sets of 15 weighted step-ups or stairclimbers to condition quads and calves.
            3. Weather Adaptation: Under $localWeather conditions, focus on dynamic indoor mobility stretches or slow uphill trail pacing. Maintain hydration.
        """.trimIndent()

        if (isOfflineMode || BuildConfig.GEMINI_API_KEY.isEmpty() || BuildConfig.GEMINI_API_KEY == "MY_GEMINI_API_KEY") {
            return@withContext offlineAdvice
        }

        val prompt = """
            Create a highly practical, custom outdoor trail coaching training plan for today.
            
            ATHLETE PROFILE:
            - Fitness Class: $fitnessLevel
            - Weather Environment: $localWeather
            
            Deliver a workout recommendation consisting of:
            1. CARDIO DRILL (with HR targets)
            2. VERTICAL RESISTANCE (bodyweight/resistance moves matching trail climbs)
            3. SPECIAL WEATHER COPE (equipment or hydration strategy for $localWeather)
            
            Be brief, motivating, and use clear Material bullet formatting.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "You are an elite ultra-trail running and trekking athletic trainer. Deliver professional, precise training guides under 150 words.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            return@withContext response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: offlineAdvice
        } catch (e: Exception) {
            Log.e(TAG, "Gemini training call failed", e)
            return@withContext offlineAdvice
        }
    }
}

data class PredictionResult(
    val predictedHours: Double,
    val predictedPaceMinPerKm: Double,
    val modelSource: String,
    val safetyAdvice: String
)
