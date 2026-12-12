# Spesifikasi UI: Kurētune

> Design Read: Aplikasi pemutar musik mobile untuk pendengar harian, dengan bahasa visual analog-studio yang hangat dan terstruktur, dial **ENERGY 2 / RHYTHM 2 / MOTION 2**.

---

## 1. Dua Arah Desain

### Arah 1: Warm Turntable (Dark Analog Studio)
Latar arang hangat (`#121110`) dipadukan dengan teks krem (`#F2EDE4`) dan satu aksen terakota hangat (`#F48452`), menghindari skema hitam pekat atau gradien biru-ungu generik. Sampul album memakai sudut tajam terukur (`6px`) seperti kemasan fisik piringan hitam atau kaset, sementara tombol putar utama dan chip filter memakai bentuk kapsul agar fungsi kontrol langsung terpisah dari karya seni. Efek kaca buram (`backdrop-filter`) dibatasi hanya pada satu elemen, yaitu mini-player mengambang di atas navigasi bawah, untuk menjaga hierarki latar dan latar depan tetap tegas.

### Arah 2: Daylight Zine (Light Editorial Paper)
Permukaan kertas gading terang (`#F6F3EC`) dipadukan dengan tinta hitam (`#181715`), aksen hijau botol (`#1E5E42`), dan garis batas `1px` yang tegas ala majalah musik cetak. Tipografi mengandalkan kontras besar antara judul editorial dan metadata ringkas yang rata kiri dengan banyak ruang kosong terstruktur. Cocok untuk menelusuri katalog musik di luar ruangan pada siang hari, tetapi terasa menyilaukan saat digunakan mendengarkan musik di kamar gelap atau malam hari.

### Pilihan: Arah 1 (Warm Turntable)
Pemutar musik di ponsel paling sering dipakai dalam durasi panjang pada kondisi cahaya redup hingga malam hari, sehingga latar arang hangat menjaga kenyamanan mata sekaligus membuat warna sampul album tetap menjadi pusat perhatian tanpa silau.

---

## 2. Alasan Setiap Keputusan Utama (R-31)

- **Warna arang hangat (`#121110`) dan aksen terakota (`#F48452`):** Dipilih agar mata tidak lelah di malam hari dan warna sampul album tidak bertabrakan dengan warna antarmuka yang terlalu mencolok.
- **Tipografi sistem sans + `tabular-nums`:** Menjaga ukuran aplikasi tetap ringan (tanpa mengunduh font eksternal) sambil memastikan angka durasi lagu tidak bergeser saat detik berjalan.
- **Radius terukur (`6px` cover, `12px` kartu, `9999px` kontrol putar):** Membedakan secara instan mana objek konten (album/lagu) dan mana tombol aksi.
- **Kaca buram hanya pada mini-player:** Memberi sinyal bahwa mini-player mengambang di atas daftar gulir tanpa merusak keterbacaan kartu atau navbar (aturan dosis R-10).
- **Variasi ritme antar layar (RHYTHM 2):** Layar Home memadukan daftar horizontal dan daftar vertikal berjarak lega, Search memakai chip filter cepat dan daftar hasil padat, sedangkan Now Playing memusatkan fokus pada satu sampul besar.

---

## 3. Token Desain

### Warna

| Token | Nilai | Fungsi | Rasio Kontras (terhadap `#121110` / `#1C1A18`) |
|---|---|---|---|
| `--bg-canvas` | `#121110` | Latar utama layar | - |
| `--bg-surface` | `#1C1A18` | Permukaan kartu, sheet, dan bar navigasi | - |
| `--bg-elevated` | `#262320` | Status hover, chip aktif sekunder, baris terpilih | - |
| `--bg-mini` | `rgba(28, 26, 24, 0.86)` | Latar mini-player (dengan `backdrop-filter: blur(14px)`) | - |
| `--text-primary` | `#F2EDE4` | Judul lagu, judul bagian, teks utama | **16.18:1** (PASS AA) |
| `--text-secondary` | `#B3ACA2` | Nama artis, durasi, label sekunder | **8.39:1** di canvas, **7.72:1** di surface (PASS AA) |
| `--accent` | `#F48452` | Tombol putar utama, indikator progres, tab aktif | **7.43:1** di canvas (PASS AA) |
| `--accent-ink` | `#121110` | Ikon/teks di atas tombol berlatar `--accent` | **7.43:1** di atas `#F48452` (PASS AA) |
| `--border-subtle` | `#332F2B` | Garis pemisah dekoratif antar baris | - |
| `--border-ui` | `#756E65` | Batas kontrol interaktif dan trek slider | **3.45:1** di `#1C1A18` (PASS non-text 3:1) |

