package com.kure.tune.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kure.tune.data.Item
import com.kure.tune.data.LyricLine
import com.kure.tune.data.SampleLyrics
import com.kure.tune.data.formatClock
import com.kure.tune.data.formatDuration
import kotlinx.coroutines.launch

// Dua panel pemutar: antrean lagu dan lirik penuh. Keduanya muncul dengan cara
// digeser naik dari bawah sampai menutupi satu layar, bukan memudar, dan bisa
// ditarik turun pakai garis indikator di tengah atas.
@Composable
fun PlayerSheet(
    visible: Boolean,
    onClosed: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val slide = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(visible) {
        if (visible) {
            slide.animateTo(0f, tween(durationMillis = 360, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
        } else {
            slide.animateTo(1f, tween(durationMillis = 240))
            onClosed()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenHeight = with(LocalDensity.current) { maxHeight.toPx() }

        Column(
            Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = slide.value * screenHeight }
                .background(Brush.verticalGradient(listOf(Palette.CanopyMid, Palette.Paper, Palette.Deep)))
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, delta ->
                            scope.launch {
                                slide.snapTo((slide.value + delta / screenHeight).coerceIn(0f, 1f))
                            }
                        },
                        onDragEnd = {
                            if (slide.value > 0.25f) {
                                scope.launch {
                                    slide.animateTo(1f, tween(durationMillis = 200))
                                    onClosed()
                                }
                            } else {
                                scope.launch { slide.animateTo(0f, tween(durationMillis = 200)) }
                            }
                        },
                        onDragCancel = { scope.launch { slide.animateTo(0f, tween(durationMillis = 200)) } },
                    )
                }
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Grabber()
            content()
        }
    }
}

@Composable
private fun Grabber() {
    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .width(44.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(Palette.InkDim.copy(alpha = 0.55f)),
        )
    }
}

/* ---------- Panel antrean ---------- */

@Composable
fun QueueSheet(
    queue: List<Item>,
    current: Item,
    shuffle: Boolean,
    loop: Boolean,
    infinite: Boolean,
    onShuffle: () -> Unit,
    onLoop: () -> Unit,
    onInfinite: () -> Unit,
    onPick: (Item) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text("Queued Song", color = Palette.Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, fontFamily = Type.Display)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QueueToggle("Shuffle", shuffle, onShuffle, Modifier.weight(1f)) { ShuffleGlyph(it, size = 20.dp) }
            QueueToggle("Loop", loop, onLoop, Modifier.weight(1f)) { RepeatGlyph(it, size = 20.dp) }
            QueueToggle("Infinite", infinite, onInfinite, Modifier.weight(1f)) { InfinityGlyph(it, size = 20.dp) }
        }

        Spacer(Modifier.height(16.dp))
        NowCard(current)
        Spacer(Modifier.height(16.dp))

        // Daftar lagu, bisa digeser atas bawah.
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(queue) { item ->
                val playing = item.id == current.id
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.radius))
                        .background(if (playing) Palette.CardHigh else Palette.Card)
                        .edge()
                        .clickable { onPick(item) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ToneColors[item.tone % ToneColors.size]),
                    )
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, color = if (playing) Palette.Accent else Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.uploader, color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(formatDuration(item.durationSec), color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

// Tiga card kecil: shuffle, loop, infinite. Warnanya ikut menyala saat hidup.
@Composable
private fun QueueToggle(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glyph: @Composable (Color) -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) Palette.Accent else Palette.Card)
            .edge(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        glyph(if (active) Palette.AccentInk else Palette.InkDim)
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            color = if (active) Palette.AccentInk else Palette.InkDim,
            fontSize = 11.sp,
            fontFamily = Type.Ui,
        )
    }
}

