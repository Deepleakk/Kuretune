package com.kure.tune.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.kure.tune.data.LibraryPlaylists
import com.kure.tune.data.ListenAgain
import com.kure.tune.data.Playlist
import com.kure.tune.data.Shelf
import com.kure.tune.data.ShelfKind
import com.kure.tune.data.Shelves
import com.kure.tune.data.TopList
import com.kure.tune.data.formatDuration

private const val RepoUrl = "https://github.com/Deepleakk/Kuretune"

private enum class UserPill(val label: String) {
    Library("Library"),
    Playlists("Playlists"),
}

private enum class PlaylistView { List, Grid2, Grid3 }

private enum class SortKey(val label: String) {
    Name("Name"),
    Artist("Artist"),
    Added("Date added"),
    Tracks("Track count"),
    LastPlayed("Last played"),
}

// Layar user. Pil di bawah judul berlaku sebagai tab, bentuknya sama dengan pil
// saran di beranda. Isi tab Library memakai sistem kolase: satu petak lebar di
// atas, empat petak persegi panjang di bawahnya.
@Composable
fun UserScreen() {
    var pill by remember { mutableStateOf(UserPill.Library) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 120.dp),
    ) {
        Header()
        Spacer(Modifier.height(14.dp))
        PillTabs(pill) { pill = it }
        Spacer(Modifier.height(22.dp))

        when (pill) {
            UserPill.Library -> LibraryPane()
            UserPill.Playlists -> PlaylistPane()
        }
    }
}

/* ---------- Teks, kepala, dan pil tab ---------- */

@Composable
private fun Title(
    text: String,
    size: TextUnit,
    weight: FontWeight,
    color: Color = Palette.Ink,
    maxLines: Int = 1,
) {
    Text(
        text,
        color = color,
        fontSize = size,
        fontWeight = weight,
        fontFamily = Type.Display,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

// Kepala layar user: nama aplikasi di kiri, tombol profil di kanan.
@Composable
private fun Header() {
    var open by remember { mutableStateOf(false) }
    var buttonSize by remember { mutableStateOf(0) }

    Box {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Title("Kurētune", size = 26.sp, weight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(44.dp)
                    .onGloballyPositioned { buttonSize = it.size.height }
                    .clip(CircleShape)
                    .background(Palette.Card)
                    .border(1.dp, Palette.Rule, CircleShape)
                    .clickable { open = true },
                contentAlignment = Alignment.Center,
            ) {
                UserGlyph(Palette.Ink, size = 22.dp)
            }
        }

        if (open) {
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, buttonSize + 8),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                ProfilePanel()
            }
        }
    }
}

// Panel profil. Baris profil paling atas sengaja lebih besar dari baris lainnya.
@Composable
private fun ProfilePanel() {
    val context = LocalContext.current

    Column(
        Modifier
            .width(252.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Palette.CardHigh)
            .border(1.dp, Palette.Rule, RoundedCornerShape(18.dp)),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Palette.Accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                UserGlyph(Palette.Accent, size = 26.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Title("azén", size = 17.sp, weight = FontWeight.SemiBold)
                Text("Not signed in", color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
            }
        }

        Hairline()
        PanelRow("Settings") { SettingsGlyph(Palette.InkDim, size = 18.dp) }
        Hairline()
        PanelRow("History") { HistoryGlyph(Palette.InkDim, size = 18.dp) }
        Hairline()
        PanelRow("Updates") { UpdatesGlyph(Palette.InkDim, size = 18.dp) }

        // Dua label versi, diambil dari paket yang terpasang supaya selalu ikut
        // build terakhir. Pemeriksaan rilis GitHub menyusul.
        Row(
            Modifier.padding(start = 44.dp, end = 14.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VersionPill("release", appVersion(context))
            VersionPill("build", appBuild(context))
        }
    }
}

@Composable
private fun PanelRow(label: String, glyph: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        glyph()
        Spacer(Modifier.width(12.dp))
        Text(label, color = Palette.Ink, fontSize = 13.sp, fontFamily = Type.Ui)
    }
}

@Composable
private fun VersionPill(name: String, value: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Palette.Card)
            .border(1.dp, Palette.Hair, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, color = Palette.InkDim, fontSize = 9.sp, fontFamily = Type.Ui)
        Spacer(Modifier.width(5.dp))
        Text(value, color = Palette.Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Ui)
    }
}

@Composable
private fun Hairline() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Hair))
}

private fun appVersion(context: Context): String = runCatching {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "-"
}.getOrDefault("-")

private fun appBuild(context: Context): String = runCatching {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()
}.getOrDefault(0L).toString()

