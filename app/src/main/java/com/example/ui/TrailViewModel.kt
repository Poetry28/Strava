package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiAdvisorService
import com.example.data.api.PredictionResult
import com.example.data.database.HikeRecordEntity
import com.example.data.database.TrailEntity
import com.example.data.database.UserProfileEntity
import com.example.data.repository.TrailRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrailViewModel(private val repository: TrailRepository) : ViewModel() {

    // --- State Management ---
    
    val trails: StateFlow<List<TrailEntity>> = repository.allTrails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hikeRecords: StateFlow<List<HikeRecordEntity>> = repository.allHikeRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current Simulated Settings
    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode = _isOfflineMode.asStateFlow()

    private val _selectedWeather = MutableStateFlow("Sunny")
    val selectedWeather = _selectedWeather.asStateFlow()

    // Tracking Selection
    private val _selectedTrailId = MutableStateFlow<String?>("yosemite_half_dome")
    val selectedTrailId = _selectedTrailId.asStateFlow()

    val selectedTrail: StateFlow<TrailEntity?> = combine(trails, _selectedTrailId) { list, id ->
        list.find { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // AI/Local Predictions
    private val _predictionResult = MutableStateFlow<PredictionResult?>(null)
    val predictionResult = _predictionResult.asStateFlow()

    private val _isAnalyzingPrediction = MutableStateFlow(false)
    val isAnalyzingPrediction = _isAnalyzingPrediction.asStateFlow()

    // AI Training Recommendations
    private val _trainingAdvice = MutableStateFlow<String?>(null)
    val trainingAdvice = _trainingAdvice.asStateFlow()

    private val _isAnalyzingTraining = MutableStateFlow(false)
    val isAnalyzingTraining = _isAnalyzingTraining.asStateFlow()

    // --- Active Hike Simulator State ---
    private val _isHikeActive = MutableStateFlow(false)
    val isHikeActive = _isHikeActive.asStateFlow()

    private val _activeElapsedMinutes = MutableStateFlow(0.0)
    val activeElapsedMinutes = _activeElapsedMinutes.asStateFlow()

    private val _activeElevationClimbed = MutableStateFlow(0.0)
    val activeElevationClimbed = _activeElevationClimbed.asStateFlow()

    private val _activeHeartRate = MutableStateFlow(75)
    val activeHeartRate = _activeHeartRate.asStateFlow()

    private val _activeCadence = MutableStateFlow(0)
    val activeCadence = _activeCadence.asStateFlow()

    private val _activeProgress = MutableStateFlow(0.0) // 0.0 to 1.0 (percent)
    val activeProgress = _activeProgress.asStateFlow()

    private var simJob: Job? = null

    init {
        viewModelScope.launch {
            repository.prePopulateIfEmpty()
            // Pull initial values to evaluate starting prediction
            delay(500) // let database seed finish
            calculatePrediction()
            fetchTrainingSuggestions()
        }
    }

    // --- Core Operations ---

    fun selectTrail(trailId: String) {
        _selectedTrailId.value = trailId
        calculateAndFetch()
    }

    fun selectWeather(weather: String) {
        _selectedWeather.value = weather
        calculateAndFetch()
    }

    fun setOfflineMode(enabled: Boolean) {
        _isOfflineMode.value = enabled
        calculateAndFetch()
    }

    private fun calculateAndFetch() {
        calculatePrediction()
        fetchTrainingSuggestions()
    }

    fun updateUserProfile(name: String, fitnessLevel: String, weightKg: Double, watchName: String) {
        viewModelScope.launch {
            val updated = UserProfileEntity(
                id = "current_user",
                name = name,
                fitnessLevel = fitnessLevel,
                weightKg = weightKg,
                pairedWatchName = watchName,
                mockWatchConnected = watchName.isNotEmpty()
            )
            repository.saveUserProfile(updated)
            // recalculate based on updated fitness level
            delay(200)
            calculatePrediction()
            fetchTrainingSuggestions()
        }
    }

    fun downloadOfflineMap(trailId: String) {
        viewModelScope.launch {
            repository.toggleTrailOfflineCache(trailId, true)
        }
    }

    fun removeOfflineMap(trailId: String) {
        viewModelScope.launch {
            repository.toggleTrailOfflineCache(trailId, false)
        }
    }

    fun calculatePrediction() {
        val trail = selectedTrail.value ?: return
        val profile = userProfile.value
        val weather = selectedWeather.value
        val offline = isOfflineMode.value

        _isAnalyzingPrediction.value = true
        viewModelScope.launch {
            val userFitness = profile?.fitnessLevel ?: "Intermediate"
            // calculate simulated dynamic historic speed
            val count = hikeRecords.value.size
            val sumPace = hikeRecords.value.sumOf { it.paceMinPerKm }
            val avgPace = if (count > 0) sumPace / count else 0.0

            val result = GeminiAdvisorService.predictTrailDuration(
                trailName = trail.name,
                distanceKm = trail.lengthKm,
                elevationGainM = trail.elevationGainMeters,
                difficulty = trail.difficulty,
                terrainType = trail.terrainType,
                userFitnessLevel = userFitness,
                currentWeather = weather,
                userAvgPaceMinPerKm = avgPace,
                isOfflineMode = offline
            )
            _predictionResult.value = result
            _isAnalyzingPrediction.value = false
        }
    }

    fun fetchTrainingSuggestions() {
        val profile = userProfile.value
        val weather = selectedWeather.value
        val offline = isOfflineMode.value

        _isAnalyzingTraining.value = true
        viewModelScope.launch {
            val advice = GeminiAdvisorService.getTrainingSuggestions(
                fitnessLevel = profile?.fitnessLevel ?: "Intermediate",
                localWeather = weather,
                isOfflineMode = offline
            )
            _trainingAdvice.value = advice
            _isAnalyzingTraining.value = false
        }
    }

    // --- Active Tracking Simulation (Smartwatch Live Sync) ---

    fun startHikeTracking() {
        val trail = selectedTrail.value ?: return
        val profile = userProfile.value
        
        simJob?.cancel()
        _isHikeActive.value = true
        _activeElapsedMinutes.value = 0.0
        _activeElevationClimbed.value = 0.0
        _activeProgress.value = 0.0
        _activeHeartRate.value = if (profile?.mockWatchConnected == true) 115 else 85
        _activeCadence.value = if (profile?.mockWatchConnected == true) 75 else 0

        simJob = viewModelScope.launch {
            val totalElev = trail.elevationGainMeters
            // We simulate climbing and completion over 20-30 cycles for demonstration
            while (_isHikeActive.value) {
                delay(1000) // 1 second update
                
                // Advance 1.5 simulated minutes per update cycle
                _activeElapsedMinutes.value += 1.5
                
                // Advance progress by 3.5%
                val newProg = (_activeProgress.value + 0.035).coerceAtMost(1.0)
                _activeProgress.value = newProg

                // Elevation climbs proportionally to progress
                _activeElevationClimbed.value = newProg * totalElev

                // Live sensors fluctuate
                if (profile?.mockWatchConnected == true) {
                    // Watch paired: generate cardiovascular parameters
                    val baseHr = 120 + (trail.elevationGainMeters / 300.0).toInt() + (-5..10).random()
                    _activeHeartRate.value = baseHr.coerceIn(90, 185)
                    _activeCadence.value = (70..88).random()
                } else {
                    // Phone tracking estimation only
                    _activeHeartRate.value = (90..110).random()
                    _activeCadence.value = 0
                }

                if (newProg >= 1.0) {
                    // Hike finished! Automatically complete and log
                    finishHikeAndLog()
                    break
                }
            }
        }
    }

    fun cancelActiveHike() {
        simJob?.cancel()
        _isHikeActive.value = false
    }

    fun finishHikeAndLog() {
        simJob?.cancel()
        val trail = selectedTrail.value
        val elapsed = _activeElapsedMinutes.value
        val elev = _activeElevationClimbed.value
        val hr = _activeHeartRate.value
        val cad = _activeCadence.value
        val weather = _selectedWeather.value
        val profile = userProfile.value

        if (trail != null && _isHikeActive.value) {
            _isHikeActive.value = false
            viewModelScope.launch {
                val speedPace = if (trail.lengthKm > 0) elapsed / trail.lengthKm else 0.0
                val newRecord = HikeRecordEntity(
                    trailId = trail.id,
                    trailName = trail.name,
                    dateMillis = System.currentTimeMillis(),
                    durationMinutes = elapsed,
                    elevationGainMeters = elev,
                    avgHeartRate = hr,
                    avgCadence = cad,
                    weatherConditions = weather,
                    paceMinPerKm = speedPace,
                    fitnessLevelAtHike = profile?.fitnessLevel ?: "Intermediate",
                    notes = "Finished simulated route in $weather weather with adaptive elevation speed tracking."
                )
                repository.insertHikeRecord(newRecord)
                
                // update predictions to reflect new logged run!
                delay(500)
                calculatePrediction()
            }
        }
    }
}

class TrailViewModelFactory(private val repository: TrailRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TrailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
