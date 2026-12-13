package com.kure.tune.data

// Isi contoh. Bentuknya sama dengan data asli yang nanti datang dari YouTube.

data class Item(
    val id: String,
    val title: String,
    val uploader: String,
    val tone: Int,
    val durationSec: Int = 0,
)

// Playlist punya sampul sendiri dan daftar lagu di dalamnya. Tanggal dan jumlah
// lagu dipakai untuk mengurutkan di layar user.
data class Playlist(
    val id: String,
    val title: String,
    val author: String,
    val tone: Int,
    val tracks: List<Item>,
    val addedDaysAgo: Int = 0,
    val trackCount: Int = tracks.size,
    val lastPlayedDaysAgo: Int = 0,
)

// Kartu koleksi di layar user.
enum class ShelfKind { Liked, Local, Downloaded, Cached }

data class Shelf(
    val id: String,
    val title: String,
    val count: String,
    val tone: Int,
    val kind: ShelfKind,
)

val Shelves = listOf(
    Shelf("s1", "Liked songs", "182 songs", 0, ShelfKind.Liked),
    Shelf("s2", "Local music", "24 files", 4, ShelfKind.Local),
    Shelf("s3", "Downloaded", "61 songs", 5, ShelfKind.Downloaded),
    Shelf("s4", "Cached", "93 songs", 2, ShelfKind.Cached),
)

// Lima lagu pertama yang tampil di kartu Top list; sisanya dibuka lewat See all.
val TopList = listOf(
    Item("t1", "Sinyal Malam", "Frekuensi", 5, 186),
    Item("t2", "Peron 4", "Kamar Senja", 0, 193),
    Item("t3", "Kopi Pagi", "Trio Selatan", 1, 245),
    Item("t4", "Hujan di Stasiun", "Kamar Senja", 6, 214),
    Item("t5", "Papan Tulis", "Trio Selatan", 2, 198),
    Item("t6", "Gelombang 02", "Frekuensi", 3, 201),
    Item("t7", "Nada Rendah", "Raka Pratama", 6, 176),
    Item("t8", "Kabel Kusut", "Frekuensi", 1, 208),
    Item("t9", "Ruang Tunggu", "Kamar Senja", 2, 187),
)

// Riwayat dengar. Bagian "Recently played" di beranda baru muncul kalau sudah
// ada riwayat (pernah memutar satu lagu) atau sudah masuk akun.
const val HasHistory = true

val RecentHistory = listOf(
    Item("h1", "Sinyal Malam", "Frekuensi", 5, 186),
    Item("h2", "Peron 4", "Kamar Senja", 0, 193),
    Item("h3", "Kopi Pagi", "Trio Selatan", 1, 245),
    Item("h4", "Hujan di Stasiun", "Kamar Senja", 6, 214),
    Item("h5", "Papan Tulis", "Trio Selatan", 2, 198),
    Item("h6", "Gelombang 02", "Frekuensi", 3, 201),
    Item("h7", "Nada Rendah", "Raka Pratama", 6, 176),
    Item("h8", "Kabel Kusut", "Frekuensi", 1, 208),
    Item("h9", "Ruang Tunggu", "Kamar Senja", 2, 187),
    Item("h10", "Pita Basah", "Nadia & Band", 5, 231),
    Item("h11", "Sore Panjang", "Trio Selatan", 7, 212),
)

// Daftar playlist di tab Playlists. Sebagian dipakai juga di beranda.
val LibraryPlaylists = listOf(
    Playlist("lp1", "Late Shift", "Kamar Senja", 1, TopList, addedDaysAgo = 2, trackCount = 42, lastPlayedDaysAgo = 1),
    Playlist("lp2", "NCS Essentials", "NoCopyrightSounds", 3, TopList, addedDaysAgo = 9, trackCount = 128, lastPlayedDaysAgo = 6),
    Playlist("lp3", "Sunday Slow", "Trio Selatan", 6, TopList, addedDaysAgo = 5, trackCount = 27, lastPlayedDaysAgo = 12),
    Playlist("lp4", "Warehouse Finds", "Frekuensi", 4, TopList, addedDaysAgo = 21, trackCount = 64, lastPlayedDaysAgo = 30),
    Playlist("lp5", "Rainy Window", "Kamar Senja", 5, TopList, addedDaysAgo = 34, trackCount = 18, lastPlayedDaysAgo = 3),
    Playlist("lp6", "Analog Funk", "Frekuensi", 7, TopList, addedDaysAgo = 1, trackCount = 51, lastPlayedDaysAgo = 40),
    Playlist("lp7", "Quiet Hours", "Nadia & Band", 0, TopList, addedDaysAgo = 12, trackCount = 9, lastPlayedDaysAgo = 9),
    Playlist("lp8", "Kaset Lama", "Raka Pratama", 2, TopList, addedDaysAgo = 60, trackCount = 73, lastPlayedDaysAgo = 18),
    Playlist("lp9", "Studio Notes", "Nadia & Band", 6, TopList, addedDaysAgo = 7, trackCount = 36, lastPlayedDaysAgo = 0),
    Playlist("lp10", "Night Drive", "Elektronomia", 3, TopList, addedDaysAgo = 16, trackCount = 112, lastPlayedDaysAgo = 2),
)

