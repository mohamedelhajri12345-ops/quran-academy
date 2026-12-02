package com.hajr.quranacademy

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.hajr.quranacademy.ui.QuranAcademyRoot
import com.hajr.quranacademy.ui.theme.QuranAcademyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as? QuranAcademyApp
        val container = app?.let { runCatching { it.container }.getOrNull() }
            ?: runCatching { com.hajr.quranacademy.data.AppContainer(applicationContext) }.getOrNull()

        if (container == null) {
            showCrashScreen(app?.startupError)
            return
        }

        try {
            setContent {
                val dark by remember { container.progressStore.darkTheme }.collectAsState(initial = false)
                QuranAcademyTheme(darkTheme = dark) {
                    QuranAcademyRoot(container = container)
                }
            }
        } catch (error: Throwable) {
            Log.e("QuranAcademy", "composition failed", error)
            showCrashScreen(error)
        }
    }

    private fun showCrashScreen(error: Throwable?) {
        if (error != null) {
            runCatching {
                java.io.File(filesDir, "last_crash.txt").writeText(
                    "Quran Academy — startup crash\n" +
                        "Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}\n" +
                        "Android: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})\n\n" +
                        error.stackTraceToString()
                )
            }
        }
        startActivity(Intent(this, CrashActivity::class.java))
        finish()
    }
}
