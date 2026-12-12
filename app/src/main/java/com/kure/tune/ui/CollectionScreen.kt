package com.kure.tune.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.kure.tune.data.Item
import com.kure.tune.data.formatDuration
import com.kure.tune.data.totalDurationText
import kotlin.math.roundToInt

// Layar satu koleksi: liked songs, cached, downloaded, isi playlist, lagu lokal,
// atau top list. Yang punya sampul memakai kepala bergambar 1:1; yang tidak
// (lagu lokal dan top list) langsung memakai bar tipis berisi tombol kembali.
data class CollectionDetail(
    val title: String,
    val tracks: List<Item>,
    val tone: Int = 0,
    val hasHero: Boolean = true,
)

private enum class CollectionView { List, Grid2, Grid3 }

private enum class CollectionSort(val label: String) {
    Name("Name"),
    Artist("Artist"),
    Duration("Duration"),
    Custom("Custom order"),
}

@Composable
fun CollectionScreen(
    detail: CollectionDetail,
    onBack: () -> Unit,
    onOpen: (Item) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember(detail) { mutableStateOf("") }
    var searchOpen by remember(detail) { mutableStateOf(false) }
    var view by rememberSaveable { mutableStateOf(CollectionView.List) }
    var sort by rememberSaveable { mutableStateOf(CollectionSort.Name) }
    var ascending by rememberSaveable { mutableStateOf(true) }
    var unlocked by rememberSaveable { mutableStateOf(false) }
    // Urutan sendiri hanya untuk tampilan daftar. Tata letak grid selalu urut
    // menurut pilihan sortir, tidak bisa diatur manual.
    var order by remember(detail) { mutableStateOf(detail.tracks) }

    val customAllowed = view == CollectionView.List
    val activeSort = if (!customAllowed && sort == CollectionSort.Custom) CollectionSort.Name else sort
    val reorderable = customAllowed && activeSort == CollectionSort.Custom && unlocked && query.isBlank()

    val visible = remember(order, activeSort, ascending, query) {
        val base = if (activeSort == CollectionSort.Custom) {
            order
        } else {
            val comparator: Comparator<Item> = when (activeSort) {
                CollectionSort.Name -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
                CollectionSort.Artist -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.uploader }
                CollectionSort.Duration -> compareBy { it.durationSec }
                CollectionSort.Custom -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
            }
            order.sortedWith(if (ascending) comparator else comparator.reversed())
        }
        val needle = query.trim()
        if (needle.isEmpty()) {
            base
        } else {
            base.filter { it.title.contains(needle, true) || it.uploader.contains(needle, true) }
        }
    }

    fun move(from: Int, steps: Int) {
        val target = from + steps
        if (target !in order.indices) return
        val list = order.toMutableList()
        list.add(target, list.removeAt(from))
        order = list
    }

    Box(modifier.fillMaxSize()) {
        // Latar memakai warna gelap yang sama dengan wallpaper, bukan hitam bawaan.
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Palette.Paper, Palette.Deep))))

        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            if (detail.hasHero) {
                HeroBlock(
                    detail = detail,
                    onBack = onBack,
                    onToggleSearch = { searchOpen = !searchOpen },
                )
            } else {
                CompactHeader(
                    title = detail.title,
                    onBack = onBack,
                    onToggleSearch = { searchOpen = !searchOpen },
                )
            }

            Column(Modifier.padding(horizontal = 16.dp)) {
                if (searchOpen) {
                    Spacer(Modifier.height(12.dp))
                    SearchField(query) { query = it }
                }

                if (detail.hasHero) {
                    Spacer(Modifier.height(16.dp))
                    ActionIcons()
                    Spacer(Modifier.height(14.dp))
                    PlayAllButton { detail.tracks.firstOrNull()?.let(onOpen) }
                    Spacer(Modifier.height(22.dp))
                } else {
                    Spacer(Modifier.height(16.dp))
                }

                CollectionToolbar(
                    view = view,
                    sort = activeSort,
                    ascending = ascending,
                    customAllowed = customAllowed,
                    unlocked = unlocked,
                    onView = { view = it },
                    onSort = { sort = it },
                    onDirection = { ascending = !ascending },
                    onToggleLock = { unlocked = !unlocked },
                )

                Spacer(Modifier.height(14.dp))

                if (visible.isEmpty()) {
                    Text(
                        "Nothing matches that name.",
                        color = Palette.InkDim,
                        fontSize = 13.sp,
                        fontFamily = Type.Ui,
                        modifier = Modifier.padding(vertical = 18.dp),
                    )
                } else {
                    when (view) {
                        CollectionView.List -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            visible.forEachIndexed { index, item ->
                                CollectionRow(
                                    item = item,
                                    showHandle = reorderable,
                                    onClick = { onOpen(item) },
                                    onMove = { steps -> move(index, steps) },
                                )
                            }
                        }
                        CollectionView.Grid2 -> CollectionGrid(visible, columns = 2, onOpen = onOpen)
                        CollectionView.Grid3 -> CollectionGrid(visible, columns = 3, onOpen = onOpen)
                    }
                }

                Spacer(Modifier.height(140.dp))
            }
        }
    }
}

