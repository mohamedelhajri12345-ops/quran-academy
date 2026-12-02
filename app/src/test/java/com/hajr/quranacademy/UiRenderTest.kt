package com.hajr.quranacademy

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Renders the real home screen on a JVM Android runtime and checks that Arabic
 * navigation is actually on screen, which is exactly what used to come up blank.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UiRenderTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreen_rendersArabicNavigationAndCards() {
        compose.waitForIdle()
        compose.onNodeWithText("الرئيسية").assertIsDisplayed()
        // The word appears twice (navigation tab and quick access card): both must exist.
        compose.onAllNodesWithText("المصحف").assertCountEquals(2)
        compose.onNodeWithText("متابعة التعلم").assertIsDisplayed()
    }
}
