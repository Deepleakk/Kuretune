package com.kure.tune.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kure.tune.data.Artists
import com.kure.tune.data.Collage
import com.kure.tune.data.Community
import com.kure.tune.data.Featured
import com.kure.tune.data.Forgotten
import com.kure.tune.data.Item
import com.kure.tune.data.ListenAgain
import com.kure.tune.data.Mixes
import com.kure.tune.data.Playlist
import com.kure.tune.data.QuickPicks
import com.kure.tune.data.formatDuration
import com.kure.tune.data.randomPills
import kotlin.random.Random

private enum class Tab { Home, Search, User }

// Bagian beranda dibuat sebagai tipe, bukan satu komposisi tetap: tiap tipe punya
// bentuk kartu dan ritme sendiri (docs/UI-SPEC.md 8).
private sealed interface HomeSection {
    data object Hero : HomeSection
    data object PlaylistList : HomeSection
    data object Collage : HomeSection
    data object Songs : HomeSection
    data object ForgottenRail : HomeSection
    data object ArtistRail : HomeSection
    data object MixGrid : HomeSection
    data object WideRail : HomeSection
}

@Composable
fun KuretuneApp() {
    var tab by remember { mutableStateOf(Tab.Home) }

    // Urutan bagian diacak tiap aplikasi dibuka, kecuali yang pertama dan terakhir.
    val order = remember { shuffledSections() }

    Box(Modifier.fillMaxSize()) {
        // Latar: 35% atas hijau, 65% bawah gelap. Bukan hitam pekat.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Palette.Canopy,
                        0.35f to Palette.CanopyMid,
                        0.62f to Palette.Paper,
                        1.0f to Palette.Deep,
                    ),
                ),
        )

        Box(Modifier.fillMaxSize().statusBarsPadding()) {
            when (tab) {
                Tab.Home -> HomeContent(order)
                Tab.Search -> PlaceholderScreen(
                    title = "Search",
                    note = "Searching arrives with the data layer. For now everything lives on Home.",
                )
                Tab.User -> UserScreen()
            }
        }

        // Dock melayang: jarak 15 dp dari bawah, ditambah ruang tombol sistem.
        FloatingDock(
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 15.dp),
        )
    }
}

private fun shuffledSections(): List<HomeSection> {
    val middle = listOf(
        HomeSection.PlaylistList,
        HomeSection.Collage,
        HomeSection.Songs,
        HomeSection.ForgottenRail,
        HomeSection.ArtistRail,
        HomeSection.MixGrid,
    ).shuffled(Random)
    return listOf(HomeSection.Hero) + middle + HomeSection.WideRail
}

@Composable
private fun HomeContent(order: List<HomeSection>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 110.dp),
    ) {
        item { Masthead() }
        item { Spacer(Modifier.height(14.dp)) }
        item { PillRow() }
        item { Spacer(Modifier.height(24.dp)) }

        order.forEach { section ->
            when (section) {
                HomeSection.Hero -> {
                    item { SectionLabel("Made for you") }
                    item { HeroCarousel() }
                }
                HomeSection.PlaylistList -> {
                    item { SectionLabel("From the community") }
                    item { CommunityRow(Community) }
                }
                HomeSection.Collage -> {
                    item { SectionLabel("Mixed shelf") }
                    item { CollageGrid(Collage) }
                }
                HomeSection.Songs -> {
                    item { SectionLabel("Quick picks") }
                    item { SongRows(QuickPicks) }
                }
                HomeSection.ForgottenRail -> {
                    item { SectionLabel("Forgotten playlists") }
                    item { NarrowRail(Forgotten) }
                }
                HomeSection.ArtistRail -> {
                    item { SectionLabel("Artists you play") }
                    item { ArtistRail() }
                }
                HomeSection.MixGrid -> {
                    item { SectionLabel("Mixes for tonight") }
                    item { MixGrid() }
                }
                HomeSection.WideRail -> {
                    item { SectionLabel("Listen again") }
                    item { WideRail(ListenAgain) }
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, note: String) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
        Text(title, color = Palette.Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = Type.Display)
        Spacer(Modifier.height(8.dp))
        Text(note, color = Palette.InkDim, fontSize = 14.sp, fontFamily = Type.Ui)
    }
}

/* ---------- Bagian atas ---------- */

@Composable
private fun Masthead() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            "Good evening, user",
            color = Palette.Ink,
            fontSize = Dimens.greeting,
            fontWeight = FontWeight.Bold,
            fontFamily = Type.Display,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Box(
            modifier = Modifier
                .size(Dimens.touch)
                .clip(CircleShape)
                .background(Palette.Card),
            contentAlignment = Alignment.Center,
        ) {
            Text("U", color = Palette.InkDim, fontSize = Dimens.itemSub, fontFamily = Type.Display)
        }
    }
}

