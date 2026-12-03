package com.hajr.quranacademy.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hajr.quranacademy.data.model.LessonProgress
import com.hajr.quranacademy.data.model.MemorizedAyah
import com.hajr.quranacademy.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "quran_academy")

/**
 * Local, offline-first progress store. Every value is written through DataStore,
 * so progress survives app restarts and never depends on network availability.
 * When Supabase is configured, ProgressSync mirrors these values to the server.
 */
class ProgressStore(private val context: Context) {

    private object Keys {
        val NAME = stringPreferencesKey("profile_name")
        val EMAIL = stringPreferencesKey("profile_email")
        val AGE_GROUP = stringPreferencesKey("profile_age_group")
        val READING_LEVEL = stringPreferencesKey("profile_reading_level")
        val GOALS = stringSetPreferencesKey("profile_goals")
        val METHODS = stringSetPreferencesKey("profile_methods")
        val DAILY_MINUTES = intPreferencesKey("profile_daily_minutes")
        val ONBOARDED = booleanPreferencesKey("profile_onboarded")
        val GOAL = intPreferencesKey("daily_goal")
        val STREAK = intPreferencesKey("streak")
        val LAST_DAY = stringPreferencesKey("last_active_day")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val LAST_RECITER = stringPreferencesKey("last_reciter")
        val SPEED = intPreferencesKey("playback_speed_percent")
        val DARK = booleanPreferencesKey("dark_theme")
    }

    val profile: Flow<UserProfile> = context.dataStore.data.map { p ->
        UserProfile(
            name = p[Keys.NAME] ?: "",
            email = p[Keys.EMAIL] ?: "",
            dailyGoalAyahs = p[Keys.GOAL] ?: 5,
            streak = p[Keys.STREAK] ?: 0,
            lastActiveDay = p[Keys.LAST_DAY] ?: "",
            ageGroup = p[Keys.AGE_GROUP] ?: "",
            readingLevel = p[Keys.READING_LEVEL] ?: "",
            goals = (p[Keys.GOALS] ?: emptySet()).toList(),
            methods = (p[Keys.METHODS] ?: emptySet()).toList(),
            dailyMinutes = p[Keys.DAILY_MINUTES] ?: 10,
            onboarded = p[Keys.ONBOARDED] ?: false
        )
    }

    suspend fun saveProfile(name: String, email: String) {
        context.dataStore.edit { it[Keys.NAME] = name; it[Keys.EMAIL] = email }
    }

    suspend fun setDailyGoal(ayahs: Int) {
        context.dataStore.edit { it[Keys.GOAL] = ayahs.coerceIn(1, 50) }
    }

    /** Records one active day and advances the streak when the previous day was yesterday. */
    suspend fun markActiveToday() {
        val today = LocalDate.now().toString()
        context.dataStore.edit { p ->
            val last = p[Keys.LAST_DAY]
            if (last != today) {
                val streak = p[Keys.STREAK] ?: 0
                val continues = last == LocalDate.now().minusDays(1).toString()
                p[Keys.STREAK] = if (continues) streak + 1 else 1
                p[Keys.LAST_DAY] = today
            }
        }
    }

    // ---- lessons ----

    fun lessonProgress(trackId: String): Flow<Map<String, LessonProgress>> =
        context.dataStore.data.map { p ->
            p.asMap().keys
                .filter { it.name.startsWith("lesson_$trackId") }
                .mapNotNull { key ->
                    val id = key.name.removePrefix("lesson_${trackId}_")
                    if (id.isEmpty()) null
                    else LessonProgress(
                        lessonId = id,
                        completed = p[booleanPreferencesKey("lesson_${trackId}_$id")] ?: false,
                        bestScore = p[intPreferencesKey("score_${trackId}_$id")] ?: 0
                    )
                }.associateBy { it.lessonId }
        }

