package com.kure.tune.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kure.tune.data.Item
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Mini player. Muncul membesar dari balik dock (titik pusatnya di tombol search),
// dan ditutup dengan cara diseret ke bawah.
@Composable
fun MiniPlayer(
    item: Item,
    visible: Boolean,
    isPlaying: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onTogglePlay: () -> Unit,
    onDismiss: () -> Unit,
    onClosed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    val drag = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(visible) {
        if (visible) {
            drag.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 340, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
        } else {
            // Animasi pembukaannya dibalik, baru komponennya dilepas.
            progress.animateTo(0f, tween(durationMillis = 200))
            onClosed()
        }
    }

    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(66.dp)
            .graphicsLayer {
                val p = progress.value
                alpha = p
                scaleX = 0.35f + 0.65f * p
                scaleY = 0.35f + 0.65f * p
                // Titik tumbuhnya di bawah panel, tepat di tengah dock.
                transformOrigin = TransformOrigin(0.5f, 1.5f)
                translationY = drag.value
            }
            .clip(RoundedCornerShape(20.dp))
            .background(Palette.CardHigh)
            .border(1.dp, Palette.Rule, RoundedCornerShape(20.dp))
            .pointerInput(visible) {
                if (!visible) return@pointerInput
                val closeAt = 90.dp.toPx()
                detectVerticalDragGestures(
                    onVerticalDrag = { _, delta ->
                        scope.launch { drag.snapTo((drag.value + delta).coerceAtLeast(0f)) }
                    },
                    onDragEnd = {
                        if (drag.value > closeAt) {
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

// Judul yang terlalu panjang digeser ke kiri sampai ujungnya kelihatan, lalu
// berhenti dua detik dan mengulang dari awal.
@Composable
private fun MarqueeText(
    text: String,
    style: TextStyle,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    var boxWidth by remember { mutableStateOf(0) }
    val textWidth = remember(text, style) { measurer.measure(text, style).size.width }
    val travel = (textWidth - boxWidth).coerceAtLeast(0)
    val offset = remember { Animatable(0f) }

    LaunchedEffect(travel, boxWidth) {
        offset.snapTo(0f)
        if (travel <= 0) return@LaunchedEffect
        // Makin jauh jarak gesernya, makin lama durasinya, supaya kecepatannya tetap.
        val duration = with(density) { travel.toDp().value * 60f }.toInt().coerceIn(2500, 14000)

        while (true) {
            offset.animateTo(-travel.toFloat(), tween(durationMillis = duration, easing = LinearEasing))
            delay(2000)
            offset.snapTo(0f)
            delay(700)
        }
    }

    Box(modifier.clipToBounds().onSizeChanged { boxWidth = it.width }) {
        Text(
            text = text,
            color = color,
            style = style,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.offset { IntOffset(offset.value.roundToInt(), 0) },
        )
    }
}