// Pil saran: tanpa tanda #, isinya acak setiap aplikasi dibuka.
@Composable
private fun PillRow() {
    val pills = remember { randomPills() }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(pills) { label ->
            Surface(
                shape = RoundedCornerShape(50),
                color = Palette.Card.copy(alpha = 0.72f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Palette.Rule),
            ) {
                Text(
                    label,
                    color = Palette.InkDim,
                    fontSize = 13.sp,
                    fontFamily = Type.Ui,
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(Palette.Accent))
        Spacer(Modifier.width(8.dp))
        Text(text, color = Palette.Ink, fontSize = Dimens.sectionLabel, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display)
    }
}

/* ---------- Potongan kartu ---------- */

@Composable
private fun Thumb(tone: Int, modifier: Modifier, shape: Int = 10) {
    Box(
        modifier
            .clip(RoundedCornerShape(shape.dp))
            .background(ToneColors[tone % ToneColors.size]),
    )
}

@Composable
private fun TrackRow(item: Item, thumb: Dp = 40.dp) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Thumb(item.tone, Modifier.size(thumb), shape = 8)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.uploader, color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (item.durationSec > 0) {
            Text(formatDuration(item.durationSec), color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
        }
    }
}

/* ---------- 1. Sorotan besar (16:9) ---------- */