/* ---------- Kepala ---------- */

@Composable
private fun HeroBlock(detail: CollectionDetail, onBack: () -> Unit, onToggleSearch: () -> Unit) {
    val seconds = detail.tracks.sumOf { it.durationSec }

    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        CollageThumb(detail.tracks, Modifier.fillMaxSize())

        // Shade: bagian bawah sampul menjadi gelap supaya tulisan terbaca, dan
        // menyatu dengan latar di bawahnya.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.52f)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.45f to Palette.Paper.copy(alpha = 0.55f),
                        1.0f to Palette.Paper,
                    ),
                ),
        )

        Row(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(10.dp)) {
            RoundIcon(onClick = onBack) { BackGlyph(it) }
        }
        Row(
            Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RoundIcon(onClick = onToggleSearch) { SearchLineGlyph(it) }
            // Titik tiga sengaja belum bisa ditekan.
            RoundIcon(onClick = null) { DotsGlyph(it) }
        }

        Column(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            Text(
                detail.title,
                color = Palette.Ink,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = Type.Display,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                totalDurationText(detail.tracks.size, seconds),
                color = Palette.InkDim,
                fontSize = 11.sp,
                fontFamily = Type.Ui,
            )
        }
    }
}

@Composable
private fun CompactHeader(title: String, onBack: () -> Unit, onToggleSearch: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIcon(onClick = onBack) { BackGlyph(it) }
        Spacer(Modifier.width(12.dp))
        Text(
            title,
            color = Palette.Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = Type.Display,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        RoundIcon(onClick = onToggleSearch) { SearchLineGlyph(it) }
        Spacer(Modifier.width(8.dp))
        RoundIcon(onClick = null) { DotsGlyph(it) }
    }
}

@Composable
private fun RoundIcon(onClick: (() -> Unit)?, glyph: @Composable (Color) -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Palette.Deep.copy(alpha = 0.55f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        glyph(Palette.Ink)
    }
}

/* ---------- Sampul kolase ---------- */

