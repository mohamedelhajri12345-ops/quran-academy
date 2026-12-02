package com.hajr.quranacademy.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Ayah(
    @SerialName("n") val number: Int,
    @SerialName("text") val text: String
)

@Serializable
data class Surah(
    val number: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val ayahCount: Int,
    val ayahs: List<Ayah>
) {
    val isMakki: Boolean get() = revelationType.equals("Meccan", ignoreCase = true)
}

@Serializable
data class Quran(
    val source: String,
    val ayahTotal: Int,
    val surahs: List<Surah>
)

@Serializable
data class Example(
    val text: String,
    val note: String
)

@Serializable
data class QuranRef(
    val surah: Int,
    val ayah: Int,
    val note: String = ""
)

@Serializable
data class Exercise(
    val prompt: String,
    val options: List<String> = emptyList(),
    val answer: Int = 0,
    val explain: String = ""
)

@Serializable
data class Lesson(
    val id: String,
    val order: Int,
    val title: String,
    val summary: String,
    val explanation: List<String> = emptyList(),
    val examples: List<Example> = emptyList(),
    val quranRefs: List<QuranRef> = emptyList(),
    val exercises: List<Exercise> = emptyList()
)

enum class LessonTrack { READING, TAJWEED }

@Serializable
data class Reciter(
    val id: String,
    val name: String,
    val folder: String
)

data class LessonProgress(
    val lessonId: String,
    val completed: Boolean = false,
    val bestScore: Int = 0,
    val completedAt: Long = 0L
)

data class MemorizedAyah(
    val surah: Int,
    val ayah: Int,
    val memorizedAt: Long,
    val needsRevision: Boolean = false
)

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val dailyGoalAyahs: Int = 5,
    val streak: Int = 0,
    val lastActiveDay: String = "",
    // Personalisation collected during onboarding (Part 3 of the 2.0 specification).
    val ageGroup: String = "",
    val readingLevel: String = "",
    val goals: List<String> = emptyList(),
    val methods: List<String> = emptyList(),
    val dailyMinutes: Int = 10,
    val onboarded: Boolean = false
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)
