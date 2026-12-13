package com.kure.tune.ui

import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kure.tune.data.Item
import com.kure.tune.data.LyricLine
import com.kure.tune.data.SampleLyrics
import com.kure.tune.data.formatClock

// Mode ulang lagu. Ditekan bergantian: mati, ulang semua, ulang satu lagu.
enum class RepeatMode { Off, All, One }

// Player besar. Dibuka dari mini player dengan gerakan yang sama seperti panel
// titik tiga dulu: thumb bergerak dari pojok kiri mini ke tengah sambil membesar,
// seluruh isi mini memudar, dan isi player besar memudar masuk.
@Composable
fun NowPlaying(
    item: Item,
    progress: () -> Float,
    miniBar: Rect,
    miniThumb: Rect,
    isPlaying: Boolean,
    positionSec: () -> Float,
    durationSec: Int,
    repeatMode: RepeatMode,
    inPlaylist: Boolean,
    downloaded: Boolean,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onTogglePlaylist: () -> Unit,
    onToggleDownload: () -> Unit,
    onBack: () -> Unit,
    onDragBy: (Float) -> Unit,
    onDragEnd: () -> Unit,
) {
    var showLyrics by remember { mutableStateOf(true) }
    var artBounds by remember { mutableStateOf(Rect.Zero) }

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, delta -> onDragBy(delta) },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() },
                )
            },
    ) {
        // Latar ini yang membesar: card mini player tumbuh sampai menutupi satu
        // layar, sudutnya menyusut dari 20dp ke 0. Warnanya dari palet sendiri.
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val p = progress()
                    val start = if (miniBar.width > 0f) miniBar else Rect(Offset.Zero, size)
                    val left = start.left * (1f - p)
                    val top = start.top * (1f - p)
                    val width = start.width + (size.width - start.width) * p
                    val height = start.height + (size.height - start.height) * p
                    val radius = 20.dp.toPx() * (1f - p)
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Palette.CanopyMid, Palette.Paper, Palette.Deep),
                            startY = top,
                            endY = top + height,
                        ),
                        topLeft = Offset(left, top),
                        size = Size(width, height),
                        cornerRadius = CornerRadius(radius, radius),
                        alpha = p,
                    )
                }
                .pointerInput(Unit) { detectTapGestures { } },
        )

        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Sampul menyesuaikan tinggi layar supaya sisa isinya tidak terpotong.
            val artSize = minOf(maxWidth - 40.dp, maxHeight * 0.40f)

            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                // Kepala: kembali di kiri, "Now playing" di tengah, titik tiga di kanan.
                Row(
                    Modifier
                        .fillMaxWidth()
                        .graphicsLayer { alpha = progress() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerButton(onClick = onBack) { BackGlyph(it, size = 22.dp) }
                    Spacer(Modifier.weight(1f))
                    Text("Now playing", color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, letterSpacing = 1.5.sp)
                    Spacer(Modifier.weight(1f))
                    // Titik tiga sengaja belum bisa ditekan.
                    PlayerButton(onClick = null) { DotsGlyph(it, size = 22.dp) }
                }

                Spacer(Modifier.weight(1f))

                // Sampul: satu-satunya bagian yang tidak memudar, karena dia yang
                // bergerak dari thumb mini ke tengah dan membesar.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { artBounds = it.boundsInWindow() }
                        .graphicsLayer {
                            val p = progress()
                            if (artBounds.width > 0f && miniThumb.width > 0f) {
                                val ratio = miniThumb.width / artBounds.width
                                val scale = ratio + (1f - ratio) * p
                                scaleX = scale
                                scaleY = scale
                                translationX = (miniThumb.center.x - artBounds.center.x) * (1f - p)
                                translationY = (miniThumb.center.y - artBounds.center.y) * (1f - p)
                                transformOrigin = TransformOrigin.Center
                            }
                        }
                        .size(artSize)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ToneColors[item.tone % ToneColors.size]),
                    contentAlignment = Alignment.Center,
                ) {
                    MusicNoteGlyph(Palette.Ink.copy(alpha = 0.65f), size = 56.dp)
                }

                Spacer(Modifier.weight(1f))

                // Judul dan nama pengunggah.
                Column(Modifier.fillMaxWidth().graphicsLayer { alpha = progress() }) {
                    MarqueeText(
                        text = item.title,
                        style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = Type.Display),
                        color = Palette.Ink,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(item.uploader, color = Palette.InkDim, fontSize = 13.sp, fontFamily = Type.Ui)
                }

                if (showLyrics) {
                    Spacer(Modifier.height(14.dp))
                    LyricStrip(Modifier.graphicsLayer { alpha = progress() }, positionSec = positionSec)
                }

                Spacer(Modifier.height(16.dp))

                // Bar durasi, plus angka waktu yang bisa ditekan untuk membalik
                // antara waktu berjalan dan sisa waktu.
                Column(Modifier.fillMaxWidth().graphicsLayer { alpha = progress() }) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .drawWithContent {
                                val fraction = if (durationSec > 0) {
                                    (positionSec() / durationSec).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                                drawRoundRect(color = Palette.CardHigh, cornerRadius = radius)
                                drawRoundRect(
                                    color = Palette.Accent,
                                    size = Size(size.width * fraction, size.height),
                                    cornerRadius = radius,
                                )
                            },
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TimeLabel(
                            positionSec = positionSec,
                            durationSec = durationSec,
                        )
                        }
                }

                Spacer(Modifier.height(14.dp))

                // Tombol kontrol: masing-masing punya card sendiri. Previous dan
                // next krem, pause hijau aksen dan lebih besar.
                Row(
                    Modifier.fillMaxWidth().graphicsLayer { alpha = progress() },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ControlButton(52.dp, Palette.Ink, Palette.AccentInk, onPrev) { PrevGlyph(it, size = 26.dp) }
                    Spacer(Modifier.width(16.dp))
                    ControlButton(64.dp, Palette.Accent, Palette.AccentInk, onTogglePlay) {
                        if (isPlaying) PauseGlyph(it, size = 30.dp) else PlaySolidGlyph(it, size = 30.dp)
                    }
                    Spacer(Modifier.width(16.dp))
                    ControlButton(52.dp, Palette.Ink, Palette.AccentInk, onNext) { NextGlyph(it, size = 26.dp) }
                }

                Spacer(Modifier.height(10.dp))

                // Enam tombol kecil dalam satu kartu, tapi kartunya cuma sebesar
                // ikonnya, tidak ditarik sampai tepi layar.
                Row(
                    Modifier.fillMaxWidth().graphicsLayer { alpha = progress() },
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Palette.CardHigh)
                            .edge(RoundedCornerShape(50))
                            .padding(horizontal = 5.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Daftar lagu berikutnya: halamannya belum ada, jadi belum bisa ditekan.
                        SmallButton(active = false, onClick = null) { QueueMusicGlyph(it, size = 20.dp) }

                        SmallButton(active = showLyrics, onClick = { showLyrics = !showLyrics }) {
                            LyricsGlyph(it, size = 20.dp)
                        }

                        SmallButton(active = repeatMode != RepeatMode.Off, onClick = onCycleRepeat) {
                            if (repeatMode == RepeatMode.One) RepeatOneGlyph(it, size = 20.dp) else RepeatGlyph(it, size = 20.dp)
                        }

                        // Ikonnya ikut berubah kalau lagunya sudah masuk playlist.
                        SmallButton(active = inPlaylist, onClick = onTogglePlaylist) {
                            if (inPlaylist) PlaylistRemoveGlyph(it, size = 20.dp) else PlaylistAddGlyph(it, size = 20.dp)
                        }

                        SmallButton(active = false, onClick = {
                            val ok = runCatching {
                                clipboard.setText(AnnotatedString(item.title))
                            }.isSuccess
                            if (!ok) {
                                Toast.makeText(context, "Could not copy this time", Toast.LENGTH_SHORT).show()
                            } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                                Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                            }
                        }) { ShareGlyph(it, size = 20.dp) }

                        // Dan yang ini berubah kalau lagunya sudah diunduh.
                        SmallButton(active = downloaded, onClick = onToggleDownload) {
                            if (downloaded) DownloadOffGlyph(it, size = 20.dp) else DownloadTrayGlyph(it, size = 20.dp)
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun PlayerButton(onClick: (() -> Unit)?, glyph: @Composable (Color) -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        glyph(Palette.Ink)
    }
}