@Composable
private fun CollageThumb(tracks: List<Item>, modifier: Modifier) {
    val tiles = tracks.take(4)
    val gap = 3.dp

    BoxWithConstraints(modifier.background(Palette.Deep)) {
        val halfW = (maxWidth - gap) / 2
        val halfH = (maxHeight - gap) / 2

        when (tiles.size) {
            0 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                MusicNoteGlyph(Palette.InkDim, size = 44.dp)
            }
            1 -> Tile(tiles[0], Modifier.fillMaxSize())
            2 -> Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                Tile(tiles[0], Modifier.width(halfW).fillMaxHeight())
                Tile(tiles[1], Modifier.width(halfW).fillMaxHeight())
            }
            3 -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap)) {
                Tile(tiles[0], Modifier.fillMaxWidth().height(halfH))
                Row(Modifier.fillMaxWidth().height(halfH), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Tile(tiles[1], Modifier.width(halfW).fillMaxHeight())
                    Tile(tiles[2], Modifier.width(halfW).fillMaxHeight())
                }
            }
            else -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(Modifier.fillMaxWidth().height(halfH), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Tile(tiles[0], Modifier.width(halfW).fillMaxHeight())
                    Tile(tiles[1], Modifier.width(halfW).fillMaxHeight())
                }
                Row(Modifier.fillMaxWidth().height(halfH), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Tile(tiles[2], Modifier.width(halfW).fillMaxHeight())
                    Tile(tiles[3], Modifier.width(halfW).fillMaxHeight())
                }
            }
        }
    }
}

@Composable
private fun Tile(item: Item, modifier: Modifier) {
    Box(
        modifier.background(ToneColors[item.tone % ToneColors.size]),
        contentAlignment = Alignment.Center,
    ) {
        MusicNoteGlyph(Palette.Ink.copy(alpha = 0.7f), size = 30.dp)
    }
}

/* ---------- Tindakan di atas daftar ---------- */

@Composable
private fun ActionIcons() {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SmallAction { TrashGlyph(it, size = 18.dp) }
        SmallAction { DownloadTrayGlyph(it, size = 18.dp) }
        SmallAction { ShuffleGlyph(it, size = 18.dp) }
        SmallAction { EditGlyph(it, size = 18.dp) }
    }
}

// Belum tersambung ke apa pun, jadi sengaja tidak bisa ditekan.
@Composable
private fun SmallAction(glyph: @Composable (Color) -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Palette.CardHigh)
            .border(1.dp, Palette.Rule, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        glyph(Palette.Ink)
    }
}

@Composable
private fun PlayAllButton(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(50))
            .background(Palette.Accent)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        PlaySolidGlyph(Palette.AccentInk, size = 16.dp)
        Spacer(Modifier.width(9.dp))
        Text("Play all", color = Palette.AccentInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Ui)
    }
}

/* ---------- Sortir dan tata letak ---------- */

@Composable
private fun CollectionToolbar(
    view: CollectionView,
    sort: CollectionSort,
    ascending: Boolean,
    customAllowed: Boolean,
    unlocked: Boolean,
    onView: (CollectionView) -> Unit,
    onSort: (CollectionSort) -> Unit,
    onDirection: () -> Unit,
    onToggleLock: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (customAllowed && sort == CollectionSort.Custom) {
            RoundIcon(onClick = onToggleLock) { LockGlyph(it, closed = !unlocked) }
            Spacer(Modifier.width(8.dp))
        }

        SortControl(
            sort = sort,
            ascending = ascending,
            customAllowed = customAllowed,
            onSort = onSort,
            onDirection = onDirection,
        )

        Spacer(Modifier.weight(1f))

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            LayoutButton(view == CollectionView.List, onClick = { onView(CollectionView.List) }) { ListViewGlyph(it) }
            LayoutButton(view == CollectionView.Grid2, onClick = { onView(CollectionView.Grid2) }) { GridViewGlyph(it, columns = 2) }
            LayoutButton(view == CollectionView.Grid3, onClick = { onView(CollectionView.Grid3) }) { GridViewGlyph(it, columns = 3) }
        }
    }
}

