package com.hajr.quranacademy

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import org.junit.Assert.assertTrue
import org.junit.Rule
import com.hajr.quranacademy.ui.OnboardingGate
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Renders the real home screen on a JVM Android runtime and checks that the Arabic
 * 2.0 home content is actually composed (existence, not pixel visibility, so the test
 * does not depend on the Robolectric window size).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UiRenderTest {
    @Before
    fun skipOnboarding() {
        OnboardingGate.forceCompleted = true
    }

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreen_rendersArabicNavigationAndCards() {
        compose.waitForIdle()
        val expected = listOf(
            "الرئيسية",
            "المصحف",
            "هدف اليوم",
            "المسارات التعليمية",
            "متابعة التعلم"
        )
        val missing = expected.filter { label ->
            compose.onAllNodesWithText(label, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
        }
        assertTrue("Missing Arabic home content: $missing", missing.isEmpty())
    }
}
