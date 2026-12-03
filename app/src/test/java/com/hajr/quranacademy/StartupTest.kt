package com.hajr.quranacademy

import androidx.test.core.app.ActivityScenario
import com.hajr.quranacademy.ui.OnboardingGate
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Launches the real MainActivity on a JVM Android runtime to catch startup crashes
 * before shipping a build. No emulator required.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class StartupTest {
    @Before
    fun skipOnboarding() {
        OnboardingGate.forceCompleted = true
    }

    @Test
    fun mainActivity_starts_withoutCrash() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assert(!activity.isFinishing) { "Activity finished during startup" }
            }
        }
    }
}
