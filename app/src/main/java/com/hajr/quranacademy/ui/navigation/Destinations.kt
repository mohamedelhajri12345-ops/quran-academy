package com.hajr.quranacademy.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Tab(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Tab("home", "الرئيسية", Icons.Outlined.Home)
    data object Academy : Tab("academy", "الأكاديمية", Icons.Outlined.School)
    data object Mushaf : Tab("mushaf", "المصحف", Icons.Outlined.MenuBook)
    data object Learning : Tab("learning", "تعلمي", Icons.Outlined.AutoStories)
    data object Account : Tab("account", "حسابي", Icons.Outlined.AccountCircle)

    companion object {
        val items = listOf(Home, Academy, Mushaf, Learning, Account)
    }
}

/** Routes that are pushed on top of the tabs. */
object Routes {
    const val LESSON = "lesson/{track}/{lessonId}"
    const val READER = "reader/{surah}?ayah={ayah}"
    const val LISTENING = "listening"
    const val MEMORIZATION = "memorization"
    const val LAB = "lab"
    const val WRITING_LAB = "lab/writing"
    const val DICTATION = "lab/dictation"
    const val COMPLETE_VERSE = "lab/complete"
    const val WORD_ORDER = "lab/order"
    const val RECITATION = "lab/recitation"
    const val QUIZ = "quiz/{track}"
    const val UNDERSTANDING = "understanding"
    const val AUTH = "auth"

    fun lesson(track: String, id: String) = "lesson/$track/$id"
    fun reader(surah: Int, ayah: Int = 1) = "reader/$surah?ayah=$ayah"
    fun quiz(track: String) = "quiz/$track"
}