@Composable
private fun HeroCarousel() {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(Featured) { item ->
            Column(
                Modifier
                    .fillParentMaxWidth(0.88f)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.Card.copy(alpha = 0.9f)),
            ) {
                Thumb(item.tone, Modifier.fillMaxWidth().aspectRatio(16f / 9f), shape = 0)
                Column(Modifier.padding(start = 14.dp, top = 8.dp, bottom = 10.dp, end = 14.dp)) {
                    Text(item.title, color = Palette.Ink, fontSize = Dimens.cardTitle, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.uploader, color = Palette.InkDim, fontSize = Dimens.itemSub, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/* ---------- 2. Kartu playlist: tinggi tetap, geser mendatar, tanpa titik henti ---------- */

private val CommunityCardWidth = 318.dp
private val CommunityCardHeight = 372.dp

// LazyRow tanpa snapping: jari berhenti di mana saja, bukan lompat ke tengah
// kartu. Tinggi kartu dipatok supaya semua kartu sejajar walau jumlah lagunya beda.
@Composable
private fun CommunityRow(playlists: List<Playlist>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(playlists) { playlist ->
            PlaylistCard(playlist, Modifier.width(CommunityCardWidth).height(CommunityCardHeight))
        }
    }
}

@Composable
private fun PlaylistCard(playlist: Playlist, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Thumb(playlist.tone, Modifier.size(60.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(playlist.title, color = Palette.Ink, fontSize = Dimens.cardTitle, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(playlist.author, color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Hair))
        Spacer(Modifier.height(2.dp))

        // Maksimal lima lagu; ruang sisa diserap di sini supaya tombol tidak
        // bergeser saat jumlah lagunya lebih sedikit.
        Column(Modifier.weight(1f)) {
            playlist.tracks.take(5).forEach { track -> TrackRow(track, thumb = 34.dp) }
        }

        Spacer(Modifier.height(10.dp))

        // Play 70%, dua tombol lain berbagi 30%.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlayButton(Modifier.weight(7f))
            CircleAction(Modifier.weight(1.5f)) { DownloadGlyph(Palette.Ink) }
            CircleAction(Modifier.weight(1.5f)) { AddGlyph(Palette.Ink) }
        }
    }
}

@Composable
private fun PlayButton(modifier: Modifier) {
    Row(
        modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .background(Palette.Accent),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        PlayGlyph(Palette.AccentInk)
        Spacer(Modifier.width(8.dp))
        Text("Play", color = Palette.AccentInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Ui)
    }
}

@Composable
private fun CircleAction(modifier: Modifier, glyph: @Composable () -> Unit) {
    Box(
        modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .background(Palette.CardHigh),
        contentAlignment = Alignment.Center,
    ) {
        glyph()
    }
}

/* ---------- 3. Kolase asimetris: 1:1, 4:3, 16:9 dalam satu blok ---------- */

// Tinggi tiap petak dihitung dari lebar layar, bukan dari aspectRatio di dalam
// baris: dengan cara itu tepi bawah petak yang bersebelahan selalu sejajar dan
// tidak ada bidang kosong yang menganggur.
@Composable
private fun CollageGrid(items: List<Item>) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val gap = 10.dp
        val full = maxWidth

        // Baris 1: petak 1:1 di kiri, dua petak 4:3 bertumpuk di kanan.
        val rightW1 = (full - gap * 2) / 2.5f
        val row1H = rightW1 * 1.5f + gap
        val cell1H = (row1H - gap) / 2f
        val leftW1 = full - rightW1 - gap

        // Baris 3: petak 4:3 dan 1:1 dengan tinggi yang sama.
        val rightW3 = (full - gap) * 3f / 7f
        val row3H = rightW3
        val leftW3 = full - rightW3 - gap

        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                CollageCard(items[0], Modifier.width(leftW1).height(row1H))
                Column(
                    Modifier.width(rightW1),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    CollageCard(items[1], Modifier.fillMaxWidth().height(cell1H))
                    CollageCard(items[2], Modifier.fillMaxWidth().height(cell1H))
                }
            }
            CollageCard(items[3], Modifier.fillMaxWidth().height(full * 9f / 16f))
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                CollageCard(items[4], Modifier.width(leftW3).height(row3H))
                CollageCard(items[0], Modifier.width(rightW3).height(row3H))
            }
        }
    }
}

@Composable
private fun CollageCard(item: Item, modifier: Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.9f)),
    ) {
        Thumb(item.tone, Modifier.fillMaxSize(), shape = 0)
        Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
            Text(item.title, color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.uploader, color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/* ---------- 4. Baris lagu kecil ---------- */

@Composable
private fun SongRows(items: List<Item>) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.9f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        items.forEach { item -> TrackRow(item, thumb = 44.dp) }
    }
}

/* ---------- 5. Rel sempit 4:5 ---------- */

