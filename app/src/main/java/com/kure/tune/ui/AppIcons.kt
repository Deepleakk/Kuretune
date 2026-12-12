package com.kure.tune.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Ikon garis untuk layar user. Digambar sendiri supaya ukuran APK tetap kecil dan
// tebal garisnya seragam dengan ikon di beranda.

private const val Thin = 1.6f

@Composable
private fun Icon(iconSize: Dp, draw: DrawScope.(Float) -> Unit) {
    // Nilai yang dioper ke gambar adalah lebar kanvas dalam piksel, bukan ukuran dp.
    Canvas(Modifier.size(iconSize)) { draw(size.width) }
}

@Composable
fun UserGlyph(color: Color, size: Dp = 22.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawCircle(color, radius = s * 0.19f, center = Offset(s * 0.5f, s * 0.32f), style = Stroke(stroke))
    drawArc(
        color = color,
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(s * 0.16f, s * 0.46f),
        size = Size(s * 0.68f, s * 0.62f),
        style = Stroke(stroke, cap = StrokeCap.Round),
    )
}

@Composable
fun HeartGlyph(color: Color, filled: Boolean = false, size: Dp = 20.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    val path = Path().apply {
        moveTo(s * 0.5f, s * 0.84f)
        cubicTo(s * 0.10f, s * 0.56f, s * 0.12f, s * 0.22f, s * 0.32f, s * 0.20f)
        cubicTo(s * 0.43f, s * 0.19f, s * 0.5f, s * 0.30f, s * 0.5f, s * 0.34f)
        cubicTo(s * 0.5f, s * 0.30f, s * 0.57f, s * 0.19f, s * 0.68f, s * 0.20f)
        cubicTo(s * 0.88f, s * 0.22f, s * 0.90f, s * 0.56f, s * 0.5f, s * 0.84f)
        close()
    }
    drawPath(path, color, style = if (filled) Fill else Stroke(stroke))
}

@Composable
fun DeviceGlyph(color: Color, size: Dp = 20.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(s * 0.26f, s * 0.10f),
        size = Size(s * 0.48f, s * 0.80f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.10f),
        style = Stroke(stroke),
    )
    drawLine(color, Offset(s * 0.42f, s * 0.76f), Offset(s * 0.58f, s * 0.76f), stroke, StrokeCap.Round)
}

@Composable
fun DownloadTrayGlyph(color: Color, size: Dp = 20.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawLine(color, Offset(s * 0.5f, s * 0.10f), Offset(s * 0.5f, s * 0.62f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.5f, s * 0.62f), Offset(s * 0.30f, s * 0.42f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.5f, s * 0.62f), Offset(s * 0.70f, s * 0.42f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.16f, s * 0.80f), Offset(s * 0.84f, s * 0.80f), stroke, StrokeCap.Round)
}

// Awan: tiga busur yang saling menumpuk.
@Composable
fun CacheGlyph(color: Color, size: Dp = 20.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    val path = Path().apply {
        moveTo(s * 0.30f, s * 0.72f)
        cubicTo(s * 0.08f, s * 0.72f, s * 0.08f, s * 0.42f, s * 0.30f, s * 0.42f)
        cubicTo(s * 0.34f, s * 0.20f, s * 0.70f, s * 0.20f, s * 0.74f, s * 0.44f)
        cubicTo(s * 0.94f, s * 0.46f, s * 0.94f, s * 0.72f, s * 0.30f, s * 0.72f)
        close()
    }
    drawPath(path, color, style = Stroke(stroke))
}

@Composable
fun TrendGlyph(color: Color, size: Dp = 20.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawLine(color, Offset(s * 0.12f, s * 0.70f), Offset(s * 0.40f, s * 0.44f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.40f, s * 0.44f), Offset(s * 0.62f, s * 0.62f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.62f, s * 0.62f), Offset(s * 0.88f, s * 0.28f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.66f, s * 0.28f), Offset(s * 0.88f, s * 0.28f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.88f, s * 0.28f), Offset(s * 0.88f, s * 0.48f), stroke, StrokeCap.Round)
}

@Composable
fun ClockGlyph(color: Color, size: Dp = 20.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawCircle(color, radius = s * 0.38f, center = Offset(s * 0.5f, s * 0.5f), style = Stroke(stroke))
    drawLine(color, Offset(s * 0.5f, s * 0.30f), Offset(s * 0.5f, s * 0.52f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.5f, s * 0.52f), Offset(s * 0.66f, s * 0.62f), stroke, StrokeCap.Round)
}