@Composable
private fun SortControl(
    sort: CollectionSort,
    ascending: Boolean,
    customAllowed: Boolean,
    onSort: (CollectionSort) -> Unit,
    onDirection: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    var chipHeight by remember { mutableStateOf(0) }

    Box {
        Row(
            Modifier
                .onGloballyPositioned { chipHeight = it.size.height }
                .clip(RoundedCornerShape(50))
                .background(Palette.Card.copy(alpha = 0.92f))
                .border(1.dp, Palette.Rule, RoundedCornerShape(50)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .clickable { open = true }
                    .widthIn(min = 160.dp)
                    .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Sort by · ${sort.label}", color = Palette.Ink, fontSize = 12.sp, fontFamily = Type.Ui)
            }
            Box(Modifier.clickable { onDirection() }.padding(horizontal = 9.dp, vertical = 10.dp)) {
                SortArrowGlyph(Palette.Accent, ascending, size = 14.dp)
            }
        }

        if (open) {
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(0, chipHeight + 6),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    Modifier
                        .width(238.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Palette.CardHigh)
                        .border(1.dp, Palette.Rule, RoundedCornerShape(14.dp))
                        .padding(vertical = 6.dp),
                ) {
                    CollectionSort.entries.forEach { key ->
                        val enabled = customAllowed || key != CollectionSort.Custom
                        Row(
                            Modifier
                                .clickable(enabled = enabled) {
                                    onSort(key)
                                    open = false
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                key.label,
                                color = when {
                                    !enabled -> Palette.InkDim.copy(alpha = 0.5f)
                                    key == sort -> Palette.Accent
                                    else -> Palette.Ink
                                },
                                fontSize = 13.sp,
                                fontFamily = Type.Ui,
                            )
                            if (key == sort) {
                                Spacer(Modifier.width(12.dp))
                                CheckGlyph(Palette.Accent, size = 14.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LayoutButton(active: Boolean, onClick: () -> Unit, glyph: @Composable (Color) -> Unit) {
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(if (active) Palette.CardHigh else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        glyph(if (active) Palette.Accent else Palette.InkDim)
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Palette.Card.copy(alpha = 0.92f))
            .border(1.dp, Palette.Rule, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchLineGlyph(Palette.InkDim, size = 16.dp)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Search in this collection", color = Palette.InkDim, fontSize = 13.sp, fontFamily = Type.Ui)
            }
            BasicTextField(
                value = query,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(color = Palette.Ink, fontSize = 13.sp, fontFamily = Type.Ui),
                cursorBrush = SolidColor(Palette.Accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Box(Modifier.clickable { onChange("") }) {
                Text("Clear", color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
            }
        }
    }
}

/* ---------- Daftar isi ---------- */

@Composable
private fun CollectionRow(
    item: Item,
    showHandle: Boolean,
    onClick: () -> Unit,
    onMove: (Int) -> Unit,
) {
    var dragY by remember { mutableStateOf(0f) }
    var rowHeight by remember { mutableStateOf(1f) }

    Row(
        Modifier
            .fillMaxWidth()
            .onSizeChanged { rowHeight = it.height.toFloat().coerceAtLeast(1f) }
            .graphicsLayer { translationY = dragY }
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 6.dp, top = 9.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(ToneColors[item.tone % ToneColors.size]))
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.uploader, color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(formatDuration(item.durationSec), color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)

        if (showHandle) {
            Box(
                Modifier
                    .padding(start = 10.dp, end = 6.dp)
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, delta -> dragY += delta },
                            onDragEnd = {
                                val steps = (dragY / rowHeight).roundToInt()
                                dragY = 0f
                                if (steps != 0) onMove(steps)
                            },
                            onDragCancel = { dragY = 0f },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                HandleGlyph(Palette.InkDim, size = 20.dp)
            }
        }
    }
}

@Composable
private fun CollectionGrid(items: List<Item>, columns: Int, onOpen: (Item) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item ->
                    Box(Modifier.weight(1f)) { GridCard(item, columns, onOpen) }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun GridCard(item: Item, columns: Int, onOpen: (Item) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .clickable { onOpen(item) }
            .padding(8.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(ToneColors[item.tone % ToneColors.size]),
            contentAlignment = Alignment.Center,
        ) {
            MusicNoteGlyph(Palette.Ink.copy(alpha = 0.7f), size = 24.dp)
        }
        Spacer(Modifier.height(7.dp))
        Text(item.title, color = Palette.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (columns == 2) {
            Text(item.uploader, color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
