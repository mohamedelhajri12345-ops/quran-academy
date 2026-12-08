package com.hajr.quranacademy.ui.mushaf

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hajr.quranacademy.ui.theme.QuranFont
import kotlin.math.cos
import kotlin.math.sin

/** Brand palette of the reader: mint, cream and gold. */
object Brand {
    val Mint = Color(0xFFE3F1E7)        // light mint header band
    val MintDeep = Color(0xFFCFE6D8)    // pressed / secondary mint
    val Cream = Color(0xFFFAF5E7)       // warm page background
    val Paper = Color(0xFFFEFCF6)       // reading surface, barely tinted
    val Gold = Color(0xFFC9A227)
    val GoldSoft = Color(0xFFE7D9AE)
    val Ink = Color(0xFF1E2B26)
    val Faded = Color(0x8C1E2B26)       // ~55% black: readable but clearly unread
    val Muted = Color(0xFF6E7A72)
    val Emerald = Color(0xFF075B46)
}

/** Eight pointed star drawn as a path, the motif repeated across the cream page. */
private fun starPath(center: Offset, outer: Float, inner: Float): Path {
    val path = Path()
    val points = 16
    for (i in 0 until points) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = Math.PI / 2 * -1 + i * (Math.PI / 8)
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/** Very light tiled star lattice, the way classic mushaf margins are decorated. */
@Composable
fun StarPattern(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.55f),
    cell: Dp = 64.dp,
    radius: Dp = 9.dp,
    stroke: Dp = 0.8.dp
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val step = cell.toPx()
        val r = radius.toPx()
        var y = 0f
        var row = 0
        while (y < size.height + step) {
            var x = if (row % 2 == 0) 0f else step / 2f
            while (x < size.width + step) {
                drawPath(starPath(Offset(x, y), r, r * 0.46f), color, style = Stroke(stroke.toPx()))
                x += step
            }
            y += step
            row++
        }
    }
}

/** Gold divider made of small diamonds and a fine line, separating mint from cream. */
@Composable
fun OrnamentDivider(modifier: Modifier = Modifier, color: Color = Brand.Gold) {
    Canvas(modifier = modifier.fillMaxWidth().height(18.dp)) {
        val cy = size.height / 2
        val r = 5.dp.toPx()
        drawLine(color.copy(alpha = 0.45f), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1f)
        val step = 34.dp.toPx()
        var x = step / 2
        while (x < size.width) {
            val diamond = Path().apply {
                moveTo(x, cy - r); lineTo(x + r * 0.7f, cy); lineTo(x, cy + r); lineTo(x - r * 0.7f, cy); close()
            }
            drawPath(diamond, color.copy(alpha = 0.85f))
            x += step
        }
    }
}

/** Circular gold ring used for surah numbers; the numeral itself is Western. */
@Composable
fun NumberSeal(number: Int, size: Dp = 44.dp) {
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 1.4.dp.toPx()
            drawCircle(Brand.Gold.copy(alpha = 0.9f), radius = this.size.minDimension / 2 - stroke, style = Stroke(stroke))
            drawCircle(Brand.Gold.copy(alpha = 0.25f), radius = this.size.minDimension / 2 - stroke * 3, style = Stroke(stroke * 0.6f))
        }
        Text(
            text = number.toString(),
            color = Brand.Emerald,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Gold Uthmani wordmark used as the page title. */
@Composable
fun MushafTitle(modifier: Modifier = Modifier) {
    Text(
        text = "المصحف",
        fontFamily = QuranFont,
        fontSize = 30.sp,
        color = Brand.Gold,
        modifier = modifier
    )
}
