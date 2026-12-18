# Design system Holiday.com

Sumber yang berlaku: kode Compose di `app/src/main/java/com/holiday/travel/ui/`, versi 0.2.6. Desain awal berasal dari Stitch; palet biru laut diganti biru langit pada 14 Desember 2026. Penjelasan lengkap dan kontras warna ada di PRD bagian 7.

## Token

| File | Isi |
|---|---|
| `ui/theme/Color.kt` | `HolidayColors`: Brand `#2C99D5`, Deep `#176FA3`, Sky `#56B4E9`, Mist `#E6F4FC`, Ink `#0F172A`, InkMuted `#52667A`, Promo `#E92E33`, PromoSoft `#FFEBEC`, Sand `#F59E0B`, SandSoft `#FEF3C7`, Success `#0F8A5F`, Warning `#D97706`, Error `#DC2626`, Background `#F8FAFC`, OutlineSoft `#D8E4EE` |
| `ui/theme/Type.kt` | Plus Jakarta Sans variabel (400–800). Display 30, headlineLarge 28, headlineMedium 22, titleLarge 18, titleMedium 16, body 16/14/12, label 15/13/11. `MonoLarge` 22 dan `MonoSmall` 13 untuk kode |
| `ui/theme/Shape.kt` | `Radius.Sm` 8, `Md` 16, `Lg` 20, `Xl` 24 (kartu), `Sheet` 28, `Pill`. `Space`: 4, 8, 12, 16, 20, 24, 32, tepi halaman 20 |
| `ui/theme/Theme.kt` | `HolidayTheme`, mode terang (default) dan gelap. Pilih Akun → Pengaturan → Mode gelap → Simpan pengaturan. Pilihan tersimpan di perangkat. |

## Komponen (`ui/components/Components.kt`)

| Komponen | Pakai untuk |
|---|---|
| `Page` | Kerangka layar: logo, judul dengan tombol kembali, isi bergulir, `footer` di dasar isi, `sticky` di luar gulir. Menangani status bar, keyboard, dan bar navigasi sistem |
| `HolidayButton` | `Primary`, `Secondary`, `Promo`, `Warm`, `Danger`, `DangerOutline`. Tinggi 52 dp, bisa `busy` |
| `HolidayCard`, `InfoCard`, `Callout` | Kartu garis tipis tanpa bayangan; kartu judul plus keterangan; kartu kabut dengan satu tautan |
| `LabeledField`, `SelectField` | Kolom isian dengan label di dalam dan pesan salah; kolom yang membuka pemilih |
| `PillTabs`, `Tag`, `ScoreBadge`, `StepPills` | Tab kapsul, label status (`Tone`), skor 1–10, tahap Data/Bayar/Selesai |
| `GlassNav`, `StickyTotalBar` | Menu bawah kaca lima tab; bar total harga dengan satu aksi |
| `SkeletonList`, `EmptyState`, `ErrorState` | Keadaan memuat, kosong, gagal |
| `LoginBanner`, `StatusBarStrip` | Banner pesawat di halaman masuk; latar biru langit di belakang jam dan ikon |

## Aturan

- Biru langit untuk kepala layar, aksi utama, dan status aktif. Merah hanya untuk promo, sisa stok, dan tindakan berbahaya.
- Kartu tanpa bayangan; hierarki dari garis, warna latar, dan ukuran huruf.
- Area ketuk minimal 44 dp (tab, tautan) dan 48 dp (tombol ikon).
- Tidak ada data karangan di layar. Data contoh diberi label.
- Tombol yang belum berfungsi tidak ditampilkan.
