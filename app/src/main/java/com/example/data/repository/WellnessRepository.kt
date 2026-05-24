package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WellnessRepository(private val database: WellnessDatabase) {

    private val userPrefsDao = database.userPreferencesDao()
    private val challengeLogDao = database.challengeLogDao()
    private val appUsageDao = database.appUsageDao()
    private val questDao = database.questDao()

    val userPreferencesFlow: Flow<UserPreferences?> = userPrefsDao.getUserPreferencesFlow()
    val allChallengeLogsFlow: Flow<List<ChallengeLog>> = challengeLogDao.getAllLogsFlow()
    val allQuestsFlow: Flow<List<Quest>> = questDao.getAllQuestsFlow()

    fun getUsageForDateFlow(date: String): Flow<List<AppUsage>> {
        return appUsageDao.getUsageForDateFlow(date)
    }

    suspend fun initializeDatabase() {
        // 1. Initialize user preference if none exists
        val currentPrefs = userPrefsDao.getUserPreferences()
        if (currentPrefs == null) {
            val initialPrefs = UserPreferences(
                id = 1,
                interventionTone = "Gentle",
                notificationFrequency = "Medium",
                monitoredApps = "Instagram,Twitter/X,YouTube Shorts",
                dailyFocusGoalMinutes = 45,
                streakCount = 3, // Mock a 3 day streak on first launch to make it feel encouraging!
                lastActiveDate = System.currentTimeMillis() - 86400000L, // yesterday
                totalPoints = 120,
                reclaimedMinutes = 40
            )
            userPrefsDao.insertOrUpdate(initialPrefs)
        }

        // 2. Initialize quests if they are empty
        val existingQuests = questDao.getAllQuestsFlow().firstOrNull() ?: emptyList()
        if (existingQuests.isEmpty()) {
            val defaultQuests = listOf(
                Quest("q_breath_1", "First Breath", "Complete 1 breathing reset challenge", "Breathing", 1, 0, 50),
                Quest("q_breath_5", "Mindful Master", "Complete 5 breathing reset challenges", "Breathing", 5, 0, 150),
                Quest("q_stretch_3", "Elastic Mind & Body", "Complete 3 stretch sessions", "Stretch", 3, 0, 100),
                Quest("q_hydrate_4", "Hydration Hero", "Acknowledge 4 hydration breaks", "Hydration", 4, 0, 80),
                Quest("q_gratitude_3", "Heart of Gratitude", "Complete 3 gratitude prompts", "Gratitude", 3, 0, 120),
                Quest("q_reclaim_60", "Doom Destroyer", "Accumulate 60 reclaimed minutes", "Total", 60, 0, 200)
            )
            questDao.insertQuests(defaultQuests)
        }

        // 3. Initialize mock screen times for the current date and past dates (to show in dashboard chart!)
        val today = getCurrentDateString()
        val todayUsage = appUsageDao.getUsageForDate(today)
        if (todayUsage.isEmpty()) {
            // Generate some cool data points for the past 5 days, so the chart looks fully featured out of the box!
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val time = System.currentTimeMillis()
            val apps = listOf("Instagram", "Twitter/X", "YouTube Shorts")

            for (dayOffset in 4 downTo 1) {
                val dateStr = sdf.format(Date(time - dayOffset * 24 * 60 * 60 * 1000L))
                val appUsages = listMockUsagesForApps(apps, dateStr, dayOffset)
                appUsageDao.insertAll(appUsages)
            }

            // Also insert initial mock today usage
            val todayUsages = listOf(
                AppUsage(appName = "Instagram", dateString = today, usageMinutes = 42),
                AppUsage(appName = "Twitter/X", dateString = today, usageMinutes = 18),
                AppUsage(appName = "YouTube Shorts", dateString = today, usageMinutes = 30)
            )
            appUsageDao.insertAll(todayUsages)
        }
    }

    private fun listMockUsagesForApps(apps: List<String>, dateStr: String, offset: Int): List<AppUsage> {
        // Vary mock usage minutes based on offset to look natural
        val multipliers = listOf(1.5, 0.8, 1.2, 1.0, 1.4)
        val m = multipliers.getOrElse(offset) { 1.0 }
        return listOf(
            AppUsage(appName = "Instagram", dateString = dateStr, usageMinutes = (35 * m).toInt()),
            AppUsage(appName = "Twitter/X", dateString = dateStr, usageMinutes = (25 * m).toInt()),
            AppUsage(appName = "YouTube Shorts", dateString = dateStr, usageMinutes = (40 * m).toInt())
        )
    }

    suspend fun savePreferences(preferences: UserPreferences) {
        userPrefsDao.insertOrUpdate(preferences)
    }

    suspend fun updateGoalsAndSettings(tone: String, freq: String, monitored: String, goal: Int) {
        val current = userPrefsDao.getUserPreferences() ?: UserPreferences()
        val updated = current.copy(
            interventionTone = tone,
            notificationFrequency = freq,
            monitoredApps = monitored,
            dailyFocusGoalMinutes = goal
        )
        userPrefsDao.insertOrUpdate(updated)
    }

    suspend fun completeChallenge(
        challengeType: String,
        title: String,
        text: String,
        points: Int,
        userNotes: String = ""
    ) {
        // 1. Insert log
        val log = ChallengeLog(
            challengeType = challengeType,
            challengeTitle = title,
            challengeText = text,
            pointsEarned = points,
            userNotes = userNotes
        )
        challengeLogDao.insertLog(log)

        // 2. Add points to user account
        userPrefsDao.addPoints(points)

        // 3. Add reclaimed minutes (say, completing a challenge reclaims 10 minutes of focus!)
        val reclaimedAmt = when (challengeType.lowercase()) {
            "breathing" -> 5
            "stretch" -> 8
            "gratitude" -> 10
            "focus" -> 15
            else -> 5
        }
        userPrefsDao.addReclaimedMinutes(reclaimedAmt)

        // 4. Update quests matching this challengeType
        val quests = questDao.getAllQuestsFlow().firstOrNull() ?: emptyList()
        for (q in quests) {
            if (q.type.lowercase() == challengeType.lowercase() && !q.isCompleted) {
                val newCount = q.currentCount + 1
                val isNowCompleted = newCount >= q.targetCount
                questDao.updateQuestProgress(q.id, newCount, isNowCompleted)
                if (isNowCompleted) {
                    userPrefsDao.addPoints(q.pointsReward)
                }
            }
        }

        // Also update the general reclaimed minutes quest ("q_reclaim_60")
        val currentPrefs = userPrefsDao.getUserPreferences()
        val totalReclaimed = currentPrefs?.reclaimedMinutes ?: 0
        val totalQuest = quests.find { it.id == "q_reclaim_60" }
        if (totalQuest != null && !totalQuest.isCompleted) {
            val isNowCompleted = totalReclaimed >= totalQuest.targetCount
            questDao.updateQuestProgress(
                id = "q_reclaim_60",
                count = if (totalReclaimed > totalQuest.targetCount) totalQuest.targetCount else totalReclaimed,
                completed = isNowCompleted
            )
            if (isNowCompleted) {
                userPrefsDao.addPoints(totalQuest.pointsReward)
            }
        }

        // 5. Update streaks
        checkAndUpdateStreak()
    }

    suspend fun simulateDoomscrollStats(appName: String, addedMinutes: Int) {
        val today = getCurrentDateString()
        appUsageDao.addUsageMinutes(appName, today, addedMinutes)
    }

    suspend fun checkAndUpdateStreak() {
        val prefs = userPrefsDao.getUserPreferences() ?: return
        val now = System.currentTimeMillis()
        val lastActive = prefs.lastActiveDate

        val oneDayMs = 24 * 60 * 60 * 1000L
        val todayStart = getStartOfDayTimestamp(now)
        val lastActiveStart = getStartOfDayTimestamp(lastActive)

        val diffDays = ((todayStart - lastActiveStart) / oneDayMs).toInt()

        if (diffDays == 1) {
            // Consecutive day! Increment streak and update active date
            val newStreak = prefs.streakCount + 1
            userPrefsDao.updateStreak(newStreak, now)
        } else if (diffDays > 1) {
            // Streak broken! Reset to 1
            userPrefsDao.updateStreak(1, now)
        } else if (diffDays == 0 && prefs.streakCount == 0) {
            // First activity ever or today starting fresh
            userPrefsDao.updateStreak(1, now)
        } else {
            // Already active today, just update timestamp to now for safety
            userPrefsDao.insertOrUpdate(prefs.copy(lastActiveDate = now))
        }
    }

    fun getCurrentDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun getStartOfDayTimestamp(timestamp: Long): Long {
        val date = Date(timestamp)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = sdf.format(date)
        return sdf.parse(dateStr)?.time ?: timestamp
    }
}
