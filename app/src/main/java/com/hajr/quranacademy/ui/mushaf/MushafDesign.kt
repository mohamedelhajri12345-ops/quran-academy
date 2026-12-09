package com.hajr.quranacademy.ui.mushaf

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Bright, cheerful palette: light green (not mint), gold and clean white. */
object Brand {
    val Green = Color(0xFF8FE388)        // bright light green
    val GreenDeep = Color(0xFF5FCB6B)    // pressed / emphasis
    val GreenPale = Color(0xFFE9FBE7)    // very light green surface
    val Paper = Color(0xFFFFFFFF)        // page background: bright white
    val Gold = Color(0xFFC9A227)
    val GoldLight = Color(0xFFE9CE72)
    val Ink = Color(0xFF17211C)
    val Half = Color(0x8017211C)         // 50% black for unread words
    val Muted = Color(0xFF6B7A70)
    val Emerald = Color(0xFF0E6B4F)
}

private val ARABIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

fun arabicNumber(value: Int): String =
    value.toString().map { ARABIC_DIGITS[it - '0'] }.joinToString("")

/** Surah number inside a circle. Thick ring, Arabic-Indic numeral, no ornament. */
@Composable
fun NumberSeal(number: Int, size: Dp = 46.dp) {
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 3.dp.toPx()
            drawCircle(Brand.Green, radius = this.size.minDimension / 2 - stroke, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
        }
        Text(
            text = arabicNumber(number),
            color = Brand.Emerald,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Live waveform. Bars move while something is being listened to or played,
 * and the colour tells you which one: gold = your recitation, green = the reciter,
 * black = your saved recording.
 */
@Composable
fun Waveform(
    active: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    bars: Int = 26
) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phases = (0 until bars).map { i ->
        transition.animateFloat(
            initialValue = 0.18f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(420 + (i % 5) * 90),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$i"
        )
    }
    Row(
        modifier = modifier.fillMaxWidth().height(34.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until bars) {
            val level = if (active) phases[i].value else 0.16f
            Box(
                Modifier
                    .width(3.dp)
                    .height((30 * level).dp)
                    .background(color.copy(alpha = if (active) 0.95f else 0.35f), RoundedCornerShape(2.dp))
            )
        }
    }
}
