package com.kure.tune.ui

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kure.tune.data.Item
import kotlin.math.ceil
import kotlin.math.roundToInt

// Kartu mana yang titik tiganya ditekan, plus kotak tombolnya di koordinat
// root. Kotak itu jadi titik pusat lingkaran reveal dan patokan arah buka.
data class MenuTarget(val item: Item, val anchor: Rect)

private val MenuEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private const val OpenMs = 340
private const val CloseMs = 260

// Panel melayang yang tumbuh dari titik tiga. Bukan bottom sheet: posisinya
// mengikuti tombol, latar halaman diburamkan, dan panel muncul lewat lingkaran
// yang membesar (docs/UI-SPEC.md bagian 7).
@Composable
fun MenuOverlay(
    target: MenuTarget,
    visible: Boolean,
    reaction: String?,
    onReaction: (String?) -> Unit,
    onDismiss: () -> Unit,
    onClosed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var rootSize by remember { mutableStateOf(Size.Zero) }
    var panelSize by remember { mutableStateOf(Size.Zero) }
    var hint by remember { mutableStateOf<String?>(null) }
    val reveal = remember { Animatable(0f) }

    // Di bawah Android 12 tidak ada blur, jadi latar digelapkan saja.
    val dimFallback = Build.VERSION.SDK_INT < Build.VERSION_CODES.S

    BackHandler(enabled = visible) { onDismiss() }

    val marginPx = with(density) { 8.dp.toPx() }
    val panelWidth = with(density) {
        val cap = 280.dp.toPx()
        val roomy = rootSize.width - marginPx * 2f
        (if (roomy <= 0f) cap else minOf(cap, roomy)).coerceAtLeast(1f)
    }

    val placement = if (panelSize.width > 0f && rootSize.width > 0f) {
        placeMenu(target.anchor, panelSize, rootSize, marginPx)
    } else {
        null
    }

    // Lingkaran harus melewati sudut terjauh, kalau tidak sudut panel terpotong.
    val fullRadius = placement?.let { ceil(revealRadius(it.revealCenter, panelSize)) + 1f } ?: 0f

    LaunchedEffect(placement, visible) {
        if (placement == null) return@LaunchedEffect
        if (visible) {
            reveal.animateTo(fullRadius, tween(durationMillis = OpenMs, easing = MenuEase))
        } else {
            reveal.animateTo(0f, tween(durationMillis = CloseMs, easing = MenuEase))
            onClosed()
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .onSizeChanged { rootSize = Size(it.width.toFloat(), it.height.toFloat()) },
    ) {
        // Lapisan penangkap sentuhan: satu ketukan di luar panel menutup panel.
        Box(
            Modifier
                .fillMaxSize()
                .background(if (dimFallback) Palette.Paper.copy(alpha = 0.55f) else Color.Transparent)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            // Consume semua sentuhan supaya halaman di belakang
                            // tidak ikut tergulir saat panel terbuka.
                            event.changes.forEach { it.consume() }
                            if (event.type == PointerEventType.Release) onDismiss()
                        }
                }
                },
        )

        // Panel selalu ikut tersusun supaya tingginya bisa diukur; radius reveal
        // mulai dari 0, jadi sebelum terukur panelnya memang belum terlihat.
        val panelOffset = placement?.topLeft ?: Offset.Zero
        val revealShape = CircleRevealShape(
            center = placement?.revealCenter ?: Offset.Zero,
            radius = with(density) { reveal.value.toDp() },
            corner = 16.dp,
        )

        Box(
            Modifier
                .offset { IntOffset(panelOffset.x.roundToInt(), panelOffset.y.roundToInt()) }
                .width(with(density) { panelWidth.toDp() })
                .onSizeChanged { panelSize = Size(it.width.toFloat(), it.height.toFloat()) }
                .clip(revealShape),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Palette.CardHigh)
                    .border(1.dp, Palette.Edge, RoundedCornerShape(16.dp)),
            ) {
                Row(Modifier.fillMaxWidth().height(52.dp)) {
                    QuickButton(
                        label = "Like",
                        active = reaction == "like",
                        modifier = Modifier.weight(1f),
                        glyph = { ThumbUpGlyph(if (reaction == "like") Palette.Accent else Palette.Ink) },
                        onClick = { onReaction(if (reaction == "like") null else "like") },
                    )
                    QuickDivider()
                    QuickButton(
                        label = "Dislike",
                        active = reaction == "dislike",
                        modifier = Modifier.weight(1f),
                        glyph = { ThumbDownGlyph(if (reaction == "dislike") Palette.Accent else Palette.Ink) },
                        onClick = { onReaction(if (reaction == "dislike") null else "dislike") },
                    )
                    QuickDivider()
                    QuickButton(
                        label = "Share",
                        active = false,
                        modifier = Modifier.weight(1f),
                        glyph = { ShareGlyph(Palette.Ink) },
                        onClick = {
                            val ok = runCatching {
                                clipboard.setText(AnnotatedString(target.item.title))
                            }.isSuccess
                            if (!ok) {
                                hint = "Could not copy this time"
                            } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                                // Android 13 ke atas sudah menampilkan konfirmasi sendiri.
                                Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                            }
                        },
                    )
                }

                Hairline()
                ActionRow("Add to playlist") { QueueMusicGlyph(Palette.InkDim) }
                Hairline()
                ActionRow("Download") { DownloadTrayGlyph(Palette.InkDim) }
                Hairline()
                ActionRow("Info") { InfoGlyph(Palette.InkDim) }

                hint?.let { text ->
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Hair))
                    Text(
                        text,
                        color = Palette.Accent,
                        fontSize = 12.sp,
                        fontFamily = Type.Ui,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickDivider() {
    Box(Modifier.width(1.dp).fillMaxHeight().background(Palette.Hair))
}

@Composable
private fun Hairline() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Hair))
}

@Composable
private fun QuickButton(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    glyph: @Composable () -> Unit,
) {
    Box(
        modifier
            .fillMaxHeight()
            .toggleable(value = active, role = Role.Button, onValueChange = { onClick() })
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        glyph()
    }
}

// Baris tindakan. Semuanya belum tersambung ke data, jadi tampil nonaktif
// dengan pil SOON seperti versi web.
@Composable
private fun ActionRow(label: String, glyph: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        glyph()
        Text(
            label,
            color = Palette.InkDim,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = Type.Ui,
            modifier = Modifier.weight(1f),
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            border = BorderStroke(1.dp, Palette.Hair),
        ) {
            Text(
                "SOON",
                color = Palette.InkDim,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                fontFamily = Type.Ui,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}