    suspend fun completeLesson(trackId: String, lessonId: String, score: Int) {
        context.dataStore.edit { p ->
            p[booleanPreferencesKey("lesson_${trackId}_$lessonId")] = true
            val key = intPreferencesKey("score_${trackId}_$lessonId")
            p[key] = maxOf(p[key] ?: 0, score)
        }
    }

    // ---- memorisation ----

    fun memorized(): Flow<Set<Pair<Int, Int>>> = context.dataStore.data.map { p ->
        p.asMap().keys
            .filter { it.name.startsWith("mem_") }
            .mapNotNull { key ->
                val parts = key.name.removePrefix("mem_").split("_")
                val s = parts.getOrNull(0)?.toIntOrNull()
                val a = parts.getOrNull(1)?.toIntOrNull()
                if (s != null && a != null) s to a else null
            }.toSet()
    }

    suspend fun setMemorized(surah: Int, ayah: Int, memorized: Boolean) {
        context.dataStore.edit { p ->
            p[booleanPreferencesKey("mem_${surah}_$ayah")] = memorized
        }
    }

    suspend fun setRevision(surah: Int, ayah: Int, needsRevision: Boolean) {
        context.dataStore.edit { p ->
            p[booleanPreferencesKey("rev_${surah}_$ayah")] = needsRevision
        }
    }

    fun revisionList(): Flow<Set<Pair<Int, Int>>> = context.dataStore.data.map { p ->
        p.asMap().keys
            .filter { it.name.startsWith("rev_") }
            .mapNotNull { key ->
                val parts = key.name.removePrefix("rev_").split("_")
                val s = parts.getOrNull(0)?.toIntOrNull()
                val a = parts.getOrNull(1)?.toIntOrNull()
                if (s != null && a != null) s to a else null
            }.toSet()
    }

    // ---- playback position ----

    suspend fun savePlaybackPosition(surah: Int, ayah: Int) {
        context.dataStore.edit { it[Keys.LAST_SURAH] = surah; it[Keys.LAST_AYAH] = ayah }
    }

    val playbackPosition: Flow<Pair<Int, Int>> = context.dataStore.data.map { p ->
        (p[Keys.LAST_SURAH] ?: 1) to (p[Keys.LAST_AYAH] ?: 1)
    }

    suspend fun saveReciter(id: String) { context.dataStore.edit { it[Keys.LAST_RECITER] = id } }
    val reciter: Flow<String> = context.dataStore.data.map { it[Keys.LAST_RECITER] ?: "ar.alafasy" }

    suspend fun setPlaybackSpeed(percent: Int) {
        context.dataStore.edit { it[Keys.SPEED] = percent.coerceIn(50, 150) }
    }
    val playbackSpeed: Flow<Int> = context.dataStore.data.map { it[Keys.SPEED] ?: 100 }

    suspend fun setDarkTheme(enabled: Boolean) { context.dataStore.edit { it[Keys.DARK] = enabled } }
    val darkTheme: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK] ?: false }

    // ---- quiz history ----

    suspend fun recordQuiz(quizId: String, score: Int, total: Int) {
        context.dataStore.edit { p ->
            p[intPreferencesKey("quiz_${quizId}_score")] = score
            p[intPreferencesKey("quiz_${quizId}_total")] = total
            p[longPreferencesKey("quiz_${quizId}_at")] = System.currentTimeMillis()
        }
    }

    /** Persists the onboarding answers and marks the learner as configured. */
    suspend fun saveOnboarding(
        ageGroup: String,
        readingLevel: String,
        goals: List<String>,
        methods: List<String>,
        dailyMinutes: Int
    ) {
        context.dataStore.edit { p ->
            p[Keys.AGE_GROUP] = ageGroup
            p[Keys.READING_LEVEL] = readingLevel
            p[Keys.GOALS] = goals.toSet()
            p[Keys.METHODS] = methods.toSet()
            p[Keys.DAILY_MINUTES] = dailyMinutes
            p[Keys.ONBOARDED] = true
        }
    }
}
