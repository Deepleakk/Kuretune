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
    // Palet mengikuti saran subq (gemini): latar netral gelap, permukaan naik
    // bertingkat, dan hijau matcha cuma dipakai sebagai aksen.
    //
    // Angka kontras terukur (WCAG):
    //   Ink di Paper 17,6:1 | Ink di Card 14,9:1 | InkDim di Card 5,6:1
    //   Accent di Card 9,5:1 | teks tombol di Accent 11,3:1
    //
    // Satu koreksi dari usulan: card dinaikkan dua langkah (#161B18 -> #1B211D).
    // Dengan angka aslinya, pemisahan latar ke card cuma 1,11:1, praktis sama
    // dengan palet lama (1,10:1), jadi kartu tetap terlihat menyatu. Dengan
    // #1B211D jadi 1,18:1 dan elevated 1,19:1, dan kontras teksnya tetap lolos.

    // Dasar layar, netral supaya sampul warna apa pun tidak bertabrakan.
    val Paper = Color(0xFF0B0E0C)
    // Gradien atas: hijau aksen 16% di atas dasar, jadi tidak terlalu pekat.
    val Canopy = Color(0xFF242D21)
    val CanopyMid = Color(0xFF151A16)
    val Deep = Color(0xFF080A09)

    // Permukaan bertingkat.
    val Card = Color(0xFF1B211D)
    val CardHigh = Color(0xFF262F29)
    val Rule = Color(0xFF2E3831)

    val Hair = Color(0x1FF1F5F2)
    // border-subtle: putih 6%, boleh dipakai tipis kalau masih perlu batas.
    val Edge = Color(0x0FFFFFFF)

    val Ink = Color(0xFFF1F5F2)
    val InkDim = Color(0xFF8E9A92)
    val Accent = Color(0xFFA9D18E)
    val AccentInk = Color(0xFF0B0E0C)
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