### Tipografi

- **Font family:** `-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif`
- **Angka durasi & waktu:** `font-variant-numeric: tabular-nums`
- **Skala ukuran:**
  - `--text-display`: `1.5rem` (24px), weight `700`, line-height `1.2` (sapaan Home, judul lagu di Now Playing penuh)
  - `--text-title`: `1.125rem` (18px), weight `600`, line-height `1.3` (judul shelf)
  - `--text-body`: `0.9375rem` (15px), weight `500`, line-height `1.4` (judul lagu di daftar, item Library)
  - `--text-meta`: `0.8125rem` (13px), weight `400`, line-height `1.4` (nama artis, subjudul)
  - `--text-micro`: `0.75rem` (12px), weight `500`, line-height `1.2` (label navigasi bawah, timer lagu)

### Radius

- `--radius-art`: `6px` (sampul album dan thumbnail lagu)
- `--radius-card`: `12px` (kartu shelf dan kontainer antrean)
- `--radius-pill`: `9999px` (tombol play/pause utama, chip genre, thumb slider)

### Spasi & Safe Area

- Skala spasi dasar: `4px`, `8px`, `12px`, `16px`, `24px`, `32px`.
- Padding horizontal layar: `16px` (`--space-page`).
- Ruang aman notch & gesture bar:
  - Header atas memakai `padding-top: calc(16px + env(safe-area-inset-top, 0px))`.
  - Navigasi bawah memakai `padding-bottom: calc(8px + env(safe-area-inset-bottom, 0px))`.
  - Area konten utama menyisakan `padding-bottom` cukup untuk tinggi mini-player (`64px`) + bottom nav (`64px`) + `env(safe-area-inset-bottom, 0px)` agar item paling bawah tidak pernah tertutup.

### Bayangan

- Semua kartu datar tanpa bayangan (menggunakan perbedaan warna `--bg-surface` dan garis tipis).
- Bayangan hanya dipakai pada mini-player mengambang dan sheet Now Playing penuh (`0 -8px 24px rgba(0, 0, 0, 0.45)`) untuk menandai lapisan di atas daftar gulir.

---

## 4. Aturan Gerak (Motion)

Sesuai dial **MOTION 2**: gerak dipakai hanya untuk transisi antar tampilan dan umpan balik sentuh, tanpa animasi berulang/loop. Semua gerak non-esensial dimatikan di bawah `@media (prefers-reduced-motion: reduce)`.

| Interaksi | Properti | Durasi | Easing | Tujuan UX |
|---|---|---|---|---|
| Pindah tab (Home / Search / Library) | `opacity`, `transform: translateY(6px)` | `160ms` | `cubic-bezier(0.2, 0.8, 0.2, 1)` | Menegaskan pergantian layar tanpa terasa lambat |
| Buka / tutup Now Playing penuh | `transform: translateY(100% -> 0)` | `260ms` | `cubic-bezier(0.22, 1, 0.36, 1)` | Memberi kesan lembar pemutar naik dari mini-player |
| Tekan tombol kontrol (`:active`) | `transform: scale(0.95)` | `90ms` | `ease-out` | Umpan balik taktil instan saat disentuh jempol |
| Perubahan ikon Play / Pause | Pergantian langsung (tanpa animasi morph) | `0ms` | - | Status putar/jeda harus terbaca seketika |

---

## 5. Aksesibilitas & Target Sentuh

- Semua tombol kontrol, baris lagu, chip genre, dan tab navigasi memiliki area sentuh minimal **44x44 px** dengan jarak antar kontrol minimal `8px`.
- Setiap elemen interaktif menggunakan elemen HTML native (`<button type="button">`, `<input type="range">`, `<input type="search">`) dengan `cursor: pointer`, `:focus-visible` berwarna `#F48452` (`2px solid`), serta `aria-label` untuk tombol ikon saja.
- Halaman penuh memiliki satu `<h1>` per layar aktif, landmark `<main>` dan `<nav>`, serta mendukung navigasi keyboard (Tab, Enter/Space, dan Escape untuk menutup Now Playing penuh).


---

