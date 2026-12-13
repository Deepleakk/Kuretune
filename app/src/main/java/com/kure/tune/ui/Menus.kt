package com.kure.tune.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// Isi panel titik tiga. Satu baris bisa ditandai sudah aktif, dan yang belum
// tersambung ditandai SOON supaya tidak jadi tombol bohong.
data class MenuAction(
    val label: String,
    val glyph: @Composable (Color) -> Unit,
    val active: Boolean = false,
    val soon: Boolean = false,
    val onClick: () -> Unit = {},
)

data class ActionMenuTarget(
    val title: String,
    val subtitle: String,
    val actions: List<MenuAction>,
)

// Panel titik tiga. Bukaannya selalu berhenti di 30% layar, bisa ditarik atau
// digulir, tapi mentok di 70% layar - tidak pernah menutupi satu layar penuh.
@Composable
fun ActionSheet(
    visible: Boolean,
    target: ActionMenuTarget?,
    onRequestClose: () -> Unit,
    onClosed: () -> Unit,
) {
    val slide = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(visible) {
        if (visible) {
            slide.animateTo(0.4f, tween(durationMillis = 320, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
        } else {
            slide.animateTo(1f, tween(durationMillis = 240))
            onClosed()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenHeight = with(LocalDensity.current) { maxHeight.toPx() }
        // Diambil di sini karena di dalam Column, maxHeight tidak bisa dipanggil lagi.
        val sheetHeight = maxHeight * 0.7f

        // Ketukan di luar panel menutup panelnya.
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { onRequestClose() } },
        )
        Column(Modifier.align(Alignment.BottomCenter)) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(sheetHeight)
                    .graphicsLayer { translationY = slide.value * screenHeight }
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Palette.CardHigh)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, delta ->
                                scope.launch {
                                    slide.snapTo((slide.value + delta / screenHeight).coerceIn(0.4f, 1f))
                                }
                            },
                            onDragEnd = {
                                if (slide.value > 0.72f) {
                                    scope.launch {
                                        slide.animateTo(1f, tween(durationMillis = 200))
                                        onRequestClose()
                                    }
                                } else {
                                    scope.launch { slide.animateTo(0.4f, tween(durationMillis = 200)) }
                                }
                            },
                            onDragCancel = { scope.launch { slide.animateTo(0.4f, tween(durationMillis = 200)) } },
                        )
                    }
                    .navigationBarsPadding(),
            ) {
                Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .width(44.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Palette.InkDim.copy(alpha = 0.55f)),
                    )
                }

                if (target != null) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                        Text(
                            target.title,
                            color = Palette.Ink,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Type.Display,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            target.subtitle,
                            color = Palette.InkDim,
                            fontSize = 11.sp,
                            fontFamily = Type.Ui,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    target?.actions?.forEach { action ->
                        MenuRowItem(action)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRowItem(action: MenuAction) {
    val enabled = !action.soon
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = action.onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
            action.glyph(if (action.active) Palette.Accent else Palette.InkDim)
        }
        Spacer(Modifier.width(14.dp))
        Text(
            action.label,
            color = when {
                !enabled -> Palette.InkDim
                action.active -> Palette.Accent
                else -> Palette.Ink
            },
            fontSize = 14.sp,
            fontFamily = Type.Ui,
            modifier = Modifier.weight(1f),
        )
        if (action.soon) {
            Text(
                "SOON",
                color = Palette.InkDim,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp,
                fontFamily = Type.Ui,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Palette.Card)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

/* ---------- Isi menu menurut konteks ---------- */

fun songMenu(
    liked: Boolean,
    inPlaylist: Boolean,
    downloaded: Boolean,
    onLike: () -> Unit,
    onAddToQueue: () -> Unit,
    onTogglePlaylist: () -> Unit,
    onToggleDownload: () -> Unit,
    onShare: () -> Unit,
): List<MenuAction> = listOf(
    MenuAction(if (liked) "Liked" else "Like", { HeartGlyph(it, filled = liked, size = 20.dp) }, active = liked, onClick = onLike),
    MenuAction("Add to queue", { QueueMusicGlyph(it, size = 18.dp) }, onClick = onAddToQueue),
    MenuAction(
        if (inPlaylist) "Remove from playlist" else "Add to playlist",
        { if (inPlaylist) PlaylistRemoveGlyph(it, size = 18.dp) else PlaylistAddGlyph(it, size = 18.dp) },
        active = inPlaylist,
        onClick = onTogglePlaylist,
    ),
    MenuAction(
        if (downloaded) "Remove download" else "Download",
        { if (downloaded) DownloadOffGlyph(it, size = 18.dp) else DownloadTrayGlyph(it, size = 18.dp) },
        active = downloaded,
        onClick = onToggleDownload,
    ),
    MenuAction("Share", { ShareGlyph(it, size = 18.dp) }, onClick = onShare),
    MenuAction("Info", { InfoGlyph(it, size = 18.dp) }, soon = true),
)

fun playlistMenu(
    downloaded: Boolean,
    onAddToQueue: () -> Unit,
    onToggleDownload: () -> Unit,
    onShare: () -> Unit,
): List<MenuAction> = listOf(
    MenuAction("Edit playlist", { EditGlyph(it, size = 18.dp) }, soon = true),
    MenuAction("Rename", { EditGlyph(it, size = 18.dp) }, soon = true),
    MenuAction("Change cover", { SparkGlyph(it, size = 18.dp) }, soon = true),
    MenuAction("Add to queue", { QueueMusicGlyph(it, size = 18.dp) }, onClick = onAddToQueue),
    MenuAction(
        if (downloaded) "Remove download" else "Download playlist",
        { if (downloaded) DownloadOffGlyph(it, size = 18.dp) else DownloadTrayGlyph(it, size = 18.dp) },
        active = downloaded,
        onClick = onToggleDownload,
    ),
    MenuAction("Share", { ShareGlyph(it, size = 18.dp) }, onClick = onShare),
    MenuAction("Delete playlist", { TrashGlyph(it, size = 18.dp) }, soon = true),
)

// Untuk koleksi yang isinya daftar lagu (lagu lokal atau top list).
fun songListMenu(
    downloaded: Boolean,
    onAddToQueue: () -> Unit,
    onToggleDownload: () -> Unit,
    onShare: () -> Unit,
): List<MenuAction> = listOf(
    MenuAction("Add all to queue", { QueueMusicGlyph(it, size = 18.dp) }, onClick = onAddToQueue),
    MenuAction(
        if (downloaded) "Remove download" else "Download all",
        { if (downloaded) DownloadOffGlyph(it, size = 18.dp) else DownloadTrayGlyph(it, size = 18.dp) },
        active = downloaded,
        onClick = onToggleDownload,
    ),
    MenuAction("Share", { ShareGlyph(it, size = 18.dp) }, onClick = onShare),
    MenuAction("Info", { InfoGlyph(it, size = 18.dp) }, soon = true),
)

// Membuka lembar share Android, jadi WhatsApp dan lainnya ikut muncul.
fun shareText(context: Context, title: String, subtitle: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, "$title — $subtitle")
    }
    runCatching { context.startActivity(Intent.createChooser(send, "Share")) }
}
