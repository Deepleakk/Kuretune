package com.kure.tune.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kure.tune.R

// Palet dan ukuran diambil dari docs/UI-SPEC.md, sama dengan versi web.
object Palette {
    val Paper = Color(0xFF0E1411)
    // Ujung gradient latar: hijau daun di atas, arang kehijauan di bawah.
    val Canopy = Color(0xFF2C4A33)
    val CanopyMid = Color(0xFF1A2B20)
    val Deep = Color(0xFF0A0F0C)
    val Card = Color(0xFF171E19)
    // Permukaan panel titik tiga, satu tingkat di atas kartu (--card-high di web).
    val CardHigh = Color(0xFF1E2820)
    val Rule = Color(0xFF28332B)
    val Hair = Color(0x24F1EEE7)
    // Garis tepi permukaan. Warna kartu dan latar hampir sama, jadi tanpa garis ini
    // batas kartu susah dilihat.
    val Edge = Color(0x33F1EEE7)
    val Ink = Color(0xFFF1EEE7)
    val InkDim = Color(0xFF9DAA9F)
    val Accent = Color(0xFFA8C686)
    val AccentInk = Color(0xFF0B110C)
}

object Type {
    // Compose tidak membaca woff2, jadi hurufnya TTF.
    val Display = FontFamily(Font(R.font.bricolagegrotesque))
    val Ui = FontFamily(Font(R.font.plusjakartasans))
}

object Dimens {
    val gutter = 16.dp
    val radius = 16.dp
    val cardRadius = 10.dp
    val touch = 44.dp

    val greeting = 26.sp
    val cardTitle = 16.sp
    val sectionLabel = 17.sp
    val itemTitle = 15.sp
    val itemSub = 12.sp
    val micro = 11.sp
}

// Garis tepi tipis untuk semua permukaan kartu.
fun Modifier.edge(shape: Shape = RoundedCornerShape(Dimens.radius)): Modifier =
    border(1.dp, Palette.Edge, shape)

// Sampul sementara berupa warna solid, sama seperti versi web.
val ToneColors = listOf(
    Color(0xFF2E4634),
    Color(0xFF6B4A32),
    Color(0xFF3E5E4A),
    Color(0xFF5A4A6B),
    Color(0xFF8A6A3C),
    Color(0xFF2F4A55),
    Color(0xFF7C9A5E),
    Color(0xFF4A3F35),
)
