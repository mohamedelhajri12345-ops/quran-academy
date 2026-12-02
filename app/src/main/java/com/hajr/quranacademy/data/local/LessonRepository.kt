package com.hajr.quranacademy.data.local

import android.content.Context
import com.hajr.quranacademy.data.model.Lesson
import com.hajr.quranacademy.data.model.LessonTrack
import kotlinx.serialization.json.Json

class LessonRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    val readingLessons: List<Lesson> by lazy { load("lessons/reading_lessons.json") }
    val tajweedLessons: List<Lesson> by lazy { load("lessons/tajweed_lessons.json") }

    private fun load(path: String): List<Lesson> =
        runCatching {
            context.assets.open(path).bufferedReader().use { reader ->
                json.decodeFromString<List<Lesson>>(reader.readText())
            }.sortedBy { it.order }
        }.getOrElse { error ->
            android.util.Log.e("LessonRepository", "Failed to load $path", error)
            emptyList()
        }

    fun lessons(track: LessonTrack): List<Lesson> =
        if (track == LessonTrack.READING) readingLessons else tajweedLessons

    fun lesson(track: LessonTrack, id: String): Lesson? = lessons(track).firstOrNull { it.id == id }

    fun nextLesson(track: LessonTrack, completedIds: Set<String>): Lesson? =
        lessons(track).firstOrNull { it.id !in completedIds }
}
