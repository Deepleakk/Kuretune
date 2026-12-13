package com.kure.tune.ui

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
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

private enum class PlayerSheetKind { None, Queue, Lyrics }

// Card mini player yang membesar. Digambar SEBELUM mini player supaya isi mini
// player tetap terlihat di atasnya sambil memudar, sedangkan card-nya sendiri
// benar-benar melar dari ukuran mini sampai menutupi satu layar.
// Digambar dengan ukuran, bukan diperbesar sebagai kotak, supaya isinya tidak ikut
// melar. Warnanya mulai dari warna card mini lalu beralih ke warna wallpaper.
@Composable
fun PlayerBackdrop(progress: () -> Float, miniBar: Rect) {
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                val p = progress()
                val start = if (miniBar.width > 0f) miniBar else Rect(Offset.Zero, size)
                val left = start.left * (1f - p)
                val topY = start.top * (1f - p)
                val width = start.width + (size.width - start.width) * p
                val height = start.height + (size.height - start.height) * p
                val radius = 20.dp.toPx() * (1f - p)

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lerp(Palette.CardHigh, Palette.CanopyMid, p),
                            lerp(Palette.CardHigh, Palette.Paper, p),
                            lerp(Palette.CardHigh, Palette.Deep, p),
                        ),
                        startY = topY,
                        endY = topY + height,
                    ),
                    topLeft = Offset(left, topY),
                    size = Size(width, height),
                    cornerRadius = CornerRadius(radius, radius),
                )
            },
    )
}

// Player besar. Isinya memudar masuk mengikuti gerakan card, sedangkan sampulnya
// bergerak dari thumb mini ke tengah sambil membesar.
@Composable
fun NowPlaying(
    item: Item,
    queue: List<Item>,
    progress: () -> Float,
    miniBar: Rect,
    miniThumb: Rect,
    isPlaying: Boolean,
    positionSec: () -> Float,
    durationSec: Int,
    repeatMode: RepeatMode,
    shuffle: Boolean,
    infinite: Boolean,
    inPlaylist: Boolean,
    downloaded: Boolean,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLoop: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleInfinite: () -> Unit,
    onTogglePlaylist: () -> Unit,
    onToggleDownload: () -> Unit,
    onPick: (Item) -> Unit,
    onBack: () -> Unit,
    onDragBy: (Float) -> Unit,
    onDragEnd: () -> Unit,
) {
    var artBounds by remember { mutableStateOf(Rect.Zero) }
    var sheet by remember { mutableStateOf(PlayerSheetKind.None) }
    var sheetVisible by remember { mutableStateOf(false) }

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
        // Lapisan bening yang menahan sentuhan supaya tidak menembus ke belakang.
        Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } })

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val artSize = minOf(maxWidth - 40.dp, maxHeight * 0.40f)

            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().graphicsLayer { alpha = progress() },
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

                Spacer(Modifier.height(14.dp))
                LyricStrip(Modifier.graphicsLayer { alpha = progress() }, positionSec = positionSec)
                Spacer(Modifier.height(16.dp))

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
                        TimeLabel(positionSec = positionSec, durationSec = durationSec)
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Tombol kontrol: masing-masing punya card sendiri.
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

                Spacer(Modifier.height(12.dp))

                // Enam tombol kecil: card-nya krem supaya tidak menyatu dengan latar.
                Row(
                    Modifier.fillMaxWidth().graphicsLayer { alpha = progress() },
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Palette.Ink)
                            .padding(horizontal = 5.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SmallButton(
                            active = false,
                            onClick = {
                                sheet = PlayerSheetKind.Queue
                                sheetVisible = true
                            },
                        ) { QueueMusicGlyph(it, size = 20.dp) }

                        // Bukan lagi tombol nyala/mati untuk lirik kecil, tapi pembuka
                        // panel lirik penuh.
                        SmallButton(
                            active = false,
                            onClick = {
                                sheet = PlayerSheetKind.Lyrics
                                sheetVisible = true
                            },
                        ) { LyricsGlyph(it, size = 20.dp) }

                        SmallButton(active = repeatMode != RepeatMode.Off, onClick = onCycleRepeat) {
                            if (repeatMode == RepeatMode.One) RepeatOneGlyph(it, size = 20.dp) else RepeatGlyph(it, size = 20.dp)
                        }

                        SmallButton(active = inPlaylist, onClick = onTogglePlaylist) {
                            if (inPlaylist) PlaylistRemoveGlyph(it, size = 20.dp) else PlaylistAddGlyph(it, size = 20.dp)
                        }

                        // Share membuka lembar berbagi Android.
                        SmallButton(active = false, onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, item.title)
                                putExtra(Intent.EXTRA_TEXT, "${item.title} — ${item.uploader}")
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(send, "Share"))
                            }
                        }) { ShareGlyph(it, size = 20.dp) }

                        SmallButton(active = downloaded, onClick = onToggleDownload) {
                            if (downloaded) DownloadOffGlyph(it, size = 20.dp) else DownloadTrayGlyph(it, size = 20.dp)
                        }
                    }
                }
            }
        }

        if (sheet != PlayerSheetKind.None) {
            PlayerSheet(
                visible = sheetVisible,
                onClosed = { sheet = PlayerSheetKind.None },
            ) {
                when (sheet) {
                    PlayerSheetKind.Queue -> QueueSheet(
                        queue = queue,
                        current = item,
                        shuffle = shuffle,
                        loop = repeatMode == RepeatMode.One,
                        infinite = infinite,
                        onShuffle = onToggleShuffle,
                        onLoop = onToggleLoop,
                        onInfinite = onToggleInfinite,
                        onPick = onPick,
                    )

                    PlayerSheetKind.Lyrics -> LyricsSheet(
                        current = item,
                        positionSec = positionSec,
                        durationSec = durationSec,
                        isPlaying = isPlaying,
                        onTogglePlay = onTogglePlay,
                        onPrev = onPrev,
                        onNext = onNext,
                    )

                    PlayerSheetKind.None -> Unit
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

// Di dalam card krem, tombol yang hidup ditandai lingkaran hijau aksen.
@Composable
private fun SmallButton(active: Boolean, onClick: (() -> Unit)?, glyph: @Composable (Color) -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (active) Palette.Accent else Color.Transparent)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        glyph(if (active) Palette.AccentInk else Palette.AccentInk.copy(alpha = 0.5f))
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

// Satu baris lirik di player. Warnanya bergerak dari abu-abu ke putih mengikuti
// waktu, dan saat barisnya habis, baris berikutnya naik dari bawah sementara yang
// lama naik keluar sambil memudar.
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
