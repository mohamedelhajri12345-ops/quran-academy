package com.hajr.quranacademy

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import com.hajr.quranacademy.ui.OnboardingGate
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Walks through every bottom navigation destination. A screen that throws during
 * composition fails this test instead of showing a blank page on the phone.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class NavigationTest {
    @Before
    fun skipOnboarding() {
        OnboardingGate.forceCompleted = true
    }

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun openTab(label: String) {
        compose.waitForIdle()
        // Index 0 is always the bottom navigation item.
        compose.onAllNodesWithText(label)[0].performClick()
        compose.waitForIdle()
    }

    @Test
    fun everyTab_opensWithoutCrash() {
        openTab("الأكاديمية")
        compose.onAllNodesWithText("الأكاديمية").assertCountEquals(2)

        openTab("المصحف")
        compose.onAllNodesWithText("المصحف").assertCountEquals(2)

        openTab("تعلمي")
        compose.onAllNodesWithText("تعلمي").assertCountEquals(2)

        openTab("حسابي")
        compose.onAllNodesWithText("الملف الشخصي").assertCountEquals(1)

        openTab("الرئيسية")
        compose.onAllNodesWithText("الرئيسية").assertCountEquals(1)
    }
}