// Penyanyi untuk rel bulat di beranda.
data class Artist(val name: String, val tone: Int)

val Artists = listOf(
    Artist("Kamar Senja", 0),
    Artist("Trio Selatan", 4),
    Artist("Frekuensi", 5),
    Artist("Nadia & Band", 3),
    Artist("Raka Pratama", 6),
    Artist("Elektronomia", 2),
)

// Kartu lebar 2:1 di beranda.
val Mixes = listOf(
    Item("x1", "Sore Panjang", "Trio Selatan", 7),
    Item("x2", "Kabel Kusut", "Frekuensi", 1),
    Item("x3", "Ruang Tunggu", "Kamar Senja", 2),
    Item("x4", "Pita Basah", "Nadia & Band", 5),
)

// Saran acak di deretan pil atas. Sengaja tidak memakai tanda #.
val PillIdeas = listOf(
    "Late night",
    "City pop",
    "Focus",
    "Warm up",
    "Slow morning",
    "Discover",
    "Rainy day",
    "Instrumental",
    "Drive home",
    "New picks",
)

fun randomPills(count: Int = 4): List<String> = PillIdeas.shuffled().take(count)

val Featured = listOf(
    Item("f1", "Late Night Lo-Fi", "Kurētune Editorial", 2),
    Item("f2", "Rainy Window", "Kamar Senja", 5),
    Item("f3", "Sunday Jazz", "Trio Selatan", 1),
    Item("f4", "Analog Funk", "Frekuensi", 4),
)

val Community = listOf(
    Playlist(
        id = "p1",
        title = "NCS Essentials",
        author = "NoCopyrightSounds",
        tone = 3,
        tracks = listOf(
            Item("p1t1", "Flutter", "Diamond Eyes", 0, 240),
            Item("p1t2", "C U Again", "Jéja, Mikk Mäe", 3, 203),
            Item("p1t3", "Weakness", "Prismo", 5, 198),
            Item("p1t4", "Cartoon", "Futuristik", 2, 187),
            Item("p1t5", "Skyline", "Elektronomia", 4, 221),
        ),
    ),
    Playlist(
        id = "p2",
        title = "Late Shift",
        author = "Kamar Senja",
        tone = 1,
        tracks = listOf(
            Item("p2t1", "Peron 4", "Kamar Senja", 0, 193),
            Item("p2t2", "Jalan Pulang", "Kamar Senja", 4, 208),
            Item("p2t3", "Meja Kayu", "Kamar Senja", 1, 176),
        ),
    ),
    Playlist(
        id = "p3",
        title = "Sunday Slow",
        author = "Trio Selatan",
        tone = 6,
        tracks = listOf(
            Item("p3t1", "Kopi Pagi", "Trio Selatan", 1, 245),
            Item("p3t2", "Hujan Tipis", "Trio Selatan", 7, 212),
            Item("p3t3", "Papan Tulis", "Trio Selatan", 2, 198),
            Item("p3t4", "Sore Panjang", "Trio Selatan", 5, 231),
        ),
    ),
    Playlist(
        id = "p4",
        title = "Warehouse Finds",
        author = "Frekuensi",
        tone = 4,
        tracks = listOf(
            Item("p4t1", "Sinyal Malam", "Frekuensi", 5, 186),
            Item("p4t2", "Gelombang 02", "Frekuensi", 3, 201),
        ),
    ),
)