@Composable
fun SparkGlyph(color: Color, size: Dp = 20.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawLine(color, Offset(s * 0.5f, s * 0.10f), Offset(s * 0.5f, s * 0.90f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.10f, s * 0.5f), Offset(s * 0.90f, s * 0.5f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.22f, s * 0.22f), Offset(s * 0.78f, s * 0.78f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.78f, s * 0.22f), Offset(s * 0.22f, s * 0.78f), stroke, StrokeCap.Round)
}

// Kucing GitHub: kepala bulat, dua telinga, dua mata.
@Composable
fun GitHubGlyph(color: Color, size: Dp = 22.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawCircle(color, radius = s * 0.32f, center = Offset(s * 0.5f, s * 0.54f), style = Stroke(stroke))
    val left = Path().apply {
        moveTo(s * 0.26f, s * 0.32f); lineTo(s * 0.24f, s * 0.08f); lineTo(s * 0.46f, s * 0.24f); close()
    }
    val right = Path().apply {
        moveTo(s * 0.74f, s * 0.32f); lineTo(s * 0.76f, s * 0.08f); lineTo(s * 0.54f, s * 0.24f); close()
    }
    drawPath(left, color, style = Stroke(stroke, join = StrokeJoin.Round))
    drawPath(right, color, style = Stroke(stroke, join = StrokeJoin.Round))
    drawCircle(color, radius = stroke * 0.9f, center = Offset(s * 0.40f, s * 0.52f))
    drawCircle(color, radius = stroke * 0.9f, center = Offset(s * 0.60f, s * 0.52f))
}

@Composable
fun StarGlyph(color: Color, filled: Boolean = false, size: Dp = 18.dp) = Icon(size) { s ->
    val path = starPath(s, s / 2f, s * 0.54f, s * 0.44f, s * 0.19f)
    drawPath(path, color, style = if (filled) Fill else Stroke(Thin.dp.toPx()))
}

private fun starPath(s: Float, cx: Float, cy: Float, outer: Float, inner: Float): Path {
    val path = Path()
    repeat(10) { i ->
        val radius = if (i % 2 == 0) outer else inner
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val x = cx + (radius * cos(angle)).toFloat()
        val y = cy + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Composable
fun ListViewGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    listOf(0.2f, 0.5f, 0.8f).forEach { y ->
        drawLine(color, Offset(s * 0.36f, s * y), Offset(s * 0.88f, s * y), stroke, StrokeCap.Round)
        drawCircle(color, radius = stroke * 0.8f, center = Offset(s * 0.16f, s * y))
    }
}

@Composable
fun GridViewGlyph(color: Color, size: Dp = 18.dp, columns: Int) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    val gap = s * 0.10f
    val cell = (s - gap * (columns + 1)) / columns
    repeat(columns) { row ->
        repeat(columns) { col ->
            drawRoundRect(
                color = color,
                topLeft = Offset(gap + col * (cell + gap), gap + row * (cell + gap)),
                size = Size(cell, cell),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.05f),
                style = Stroke(stroke * 0.8f),
            )
        }
    }
}

@Composable
fun SortArrowGlyph(color: Color, ascending: Boolean, size: Dp = 14.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    val top = if (ascending) s * 0.16f else s * 0.84f
    val bottom = if (ascending) s * 0.84f else s * 0.16f
    drawLine(color, Offset(s * 0.5f, top), Offset(s * 0.5f, bottom), stroke, StrokeCap.Round)
    val tipY = if (ascending) s * 0.12f else s * 0.88f
    val wingY = if (ascending) s * 0.44f else s * 0.56f
    drawLine(color, Offset(s * 0.5f, tipY), Offset(s * 0.24f, wingY), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.5f, tipY), Offset(s * 0.76f, wingY), stroke, StrokeCap.Round)
}

@Composable
fun SearchLineGlyph(color: Color, size: Dp = 17.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawCircle(color, radius = s * 0.30f, center = Offset(s * 0.42f, s * 0.42f), style = Stroke(stroke))
    drawLine(color, Offset(s * 0.64f, s * 0.64f), Offset(s * 0.88f, s * 0.88f), stroke, StrokeCap.Round)
}

@Composable
fun PlaySolidGlyph(color: Color, size: Dp = 14.dp) = Icon(size) { s ->
    val path = Path().apply {
        moveTo(s * 0.22f, s * 0.12f)
        lineTo(s * 0.88f, s * 0.5f)
        lineTo(s * 0.22f, s * 0.88f)
        close()
    }
    drawPath(path, color)
}

