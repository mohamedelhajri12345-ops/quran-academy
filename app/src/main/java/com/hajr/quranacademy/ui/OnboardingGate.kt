package com.hajr.quranacademy.ui

/**
 * Test seam: lets instrumentation-free JVM tests skip the first-run onboarding
 * without weakening the real first-launch experience for users.
 */
object OnboardingGate {
    @Volatile
    var forceCompleted: Boolean = false
}
