package com.kure.tune.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.kure.tune.data.RecentHistory
import com.kure.tune.data.formatDuration
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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

    // Urutan bagian tengah diacak tiap aplikasi dibuka.
    // Diacak lagi tiap kali beranda dibuka, bukan sekali per proses, supaya
    // susunannya tidak terlihat itu-itu saja.
    var order by remember { mutableStateOf(shuffledSections()) }
    fun reshuffle() {
        var next = shuffledSections()
        // Jangan sampai hasil acaknya kebetulan sama persis dengan yang sekarang.
        while (next == order) next = shuffledSections()
        order = next
    }

    // Sementara belum ada pemutar besar: setiap kartu yang ditekan membuka mini
    // player, dan tombol previous/next berjalan pada satu daftar lagu contoh.
    // Daftar antrean tetap urut seperti aslinya. Shuffle tidak mengubah daftarnya,
    // cuma membuat lagu berikutnya melompat ke pilihan acak.
    val queue = remember { mutableStateListOf<Item>().apply { addAll(playbackQueue()) } }
    var shuffle by remember { mutableStateOf(false) }
    var infinite by remember { mutableStateOf(true) }
    var nowPlaying by remember { mutableStateOf<Item?>(null) }
    var miniVisible by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var detail by remember { mutableStateOf<CollectionDetail?>(null) }
    // Bagian Recently played baru muncul setelah satu lagu benar-benar diputar
    // (nanti bisa juga karena sudah masuk akun).
    var listened by remember { mutableStateOf(false) }

    // Keadaan pemutar. Transisinya satu angka: 0 = mini player, 1 = player penuh.
    val playerTransition = remember { Animatable(0f) }
    var playerOpen by remember { mutableStateOf(false) }
    var miniGeometry by remember { mutableStateOf<MiniGeometry?>(null) }
    val position = remember { mutableStateOf(0f) }
    var repeatMode by remember { mutableStateOf(RepeatMode.Off) }
    val inPlaylist = remember { mutableStateMapOf<String, Boolean>() }
    val downloaded = remember { mutableStateMapOf<String, Boolean>() }
    val liked = remember { mutableStateMapOf<String, Boolean>() }
    val playlistDownloaded = remember { mutableStateMapOf<String, Boolean>() }
    var screenSize by remember { mutableStateOf(Size.Zero) }
    var actionMenu by remember { mutableStateOf<ActionMenuTarget?>(null) }
    var actionMenuVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val closeDistance = with(density) { 340.dp.toPx() }

    fun open(item: Item) {
        if (nowPlaying?.id != item.id) position.value = 0f
        nowPlaying = item
        isPlaying = true
        miniVisible = true
        listened = true
    }

    fun openPlayer() {
        playerOpen = true
        scope.launch {
            playerTransition.animateTo(1f, tween(durationMillis = 360, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
        }
    }

    fun closePlayer() {
        scope.launch {
            playerTransition.animateTo(0f, tween(durationMillis = 280))
            playerOpen = false
        }
    }

    fun dragPlayerBy(delta: Float) {
        scope.launch {
            playerTransition.snapTo((playerTransition.value - delta / closeDistance).coerceIn(0f, 1f))
        }
    }

    fun endPlayerDrag() {
        if (playerTransition.value < 0.65f) {
            scope.launch {
                playerTransition.animateTo(0f, tween(durationMillis = 240))
                playerOpen = false
            }
        } else {
            scope.launch { playerTransition.animateTo(1f, tween(durationMillis = 200)) }
        }
    }

    fun step(delta: Int) {
        val current = nowPlaying ?: return
        val index = queue.indexOfFirst { it.id == current.id }
        if (index < 0) return
        if (shuffle && queue.size > 1) {
            // Shuffle: daftarnya diam, yang diacak cuma pilihan lagunya.
            var pick = index
            while (pick == index) pick = queue.indices.random()
            nowPlaying = queue[pick]
        } else {
            nowPlaying = queue[(index + delta + queue.size) % queue.size]
        }
    }

    fun addToQueue(item: Item) {
        val current = nowPlaying
        val at = if (current == null) queue.size else queue.indexOfFirst { it.id == current.id } + 1
        queue.add(at.coerceIn(0, queue.size), item)
    }

    fun openSongMenu(item: Item) {
        actionMenu = ActionMenuTarget(
            title = item.title,
            subtitle = item.uploader,
            actions = songMenu(
                liked = liked[item.id] == true,
                inPlaylist = inPlaylist[item.id] == true,
                downloaded = downloaded[item.id] == true,
                onLike = { liked[item.id] = !(liked[item.id] ?: false) },
                onAddToQueue = { addToQueue(item) },
                onTogglePlaylist = { inPlaylist[item.id] = !(inPlaylist[item.id] ?: false) },
                onToggleDownload = { downloaded[item.id] = !(downloaded[item.id] ?: false) },
                onShare = { shareText(context, item.title, item.uploader) },
            ),
        )
        actionMenuVisible = true
    }

    fun openCollectionMenu(title: String, subtitle: String, tracks: List<Item>, isPlaylist: Boolean) {
        val key = "$title|$subtitle"
        val alreadyDownloaded = playlistDownloaded[key] == true
        val actions = if (isPlaylist) {
            playlistMenu(
                downloaded = alreadyDownloaded,
                onAddToQueue = { tracks.forEach { addToQueue(it) } },
                onToggleDownload = { playlistDownloaded[key] = !alreadyDownloaded },
                onShare = { shareText(context, title, subtitle) },
            )
        } else {
            songListMenu(
                downloaded = alreadyDownloaded,
                onAddToQueue = { tracks.forEach { addToQueue(it) } },
                onToggleDownload = { playlistDownloaded[key] = !alreadyDownloaded },
                onShare = { shareText(context, title, subtitle) },
            )
        }
        actionMenu = ActionMenuTarget(title = title, subtitle = subtitle, actions = actions)
        actionMenuVisible = true
    }

    // Posisi lagu berjalan selama tidak dijeda. Durasinya masih contoh.
    val loop = repeatMode == RepeatMode.One
    val duration = nowPlaying?.let { if (it.durationSec > 0) it.durationSec else 210 } ?: 210
    LaunchedEffect(nowPlaying?.id, isPlaying, loop, infinite) {
        val track = nowPlaying ?: return@LaunchedEffect
        val total = if (track.durationSec > 0) track.durationSec else 210
        position.value = 0f
        while (isPlaying) {
            delay(120)
            position.value += 0.12f
            if (position.value >= total) {
                when {
                    // Loop: memutar ulang lagu yang sedang dimuat dari awal.
                    loop -> position.value = 0f
                    // Infinite: memuat lagu berikutnya dari antrean.
                    infinite -> {
                        step(1)
                        return@LaunchedEffect
                    }
                    // Dua-duanya mati: berhenti, tidak memuat suara baru.
                    else -> {
                        position.value = total.toFloat()
                        isPlaying = false
                    }
                }
            }
        }
    }

    // Tombol kembali perangkat: player besar dulu, baru layar koleksi.
    BackHandler(enabled = detail != null) { detail = null }
    BackHandler(enabled = playerOpen) { closePlayer() }
    BackHandler(enabled = actionMenuVisible) { actionMenuVisible = false }

    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged { screenSize = Size(it.width.toFloat(), it.height.toFloat()) },
    ) {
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
                Tab.Home -> HomeContent(
                    order = order,
                    onOpen = ::open,
                    onSeeAll = { tab = Tab.User },
                    showRecentlyPlayed = listened,
                )
                Tab.Search -> PlaceholderScreen(
                    title = "Search",
                    note = "Searching arrives with the data layer. For now everything lives on Home.",
                )
                Tab.User -> UserScreen(
                    onOpenDetail = { detail = it },
                    onRowMenu = { playlist ->
                        openCollectionMenu(
                            title = playlist.title,
                            subtitle = "${playlist.trackCount} tracks · ${playlist.author}",
                            tracks = playlist.tracks,
                            isPlaylist = true,
                        )
                    },
                )
            }
        }

        // Dock melayang: jarak 15 dp dari bawah, ditambah ruang tombol sistem.
        FloatingDock(
            selected = tab,
            onSelect = {
                tab = it
                if (it == Tab.Home) reshuffle()
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 15.dp),
        )

        // Layar koleksi menutupi seluruh layar, termasuk dock.
        detail?.let { current ->
            CollectionScreen(
                detail = current,
                onBack = { detail = null },
                onOpen = ::open,
                onOpenMenu = {
                    openCollectionMenu(
                        title = current.title,
                        subtitle = "${current.tracks.size} songs",
                        tracks = current.tracks,
                        isPlaylist = current.hasHero,
                    )
                },
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Mini player digambar sebelum player besar: panelnya tumbuh dari balik dock.
        nowPlaying?.let { item ->
            MiniPlayer(
                item = item,
                visible = miniVisible,
                isPlaying = isPlaying,
                interactive = !playerOpen,
                playerFade = { playerTransition.value },
                screenSize = screenSize,
                onPrev = { step(-1) },
                onNext = { step(1) },
                onTogglePlay = { isPlaying = !isPlaying },
                onOpenPlayer = ::openPlayer,
                onGeometry = { miniGeometry = it },
                onDismiss = { miniVisible = false },
                onClosed = { nowPlaying = null },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (detail != null) 16.dp else 89.dp),
            )
        }

        // Player besar digambar paling akhir supaya menutupi semuanya.
        if (playerOpen) {
            nowPlaying?.let { item ->
                NowPlaying(
                    item = item,
                    queue = queue,
                    progress = { playerTransition.value },
                    miniThumb = miniGeometry?.thumb ?: Rect.Zero,
                    isPlaying = isPlaying,
                    positionSec = { position.value },
                    durationSec = duration,
                    repeatMode = repeatMode,
                    shuffle = shuffle,
                    infinite = infinite,
                    inPlaylist = inPlaylist[item.id] == true,
                    downloaded = downloaded[item.id] == true,
                    onTogglePlay = { isPlaying = !isPlaying },
                    onPrev = { step(-1) },
                    onNext = { step(1) },
                    onCycleRepeat = {
                        repeatMode = when (repeatMode) {
                            RepeatMode.Off -> RepeatMode.All
                            RepeatMode.All -> RepeatMode.One
                            RepeatMode.One -> RepeatMode.Off
                        }
                    },
                    onToggleLoop = {
                        repeatMode = if (repeatMode == RepeatMode.One) RepeatMode.Off else RepeatMode.One
                    },
                    onToggleShuffle = { shuffle = !shuffle },
                    onToggleInfinite = { infinite = !infinite },
                    onTogglePlaylist = { inPlaylist[item.id] = !(inPlaylist[item.id] ?: false) },
                    onToggleDownload = { downloaded[item.id] = !(downloaded[item.id] ?: false) },
                    onPick = { open(it) },
                    onOpenMenu = { openSongMenu(item) },
                    onBack = ::closePlayer,
                    onDragBy = ::dragPlayerBy,
                    onDragEnd = ::endPlayerDrag,
                )
            }
        }
        if (actionMenu != null) {
            ActionSheet(
                visible = actionMenuVisible,
                target = actionMenu,
                onRequestClose = { actionMenuVisible = false },
                onClosed = { actionMenu = null },
            )
        }
    }
}