@Composable
private fun PillTabs(selected: UserPill, onSelect: (UserPill) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        UserPill.entries.forEach { item ->
            val active = item == selected
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (active) Palette.Accent else Palette.Card.copy(alpha = 0.72f))
                    .then(if (active) Modifier else Modifier.border(1.dp, Palette.Rule, RoundedCornerShape(50)))
                    .clickable { onSelect(item) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    item.label,
                    color = if (active) Palette.AccentInk else Palette.InkDim,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    fontFamily = Type.Ui,
                )
            }
        }
    }
}

// Judul bagian: ikon di kiri, namanya persis di kanan ikon.
@Composable
private fun SectionHead(text: String, glyph: @Composable (Color) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        glyph(Palette.Accent)
        Spacer(Modifier.width(9.dp))
        Title(text, size = 17.sp, weight = FontWeight.SemiBold)
    }
}

/* ---------- Tab Library ---------- */

@Composable
private fun LibraryPane() {
    Column(Modifier.fillMaxWidth()) {
        TopListCard()
        Spacer(Modifier.height(10.dp))
        ShelfGrid(Shelves)
        Spacer(Modifier.height(28.dp))

        SectionHead("Recently played", glyph = { ClockGlyph(it, size = 19.dp) })
        Spacer(Modifier.height(12.dp))
        RecentlyRail()
        Spacer(Modifier.height(28.dp))

        GitHubCard()
    }
}

// Petak lebar penuh: nomor urut, sampul kecil, judul, durasi.
@Composable
private fun TopListCard() {
    // Lima lagu dulu; sisanya dibuka lewat baris di bawah kartu.
    var expanded by remember { mutableStateOf(false) }
    val shown = if (expanded) TopList else TopList.take(5)

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TrendGlyph(Palette.Accent, size = 22.dp)
            Spacer(Modifier.width(10.dp))
            Title("Top list", size = 19.sp, weight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("This week", color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
        }
        Spacer(Modifier.height(14.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Hair))
        Spacer(Modifier.height(8.dp))
        shown.forEachIndexed { index, item ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${index + 1}",
                    color = if (index == 0) Palette.Accent else Palette.InkDim,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = Type.Ui,
                    modifier = Modifier.width(18.dp),
                )
                Box(Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(ToneColors[item.tone % ToneColors.size]))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.title, color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.uploader, color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(formatDuration(item.durationSec), color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
            }
        }

        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Hair))
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (expanded) "Show less" else "See all ${TopList.size} songs",
                color = Palette.Accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = Type.Ui,
            )
            Spacer(Modifier.weight(1f))
            ArrowRightGlyph(Palette.Accent, size = 16.dp)
        }
    }
}

