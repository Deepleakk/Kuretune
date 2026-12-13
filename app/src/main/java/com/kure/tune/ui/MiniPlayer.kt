package com.kure.tune.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kure.tune.data.Item
import kotlinx.coroutines.launch

// Kotak mini player dan kotak thumbnya di koordinat layar. Dipakai player besar
// supaya thumbnya bisa bergerak dari pojok kiri mini ke tengah layar.
data class MiniGeometry(val bar: Rect, val thumb: Rect)

// Mini player. Muncul membesar dari balik dock, dibuka jadi player besar dengan
// diseret ke atas atau ditekan, dan ditutup dengan diseret ke bawah.
@Composable
fun MiniPlayer(
    item: Item,
    visible: Boolean,
    isPlaying: Boolean,
    interactive: Boolean,
    playerFade: () -> Float,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onTogglePlay: () -> Unit,
    onOpenPlayer: () -> Unit,
    onGeometry: (MiniGeometry) -> Unit,
    onDismiss: () -> Unit,
    onClosed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reveal = remember { Animatable(0f) }
    val drag = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    var barBounds by remember { mutableStateOf(Rect.Zero) }
    var thumbBounds by remember { mutableStateOf(Rect.Zero) }

    LaunchedEffect(barBounds, thumbBounds) {
        if (barBounds.width > 0f && thumbBounds.width > 0f) {
            onGeometry(MiniGeometry(barBounds, thumbBounds))
        }
    }

    LaunchedEffect(visible) {
        if (visible) {
            drag.snapTo(0f)
            reveal.animateTo(1f, tween(durationMillis = 340, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
        } else {
            // Animasi pembukaannya dibalik, baru komponennya dilepas.
            reveal.animateTo(0f, tween(durationMillis = 200))
            onClosed()
        }
    }

    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(66.dp)
            .onGloballyPositioned { barBounds = it.boundsInWindow() }
            .graphicsLayer {
                // Memudar saat player besar terbuka, supaya tidak ada dua tampilan
                // yang saling menumpuk.
                alpha = reveal.value * (1f - playerFade())
                scaleX = 0.35f + 0.65f * reveal.value
                scaleY = 0.35f + 0.65f * reveal.value
                transformOrigin = TransformOrigin(0.5f, 1.5f)
                translationY = drag.value
            }
            .clip(RoundedCornerShape(20.dp))
            .background(Palette.CardHigh)
            .border(1.dp, Palette.Edge, RoundedCornerShape(20.dp))
            .clickable(enabled = interactive) { onOpenPlayer() }
            .pointerInput(interactive) {
                if (!interactive) return@pointerInput
                val closeAt = 90.dp.toPx()
                val openAt = 42.dp.toPx()
                val upLimit = -60.dp.toPx()
                detectVerticalDragGestures(
                    onVerticalDrag = { _, delta ->
                        scope.launch {
                            drag.snapTo((drag.value + delta).coerceIn(upLimit, Float.MAX_VALUE))
                        }
                    },
                    onDragEnd = {
                        val moved = drag.value
                        if (moved < -openAt) {
                            scope.launch { drag.animateTo(0f, tween(durationMillis = 120)) }
                            onOpenPlayer()
                        } else if (moved > closeAt) {
                            scope.launch {
                                drag.animateTo(600f, tween(durationMillis = 160))
                                onDismiss()
                            }
                        } else {
                            scope.launch { drag.animateTo(0f, tween(durationMillis = 180)) }
                        }
                    },
                    onDragCancel = { scope.launch { drag.animateTo(0f, tween(durationMillis = 180)) } },
                )
            }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .onGloballyPositioned { thumbBounds = it.boundsInWindow() }
                .clip(RoundedCornerShape(12.dp))
                .background(ToneColors[item.tone % ToneColors.size]),
        )
        Spacer(Modifier.width(11.dp))

        Column(Modifier.weight(1f)) {
            MarqueeText(
                text = item.title,
                style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display),
                color = Palette.Ink,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                item.uploader,
                color = Palette.InkDim,
                fontSize = 11.sp,
                fontFamily = Type.Ui,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.width(6.dp))
        ControlButton(onClick = onPrev) { PrevGlyph(it, size = 19.dp) }
        ControlButton(onClick = onTogglePlay) {
            if (isPlaying) PauseGlyph(it, size = 20.dp) else PlaySolidGlyph(it, size = 20.dp)
        }
        ControlButton(onClick = onNext) { NextGlyph(it, size = 19.dp) }
    }
}

@Composable
private fun ControlButton(onClick: () -> Unit, glyph: @Composable (androidx.compose.ui.graphics.Color) -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        glyph(Palette.Ink)
    }
}
