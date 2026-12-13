package com.kure.tune.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kure.tune.R

// Ikon diambil dari Material Symbols Outlined (Google, Apache License 2.0).
// Berkas vektornya ada di res/drawable dengan awalan ms_, satu ikon satu berkas.
// Asal-usul dan lisensinya dicatat di docs/ICONS.md.
//
// Cara memanggilnya tidak berubah: tetap fungsi dengan warna dan ukuran, jadi
// semua pemanggil di layar-layar lain tidak perlu disentuh.

@Composable
private fun VectorGlyph(res: Int, color: Color, size: Dp) {
    Icon(
        painter = painterResource(res),
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(size),
    )
}

/* ---------- Ikon Material Symbols ---------- */

@Composable
fun UserGlyph(color: Color, size: Dp = 22.dp) = VectorGlyph(R.drawable.ms_person, color, size)

@Composable
fun HeartGlyph(color: Color, filled: Boolean = false, size: Dp = 20.dp) =
    VectorGlyph(if (filled) R.drawable.ms_favorite else R.drawable.ms_favorite_border, color, size)

@Composable
fun DeviceGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_smartphone, color, size)

@Composable
fun DownloadTrayGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_download, color, size)

@Composable
fun CacheGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_cloud, color, size)

@Composable
fun TrendGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_trending_up, color, size)

@Composable
fun ClockGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_schedule, color, size)

@Composable
fun SparkGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_auto_awesome, color, size)

@Composable
fun StarGlyph(color: Color, filled: Boolean = false, size: Dp = 18.dp) =
    VectorGlyph(if (filled) R.drawable.ms_star else R.drawable.ms_star_border, color, size)

@Composable
fun ListViewGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_format_list_bulleted, color, size)

@Composable
fun GridViewGlyph(color: Color, size: Dp = 18.dp, columns: Int) =
    VectorGlyph(if (columns >= 3) R.drawable.ms_apps else R.drawable.ms_grid_view, color, size)

@Composable
fun SortArrowGlyph(color: Color, ascending: Boolean, size: Dp = 14.dp) =
    VectorGlyph(if (ascending) R.drawable.ms_arrow_upward else R.drawable.ms_arrow_downward, color, size)

@Composable
fun SearchLineGlyph(color: Color, size: Dp = 17.dp) = VectorGlyph(R.drawable.ms_search, color, size)

@Composable
fun PlaySolidGlyph(color: Color, size: Dp = 14.dp) = VectorGlyph(R.drawable.ms_play_arrow, color, size)

@Composable
fun PlusRingGlyph(color: Color, size: Dp = 16.dp) = VectorGlyph(R.drawable.ms_add_circle, color, size)

@Composable
fun CheckGlyph(color: Color, size: Dp = 16.dp) = VectorGlyph(R.drawable.ms_check, color, size)

@Composable
fun PrevGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_skip_previous, color, size)

@Composable
fun NextGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_skip_next, color, size)

@Composable
fun PauseGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_pause, color, size)

@Composable
fun ArrowRightGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_arrow_forward, color, size)

@Composable
fun SettingsGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_tune, color, size)

@Composable
fun HistoryGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_history, color, size)

@Composable
fun UpdatesGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_system_update, color, size)

@Composable
fun BackGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_arrow_back, color, size)

@Composable
fun DotsGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_more_vert, color, size)

@Composable
fun MusicNoteGlyph(color: Color, size: Dp = 22.dp) = VectorGlyph(R.drawable.ms_music_note, color, size)

@Composable
fun TrashGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_delete, color, size)

@Composable
fun ShuffleGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_shuffle, color, size)

@Composable
fun EditGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_edit, color, size)

@Composable
fun LockGlyph(color: Color, size: Dp = 18.dp, closed: Boolean) =
    VectorGlyph(if (closed) R.drawable.ms_lock else R.drawable.ms_lock_open, color, size)

@Composable
fun HandleGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_drag_handle, color, size)

@Composable
fun HomeNavGlyph(color: Color, size: Dp = 22.dp) = VectorGlyph(R.drawable.ms_home, color, size)

@Composable
fun AddGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_add, color, size)

@Composable
fun ThumbUpGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_thumb_up, color, size)

@Composable
fun ThumbDownGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_thumb_down, color, size)

@Composable
fun ShareGlyph(color: Color, size: Dp = 20.dp) = VectorGlyph(R.drawable.ms_share, color, size)

@Composable
fun QueueMusicGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_queue_music, color, size)

@Composable
fun InfoGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_info, color, size)

@Composable
fun LyricsGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_lyrics, color, size)

@Composable
fun RepeatGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_repeat, color, size)

@Composable
fun RepeatOneGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_repeat_one, color, size)

@Composable
fun PlaylistAddGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_playlist_add, color, size)

// Ikon yang berubah saat keadaannya berubah: sudah masuk playlist atau sudah diunduh.
@Composable
fun PlaylistRemoveGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_playlist_remove, color, size)

@Composable
fun DownloadOffGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_file_download_off, color, size)

// Infinite: memuat lagu baru terus tanpa henti.
@Composable
fun InfinityGlyph(color: Color, size: Dp = 18.dp) = VectorGlyph(R.drawable.ms_all_inclusive, color, size)

/* ---------- Satu-satunya ikon yang digambar sendiri ---------- */

// Material Symbols tidak punya ikon GitHub, jadi yang ini tetap digambar tangan:
// kepala bulat, dua telinga, dua mata.
@Composable
fun GitHubGlyph(color: Color, size: Dp = 22.dp) = CanvasIcon(size) { s ->
    val stroke = 1.6.dp.toPx()
    drawCircle(color, radius = s * 0.32f, center = Offset(s * 0.5f, s * 0.54f), style = Stroke(stroke))
    val left = Path().apply {
        moveTo(s * 0.26f, s * 0.32f); lineTo(s * 0.24f, s * 0.08f); lineTo(s * 0.46f, s * 0.24f); close()
    }
    val right = Path().apply {
        moveTo(s * 0.74f, s * 0.32f); lineTo(s * 0.76f, s * 0.08f); lineTo(s * 0.54f, s * 0.24f); close()
    }
    drawPath(left, color, style = Stroke(stroke, join = StrokeJoin.Round))
    drawPath(right, color, style = Stroke(stroke, join = StrokeJoin.Round))
    drawCircle(color, radius = stroke * 0.9f, center = Offset(s * 0.40f, s * 0.52f))
    drawCircle(color, radius = stroke * 0.9f, center = Offset(s * 0.60f, s * 0.52f))
}

@Composable
private fun CanvasIcon(iconSize: Dp, draw: DrawScope.(Float) -> Unit) {
    // Nilai yang dioper ke gambar adalah lebar kanvas dalam piksel, bukan ukuran dp.
    Canvas(Modifier.size(iconSize)) { draw(size.width) }
}