@Composable
fun PlusRingGlyph(color: Color, size: Dp = 16.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawCircle(color, radius = s * 0.42f, center = Offset(s * 0.5f, s * 0.5f), style = Stroke(stroke))
    drawLine(color, Offset(s * 0.5f, s * 0.30f), Offset(s * 0.5f, s * 0.70f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.30f, s * 0.5f), Offset(s * 0.70f, s * 0.5f), stroke, StrokeCap.Round)
}

@Composable
fun CheckGlyph(color: Color, size: Dp = 16.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx() * 1.2f
    drawLine(color, Offset(s * 0.18f, s * 0.54f), Offset(s * 0.42f, s * 0.78f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.42f, s * 0.78f), Offset(s * 0.84f, s * 0.26f), stroke, StrokeCap.Round)
}

/* ---------- Kontrol pemutar ---------- */

@Composable
fun PrevGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx() * 1.2f
    drawLine(color, Offset(s * 0.24f, s * 0.16f), Offset(s * 0.24f, s * 0.84f), stroke, StrokeCap.Round)
    val path = Path().apply {
        moveTo(s * 0.80f, s * 0.18f)
        lineTo(s * 0.80f, s * 0.82f)
        lineTo(s * 0.36f, s * 0.50f)
        close()
    }
    drawPath(path, color)
}

@Composable
fun NextGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx() * 1.2f
    drawLine(color, Offset(s * 0.76f, s * 0.16f), Offset(s * 0.76f, s * 0.84f), stroke, StrokeCap.Round)
    val path = Path().apply {
        moveTo(s * 0.20f, s * 0.18f)
        lineTo(s * 0.20f, s * 0.82f)
        lineTo(s * 0.64f, s * 0.50f)
        close()
    }
    drawPath(path, color)
}

@Composable
fun PauseGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    drawRoundRect(
        color = color,
        topLeft = Offset(s * 0.26f, s * 0.16f),
        size = Size(s * 0.16f, s * 0.68f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.06f),
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(s * 0.58f, s * 0.16f),
        size = Size(s * 0.16f, s * 0.68f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.06f),
    )
}

@Composable
fun ArrowRightGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx() * 1.2f
    drawLine(color, Offset(s * 0.16f, s * 0.50f), Offset(s * 0.84f, s * 0.50f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.84f, s * 0.50f), Offset(s * 0.58f, s * 0.24f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.84f, s * 0.50f), Offset(s * 0.58f, s * 0.76f), stroke, StrokeCap.Round)
}

/* ---------- Ikon panel profil ---------- */

// Setelan: tiga garis dengan tombol geser.
@Composable
fun SettingsGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    listOf(0.24f to 0.34f, 0.50f to 0.68f, 0.76f to 0.44f).forEach { (y, knob) ->
        drawLine(color, Offset(s * 0.14f, s * y), Offset(s * 0.86f, s * y), stroke, StrokeCap.Round)
        drawCircle(color, radius = stroke * 1.6f, center = Offset(s * knob, s * y))
    }
}

@Composable
fun HistoryGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawArc(
        color = color,
        startAngle = 30f,
        sweepAngle = 300f,
        useCenter = false,
        topLeft = Offset(s * 0.16f, s * 0.16f),
        size = Size(s * 0.68f, s * 0.68f),
        style = Stroke(stroke, cap = StrokeCap.Round),
    )
    drawLine(color, Offset(s * 0.50f, s * 0.30f), Offset(s * 0.50f, s * 0.52f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.50f, s * 0.52f), Offset(s * 0.66f, s * 0.62f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.16f, s * 0.34f), Offset(s * 0.16f, s * 0.66f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.16f, s * 0.66f), Offset(s * 0.48f, s * 0.66f), stroke, StrokeCap.Round)
}

// Pembaruan: kotak aplikasi dengan panah naik, tanda ada versi baru.
@Composable
fun UpdatesGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(s * 0.18f, s * 0.46f),
        size = Size(s * 0.64f, s * 0.42f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.10f),
        style = Stroke(stroke),
    )
    drawLine(color, Offset(s * 0.50f, s * 0.44f), Offset(s * 0.50f, s * 0.06f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.50f, s * 0.06f), Offset(s * 0.30f, s * 0.26f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.50f, s * 0.06f), Offset(s * 0.70f, s * 0.26f), stroke, StrokeCap.Round)
}