// Card 8:4 (2:1) untuk lagu yang sedang diputar.
@Composable
fun NowCard(item: Item) {
    Row(
        Modifier
            .fillMaxWidth()
            .aspectRatio(2.4f)
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card)
            .edge()
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(ToneColors[item.tone % ToneColors.size]),
            contentAlignment = Alignment.Center,
        ) {
            MusicNoteGlyph(Palette.Ink.copy(alpha = 0.6f), size = 26.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Now playing", color = Palette.Accent, fontSize = 10.sp, fontFamily = Type.Ui)
            Spacer(Modifier.height(2.dp))
            Text(item.title, color = Palette.Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.uploader, color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/* ---------- Panel lirik penuh ---------- */

@Composable
fun LyricsSheet(
    current: Item,
    positionSec: () -> Float,
    durationSec: Int,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        NowCard(current)
        Spacer(Modifier.height(16.dp))

        // Sampul dan asal liriknya.
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(ToneColors[current.tone % ToneColors.size]),
                contentAlignment = Alignment.Center,
            ) {
                MusicNoteGlyph(Palette.Ink.copy(alpha = 0.6f), size = 40.dp)
            }
            Spacer(Modifier.height(8.dp))
            Text("source: lrc.red", color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
        }

        Spacer(Modifier.height(16.dp))
        FullLyrics(Modifier.weight(1f), positionSec = positionSec)

        Spacer(Modifier.height(12.dp))
        PlaybackBar(positionSec = positionSec, durationSec = durationSec)

        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallControl(Palette.Ink, Palette.AccentInk, onPrev) { PrevGlyph(it, size = 22.dp) }
            Spacer(Modifier.width(14.dp))
            SmallControl(Palette.Accent, Palette.AccentInk, onTogglePlay) {
                if (isPlaying) PauseGlyph(it, size = 26.dp) else PlaySolidGlyph(it, size = 26.dp)
            }
            Spacer(Modifier.width(14.dp))
            SmallControl(Palette.Ink, Palette.AccentInk, onNext) { NextGlyph(it, size = 22.dp) }
        }
        Spacer(Modifier.height(8.dp))
    }
}

// Baris yang sudah lewat diredupkan, baris sekarang dibuat putih dan tebal,
// baris berikutnya redup lagi.
@Composable
private fun FullLyrics(modifier: Modifier, positionSec: () -> Float) {
    val lines: List<LyricLine> = SampleLyrics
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

    Column(modifier.verticalScroll(rememberScrollState())) {
        lines.forEachIndexed { i, line ->
            val isNow = i == index
            Text(
                line.text,
                color = when {
                    isNow -> Palette.Ink
                    i < index -> Palette.InkDim.copy(alpha = 0.45f)
                    else -> Palette.InkDim
                },
                fontSize = if (isNow) 20.sp else 17.sp,
                fontWeight = if (isNow) FontWeight.Bold else FontWeight.Normal,
                fontFamily = Type.Display,
                modifier = Modifier.padding(vertical = 7.dp),
            )
        }
    }
}

@Composable
private fun PlaybackBar(positionSec: () -> Float, durationSec: Int) {
    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .drawWithContent {
                    val fraction = if (durationSec > 0) (positionSec() / durationSec).coerceIn(0f, 1f) else 0f
                    val radius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(color = Palette.CardHigh, cornerRadius = radius)
                    drawRoundRect(
                        color = Palette.Accent,
                        size = androidx.compose.ui.geometry.Size(size.width * fraction, size.height),
                        cornerRadius = radius,
                    )
                },
        )
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            val elapsed = positionSec().toInt().coerceIn(0, durationSec)
            Text(
                "${formatClock(elapsed)}/${formatClock(durationSec)}",
                color = Palette.InkDim,
                fontSize = 11.sp,
                fontFamily = Type.Ui,
            )
        }
    }
}

@Composable
private fun SmallControl(background: Color, tint: Color, onClick: () -> Unit, glyph: @Composable (Color) -> Unit) {
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(background).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        glyph(tint)
    }
}
