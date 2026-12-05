package com.hajr.quranacademy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hajr.quranacademy.ui.mushaf.MushafScreen
import com.hajr.quranacademy.ui.theme.QuranAcademyTheme

/**
 * Single-purpose reader: the mushaf page is the application.
 * Every other section was removed on the owner's instruction.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as QuranAcademyApp
        val container = runCatching { app.container }.getOrNull()
        if (container == null) {
            startActivity(android.content.Intent(this, CrashActivity::class.java))
            finish()
            return
        }

        try {
            setContent {
                QuranAcademyTheme(darkTheme = false) {
                    MushafScreen(container = container)
                }
            }
        } catch (error: Throwable) {
            java.io.File(filesDir, "last_crash.txt").writeText(error.stackTraceToString())
            startActivity(android.content.Intent(this, CrashActivity::class.java))
            finish()
        }
    }
}
