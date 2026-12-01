package com.hajr.quranacademy.data

import android.content.Context
import com.hajr.quranacademy.audio.QuranPlayer
import com.hajr.quranacademy.data.local.LessonRepository
import com.hajr.quranacademy.data.local.ProgressStore
import com.hajr.quranacademy.data.local.QuranRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Simple manual dependency container. One instance lives in the Application class,
 * so every screen shares the same Quran text, lessons and player.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val quranRepository = QuranRepository(appContext)
    val lessonRepository = LessonRepository(appContext)
    val progressStore = ProgressStore(appContext)

    val player: QuranPlayer by lazy { QuranPlayer(appContext, quranRepository.quran, scope) }

    init {
        scope.launch { progressStore.markActiveToday() }
    }
}