private fun playbackQueue(): List<Item> =
    (Featured + RecentHistory + Collage + QuickPicks + ListenAgain + Forgotten + Mixes)
        .distinctBy { it.id }

// Yang tetap cuma dua: Made for you di paling atas dan Recently played persis di
// bawahnya. Sisanya, termasuk Listen again, ikut diacak.
private fun shuffledSections(): List<HomeSection> = listOf(
    HomeSection.PlaylistList,
    HomeSection.Collage,
    HomeSection.Songs,
    HomeSection.ForgottenRail,
    HomeSection.ArtistRail,
    HomeSection.MixGrid,
    HomeSection.WideRail,
).shuffled(Random)

@Composable
private fun HomeContent(
    order: List<HomeSection>,
    onOpen: (Item) -> Unit,
    onSeeAll: () -> Unit,
    showRecentlyPlayed: Boolean,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 110.dp),
    ) {
        item { Masthead() }
        item { Spacer(Modifier.height(14.dp)) }
        item { PillRow() }
        item { Spacer(Modifier.height(24.dp)) }

        // Tetap paling atas.
        item { SectionLabel("Made for you") }
        item { HeroCarousel(onOpen) }
        item { Spacer(Modifier.height(28.dp)) }

        // Tempat tetap, tapi baru muncul kalau sudah ada riwayat dengar atau
        // sudah masuk akun.
        if (showRecentlyPlayed) {
            item { SectionLabel("Recently played") }
            item { RecentRail(onOpen, onSeeAll) }
            item { Spacer(Modifier.height(28.dp)) }
        }

        order.forEach { section ->
            when (section) {
                HomeSection.Hero -> Unit
                HomeSection.PlaylistList -> {
                    item { SectionLabel("From the community") }
                    item { CommunityRow(Community, onOpen) }
                }
                HomeSection.Collage -> {
                    item { SectionLabel("Mixed shelf") }
                    item { CollageGrid(Collage, onOpen) }
                }
                HomeSection.Songs -> {
                    item { SectionLabel("Quick picks") }
                    item { SongRows(QuickPicks, onOpen) }
                }
                HomeSection.ForgottenRail -> {
                    item { SectionLabel("Forgotten playlists") }
                    item { NarrowRail(Forgotten, onOpen) }
                }
                HomeSection.ArtistRail -> {
                    item { SectionLabel("Artists you may know") }
                    item { ArtistRail() }
                }
                HomeSection.MixGrid -> {
                    item { SectionLabel("Mixes for tonight") }
                    item { MixGrid(onOpen) }
                }
                HomeSection.WideRail -> {
                    item { SectionLabel("Listen again") }
                    item { WideRail(ListenAgain, onOpen) }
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

// Sapaan mengikuti jam di HP, bukan tulisan tetap.
private fun greeting(): String = when (java.time.LocalTime.now().hour) {
    in 4..10 -> "Good morning, user"
    in 11..14 -> "Good afternoon, user"
    in 15..18 -> "Good evening, user"
    else -> "Good night, user"
}

@Composable
private fun Masthead() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            greeting(),
            color = Palette.Ink,
            fontSize = Dimens.greeting,
            fontWeight = FontWeight.Bold,
            fontFamily = Type.Display,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        // Tombol yang sama persis dengan yang di layar user.
        ProfileButton()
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
                border = androidx.compose.foundation.BorderStroke(1.dp, Palette.Edge),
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
private fun TrackRow(item: Item, thumb: Dp = 40.dp, onOpen: (Item) -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onOpen(item) }
            .padding(vertical = 3.dp),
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
private fun HeroCarousel(onOpen: (Item) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(Featured) { item ->
            Column(
                Modifier
                    .fillParentMaxWidth(0.88f)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.Card.copy(alpha = 0.9f))
                    .edge()
                    .clickable { onOpen(item) },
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
private fun CommunityRow(playlists: List<Playlist>, onOpen: (Item) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(playlists) { playlist ->
            PlaylistCard(
                playlist = playlist,
                modifier = Modifier.width(CommunityCardWidth).height(CommunityCardHeight),
                onOpen = onOpen,
            )
        }
    }
}

@Composable
private fun PlaylistCard(playlist: Playlist, modifier: Modifier = Modifier, onOpen: (Item) -> Unit = {}) {
    Column(
        modifier
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.92f))
            .edge()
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
            playlist.tracks.take(5).forEach { track -> TrackRow(track, thumb = 34.dp, onOpen = onOpen) }
        }

        Spacer(Modifier.height(10.dp))

        // Play 70%, dua tombol lain berbagi 30%.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlayButton(Modifier.weight(7f), onClick = { playlist.tracks.firstOrNull()?.let(onOpen) })
            CircleAction(Modifier.weight(1.5f)) { DownloadTrayGlyph(Palette.Ink, size = 18.dp) }
            CircleAction(Modifier.weight(1.5f)) { AddGlyph(Palette.Ink) }
        }
    }
}

@Composable
private fun PlayButton(modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .background(Palette.Accent)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        PlaySolidGlyph(Palette.AccentInk, size = 14.dp)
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

/* ---------- Recently played (beranda, tempat tetap) ---------- */

private val RecentCardWidth = 150.dp

@Composable
private fun RecentRail(onOpen: (Item) -> Unit, onSeeAll: () -> Unit) {
    // Maksimal sepuluh lagu, lalu satu kartu penutup untuk membuka daftar penuh.
    val shown = RecentHistory.take(10)

    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(shown) { item ->
            Column(
                Modifier
                    .width(RecentCardWidth)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.Card.copy(alpha = 0.9f))
                    .edge()
                    .clickable { onOpen(item) },
            ) {
                Thumb(item.tone, Modifier.fillMaxWidth().aspectRatio(1f), shape = 0)
                Column(Modifier.padding(start = 9.dp, end = 9.dp, top = 6.dp, bottom = 9.dp)) {
                    Text(item.title, color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(item.uploader, color = Palette.InkDim, fontSize = 10.sp, fontFamily = Type.Ui, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        item {
            Column(
                Modifier
                    .width(RecentCardWidth)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.CardHigh)
                    .clickable(onClick = onSeeAll),
            ) {
                Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ArrowRightGlyph(Palette.Accent, size = 22.dp)
                        Spacer(Modifier.height(8.dp))
                        Text("See all", color = Palette.Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Ui)
                    }
                }
                Column(Modifier.padding(start = 9.dp, end = 9.dp, top = 6.dp, bottom = 9.dp)) {
                    Text("Recently played songs", color = Palette.Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = Type.Display, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/* ---------- 3. Kolase asimetris: 1:1, 4:3, 16:9 dalam satu blok ---------- */

// Tinggi tiap petak dihitung dari lebar layar, bukan dari aspectRatio di dalam
// baris: dengan cara itu tepi bawah petak yang bersebelahan selalu sejajar dan
// tidak ada bidang kosong yang menganggur.
@Composable
private fun CollageGrid(items: List<Item>, onOpen: (Item) -> Unit) {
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
                CollageCard(items[0], Modifier.width(leftW1).height(row1H), onOpen)
                Column(
                    Modifier.width(rightW1),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    CollageCard(items[1], Modifier.fillMaxWidth().height(cell1H), onOpen)
                    CollageCard(items[2], Modifier.fillMaxWidth().height(cell1H), onOpen)
                }
            }
            CollageCard(items[3], Modifier.fillMaxWidth().height(full * 9f / 16f), onOpen)
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                CollageCard(items[4], Modifier.width(leftW3).height(row3H), onOpen)
                CollageCard(items[0], Modifier.width(rightW3).height(row3H), onOpen)
            }
        }
    }
}

@Composable
private fun CollageCard(item: Item, modifier: Modifier, onOpen: (Item) -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.9f))
            .edge()
            .clickable { onOpen(item) },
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
private fun SongRows(items: List<Item>, onOpen: (Item) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.radius))
            .background(Palette.Card.copy(alpha = 0.9f))
            .edge()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        items.forEach { item -> TrackRow(item, thumb = 44.dp, onOpen = onOpen) }
    }
}

