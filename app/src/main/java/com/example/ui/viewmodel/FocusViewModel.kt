package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.local.AppUsage
import com.example.data.local.ChallengeLog
import com.example.data.local.Quest
import com.example.data.local.UserPreferences
import com.example.data.local.WellnessDatabase
import com.example.data.repository.WellnessRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ==========================================
// UI State Wrapper
// ==========================================

sealed interface ChallengeState {
    object Idle : ChallengeState
    object Loading : ChallengeState
    data class Success(val content: String, val type: String) : ChallengeState
    data class Error(val error: String) : ChallengeState
}

class FocusViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WellnessRepository
    init {
        val database = WellnessDatabase.getDatabase(application)
        repository = WellnessRepository(database)
        viewModelScope.launch(Dispatchers.IO) {
            repository.initializeDatabase()
        }
    }

    // ==========================================
// Database State Streams
// ==========================================

    val userPreferences: StateFlow<UserPreferences> = repository.userPreferencesFlow
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val challengeLogs: StateFlow<List<ChallengeLog>> = repository.allChallengeLogsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val quests: StateFlow<List<Quest>> = repository.allQuestsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Flow combining today's app usage with our list of tracked apps
    private val todayString = repository.getCurrentDateString()
    val todayAppUsage: StateFlow<List<AppUsage>> = repository.getUsageForDateFlow(todayString)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Derived Focus Score indicator
    val focusMetrics: StateFlow<FocusScoreMetrics> = combine(
        userPreferences,
        challengeLogs,
        todayAppUsage
    ) { prefs, logs, usage ->
        val totalStreak = prefs.streakCount
        val completedToday = logs.filter { log ->
            val timestamp = log.timestamp
            val dayStart = System.currentTimeMillis() - 86400000L
            timestamp >= dayStart
        }.size

        val totalScreenTimeMin = usage.sumOf { it.usageMinutes }
        
        // Dynamic focus score logic between 0 - 100
        // Base score starts at 50, +5 points per streak day (cap 25), +10 per completed challenge today (cap 30),
        // -5 points per 30 mins of social media screen time
        var score = 50 + (totalStreak * 5) + (completedToday * 10) - (totalScreenTimeMin / 15 * 5)
        if (score > 100) score = 100
        if (score < 10) score = 10 // baseline minimum

        val reclaimedHrs = prefs.reclaimedMinutes / 60f
        val points = prefs.totalPoints
        
        FocusScoreMetrics(
            focusScore = score,
            totalScreenTimeMin = totalScreenTimeMin,
            reclaimedHours = reclaimedHrs,
            xpPoints = points,
            completedTodayCount = completedToday
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FocusScoreMetrics()
    )

    // ==========================================
// Doomscrolling Simulator Engine State
// ==========================================

    private val _doomscrollIntensity = MutableStateFlow(0f) // 0f to 100f
    val doomscrollIntensity = _doomscrollIntensity.asStateFlow()

    private val _isDoomscrollWarningTriggered = MutableStateFlow(false)
    val isDoomscrollWarningTriggered = _isDoomscrollWarningTriggered.asStateFlow()

    private val _trackedStatusMsg = MutableStateFlow("Usage tracker running passively (Normal activity detected)")
    val trackedStatusMsg = _trackedStatusMsg.asStateFlow()

    private var lastScrollTime = 0L
    private var scrollVelocitySumValue = 0f
    private var scrollVelocitySamples = 0
    private var isSimulatingActive = false

    // ==========================================
// Active Intervention State
// ==========================================

    private val _activeChallengeState = MutableStateFlow<ChallengeState>(ChallengeState.Idle)
    val activeChallengeState = _activeChallengeState.asStateFlow()

    private val _currentChallengeType = MutableStateFlow("Breathing")
    val currentChallengeType = _currentChallengeType.asStateFlow()

    // ==========================================
// Methods
// ==========================================

    fun updateSettings(tone: String, frequency: String, monitored: String, goal: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateGoalsAndSettings(tone, frequency, monitored, goal)
        }
    }

    // Triggered when a user completes a challenge from the popup/overlay
    fun logChallengeCompleted(type: String, title: String, text: String, points: Int, notes: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            repository.completeChallenge(type, title, text, points, notes)
            // Reset active challenge screen state
            _activeChallengeState.value = ChallengeState.Idle
            resetDoomscrollTracker()
        }
    }

    fun dismissIntervention() {
        _activeChallengeState.value = ChallengeState.Idle
        _isDoomscrollWarningTriggered.value = false
        resetDoomscrollTracker()
    }

    // Fetch dynamic content from Gemini or fallbacks
    fun loadChallenge(type: String) {
        _currentChallengeType.value = type
        _activeChallengeState.value = ChallengeState.Loading
        viewModelScope.launch {
            val pref = userPreferences.value
            val tone = pref.interventionTone
            val content = GeminiClient.generateIntervention(tone, type)
            _activeChallengeState.value = ChallengeState.Success(content, type)
        }
    }

    // Doomscroll simulator event hooks
    // Triggers when user scrolls our simulator list. We calculate velocity and continuous pattern
    fun onUserScrollPerformed(velocity: Float) {
        val now = System.currentTimeMillis()
        if (lastScrollTime == 0L) {
            lastScrollTime = now
            return
        }

        val timeDiff = now - lastScrollTime
        lastScrollTime = now

        if (timeDiff in 1..250) {
            // User and continuous scrolling! Increase intensity
            scrollVelocitySumValue += velocity
            scrollVelocitySamples++
            
            val avgVelocity = scrollVelocitySumValue / scrollVelocitySamples
            
            // Build up doomscroll patterns based on velocity and sample rate
            var intensity = _doomscrollIntensity.value + (velocity / 40f) + 1.2f
            if (intensity > 100f) intensity = 100f
            _doomscrollIntensity.value = intensity

            if (intensity > 35f && intensity <= 70f) {
                _trackedStatusMsg.value = "Warn: Continuous scrolling detected inside tracked app."
            } else if (intensity > 70f) {
                _trackedStatusMsg.value = "CRITICAL: Extreme scroll velocity & dwell time detected! Doomscroll loop active."
                if (!_isDoomscrollWarningTriggered.value) {
                    // Trigger intervention instantly!
                    _isDoomscrollWarningTriggered.value = true
                    // Select a challenge dynamically
                    val randomChallengeType = listOf("Breathing", "Stretch", "Hydration", "Gratitude", "Focus").random()
                    loadChallenge(randomChallengeType)
                }
            }
        } else {
            // Stagnant scroll interval: cool down slightly
            scrollVelocitySumValue = 0f
            scrollVelocitySamples = 0
            coolDownScrollIntensity()
        }
    }

    fun simulateActiveSocialUsage(appName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.simulateDoomscrollStats(appName, 5) // simulate +5 mins of screen time in dashboard
        }
    }

    private fun coolDownScrollIntensity() {
        viewModelScope.launch {
            while (_doomscrollIntensity.value > 0f) {
                delay(300)
                var nextVal = _doomscrollIntensity.value - 3.5f
                if (nextVal < 0f) nextVal = 0f
                _doomscrollIntensity.value = nextVal
                if (nextVal == 0f) {
                    _trackedStatusMsg.value = "Usage tracker running passively (Normal activity detected)"
                }
            }
        }
    }

    private fun resetDoomscrollTracker() {
        _doomscrollIntensity.value = 0f
        _isDoomscrollWarningTriggered.value = false
        _trackedStatusMsg.value = "Usage tracker running passively (Normal activity detected)"
        lastScrollTime = 0L
        scrollVelocitySumValue = 0f
        scrollVelocitySamples = 0
    }
}

// ==========================================
// FocusScoreMetrics Data Class
// ==========================================

data class FocusScoreMetrics(
    val focusScore: Int = 50,
    val totalScreenTimeMin: Int = 0,
    val reclaimedHours: Float = 0f,
    val xpPoints: Int = 0,
    val completedTodayCount: Int = 0
)