// Empat petak sisanya: 2x2, persegi panjang, ikon di kiri lalu nama di kanan ikon.
@Composable
private fun ShelfGrid(shelves: List<Shelf>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        shelves.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { shelf -> ShelfCard(shelf, Modifier.weight(1f).height(92.dp)) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ShelfCard(shelf: Shelf, modifier: Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(Palette.CardHigh), contentAlignment = Alignment.Center) {
            when (shelf.kind) {
                ShelfKind.Liked -> HeartGlyph(Palette.Accent, size = 16.dp)
                ShelfKind.Local -> DeviceGlyph(Palette.Accent, size = 16.dp)
                ShelfKind.Downloaded -> DownloadTrayGlyph(Palette.Accent, size = 16.dp)
                ShelfKind.Cached -> CacheGlyph(Palette.Accent, size = 16.dp)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Title(shelf.title, size = 13.sp, weight = FontWeight.SemiBold)
            Text(shelf.count, color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RecentlyRail() {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(ListenAgain) { item ->
            Column(
                Modifier
                    .width(138.dp)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.Card.copy(alpha = 0.92f)),
            ) {
                Box(Modifier.fillMaxWidth().aspectRatio(1f).background(ToneColors[item.tone % ToneColors.size]))
                Column(Modifier.padding(start = 9.dp, end = 9.dp, top = 7.dp, bottom = 9.dp)) {
                    Title(item.title, size = 13.sp, weight = FontWeight.SemiBold)
                    Text(item.uploader, color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun GitHubCard() {
    val uriHandler = LocalUriHandler.current

    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GitHubGlyph(Palette.Ink, size = 22.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Title("Like this project?", size = 16.sp, weight = FontWeight.SemiBold)
                Text("Don't forget to give this project a star.", color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(50))
                .background(Palette.CardHigh)
                .border(1.dp, Palette.Rule, RoundedCornerShape(50))
                .clickable { runCatching { uriHandler.openUri(RepoUrl) } }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            StarGlyph(Palette.Accent, size = 18.dp)
            Spacer(Modifier.width(8.dp))
            Text("Star on GitHub", color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Ui)
        }
    }
}

/* ---------- Tab Playlists ---------- */

@Composable
private fun PlaylistPane() {
    var view by rememberSaveable { mutableStateOf(PlaylistView.List) }
    var sortKey by rememberSaveable { mutableStateOf(SortKey.Name) }
    var ascending by rememberSaveable { mutableStateOf(true) }
    var query by rememberSaveable { mutableStateOf("") }

    val shown = remember(sortKey, ascending, query) {
        val comparator: Comparator<Playlist> = when (sortKey) {
            SortKey.Name -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
            SortKey.Artist -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.author }
            SortKey.Added -> compareBy { it.addedDaysAgo }
            SortKey.Tracks -> compareBy { it.trackCount }
            SortKey.LastPlayed -> compareBy { it.lastPlayedDaysAgo }
        }
        val needle = query.trim()
        LibraryPlaylists
            .filter {
                needle.isEmpty() ||
                    it.title.contains(needle, ignoreCase = true) ||
                    it.author.contains(needle, ignoreCase = true)
            }
            .sortedWith(if (ascending) comparator else comparator.reversed())
    }

    Column(Modifier.fillMaxWidth()) {
        Toolbar(
            view = view,
            sortKey = sortKey,
            ascending = ascending,
            onView = { view = it },
            onSort = { sortKey = it },
            onDirection = { ascending = !ascending },
        )
        Spacer(Modifier.height(12.dp))
        SearchField(query, onChange = { query = it })
        Spacer(Modifier.height(16.dp))

        if (shown.isEmpty()) {
            Text(
                "No playlist matches that name.",
                color = Palette.InkDim,
                fontSize = 13.sp,
                fontFamily = Type.Ui,
                modifier = Modifier.padding(vertical = 20.dp),
            )
        } else {
            when (view) {
                PlaylistView.List -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    shown.forEach { PlaylistRow(it) }
                }
                PlaylistView.Grid2 -> PlaylistGrid(shown, columns = 2)
                PlaylistView.Grid3 -> PlaylistGrid(shown, columns = 3)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PlaylistGrid(playlists: List<Playlist>, columns: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        playlists.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { playlist ->
                    Box(Modifier.weight(1f)) { PlaylistGridCard(playlist) }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

// Baris alat: "Sort by" di kiri, tiga tombol tampilan di kanan.
@Composable
private fun Toolbar(
    view: PlaylistView,
    sortKey: SortKey,
    ascending: Boolean,
    onView: (PlaylistView) -> Unit,
    onSort: (SortKey) -> Unit,
    onDirection: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SortControl(sortKey, ascending, onSort, onDirection)
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            ViewButton(view == PlaylistView.List, onClick = { onView(PlaylistView.List) }) { ListViewGlyph(it) }
            ViewButton(view == PlaylistView.Grid2, onClick = { onView(PlaylistView.Grid2) }) { GridViewGlyph(it, columns = 2) }
            ViewButton(view == PlaylistView.Grid3, onClick = { onView(PlaylistView.Grid3) }) { GridViewGlyph(it, columns = 3) }
        }
    }
}

@Composable
private fun SortControl(
    sortKey: SortKey,
    ascending: Boolean,
    onSort: (SortKey) -> Unit,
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
                    .widthIn(min = 170.dp)
                    .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Sort by · ${sortKey.label}", color = Palette.Ink, fontSize = 12.sp, fontFamily = Type.Ui)
            }
            Box(Modifier.clickable { onDirection() }.padding(horizontal = 9.dp, vertical = 9.dp)) {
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
                    SortKey.entries.forEach { key ->
                        Row(
                            Modifier
                                .clickable {
                                    onSort(key)
                                    open = false
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                key.label,
                                color = if (key == sortKey) Palette.Accent else Palette.Ink,
                                fontSize = 13.sp,
                                fontFamily = Type.Ui,
                            )
                            if (key == sortKey) {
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
private fun ViewButton(active: Boolean, onClick: () -> Unit, glyph: @Composable (Color) -> Unit) {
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
                Text("Search playlists by name", color = Palette.InkDim, fontSize = 13.sp, fontFamily = Type.Ui)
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

@Composable
private fun PlaylistRow(playlist: Playlist) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlaylistCover(playlist, Modifier.size(52.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Title(playlist.title, size = 15.sp, weight = FontWeight.SemiBold)
            Text(playlist.author, color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("${playlist.trackCount} tracks", color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui)
    }
}

@Composable
private fun PlaylistGridCard(playlist: Playlist) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .padding(8.dp),
    ) {
        PlaylistCover(playlist, Modifier.fillMaxWidth().aspectRatio(1f))
        Spacer(Modifier.height(7.dp))
        Title(playlist.title, size = 12.sp, weight = FontWeight.SemiBold)
        Text("${playlist.trackCount} tracks", color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui, maxLines = 1)
    }
}

@Composable
private fun PlaylistCover(playlist: Playlist, modifier: Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ToneColors[playlist.tone % ToneColors.size]),
        contentAlignment = Alignment.Center,
    ) {
        // Tanda kecil supaya sampul warna solid tidak terbaca sebagai kotak kosong.
        Box(Modifier.size(14.dp).clip(CircleShape).background(Color(0x33000000)))
    }
}
