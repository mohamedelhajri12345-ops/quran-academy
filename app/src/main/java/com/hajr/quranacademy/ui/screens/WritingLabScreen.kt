package com.hajr.quranacademy.ui.screens

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.hajr.quranacademy.data.AppContainer
import com.hajr.quranacademy.ui.components.QuranText
import com.hajr.quranacademy.ui.components.RoundedCard
import com.hajr.quranacademy.ui.theme.Emerald
import com.hajr.quranacademy.ui.theme.Gold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private data class Stroke(val points: List<Offset>, val color: Color, val width: Float)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingLabScreen(container: AppContainer, navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val modes = listOf("تتبع الحروف", "كتابة الكلمات", "كتابة الآيات من الذاكرة")
    var mode by remember { mutableStateOf(0) }
    var penColor by remember { mutableStateOf(Emerald) }
    var penWidth by remember { mutableStateOf(6f) }
    val strokes = remember { mutableStateListOf<Stroke>() }
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var status by remember { mutableStateOf("") }

    val reference = when (mode) {
        0 -> "بِسْمِ"
        1 -> "ٱلْحَمْدُ لِلَّهِ"
        else -> container.quranRepository.ayahText(112, 1)
    }
    val traceAlpha = when (mode) { 0 -> 0.55f; 1 -> 0.32f; else -> 0.0f }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الكتابة القرآنية") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Emerald,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                modes.forEachIndexed { index, label ->
                    AssistChip(
                        onClick = { mode = index; strokes.clear(); current = emptyList() },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(22.dp))
            ) {
                if (traceAlpha > 0f) {
                    QuranText(
                        text = reference,
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = 20.dp),
                        fontSize = androidx.compose.ui.unit.TextUnit(52f, androidx.compose.ui.unit.TextUnitType.Sp)
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(penColor, penWidth) {
                            detectDragGestures(
                                onDragStart = { offset -> current = listOf(offset) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    current = current + change.position
                                },
                                onDragEnd = {
                                    if (current.isNotEmpty()) {
                                        strokes.add(Stroke(current, penColor, penWidth))
                                        current = emptyList()
                                    }
                                }
                            )
                        }
                ) {
                    strokes.forEach { stroke ->
                        for (i in 1 until stroke.points.size) {
                            drawLine(
                                color = stroke.color,
                                start = stroke.points[i - 1],
                                end = stroke.points[i],
                                strokeWidth = stroke.width,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    if (current.size > 1) {
                        for (i in 1 until current.size) {
                            drawLine(
                                color = penColor,
                                start = current[i - 1],
                                end = current[i],
                                strokeWidth = penWidth,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                listOf(Emerald, Gold, Color(0xFF142C3C), Color(0xFFB3121F)).forEach { color ->
                    Box(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (penColor == color) 3.dp else 0.dp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .pointerInput(color) { detectTapGestures { penColor = color } }
                    )
                }
                Spacer(Modifier.size(8.dp))
                IconButton(onClick = { strokes.clear(); current = emptyList(); status = "" }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "مسح")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("سماكة القلم", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = penWidth,
                    onValueChange = { penWidth = it },
                    valueRange = 2f..18f,
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        val file = withContext(Dispatchers.IO) {
                            saveStrokesToPng(context.filesDir, strokes, mode, reference)
                        }
                        status = if (file != null) "تم الحفظ: ${file.name}" else "لا يوجد كتابة لحفظها"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald)
            ) {
                Icon(Icons.Outlined.Save, contentDescription = null)
                Text("  حفظ التمرين")
            }
            if (status.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(Modifier.height(10.dp))
            RoundedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("المرجع", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    QuranText(reference, textAlign = TextAlign.Center, fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

private fun saveStrokesToPng(
    dir: File,
    strokes: List<Stroke>,
    mode: Int,
    reference: String
): File? {
    if (strokes.isEmpty()) return null
    val width = 1200
    val height = 900
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    // reference text drawn faintly for comparison
    val textPaint = Paint().apply {
        color = android.graphics.Color.argb(70, 7, 91, 70)
        textSize = 130f
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT
    }
    canvas.drawText(reference, width / 2f, height / 2f, textPaint)

    val paint = Paint().apply {
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
        style = Paint.Style.STROKE
    }
    val scaleX = width / 1080f
    val scaleY = height / 360f
    strokes.forEach { stroke ->
        paint.color = stroke.color.toArgb()
        paint.strokeWidth = stroke.width
        val path = android.graphics.Path()
        stroke.points.forEachIndexed { index, point ->
            val x = point.x * scaleX
            val y = point.y * scaleY
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, paint)
    }

    val outDir = File(dir, "writing").apply { mkdirs() }
    val file = File(outDir, "exercise_${System.currentTimeMillis()}_mode${mode + 1}.png")
    return try {
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        file
    } catch (e: Exception) {
        bitmap.recycle()
        null
    }
}
