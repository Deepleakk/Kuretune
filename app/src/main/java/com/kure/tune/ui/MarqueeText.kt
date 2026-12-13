package com.kure.tune.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// Judul yang terlalu panjang digeser ke kiri sampai ujungnya kelihatan, lalu
// berhenti dua detik dan mengulang dari awal. Dipakai mini player dan player besar.
@Composable
fun MarqueeText(
    text: String,
    style: TextStyle,
    color: Color,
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
