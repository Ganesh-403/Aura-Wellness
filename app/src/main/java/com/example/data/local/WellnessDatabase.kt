package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// Entities
// ==========================================

@Entity(tableName = "user_preferences")
data class UserPreferences(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "intervention_tone") val interventionTone: String = "Gentle", // Gentle, Energetic, Strict
    @ColumnInfo(name = "notification_frequency") val notificationFrequency: String = "Medium", // Low, Medium, High
    @ColumnInfo(name = "monitored_apps") val monitoredApps: String = "Instagram,Twitter/X,YouTube Shorts", // Comma-separated
    @ColumnInfo(name = "daily_focus_goal") val dailyFocusGoalMinutes: Int = 45,
    @ColumnInfo(name = "streak_count") val streakCount: Int = 0,
    @ColumnInfo(name = "last_active_date") val lastActiveDate: Long = 0L,
    @ColumnInfo(name = "total_points") val totalPoints: Int = 0,
    @ColumnInfo(name = "reclaimed_minutes") val reclaimedMinutes: Int = 0
)

@Entity(tableName = "challenge_logs")
data class ChallengeLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "challenge_type") val challengeType: String, // Breathing, Stretch, Hydration, Gratitude, Focus
    @ColumnInfo(name = "challenge_title") val challengeTitle: String,
    @ColumnInfo(name = "challenge_text") val challengeText: String,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "points_earned") val pointsEarned: Int = 20,
    @ColumnInfo(name = "user_notes") val userNotes: String = ""
)

@Entity(tableName = "app_usage")
data class AppUsage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "app_name") val appName: String,
    @ColumnInfo(name = "date_string") val dateString: String, // YYYY-MM-DD
    @ColumnInfo(name = "usage_minutes") val usageMinutes: Int
)

@Entity(tableName = "quests")
data class Quest(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "title") val title: String,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "type") val type: String, // Breathing, Stretch, Hydration, Gratitude, Total
    @ColumnInfo(name = "target_count") val targetCount: Int,
    @ColumnInfo(name = "current_count") val currentCount: Int,
    @ColumnInfo(name = "points_reward") val pointsReward: Int,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean = false
)

// ==========================================
// DAOs (Data Access Objects)
// ==========================================

@Dao
interface UserPreferencesDao {
    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    fun getUserPreferencesFlow(): Flow<UserPreferences?>

    @Query("SELECT * FROM user_preferences WHERE id = 1 LIMIT 1")
    suspend fun getUserPreferences(): UserPreferences?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(preferences: UserPreferences)

    @Query("UPDATE user_preferences SET streak_count = :streak, last_active_date = :lastActive WHERE id = 1")
    suspend fun updateStreak(streak: Int, lastActive: Long)

    @Query("UPDATE user_preferences SET total_points = total_points + :points WHERE id = 1")
    suspend fun addPoints(points: Int)

    @Query("UPDATE user_preferences SET reclaimed_minutes = reclaimed_minutes + :minutes WHERE id = 1")
    suspend fun addReclaimedMinutes(minutes: Int)
}

@Dao
interface ChallengeLogDao {
    @Query("SELECT * FROM challenge_logs ORDER BY timestamp DESC")
    fun getAllLogsFlow(): Flow<List<ChallengeLog>>

    @Query("SELECT * FROM challenge_logs ORDER BY timestamp DESC LIMIT 50")
    suspend fun getRecentLogs(): List<ChallengeLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ChallengeLog)

    @Query("SELECT COUNT(*) FROM challenge_logs WHERE challenge_type = :type")
    suspend fun getCountByType(type: String): Int
}

@Dao
interface AppUsageDao {
    @Query("SELECT * FROM app_usage WHERE date_string = :date")
    fun getUsageForDateFlow(date: String): Flow<List<AppUsage>>

    @Query("SELECT * FROM app_usage WHERE date_string = :date")
    suspend fun getUsageForDate(date: String): List<AppUsage>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(usages: List<AppUsage>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsage(usage: AppUsage)

    @Query("UPDATE app_usage SET usage_minutes = usage_minutes + :minutes WHERE app_name = :appName AND date_string = :date")
    suspend fun addUsageMinutes(appName: String, date: String, minutes: Int)
}

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests")
    fun getAllQuestsFlow(): Flow<List<Quest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<Quest>)

    @Query("UPDATE quests SET current_count = :count, is_completed = :completed WHERE id = :id")
    suspend fun updateQuestProgress(id: String, count: Int, completed: Boolean)

    @Query("SELECT * FROM quests WHERE id = :id")
    suspend fun getQuestById(id: String): Quest?
}

// ==========================================
// Database
// ==========================================

@Database(
    entities = [UserPreferences::class, ChallengeLog::class, AppUsage::class, Quest::class],
    version = 1,
    exportSchema = false
)
abstract class WellnessDatabase : RoomDatabase() {
    abstract fun userPreferencesDao(): UserPreferencesDao
    abstract fun challengeLogDao(): ChallengeLogDao
    abstract fun appUsageDao(): AppUsageDao
    abstract fun questDao(): QuestDao

    companion object {
        @Volatile
        private var INSTANCE: WellnessDatabase? = null

        fun getDatabase(context: android.content.Context): WellnessDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WellnessDatabase::class.java,
                    "wellness_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