## 6. Arah ketiga: Editorial Hijau (dipakai sekarang)

Bagian 1 sampai 5 di atas adalah riwayat: arah "Warm Turntable" dan "Daylight Zine" sudah dibatalkan.
Yang berlaku sekarang hanya bagian ini.

Arah "Warm Turntable" dan "Daylight Zine" dibatalkan. Yang dipakai sekarang:

- **Gaya:** editorial, seperti halaman majalah. Judul serif, keterangan sans, garis rambut 1px
  sebagai pemisah, sudut tajam, tanpa kartu, tanpa gradien, tanpa bayangan.
- **Palet:** latar `#0e1410` (hijau sangat gelap, bukan hitam), tinta `#edeae3`, keterangan
  `#9aa69b`, aksen matcha `#a8c686`, garis `#223027`. Kontras: 15.5:1, 7.4:1, 9.8:1, semua lolos AA.
- **Sampul:** warna solid dari delapan nada hijau dan tanah, karena gambar asli belum ada.
  Ini pengganti yang jelas, bukan gradien dekoratif.
- **Tipografi:** serif untuk judul dan label bagian, sans untuk kicker, tanggal, nama artis,
  dan durasi. Nama aplikasi memakai kicker huruf besar berspasi lebar, satu-satunya tempat
  gaya itu dipakai.

---

## 7. Panel titik tiga (menu kartu melayang)

Panel opsi bukan bottom sheet. Bottom sheet selalu muncul dari bawah dan menutupi
setengah layar, padahal titik tiga yang ditekan ada di kartu mana saja, sering di
tengah layar. Panel ini harus terlihat seperti keluar dari tombol yang ditekan.

### 7.1 Lapisan, dari bawah ke atas

1. **Isi halaman** (Beranda, Search, Library) dengan blur `14dp` selama panel terbuka.
2. **Kartu asal** yang titik tiganya ditekan, digambar tajam di atas lapisan blur.
3. **Penutup sentuh** (scrim) transparan selebar layar; satu ketukan menutup panel.
4. **Panel** itu sendiri, `280dp` (atau lebar layar dikurangi `16dp`), bersudut `16dp`,
   latar `#1E2820` (`CardHigh`), garis 1px `#28332B`.

Lapisan 2 dan 4 sama-sama di atas blur; scrim di antaranya tidak berwarna, hanya
menangkap sentuhan. Karena itu kartu dan panel tetap tajam sementara sisanya kabur.

### 7.2 Penempatan

- Titik pusat lingkaran: tengah tombol titik tiga, di koordinat layar.
- Kiri: `clamp(titikX - lebar/2, 8, layar - lebar - 8)`.
- Buka ke atas kalau titikY di bawah setengah layar: `atas = tombolAtas - tinggi - 8`.
  Kalau tidak, ke bawah: `atas = tombolBawah + 8`. Hasilnya dijepit ke tepi layar.
- Tinggi panel baru diketahui setelah diukur, jadi posisinya dihitung setelah satu
  kali layout; radius reveal mulai dari 0 sehingga tidak ada kilatan salah posisi.

### 7.3 Reveal lingkaran

`clip-path` versi web diganti `Shape` sendiri (`MenuReveal.kt`): irisan antara
lingkaran berpusat di tombol dan persegi bersudut bulat panel. Radius dianimasikan
dari `0` ke jarak sudut terjauh, jadi panel tumbuh dari titik yang ditekan dan
sudutnya tidak pernah terpotong. Menutup memakai animasi yang sama dibalik.

### 7.4 Isi panel

| Bagian | Ukuran | Isi |
|---|---|---|
| Baris cepat | tinggi `52dp`, 3 kolom | Like, Dislike, Share; ikon 20dp; aktif = warna aksen dan ikon terisi |
| Daftar tindakan | baris `46dp`, ikon 18dp | Add to playlist, Download, Info; semuanya nonaktif dengan pil `SOON` |
| Petunjuk | `10dp 14dp` | Hanya saat gagal menyalin: "Could not copy this time" |

Semua bagian dipisah garis rambut `rgba(241,238,231,0.14)`.

### 7.5 Gerak

| Interaksi | Properti | Durasi | Easing |
|---|---|---|---|
| Buka / tutup panel | radius reveal | `340ms` | `cubic-bezier(0.22, 1, 0.36, 1)` |
| Blur latar | radius blur `0 -> 14dp` | `240ms` | `ease` |
| Tekan tombol di panel | latar `rgba(241,238,231,0.06)` | `90ms` | `ease-out` |

