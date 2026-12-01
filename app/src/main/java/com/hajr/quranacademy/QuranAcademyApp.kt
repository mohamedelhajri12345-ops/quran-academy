package com.hajr.quranacademy

import android.app.Application
import android.util.Log
import com.hajr.quranacademy.data.AppContainer

class QuranAcademyApp : Application() {

    lateinit var container: AppContainer
        private set

    /** Null when start-up failed; MainActivity then shows the crash screen instead of a white window. */
    var startupError: Throwable? = null
        private set

    override fun onCreate() {
        super.onCreate()
        CrashReporter.install(this)
        try {
            container = AppContainer(this)
        } catch (error: Throwable) {
            startupError = error
            Log.e("QuranAcademy", "startup failed", error)
        }
    }
}
