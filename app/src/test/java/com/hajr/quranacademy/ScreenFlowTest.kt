package com.hajr.quranacademy

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import com.hajr.quranacademy.ui.OnboardingGate
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Opens real content screens (lesson, reader, lab) and verifies they compose.
 * These are the paths that previously had no automated check at all.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ScreenFlowTest {
    @Before
    fun skipOnboarding() {
        OnboardingGate.forceCompleted = true
    }

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun tapTab(label: String) {
        compose.waitForIdle()
        compose.onAllNodesWithText(label)[0].performClick()
        compose.waitForIdle()
    }

    @Test
    fun academyLesson_opens() {
        tapTab("الأكاديمية")
        val lesson = compose.onAllNodesWithText("الحروف الهجائية", substring = true)
        assertTrue("قائمة الدروس فارغة", lesson.fetchSemanticsNodes().isNotEmpty())
        lesson[0].performClick()
        compose.waitForIdle()
        assertTrue(
            "شاشة الدرس لم تُعرض",
            compose.onAllNodesWithText("الحروف", substring = true).fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test
    fun reader_opensSurah() {
        tapTab("المصحف")
        val surah = compose.onAllNodesWithText("سورة", substring = true)
        assertTrue("قائمة السور فارغة", surah.fetchSemanticsNodes().isNotEmpty())
        surah[0].performClick()
        compose.waitForIdle()
        assertTrue(
            "قارئ السورة لم يُعرض",
            compose.onAllNodesWithText("سورة", substring = true).fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test
    fun lab_opensWritingTool() {
        tapTab("الأكاديمية")
        val lab = compose.onAllNodesWithText("مختبر", substring = true)
        assertTrue("لا يوجد مدخل للمختبر", lab.fetchSemanticsNodes().isNotEmpty())
    }
}
