# Ikon: asal dan lisensi

Semua ikon antarmuka Kurētune diambil dari **Material Symbols Outlined** milik Google,
kecuali satu (lihat bagian pengecualian di bawah).

- Sumber berkas: `https://fonts.gstatic.com/s/i/short-term/release/materialsymbolsoutlined/<nama>/default/24px.svg`
- Lisensi: **Apache License 2.0**. Salinan lisensinya ada di
  `https://github.com/google/material-design-icons/blob/master/LICENSE`.
- Yang diambil hanya data garis (`d`) dari tiap SVG, lalu ditulis ulang menjadi
  vector drawable Android. Tidak ada paket ikon yang ditambahkan ke dependency.

## Kenapa tidak pakai paket ikon

`androidx.compose.material:material-icons-extended` berisi seluruh keluarga ikon dalam
satu bundel. Ukuran AAR-nya 34,07 MB, sedangkan kita hanya memakai belasan ikon.
Isi AAR `material-icons-core` (0,79 MB) juga tidak cukup karena hanya memuat 49 ikon dan
tidak punya beberapa yang kita butuh (nada lagu, gagang geser, shuffle, dan lain-lain).
Karena itu ikonnya diambil satu per satu.

## Bentuk berkas

Satu ikon satu berkas di `app/src/main/res/drawable/`, dengan awalan `ms_`.

Material Symbols memakai viewport `0 -960 960 960`, artinya sumbu Y bernilai negatif.
Android tidak mengenal titik awal viewport, jadi gambar dibungkus satu grup yang
menggeser Y sebesar 960:

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="960"
    android:viewportHeight="960">
    <group android:translateY="960">
        <path android:fillColor="#FF000000" android:pathData="..." />
    </group>
</vector>
```

`fillColor` selalu hitam; warnanya diganti di Compose lewat parameter `tint`, jadi satu
berkas bisa dipakai untuk warna apa pun.

## Cara menambah ikon baru

1. Cari namanya di https://fonts.google.com/icons (pilih gaya **Outlined**).
2. Unduh SVG-nya dengan pola URL di atas, ganti `<nama>`.
3. Salin nilai `d` dari `<path>` ke `android:pathData` pada kerangka di atas.
4. Simpan sebagai `ms_<nama>.xml`.
5. Tambahkan fungsinya di [AppIcons.kt](../app/src/main/java/com/kure/tune/ui/AppIcons.kt)
   mengikuti pola yang sudah ada, supaya pemanggilnya cukup memakai nama fungsi.

## Pemetaan yang dipakai sekarang

| Fungsi di AppIcons.kt | Ikon Material Symbols |
|---|---|
| `UserGlyph` | `person` |
| `HeartGlyph` | `favorite_border` / `favorite` |
| `DeviceGlyph` | `smartphone` |
| `DownloadTrayGlyph` | `download` |
| `CacheGlyph` | `cloud` |
| `TrendGlyph` | `trending_up` |
| `ClockGlyph` | `schedule` |
| `SparkGlyph` | `auto_awesome` |
| `StarGlyph` | `star_border` / `star` |
| `ListViewGlyph` | `format_list_bulleted` |
| `GridViewGlyph` | `grid_view` (2 kolom) / `apps` (3 kolom) |
| `SortArrowGlyph` | `arrow_upward` / `arrow_downward` |
| `SearchLineGlyph` | `search` |
| `PlaySolidGlyph` | `play_arrow` |
| `PlusRingGlyph` | `add_circle` |
| `AddGlyph` | `add` |
| `CheckGlyph` | `check` |
| `PrevGlyph` | `skip_previous` |
| `NextGlyph` | `skip_next` |
| `PauseGlyph` | `pause` |
| `ArrowRightGlyph` | `arrow_forward` |
| `SettingsGlyph` | `tune` |
| `HistoryGlyph` | `history` |
| `UpdatesGlyph` | `system_update` |
| `BackGlyph` | `arrow_back` |
| `DotsGlyph` | `more_vert` |
| `MusicNoteGlyph` | `music_note` |
| `TrashGlyph` | `delete` |
| `ShuffleGlyph` | `shuffle` |
| `EditGlyph` | `edit` |
| `LockGlyph` | `lock` / `lock_open` |
| `HandleGlyph` | `drag_handle` |
| `QueueMusicGlyph` | `queue_music` |
| `ShareGlyph` | `share` |
| `InfoGlyph` | `info` |
| `ThumbUpGlyph` / `ThumbDownGlyph` | `thumb_up` / `thumb_down` |
| `HomeNavGlyph` | `home` |

## Pengecualian

`GitHubGlyph` **tidak** dari Material Symbols, karena Material tidak punya ikon GitHub.
Ikon itu tetap digambar sendiri di `AppIcons.kt` (kepala bulat, dua telinga, dua mata),
dan lisensinya milik proyek ini sendiri.
