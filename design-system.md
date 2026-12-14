# Design system Holiday.com

Sumber: kode HTML/Tailwind hasil regenerasi Stitch dari Figma, disepakati tim 13 Desember 2026. Kode Compose ada di `app/src/main/java/com/holiday/travel/ui/`. Penjelasan lengkap dan kontras warna ada di PRD bagian 7.

## Token

| File | Isi |
|---|---|
| `ui/theme/Color.kt` | `HolidayColors`: Brand `#065F8A`, Deep `#004668`, Ink `#0B2A3E`, InkMuted `#3D5566`, Mist `#E0F2FE`, Sand `#FFB968`, SandSoft `#FFEEDF`, Success `#0D7A5F`, Warning `#B45309`, Error `#BA1A1A`, Background `#F3F9FC`, OutlineSoft `#B8CCD9` |
| `ui/theme/Type.kt` | Plus Jakarta Sans variabel (400–800). Display 30, headlineLarge 28, headlineMedium 22, titleLarge 18, titleMedium 16, body 16/14/12, label 15/13/11. `MonoLarge` 22 dan `MonoSmall` 13 untuk kode |
| `ui/theme/Shape.kt` | `Radius.Sm` 8, `Md` 16, `Lg` 20, `Xl` 24 (kartu), `Sheet` 28, `Pill`. `Space`: 4, 8, 12, 16, 20, 24, 32, tepi halaman 20 |
| `ui/theme/Theme.kt` | `HolidayTheme`, hanya mode terang |

## Komponen (`ui/components/Components.kt`)

| Komponen | Pakai untuk |
|---|---|
| `Page` | Kerangka layar: logo, judul dengan tombol kembali, isi bergulir, `footer` di dasar isi, `sticky` di luar gulir. Menangani status bar, keyboard, dan bar navigasi sistem |
| `HolidayButton` | `Primary`, `Secondary`, `Warm`, `Danger`, `DangerOutline`. Tinggi 52 dp, bisa `busy` dan `note` ("Segera") |
| `HolidayCard`, `InfoCard`, `Callout` | Kartu garis tipis tanpa bayangan; kartu judul plus keterangan; kartu kabut dengan satu tautan |
| `LabeledField`, `SelectField` | Kolom isian dengan label di dalam dan pesan salah; kolom yang membuka pemilih |
| `PillTabs`, `Tag`, `ScoreBadge`, `StepPills` | Tab kapsul, label status (`Tone`), skor 1–10, tahap Data/Bayar/Selesai |
| `BottomNav`, `StickyTotalBar` | Menu bawah lima tab; bar total harga dengan satu aksi |
| `SkeletonList`, `EmptyState`, `ErrorState` | Keadaan memuat, kosong, gagal |
| `CoastalArt` | Motif ombak dan pesawat di dasar layar, dekoratif |

## Aturan

- Biru laut hanya untuk aksi dan status aktif. Pasir paling banyak satu tombol per layar.
- Kartu tanpa bayangan; hierarki dari garis, warna latar, dan ukuran huruf.
- Area ketuk minimal 44 dp (tab, tautan) dan 48 dp (tombol ikon).
- Tidak ada data karangan di layar. Data contoh diberi label.
- Tombol yang belum berfungsi diberi label "Segera" dan menjelaskan alasannya saat diketuk.