@Composable
private fun ControlButton(
    size: androidx.compose.ui.unit.Dp,
    background: Color,
    tint: Color,
    onClick: () -> Unit,
    glyph: @Composable (Color) -> Unit,
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        glyph(tint)
    }
}

@Composable
private fun SmallButton(active: Boolean, onClick: (() -> Unit)?, glyph: @Composable (Color) -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        glyph(if (active) Palette.Accent else Palette.InkDim)
    }
}

@Composable
private fun TimeLabel(positionSec: () -> Float, durationSec: Int) {
    var showRemaining by remember { mutableStateOf(false) }

    val elapsed = positionSec().toInt().coerceIn(0, durationSec)
    val text = if (showRemaining) {
        "-${formatClock((durationSec - elapsed).coerceAtLeast(0))}/${formatClock(durationSec)}"
    } else {
        "${formatClock(elapsed)}/${formatClock(durationSec)}"
    }

    Text(
        text = text,
        color = Palette.InkDim,
        fontSize = 11.sp,
        fontFamily = Type.Ui,
        modifier = Modifier.clickable { showRemaining = !showRemaining },
    )
}

// Satu baris lirik. Warnanya bergerak dari abu-abu ke putih mengikuti waktu, dan
// saat barisnya habis, baris berikutnya naik dari bawah sementara yang lama naik
// keluar sambil memudar.
@Composable
private fun LyricStrip(modifier: Modifier, positionSec: () -> Float) {
    val lines = SampleLyrics
    val starts = remember(lines) {
        val result = mutableListOf(0f)
        lines.forEach { result.add(result.last() + it.seconds) }
        result
    }
    val indexState = remember(lines) {
        derivedStateOf {
            val now = positionSec() % starts.last().coerceAtLeast(1f)
            starts.indexOfLast { it <= now }.coerceAtLeast(0).coerceAtMost(lines.lastIndex)
        }
    }
    val index by indexState

    AnimatedContent(
        targetState = index,
        transitionSpec = {
            (slideInVertically { it / 2 } + fadeIn(tween(320))) togetherWith
                (slideOutVertically { -it / 2 } + fadeOut(tween(320)))
        },
        label = "lirik",
        modifier = modifier,
    ) { current ->
        val line: LyricLine = lines[current]
        val start = starts[current]
        val span = line.seconds.coerceAtLeast(0.1f)

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
            Text(line.text, color = Palette.InkDim, fontSize = 15.sp, fontFamily = Type.Ui, maxLines = 1, softWrap = false)
            Text(
                line.text,
                color = Palette.Ink,
                fontSize = 15.sp,
                fontFamily = Type.Ui,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.drawWithContent {
                    val fraction = ((positionSec() - start) / span).coerceIn(0f, 1f)
                    clipRect(right = size.width * fraction) { this@drawWithContent.drawContent() }
                },
            )
        }
    }
}
