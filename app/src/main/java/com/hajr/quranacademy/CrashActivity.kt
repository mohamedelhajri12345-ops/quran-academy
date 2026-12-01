package com.hajr.quranacademy

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Minimal, dependency-free screen that shows the captured crash so the user can
 * report it precisely instead of facing a blank white screen.
 */
class CrashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val report = CrashReporter.read(this).ifBlank { "لم يُسجَّل أي خطأ بعد." }

        val title = TextView(this).apply {
            text = "تعذّر تشغيل التطبيق"
            textSize = 20f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#075B46"))
            gravity = Gravity.CENTER
        }

        val body = TextView(this).apply {
            text = report
            textSize = 11f
            setTextColor(Color.parseColor("#142C3C"))
            setTextIsSelectable(true)
            typeface = Typeface.MONOSPACE
        }

        val copy = Button(this).apply {
            text = "نسخ التقرير"
            setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("crash", report))
                Toast.makeText(this@CrashActivity, "تم النسخ", Toast.LENGTH_SHORT).show()
            }
        }

        val scroll = ScrollView(this).apply { addView(body) }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
            setBackgroundColor(Color.parseColor("#F7F3E9"))
            addView(title, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            addView(scroll, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
            addView(copy, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        }

        setContentView(root)
    }
}