@Composable
private fun NarrowRail(items: List<Item>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items) { item ->
            Box(
                Modifier
                    .width(140.dp)
                    .aspectRatio(4f / 5f)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.Card.copy(alpha = 0.9f)),
            ) {
                Column {
                    Thumb(item.tone, Modifier.fillMaxWidth().aspectRatio(1f), shape = 0)
                    Column(Modifier.padding(start = 9.dp, end = 9.dp, top = 6.dp)) {
                        Text(item.title, color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.uploader, color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/* ---------- Penyanyi: rel bulat ---------- */

@Composable
private fun ArtistRail() {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        items(Artists) { artist ->
            Column(
                Modifier.width(84.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(
                    Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(ToneColors[artist.tone % ToneColors.size]),
                )
                Text(
                    artist.name,
                    color = Palette.InkDim,
                    fontSize = 11.sp,
                    fontFamily = Type.Ui,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/* ---------- Kartu 2:1 dua kolom ---------- */

@Composable
private fun MixGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Mixes.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { item ->
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(2f)
                            .clip(RoundedCornerShape(Dimens.radius))
                            .background(ToneColors[item.tone % ToneColors.size]),
                    ) {
                        Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
                            Text(item.title, color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.uploader, color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/* ---------- 6. Rel lebar 16:9 (selalu paling bawah) ---------- */

@Composable
private fun WideRail(items: List<Item>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items) { item ->
            Column(
                Modifier
                    .width(200.dp)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.Card.copy(alpha = 0.9f)),
            ) {
                Thumb(item.tone, Modifier.fillMaxWidth().aspectRatio(16f / 9f), shape = 0)
                Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 10.dp)) {
                    Text(item.title, color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.uploader, color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/* ---------- Dock ---------- */

@Composable
private fun FloatingDock(selected: Tab, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Palette.Card,
        border = androidx.compose.foundation.BorderStroke(1.dp, Palette.Rule),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DockButton(selected = selected == Tab.Home, onClick = { onSelect(Tab.Home) }) {
                HomeGlyph(if (selected == Tab.Home) Palette.Ink else Palette.InkDim)
            }
            SearchButton(onClick = { onSelect(Tab.Search) })
            DockButton(selected = selected == Tab.User, onClick = { onSelect(Tab.User) }) {
                UserGlyph(if (selected == Tab.User) Palette.Ink else Palette.InkDim)
            }
        }
    }
}

@Composable
private fun DockButton(selected: Boolean, onClick: () -> Unit, glyph: @Composable () -> Unit) {
    Box(
        Modifier
            .size(width = 52.dp, height = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        glyph()
    }
}

@Composable
private fun SearchButton(onClick: () -> Unit) {
    Box(
        Modifier
            .size(width = 64.dp, height = 56.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Palette.Accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        SearchGlyph(Palette.AccentInk)
    }
}

/* ---------- Ikon ---------- */

@Composable
private fun HomeGlyph(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()
        drawLine(color, Offset(w * 0.14f, h * 0.46f), Offset(w * 0.5f, h * 0.16f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.86f, h * 0.46f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.22f, h * 0.42f), Offset(w * 0.22f, h * 0.84f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.78f, h * 0.42f), Offset(w * 0.78f, h * 0.84f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.22f, h * 0.84f), Offset(w * 0.78f, h * 0.84f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun SearchGlyph(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
        val stroke = 2.dp.toPx()
        drawCircle(color, radius = size.width * 0.3f, center = Offset(size.width * 0.44f, size.height * 0.44f), style = Stroke(stroke))
        drawLine(color, Offset(size.width * 0.66f, size.height * 0.66f), Offset(size.width * 0.88f, size.height * 0.88f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun PlayGlyph(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(14.dp)) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.12f)
            lineTo(size.width * 0.88f, size.height * 0.5f)
            lineTo(size.width * 0.2f, size.height * 0.88f)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
private fun DownloadGlyph(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(16.dp)) {
        val s = size.width
        val stroke = 1.6.dp.toPx()
        drawLine(color, Offset(s * 0.5f, s * 0.08f), Offset(s * 0.5f, s * 0.62f), stroke, StrokeCap.Round)
        drawLine(color, Offset(s * 0.5f, s * 0.62f), Offset(s * 0.3f, s * 0.42f), stroke, StrokeCap.Round)
        drawLine(color, Offset(s * 0.5f, s * 0.62f), Offset(s * 0.7f, s * 0.42f), stroke, StrokeCap.Round)
        drawLine(color, Offset(s * 0.14f, s * 0.84f), Offset(s * 0.86f, s * 0.84f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun AddGlyph(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(16.dp)) {
        val s = size.width
        val stroke = 1.6.dp.toPx()
        drawLine(color, Offset(s * 0.5f, s * 0.14f), Offset(s * 0.5f, s * 0.86f), stroke, StrokeCap.Round)
        drawLine(color, Offset(s * 0.14f, s * 0.5f), Offset(s * 0.86f, s * 0.5f), stroke, StrokeCap.Round)
    }
}
