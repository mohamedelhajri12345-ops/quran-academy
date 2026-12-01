package com.hajr.quranacademy

import android.app.Application
import com.hajr.quranacademy.data.AppContainer

class QuranAcademyApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
