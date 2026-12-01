package com.hajr.quranacademy

import android.os.Bundle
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
        val container = (application as QuranAcademyApp).container

        setContent {
            val dark by remember { container.progressStore.darkTheme }.collectAsState(initial = false)
            QuranAcademyTheme(darkTheme = dark) {
                QuranAcademyRoot(container = container)
            }
        }
    }
}