/* ---------- 5. Rel sempit 4:5 ---------- */

@Composable
private fun NarrowRail(items: List<Item>, onOpen: (Item) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items) { item ->
            Box(
                Modifier
                    .width(140.dp)
                    .aspectRatio(4f / 5f)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.Card.copy(alpha = 0.9f))
                    .edge()
                    .clickable { onOpen(item) },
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
private fun MixGrid(onOpen: (Item) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Mixes.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { item ->
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(2f)
                            .clip(RoundedCornerShape(Dimens.radius))
                            .background(ToneColors[item.tone % ToneColors.size])
                            .clickable { onOpen(item) },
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
private fun WideRail(items: List<Item>, onOpen: (Item) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items) { item ->
            Column(
                Modifier
                    .width(200.dp)
                    .clip(RoundedCornerShape(Dimens.radius))
                    .background(Palette.Card.copy(alpha = 0.9f))
                    .edge()
                    .clickable { onOpen(item) },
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
        border = androidx.compose.foundation.BorderStroke(1.dp, Palette.Edge),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DockButton(selected = selected == Tab.Home, onClick = { onSelect(Tab.Home) }) {
                HomeNavGlyph(if (selected == Tab.Home) Palette.Ink else Palette.InkDim)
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
        SearchLineGlyph(Palette.AccentInk, size = 24.dp)
    }
}