Kalau skala animasi sistem 0 (reduce motion), semua durasi jadi 0 dan panel langsung tampil.

### 7.6 Interaksi & aksesibilitas

- Tutup saat: ketuk scrim, tombol kembali, geser halaman di belakang (scroll),
  atau pilih tindakan.
- Tombol aksi minimal `44dp`; ikon saja wajib punya label aksesibilitas.
- Fokus pertama masuk ke panel saat dibuka.

### 7.7 Catatan platform

- Blur hanya tersedia di Android 12 ke atas (`Modifier.blur`). Di bawah itu
  (minSdk 26) latar diganti warna `#0E1411` dengan alfa 0.55; panel tetap sama.
- Menyalin judul: Android 13 ke atas sudah menampilkan konfirmasi sendiri, jadi
  toast hanya dipakai di versi lama.

---

## 8. Tipe kartu beranda

Bagian beranda bukan susunan tetap. Ada tipe bagian, dan urutannya diacak setiap
aplikasi dibuka kecuali yang pertama dan yang terakhir.

| Posisi | Bagian | Tipe kartu | Bentuk |
|---|---|---|---|
| tetap pertama | Made for you | sorotan | 16:9, digeser mendatar |
| acak | From the community | kartu playlist | tinggi tetap `372dp`, lebar `290dp`, digeser mendatar tanpa titik henti |
| acak | Mixed shelf | kolase | 1:1, 4:3, dan 16:9 dicampur dalam satu blok |
| acak | Quick picks | baris lagu | daftar di dalam satu kartu |
| acak | Forgotten playlists | rel sempit | 4:5 |
| tetap terakhir | Listen again | rel lebar | 16:9 |

Kartu playlist: sampul `60dp` di kiri, judul dan nama author kecil di kanan, garis
rambut, maksimal lima lagu, lalu baris tombol Play 70% + download + add playlist.
Tinggi dipatok supaya kartu tetap sejajar walau jumlah lagunya berbeda.

Aturan ukuran: petak yang bersebelahan dalam satu baris dihitung tingginya dari
lebar layar (`BoxWithConstraints`), bukan dari `aspectRatio` di dalam baris. Dengan
begitu tepi bawahnya selalu sejajar dan tidak ada bidang kosong yang menganggur.

Bagian yang memakai rasio campur hanya kolase. Bagian lain satu rasio saja, supaya
variasi terasa antar bagian, bukan di dalam bagian.

Deretan pil: tanpa tanda `#`, huruf `13sp`, isinya saran acak setiap aplikasi dibuka.

Latar: gradient vertikal, `#2C4A33` di atas, `#1A2B20` pada 35%, `#0E1411` pada 62%,
`#0A0F0C` di bawah. Bukan hitam pekat.

---

## 9. Layar satu koleksi

Dipakai untuk liked songs, cached, downloaded, isi playlist, lagu lokal, dan top list.

- **Punya sampul:** kepala 1:1 selebar layar tanpa bar judul terpisah. Isi sampul
  adalah kolase potongan lagu, maksimal empat petak: 1 lagu satu petak penuh, 2 lagu
  bersebelahan, 3 lagu satu di atas dan dua di bawah, 4 lagu ke atas 2x2. Bagian bawah
  sampul diberi shade menuju warna `#0E1411` supaya judul terbaca dan menyatu dengan
  latar di bawahnya. Tombol kembali di kiri atas, search dan titik tiga di kanan atas.
  Di dalam shade: judul, lalu `Total N Song, xh ym zs`.
- **Tanpa sampul** (lagu lokal dan top list): hanya bar tipis berisi kembali, judul,
  search, dan titik tiga.
- **Tindakan** (hanya versi bersampul): ikon delete, download, shuffle, edit di kiri,
  lalu tombol Play all selebar layar.
- **Sortir dan tata letak** ada di dua versi. Pilihan sortir: Name, Artist, Duration,
  dan Custom order. Custom order hanya untuk tata letak list dan punya gembok: terbuka
  berarti tiap baris dapat gagang dua garis untuk digeser ke atas atau ke bawah,
  tertutup berarti urutan tetap. Tata letak grid tidak boleh custom order.
- Latar layar memakai gelap yang sama dengan wallpaper, bukan hitam bawaan.
