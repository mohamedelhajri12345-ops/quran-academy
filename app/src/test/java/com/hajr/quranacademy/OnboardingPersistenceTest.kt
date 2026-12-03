package com.hajr.quranacademy

import androidx.test.core.app.ApplicationProvider
import com.hajr.quranacademy.data.local.ProgressStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Regression guard for the first-run flow: saving onboarding must make the profile
 * report onboarded = true, otherwise the app can never leave the onboarding screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class OnboardingPersistenceTest {

    @Test
    fun savedOnboarding_isVisibleInProfile() = runBlocking {
        val store = ProgressStore(ApplicationProvider.getApplicationContext())
        store.saveOnboarding(
            ageGroup = "طفل: 8–12 سنة",
            readingLevel = "معرفة الحروف",
            goals = listOf("تعلم القراءة من الصفر"),
            methods = listOf("التعلم بالصوت"),
            dailyMinutes = 15
        )
        val profile = store.profile.first()
        assertTrue("profile must report a completed onboarding", profile.onboarded)
        assertEquals(15, profile.dailyMinutes)
        assertEquals("طفل: 8–12 سنة", profile.ageGroup)
        assertEquals(listOf("تعلم القراءة من الصفر"), profile.goals)
    }
}