/* ---------- Layar detail koleksi ---------- */

@Composable
fun BackGlyph(color: Color, size: Dp = 20.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx() * 1.2f
    drawLine(color, Offset(s * 0.84f, s * 0.5f), Offset(s * 0.16f, s * 0.5f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.16f, s * 0.5f), Offset(s * 0.44f, s * 0.22f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.16f, s * 0.5f), Offset(s * 0.44f, s * 0.78f), stroke, StrokeCap.Round)
}

@Composable
fun DotsGlyph(color: Color, size: Dp = 20.dp) = Icon(size) { s ->
    listOf(0.24f, 0.5f, 0.76f).forEach { x ->
        drawCircle(color, radius = s * 0.055f, center = Offset(s * x, s * 0.5f))
    }
}

// Nada lagu: dipakai sebagai isi petak sampul ketika gambar asli belum ada.
@Composable
fun MusicNoteGlyph(color: Color, size: Dp = 22.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx() * 1.1f
    drawLine(color, Offset(s * 0.62f, s * 0.18f), Offset(s * 0.62f, s * 0.66f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.62f, s * 0.18f), Offset(s * 0.34f, s * 0.26f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.34f, s * 0.26f), Offset(s * 0.34f, s * 0.70f), stroke, StrokeCap.Round)
    drawCircle(color, radius = s * 0.15f, center = Offset(s * 0.22f, s * 0.72f), style = Stroke(stroke))
    drawCircle(color, radius = s * 0.15f, center = Offset(s * 0.50f, s * 0.66f), style = Stroke(stroke))
}

@Composable
fun TrashGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawLine(color, Offset(s * 0.16f, s * 0.28f), Offset(s * 0.84f, s * 0.28f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.40f, s * 0.28f), Offset(s * 0.42f, s * 0.14f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.60f, s * 0.28f), Offset(s * 0.58f, s * 0.14f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.42f, s * 0.14f), Offset(s * 0.58f, s * 0.14f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.24f, s * 0.28f), Offset(s * 0.30f, s * 0.86f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.76f, s * 0.28f), Offset(s * 0.70f, s * 0.86f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.30f, s * 0.86f), Offset(s * 0.70f, s * 0.86f), stroke, StrokeCap.Round)
}

@Composable
fun ShuffleGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawLine(color, Offset(s * 0.12f, s * 0.28f), Offset(s * 0.40f, s * 0.28f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.40f, s * 0.28f), Offset(s * 0.62f, s * 0.72f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.62f, s * 0.72f), Offset(s * 0.88f, s * 0.72f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.12f, s * 0.72f), Offset(s * 0.40f, s * 0.72f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.40f, s * 0.72f), Offset(s * 0.62f, s * 0.28f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.62f, s * 0.28f), Offset(s * 0.88f, s * 0.28f), stroke, StrokeCap.Round)
}

@Composable
fun EditGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    val path = Path().apply {
        moveTo(s * 0.62f, s * 0.14f)
        lineTo(s * 0.86f, s * 0.38f)
        lineTo(s * 0.40f, s * 0.84f)
        lineTo(s * 0.14f, s * 0.86f)
        lineTo(s * 0.16f, s * 0.60f)
        close()
    }
    drawPath(path, color, style = Stroke(stroke))
}

@Composable
fun LockGlyph(color: Color, size: Dp = 18.dp, closed: Boolean) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(s * 0.22f, s * 0.46f),
        size = Size(s * 0.56f, s * 0.40f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.09f),
        style = Stroke(stroke),
    )
    // Gembok terbuka: bagian atasnya digeser ke samping.
    val arcLeft = if (closed) s * 0.34f else s * 0.46f
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(arcLeft, s * 0.18f),
        size = Size(s * 0.32f, s * 0.34f),
        style = Stroke(stroke, cap = StrokeCap.Round),
    )
}

// Dua garis untuk menggeser urutan, bukan satu titik.
@Composable
fun HandleGlyph(color: Color, size: Dp = 18.dp) = Icon(size) { s ->
    val stroke = Thin.dp.toPx()
    drawLine(color, Offset(s * 0.22f, s * 0.42f), Offset(s * 0.78f, s * 0.42f), stroke, StrokeCap.Round)
    drawLine(color, Offset(s * 0.22f, s * 0.62f), Offset(s * 0.78f, s * 0.62f), stroke, StrokeCap.Round)
}