// Bagian kolase: campuran potongan 1:1, 4:3, dan 16:9.
val Collage = listOf(
    Item("m1", "Rekaman Kamar", "Nadia & Band", 0),
    Item("m2", "Pita Coba-coba", "Kamar Senja", 4),
    Item("m3", "Demo 2019", "Raka Pratama", 6),
    Item("m4", "Arsip Pribadi", "Kamar Senja", 5),
    Item("m5", "Buku Harian", "Nadia & Band", 7),
)

val QuickPicks = listOf(
    Item("q1", "Hujan di Stasiun", "Kamar Senja", 0, 214),
    Item("q2", "Lampu Kuning", "Raka Pratama", 2, 198),
    Item("q3", "Kopi Pagi", "Trio Selatan", 1, 245),
    Item("q4", "Sinyal Malam", "Frekuensi", 5, 186),
    Item("q5", "Catatan Kertas", "Nadia & Band", 7, 229),
)

val Forgotten = listOf(
    Item("g1", "Demo 2019", "Raka Pratama", 6),
    Item("g2", "Rekaman Kamar", "Nadia & Band", 0),
    Item("g3", "Pita Coba-coba", "Kamar Senja", 4),
    Item("g4", "Meja Kayu", "Trio Selatan", 1),
)

val ListenAgain = listOf(
    Item("l1", "Sinyal Malam", "Frekuensi", 5),
    Item("l2", "Hujan di Stasiun", "Kamar Senja", 0),
    Item("l3", "Gelombang 02", "Frekuensi", 3),
    Item("l4", "Papan Tulis", "Trio Selatan", 2),
    Item("l5", "Nada Rendah", "Raka Pratama", 6),
)

fun formatDuration(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)

/* ---------- Isi tiap koleksi di layar user ---------- */

// Lagu-lagu untuk layar detail koleksi. Durasi diisi supaya totalnya bisa dihitung.
val LikedSongs = listOf(
    Item("k1", "Sinyal Malam", "Frekuensi", 5, 186),
    Item("k2", "Peron 4", "Kamar Senja", 0, 193),
    Item("k3", "Kopi Pagi", "Trio Selatan", 1, 245),
    Item("k4", "Hujan di Stasiun", "Kamar Senja", 6, 214),
    Item("k5", "Papan Tulis", "Trio Selatan", 2, 198),
    Item("k6", "Gelombang 02", "Frekuensi", 3, 201),
    Item("k7", "Nada Rendah", "Raka Pratama", 6, 176),
    Item("k8", "Kabel Kusut", "Frekuensi", 1, 208),
)

val DownloadedSongs = listOf(
    Item("d1", "Ruang Tunggu", "Kamar Senja", 2, 187),
    Item("d2", "Pita Basah", "Nadia & Band", 5, 231),
    Item("d3", "Sore Panjang", "Trio Selatan", 7, 212),
    Item("d4", "Meja Kayu", "Trio Selatan", 1, 176),
)

val CachedSongs = listOf(
    Item("c1", "Kabel Kusut", "Frekuensi", 1, 208),
    Item("c2", "Hujan Tipis", "Trio Selatan", 7, 212),
    Item("c3", "Rekaman Kamar", "Nadia & Band", 0, 168),
)

// Berkas lokal: durasinya tidak diketahui, jadi tidak ditampilkan.
val LocalSongs = listOf(
    Item("o1", "Demo 2019", "Raka Pratama", 6),
    Item("o2", "Pita Coba-coba", "Kamar Senja", 4),
    Item("o3", "Arsip Pribadi", "Kamar Senja", 5),
)

fun totalDurationText(count: Int, seconds: Int): String {
    if (seconds <= 0) return "Total $count Song"
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return "Total $count Song, ${h}h ${m}m ${s}s"
}

/* ---------- Lirik contoh untuk player besar ---------- */

// Tiap baris punya durasi sendiri; durasi itu dipakai untuk menggeser warna
// abu-abu menjadi putih pada animasi lirik.
data class LyricLine(val text: String, val seconds: Float)

val SampleLyrics = listOf(
    LyricLine("dia masa lalumu", 3.4f),
    LyricLine("aku masa depanmu", 3.2f),
    LyricLine("jangan lihat ke belakang", 3.6f),
    LyricLine("kita jalan pelan-pelan", 3.5f),
    LyricLine("sampai lampu kota jadi bintang", 4.0f),
    LyricLine("dan kau tak perlu takut", 3.3f),
)

// Waktu format mm:ss untuk bar durasi.
fun formatClock(seconds: Int): String = "%02d:%02d".format(seconds / 60, seconds % 60)
