# PRD dan ERD Holiday.com

**Aplikasi pemesanan hotel, tiket pesawat, dan kereta api**

Versi 1.5 · 16 Desember 2026 · sesuai aplikasi versi 0.2.6

---

## 1. Ringkasan

Holiday.com adalah aplikasi perjalanan Android untuk pengguna Indonesia. Dalam satu akun, pengguna mencari, memesan, membayar (simulasi), dan mengelola pesanan hotel, pesawat, dan kereta. Tampilannya memakai kartu putih membulat, foto besar, dan menu bawah berefek kaca. Warna utamanya biru langit di atas latar putih, dengan merah untuk promo.

Dokumen ini menjelaskan aplikasi yang sudah jadi. Rancangan untuk rilis komersial yang belum dibangun dipisah di Lampiran A.

| Keputusan | Isi |
|---|---|
| Platform | Android native, minimum Android 8.0 (API 26), target API 35. Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Akun | Supabase Auth: email dan kata sandi, kode OTP email, serta Google (OAuth PKCE). Data profil di tabel `public.profiles` |
| Data di HP | SQLite untuk pesanan, stok, pembayaran, ulasan, dan penumpang. SharedPreferences untuk sesi terenkripsi, pengaturan, riwayat cari, dan hotel tersimpan |
| Batas data server | Supabase menyimpan akun dan log pemesanan. Pesanan lengkap, penumpang, ulasan, dan foto unggahan tetap di HP |
| Katalog | `catalog.json` di dalam aplikasi: 7 kota, 13 hotel, 3 tipe kamar, 9 jadwal pesawat, 6 jadwal kereta |
| Produk | Hotel, pesawat, kereta |
| Bahasa dan mata uang | Bahasa Indonesia, Rupiah |
| Warna | Biru langit `#2C99D5`, biru tua `#176FA3`, tinta `#0F172A`, merah promo `#E92E33`, latar `#F8FAFC` (bagian 7.2) |
| Pembayaran | Simulasi: QRIS, tunai di hotel, kartu debit, e-wallet, dan transfer bank (virtual account) |
| Biaya layanan | Hanya paket gratis. Penagihan Google Cloud tidak diaktifkan |

**Desain UI:** wireframe dibuat di Figma (bagian 18.2), diolah menjadi desain UI lewat Stitch, lalu dibangun sebagai Jetpack Compose. Palet awal biru laut diganti biru langit pada 14 Desember 2026. Tangkapan layar aplikasi terbaru ada di bagian 18.

### 1.1 Tujuan

1. Pengguna menyelesaikan pesanan hotel pertama dalam waktu kurang dari 3 menit.
2. Harga di hasil pencarian sudah termasuk pajak dan biaya, sama dengan yang dibayar.
3. Biaya batal terlihat sebelum membayar dan sebelum mengonfirmasi pembatalan.
4. Voucher dan e-tiket bisa dibuka tanpa internet.
5. Perpindahan menu dan gulir terasa ringan di HP kelas menengah.

### 1.2 Pengguna

| Pengguna | Kebutuhan utama | Dilayani di versi ini |
|---|---|---|
| Wisatawan (solo, pasangan) | Hotel murah, cepat pesan, banyak foto dan ulasan | Ya |
| Keluarga | Pesan untuk beberapa orang sekaligus, simpan data penumpang | Ya |
| Pekerja yang sering bepergian | Pesawat atau kereta plus hotel | Ya, sebagai pesanan terpisah |
| Mitra hotel | Mengatur kamar, harga, dan stok | Belum (Lampiran A) |
| Admin Holiday.com | Verifikasi mitra, refund, promo | Label peran dan ringkasan katalog saja |

---

## 2. Analisis video referensi

Video berdurasi 18 detik, menampilkan prototipe Flutter di simulator iPhone 17 Pro. Isinya dua layar: beranda dan detail hotel. Analisis ini berdasarkan gambar; audionya tidak ditranskripsi.

### 2.1 Yang terlihat di video

| Waktu | Layar | Yang terjadi |
|---|---|---|
| 0–2 dtk | Beranda | Logo dan judul muncul huruf demi huruf, foto hero bergeser masuk, kolom cari melebar dan teksnya seperti diketik, kartu form muncul berurutan |
| 3–5 dtk | Beranda | Kategori Hotels, Flights, Car Rentals, Attractions. Pil hijau meluncur ke kategori yang dipilih |
| 5–6 dtk | Beranda | Ikon hati di kartu destinasi berubah merah. Panah pada baris form berputar |
| 6–8 dtk | Beranda ke detail | Tombol "Search Hotels" menyusut menjadi lingkaran pemuat, lalu membesar membuka layar detail |
| 8–10 dtk | Detail hotel | Panel naik dari bawah, harga dan rating berputar seperti odometer, ikon fasilitas muncul satu per satu |
| 10–12 dtk | Detail hotel | Hati membesar saat ditekan. Panel ditarik ke bawah dan foto ikut meregang |
| 12–14 dtk | Detail hotel | "Reserve Now" menjadi "Reserving" dengan garis progres, lalu "Reserved" dengan centang dan konfeti |
| 14–18 dtk | Transisi | Kembali dengan lingkaran menutup. Kartu destinasi membesar menjadi foto detail. Ikon menu bawah terisi saat dipilih |

Potongan kode di video juga memperlihatkan getaran halus (*haptic feedback*) pada ketukan: ringan untuk tombol hati, sedang untuk pencarian dan pemesanan.

### 2.2 Yang diambil dan yang diperbaiki

| Di video | Di Holiday.com |
|---|---|
| Gaya kartu, foto besar, panel detail, tombol harga menempel di bawah | Diambil |
| Semua animasi ketukan | Dipilih yang ringan agar perpindahan tetap cepat (bagian 8) |
| Warna hijau | Diganti biru langit dan merah promo |
| Tombol bergradasi sampai hijau muda dengan teks putih | Diganti warna rata agar teks tetap terbaca |
| Ganti kategori ke Flights, form tetap form hotel | Form berubah sesuai kategori |
| Tombol cari langsung membuka satu hotel | Membuka daftar hasil dengan filter dan urutan |
| "Reserve Now" langsung selesai | Ada data tamu, ringkasan harga, dan pembayaran |
| Konfeti muncul setelah progres singkat | Konfeti tidak dipakai. Layar konfirmasi menampilkan tanda centang dan kode pesanan |
| Badge "Best Price Guaranteed" | Tidak dipakai sampai ada aturan jaminan harga yang nyata |
| Logo dan nama Booking.com | Tidak dipakai. Identitas sendiri |

---

## 3. Hasil riset

### 3.1 Temuan umum

| Temuan | Dampak ke produk | Sumber |
|---|---|---|
| Perkenalan aplikasi perlu tombol lewati atau masuk yang selalu terlihat | Halaman perkenalan dan login bisa dilewati | [27] |
| Form pencarian perlu menjadi isi utama beranda. Baymard menemukan 25–30% situs akomodasi tidak melakukannya | Form cari tampil penuh di layar pertama tanpa digulir | [1], [2] |
| Harga "belum termasuk pajak dan biaya" membingungkan pengguna | Harga total tampil sejak hasil pencarian | [1] |
| 40% situs tidak punya filter khusus industri | Filter batal gratis, skor, dan sarapan | [1] |
| Pengguna menyukai kalender yang menampilkan harga per hari. Tanggal penuh perlu ditandai | Kalender harga dan status penuh | [2] |
| Booking.com memakai asisten AI, filter pintar, dan program loyalitas Genius | Keduanya masuk rencana, belum dibangun | [3], [4] |
| Traveloka menyediakan Price Alert serta Refund & Reschedule di tiap pesanan | Batal dan refund simulasi dibangun. Price alert dan ubah jadwal masuk rencana | [5], [6] |
| tiket.com memungkinkan ubah tanggal hotel tanpa biaya. Sebagian pengguna mengeluh soal biaya refund yang tidak terlihat | Biaya batal tampil sebelum bayar dan sebelum konfirmasi batal | [7], [8] |
| Portal self-service Amadeus ditutup 17 Juli 2026. Akses baru lewat kontrak Enterprise | Versi ini memakai katalog di dalam aplikasi. Pemasok asli masuk Lampiran A | [9] |
| Duffel menyediakan Garuda Indonesia dan 300+ maskapai. Kelayakan penjual dari Indonesia belum terkonfirmasi | Kandidat pemasok pesawat, perlu ditanyakan | [10] |
| KAI menjual lewat mitra seperti Traveloka dan tiket.com. Dokumen API publik tidak ditemukan | Kereta perlu kerja sama B2B. Data contoh dipakai sampai kontrak ada | [11] |
| Kemampuan refund QRIS berbeda per penerbit, ada yang tidak mendukung | Dibutuhkan saat payment gateway dipakai (Lampiran A) | [12] |
| Token webhook Xendit bersifat statis, sehingga permintaan bisa diputar ulang | Dibutuhkan saat payment gateway dipakai (Lampiran A) | [13] |
| UU PDP mewajibkan pemberitahuan kegagalan pelindungan data paling lambat 3×24 jam | Nomor identitas dienkripsi dan tidak dikirim ke server | [14] |

### 3.2 Fitur unggulan aplikasi lain

| Aplikasi | Fitur unggulan | Yang dipelajari | Sumber |
|---|---|---|---|
| **Traveloka** | Price Alert dengan label harga rendah, rata-rata, atau tinggi. Passenger Quick-Pick. Refund dan ubah jadwal di satu tempat | Pengguna terbantu jika tahu harga sekarang sedang murah atau mahal | [5], [17] |
| **Booking.com** | Genius: diskon langsung sejak daftar, level naik sesuai jumlah pesanan. Ada label di hotel yang ikut | Manfaat yang langsung terasa membuat orang mau daftar | [4] |
| **tiket.com** | Ubah tanggal hotel tanpa biaya. Bayar uang muka untuk mengunci tiket pesawat. Kompensasi otomatis saat pesawat terlambat | Fleksibilitas menjadi alasan memilih | [7], [18] |
| **Agoda** | AgodaCash: saldo masuk setelah menginap. Tampilan peta. Mengunci harga beberapa hari | Saldo yang jelas nilainya lebih mudah dipahami daripada poin | [19], [20] |
| **Trip.com** | Semua pesanan menjadi garis waktu perjalanan. Asisten TripGenie dan Trip Coins | Hotel, pesawat, dan kereta tampil sebagai satu perjalanan | [21], [22] |
| **Airbnb** | Split Stays: satu perjalanan dibagi dua penginapan | Menarik untuk menginap lama, belum perlu di awal | [23] |
| **Access by KAI** | Boarding wajah, perencana perjalanan, pelacakan kereta | Fitur khusus KAI, hanya bisa ditiru lewat kerja sama | [24] |
| **Hopper** | Mengunci harga dan batal dengan alasan apa pun | Butuh modal untuk menanggung selisih. Ada keluhan harga yang dikunci ternyata habis | [25], [26] |

Aturan program tiap aplikasi bisa berubah. Tabel ini dipakai sebagai ide fitur, bukan sebagai acuan angka.

### 3.3 Fitur unggulan Holiday.com

| Fitur | Terinspirasi dari | Cara kerja di Holiday.com | Status |
|---|---|---|---|
| **Penumpang cepat** | Traveloka | Pilih penumpang tersimpan saat mengisi data pemesan | Selesai |
| **Harga jujur** | Temuan Baymard | Harga total termasuk pajak sejak hasil pencarian | Selesai |
| **Kalender harga** | Traveloka | Harga termurah per tanggal untuk hotel, pesawat, dan kereta | Selesai |
| **Peta harga** | Agoda | Pin harga hotel di peta ilustrasi kota | Selesai |
| **Batal transparan** | Keluhan pengguna tiket.com | Syarat batal tampil di pilihan kamar, biayanya tampil sebelum batal | Selesai |
| **Voucher tanpa internet** | Access by KAI | Kode QR tersimpan di HP dan bisa disimpan sebagai PDF | Selesai |
| **Promo siap salin** | Booking.com | Empat kode promo di Beranda dan di halaman bayar | Selesai |
| **Penanda harga, price alert** | Traveloka, Trip.com | Label murah atau mahal, notifikasi harga turun | Rencana |
| **Level anggota, saldo liburan** | Booking.com, Agoda | Diskon dan poin setelah perjalanan selesai | Rencana |

---

## 4. Ruang lingkup

| Tahap | Isi | Status |
|---|---|---|
| **1. Proyek akhir** | Akun, pencarian, pemesanan, pembayaran simulasi, voucher, batal dan refund simulasi, ulasan, tersimpan, notifikasi lokal | Selesai di versi 0.2.6 |
| **2. Rilis komersial** | Pemasok asli, payment gateway, pesanan di server, panel mitra dan admin, push notification | Belum dibangun (Lampiran A) |
| **3. Lanjutan** | Website, sewa mobil, atraksi, bus, price alert, loyalti, mode gelap, multi bahasa | Belum dibangun |

**Di luar cakupan:** visa, umrah, paylater milik sendiri, penyimpanan nomor kartu, dan media sosial antarpengguna.

### 4.1 Cakupan proyek akhir Pemrograman Mobile (P13–P16)

Standar minimal mata kuliah: minimal 3 layar, minimal 1 sumber data (lokal atau API), ditulis dengan Kotlin, dan bisa didemokan di HP sekitar 3 menit. Holiday.com memenuhinya dengan dua sumber data: Supabase lewat REST API dan SQLite di HP.

**Pengguna:** wisatawan domestik usia 18–35 tahun yang memesan hotel untuk liburan akhir pekan dari HP Android.

**Masalah:** harga hotel di banyak aplikasi baru terlihat lengkap dengan pajak di langkah terakhir, dan biaya batal sering baru diketahui setelah membayar. Akibatnya pengguna membandingkan harga yang salah dan ragu memesan.

**Solusi:** Holiday.com menampilkan harga total dan syarat batal sejak awal, lalu menyimpan voucher di HP agar bisa dibuka tanpa internet.

| MoSCoW | Fitur | Status |
|---|---|---|
| **Must have** | Masuk dengan Supabase Auth. Cari hotel, lihat kamar, pesan dengan pembayaran simulasi. Pesanan dengan voucher QR di HP. Notifikasi lokal | Selesai |
| **Should have** | Tersimpan, batal dan refund simulasi, foto profil dari kamera, hotel di sekitar saya, penumpang tersimpan | Selesai |
| **Could have** | Pesawat dan kereta, ulasan dengan foto, kalender harga, peta harga, login Google | Selesai |
| **Won't have** | Panel mitra dan admin, payment gateway asli, login Apple, price alert, loyalti, push dari server | Tidak dikerjakan |

#### Peta materi pertemuan ke fitur

| Pertemuan | Materi | Dipakai di Holiday.com |
|---|---|---|
| P1–P3 | Dasar Kotlin, fungsi, OOP | `data class` (`Search`, `LocalOrder`, `SupabaseSession`), `sealed interface` untuk keadaan layar (`Load`), `enum` urutan dan tujuan OTP |
| P4 | Menyiapkan proyek Android | Proyek Gradle Kotlin, satu modul `app`, build debug dan release (R8) |
| P5 | Merancang UI | Layar Compose dan tema Material 3 dengan token di bagian 7 |
| P6 | Klik dan navigasi | Navigation Compose: rute dengan argumen (`hotel/{id}`, `order/{id}`), deep link `holiday://hotel/{id}` |
| P7 | Logika dan validasi | Validasi email, kata sandi, OTP 6 digit, nomor HP, KTP 16 digit, hitung total, biaya batal, dan promo |
| P9 | Penyimpanan lokal | SQLite (`SQLiteOpenHelper`) dan SharedPreferences |
| P10 | REST API | Supabase Auth dan PostgREST dengan `HttpURLConnection` |
| P11 | Coroutine | `viewModelScope`, `suspend`, dan `Dispatchers.IO`. Keadaan memuat, kosong, dan gagal dengan tombol coba lagi |
| P12 | Fitur perangkat | **Notifikasi:** voucher terbit dan pengingat check-in. **Kamera:** foto profil dan foto ulasan. **Lokasi:** kota katalog terdekat |
| P13 | Proposal | Bagian 4.1, rencana kerja bagian 15, dan risiko bagian 16 |

#### Status pembangunan per 16 Desember 2026 (versi 0.2.6)

| Bagian | Sudah | Belum |
|---|---|---|
| UI | Layar HL-01 sampai HL-25 dan variasinya | Mode gelap |
| Akun | Email dan kata sandi, OTP email, Google, ganti email, hapus akun di server | Login Apple (perlu Apple Developer Program) |
| Data di HP | Pesanan, stok, pembayaran, refund, ulasan, penumpang, tiket bantuan, promo | Pesanan tidak tersinkron antar-HP |
| Server | Supabase Auth, `profiles`, trigger profil, `delete_own_account`, Row Level Security | Katalog dan pesanan di server |
| Perangkat | Notifikasi lokal, kamera, galeri, lokasi | Pengingat batas bayar saat aplikasi tertutup |
| Pengujian | 18 tes instrumentasi lulus. Gulir dan hapus akun dicoba di HP fisik | Uji ganti akun Google di HP fisik |

---

## 5. Fitur

Status: **Selesai** ada di versi 0.2.6, **Sebagian** berjalan dengan batasan yang ditulis, **Rencana** belum dibangun.

### 5.1 Akun

| ID | Fitur | Ketentuan | Status |
|---|---|---|---|
| AK-1 | Masuk dan daftar | Satu halaman dengan tab Masuk dan Daftar. Email dan kata sandi minimal 6 karakter, atau kode OTP 6 digit ke email. Akun baru memverifikasi email | Selesai |
| AK-2 | Masuk dengan Google | OAuth PKCE lewat browser, kembali ke aplikasi lewat `holiday://auth-callback`. Selalu menampilkan pemilih akun. Selama consent screen berstatus Testing, hanya akun penguji yang dijamin bisa masuk | Selesai |
| AK-3 | Masuk dengan Apple | Kode siap. Tombol tersembunyi sampai provider aktif di Supabase | Rencana |
| AK-4 | Lanjut sebagai tamu | Cari, lihat detail, dan simpan hotel tanpa akun. Login diminta saat memesan, membuka Pesanan, dan membuka Notifikasi, lalu kembali ke tujuan semula | Selesai |
| AK-5 | Tetap masuk | Sesi diperiksa saat Splash dan diperpanjang otomatis | Selesai |
| AK-6 | Profil | Ubah nama, nomor HP, dan foto (kamera atau galeri). Ganti email perlu kode OTP. Foto unggahan disimpan di HP | Selesai |
| AK-7 | Penumpang tersimpan | Nama, tanggal lahir, KTP atau paspor. Nomor identitas terenkripsi di HP | Selesai |
| AK-8 | Pengaturan | Notifikasi pembayaran dan tiket, pengingat perjalanan, promo, dan kurangi animasi | Selesai |
| AK-9 | Keamanan dan perangkat | Menampilkan HP ini. Keluar dari semua perangkat mencabut semua sesi di Supabase | Selesai |
| AK-10 | Keluar | Tombol di halaman Akun dengan layar konfirmasi (bagian 6.6) | Selesai |
| AK-11 | Hapus akun | Akun dan profil dihapus di Supabase, lalu data di HP. Jika server gagal, tidak ada yang dihapus | Selesai |

### 5.2 Pencarian dan hasil

| ID | Fitur | Ketentuan | Status |
|---|---|---|---|
| CR-1 | Kategori | Hotel, Pesawat, Kereta. Form berubah sesuai kategori | Selesai |
| CR-2 | Form hotel | Kota tujuan, check-in, check-out, tamu, dan kamar (maks 4) | Selesai |
| CR-3 | Form pesawat | Sekali jalan atau pulang-pergi, 7 bandara, tanggal, dewasa/anak/bayi, kelas Ekonomi atau Bisnis, tukar asal dan tujuan | Selesai |
| CR-4 | Form kereta | 5 stasiun, sekali jalan atau pulang-pergi, dewasa dan bayi | Selesai |
| CR-5 | Pilih tujuan | Daftar kota, bandara, atau stasiun dari katalog. Pencarian terakhir tampil di Beranda dan Jelajah | Selesai |
| CR-6 | Kalender harga | Harga termurah per tanggal. Harga berubah menurut hari, musim liburan, dan rute. Tanggal penuh tidak bisa dipilih | Selesai |
| CR-7 | Filter hotel | Batal gratis, skor 8 ke atas, termasuk sarapan | Selesai |
| CR-8 | Urutan | Hotel: harga terendah, skor tertinggi, ulasan terbanyak. Tiket: harga terendah | Selesai |
| CR-9 | Peta harga | Pin harga per hotel di peta ilustrasi, filter cepat, dan kartu hotel terpilih | Selesai |
| CR-10 | Hotel di sekitar saya | Memakai lokasi terakhir untuk memilih kota katalog terdekat. Izin ditolak: pengguna memilih kota sendiri | Selesai |
| CR-11 | Filter jam dan operator tiket | Jam berangkat, transit, maskapai | Rencana |

### 5.3 Detail produk

| ID | Fitur | Ketentuan | Status |
|---|---|---|---|
| DT-1 | Detail hotel | Galeri foto per ruangan, skor, fasilitas, dan ulasan. Ulasan katalog diberi label contoh | Selesai |
| DT-2 | Pilihan kamar | Superior, Deluxe, Suite Keluarga: kapasitas, kasur, sarapan, syarat batal, sisa kamar dari stok | Selesai |
| DT-3 | Tiket pesawat dan kereta | Jadwal, durasi, transit, kelas, dan harga tampil di kartu hasil. Memilih kartu langsung ke data pemesan | Selesai |
| DT-4 | Bagikan | Tautan `holiday://hotel/{id}`. Tautan membuka detail hotel jika aplikasi sedang tertutup, tetapi belum berpindah halaman jika aplikasi sudah terbuka | Sebagian |
| DT-5 | Pilih kursi | Denah gerbong atau kabin | Rencana |

### 5.4 Pemesanan dan pembayaran

| ID | Fitur | Ketentuan | Status |
|---|---|---|---|
| PB-1 | Cek ulang harga | Harga dihitung ulang sebelum pesanan dibuat. Jika berubah, pengguna harus menyetujui | Selesai |
| PB-2 | Data pemesan dan penumpang | Terisi dari profil, ditambah pilihan penumpang tersimpan | Selesai |
| PB-3 | Batas waktu bayar | 15 menit dengan hitung mundur. Setelah habis, stok dilepas | Selesai |
| PB-4 | Metode bayar | QRIS, tunai (khusus hotel), kartu debit, e-wallet, transfer bank. Semuanya simulasi dan diberi label mode demo | Selesai |
| PB-5 | Promo | `LIBURAN10`, `HEMAT50`, `TERBANG15`, `WEEKEND75`. Satu kode per pesanan. Setiap kode bisa dipakai 3 kali per akun. Sisa pemakaian tampil di Beranda. Masa berlaku, sisa pemakaian, dan transaksi minimum diperiksa di database HP | Selesai |
| PB-6 | Voucher dan e-tiket | Kode QR, simpan PDF, bagikan. Terbuka tanpa internet | Selesai |
| PB-7 | Paket liburan | Pesawat pergi, hotel, dan kereta pulang dalam satu pesanan dan satu pembayaran. Berangkat dari Jakarta ke Yogyakarta, Surabaya, atau Bandung. Harga paket adalah jumlah ketiga bagian | Selesai |

| Kode promo | Potongan | Transaksi minimum |
|---|---|---|
| `LIBURAN10` | 10%, maksimal Rp150.000 | Rp500.000 |
| `HEMAT50` | Rp50.000 | Rp400.000 |
| `TERBANG15` | 15%, maksimal Rp200.000 | Rp800.000 |
| `WEEKEND75` | Rp75.000 | Rp600.000 |

### 5.5 Setelah pemesanan

| ID | Fitur | Ketentuan | Status |
|---|---|---|---|
| PS-1 | Pesanan saya | Tab Aktif, Selesai, Dibatalkan. Detail berisi riwayat status | Selesai |
| PS-2 | Batal dan refund | Biaya dan perkiraan pengembalian tampil sebelum konfirmasi. Refund hanya simulasi | Selesai |
| PS-3 | Ulasan | Hanya untuk hotel yang selesai. Skor 1–10, minimal 10 karakter, foto dari kamera atau galeri | Selesai |
| PS-4 | Tersimpan | Hotel dikelompokkan per kota, tab Hotel dan Destinasi. Daftar dipisah per akun | Selesai |
| PS-5 | Notifikasi | Voucher terbit dan pengingat perjalanan H-1 atau hari H, diperiksa saat aplikasi dibuka. Riwayat kejadian tampil di halaman Notifikasi | Selesai |
| PS-6 | Bantuan | FAQ yang bisa dicari dan tiket bantuan yang terhubung ke pesanan, disimpan di HP | Selesai |
| PS-7 | Ubah jadwal | Mengganti tanggal tanpa membatalkan | Rencana |
| PS-8 | Log pemesanan | Menu Akun. Mencatat pesan, bayar, batal, dan kedaluwarsa. Disimpan di HP, lalu disalin ke Supabase saat terhubung | Selesai |

---

## 6. Halaman dan alur aplikasi

### 6.1 Alur lengkap, dari login sampai logout

```mermaid
flowchart TD
  S[Splash, periksa sesi] --> Q{{Sesi masih berlaku?}}
  Q -->|Ya| H[Beranda]
  Q -->|Tidak| L[Masuk atau daftar]
  L -->|Email dan kata sandi| H
  L -->|Google| G[Pemilih akun di browser]
  G -->|holiday://auth-callback| H
  L -->|OTP atau akun baru| OTP[Kode 6 digit]
  OTP --> N{{Profil lengkap?}}
  N -->|Belum| PR[Lengkapi profil]
  N -->|Sudah| H
  PR --> H
  L -->|Lihat-lihat dulu| H
  H --> R[Cari dan hasil]
  R --> D[Detail hotel]
  D --> C[Data pemesan]
  R -->|Tiket| C
  C --> P[Pembayaran]
  P --> K[Konfirmasi dan voucher]
  K --> O[Pesanan]
  H --> O
  H --> W[Tersimpan]
  H --> A[Akun]
  A --> X{{Keluar?}}
  X -->|Batal| A
  X -->|Ya, keluar| L
```

Tamu yang menekan **Pesan** diarahkan ke halaman masuk, lalu kembali ke data pemesan dengan pilihan tanggal dan kamar yang sama.

Menu bawah: **Beranda, Pesanan, Jelajah, Tersimpan, Akun**. Posisi gulir setiap tab tersimpan saat berpindah.

### 6.2 Daftar halaman

| ID | Halaman | Isi utama | Lanjut ke |
|---|---|---|---|
| HL-01 | Splash | Logo, animasi lepas landas, pemeriksaan sesi | HL-03, HL-06 |
| HL-02 | Perkenalan | Satu foto, judul, Lanjut dan Lewati. Tersedia di kode, tetapi Splash versi 0.2.6 langsung membuka HL-03 | HL-03, HL-06 |
| HL-03 | Masuk atau daftar | Tab Masuk dan Daftar, email, kata sandi, OTP, Google, Lihat-lihat dulu | HL-04, HL-06 |
| HL-04 | Verifikasi email | 6 kotak angka, kirim ulang dengan hitung mundur | HL-05, HL-06 |
| HL-05 | Lengkapi profil | Nama dan nomor HP, hanya jika belum lengkap | HL-06 |
| HL-06 | **Beranda** | Rekomendasi, pencarian, promo, hotel, dan destinasi (bagian 6.4) | HL-07, HL-08, HL-09 |
| HL-07 | Pencarian (Jelajah) | Form Hotel, Pesawat, atau Kereta | HL-08, KH |
| HL-08 | Hasil pencarian | Daftar, filter, urutkan, peta, sekitar saya | HL-09, HL-10, PH |
| HL-09 | Detail hotel | Galeri, fasilitas, pilihan kamar, ulasan | HL-10 |
| HL-10 | Data pemesan | Kontak, tamu atau penumpang, penumpang tersimpan | HL-11 |
| HL-11 | Pembayaran | Metode, promo, ringkasan harga, hitung mundur, lalu instruksi per metode | HL-12 |
| HL-12 | Konfirmasi | Kode pesanan, izin notifikasi, Lihat Pesanan | HL-06, HL-14 |
| HL-13 | Voucher atau e-tiket | Kode QR, simpan PDF, bagikan | HL-14 |
| HL-14 | **Pesanan** | Tab Aktif, Selesai, Dibatalkan | HL-13, HL-15 |
| HL-15 | Detail pesanan | Riwayat status, total, bantuan, batalkan, ulasan | HL-13, HL-16, BU |
| HL-16 | Batalkan pesanan | Biaya dan perkiraan pengembalian | HL-15 |
| HL-17 | **Tersimpan** | Hotel dan destinasi favorit | HL-08, HL-09 |
| HL-18 | Notifikasi | Riwayat pesanan dan kode promo | HL-14 |
| HL-19 | **Akun** | Profil dan menu (bagian 6.5) | HL-20 sampai HL-25 |
| HL-20 | Ubah profil | Foto, nama, email, nomor HP | HL-19, HL-04 |
| HL-21 | Penumpang tersimpan | Tambah, ubah, hapus | HL-19 |
| HL-22 | Pengaturan | Notifikasi dan gerakan animasi | HL-19 |
| HL-23 | Keamanan dan perangkat | HP ini, keluar dari semua perangkat, hapus akun | HL-03, HL-19 |
| HL-24 | Pusat bantuan | FAQ dan tiket bantuan | HL-19 |
| HL-25 | Konfirmasi keluar | Peringatan perjalanan 24 jam, Batal atau Ya, keluar | HL-03, HL-19 |
| KH | Kalender harga | Harga per tanggal, rentang menginap atau pulang-pergi | HL-07, HL-08 |
| PH | Peta harga | Pin harga per hotel | HL-09 |
| BU | Beri ulasan | Skor, cerita, foto | HL-15 |
| US | Ulasan saya | Riwayat ulasan akun | HL-19 |

Layar data punya empat keadaan: **memuat** (kerangka), **isi**, **kosong** (penjelasan dan satu tombol lanjut), dan **gagal** (penjelasan dan tombol coba lagi).

### 6.3 Isi halaman masuk

| Urutan | Elemen | Ketentuan |
|---|---|---|
| 1 | Kepala biru langit | Logo dan banner: pesawat diam di tengah, asap dan awan bergerak ke kiri |
| 2 | Tab Masuk dan Daftar | Daftar menambah nama lengkap dan nomor HP |
| 3 | Email dan kata sandi | Kata sandi minimal 6 karakter, bisa ditampilkan |
| 4 | Kode OTP email | Tautan untuk masuk tanpa kata sandi |
| 5 | Lanjutkan dengan Google | Tampil jika provider aktif di Supabase. Jika HP sempat offline, tombol muncul setelah koneksi pulih |
| 6 | Lihat-lihat dulu | Masuk ke Beranda sebagai tamu |
| 7 | Syarat Layanan dan Kebijakan Privasi | Juga memuat kredit foto kota |

Pesan salah memakai bahasa biasa, misalnya "Email atau kata sandi salah. Periksa kembali lalu coba lagi." Detail teknis server tidak ditampilkan.

### 6.4 Isi beranda

| Urutan | Bagian | Isi | Tampil untuk |
|---|---|---|---|
| 1 | Kepala biru langit | Logo, "Halo, {nama depan}!", lonceng, foto profil | Semua. Tamu melihat "Halo, Pengguna!" |
| 2 | Rekomendasi | Tujuh kartu bergeser otomatis tiap 4 detik. Ketuk untuk membuka hasil pencarian terkait | Semua |
| 3 | Kolom cari | Membuka tab Jelajah | Semua |
| 4 | Form cepat | Tab Hotel, Pesawat, Kereta dengan tombol cari | Semua |
| 5 | Lanjutkan pencarian | Pencarian terakhir | Jika ada riwayat |
| 6 | Promo spesial untukmu | Empat kode promo dengan syarat dan tombol salin | Semua |
| 7 | Hotel populer | Empat hotel dengan ulasan terbanyak | Semua |
| 8 | Destinasi populer | Enam kota dengan foto ikonnya dan jumlah penginapan | Semua |

| Kota | Foto |
|---|---|
| Labuan Bajo | Pulau Padar |
| Ubud | Pura Taman Saraswati |
| Yogyakarta | Candi Prambanan |
| Bandung | Gedung Sate |
| Jakarta | Monas |
| Malang | Kampung Warna-Warni Jodipan |
| Surabaya (di katalog) | Tugu Pahlawan |

### 6.5 Isi akun dan profil

| Urutan | Kartu | Isi |
|---|---|---|
| 1 | Profil | Foto, nama, email |
| 2 | Penumpang tersimpan | Kelola data penumpang |
| 3 | Ulasan saya | Riwayat ulasan |
| 4 | Pengaturan | Notifikasi dan gerakan animasi |
| 5 | Keamanan dan perangkat | Sesi di HP ini, keluar dari semua perangkat, hapus akun |
| 6 | Pusat bantuan | FAQ dan tiket bantuan |
| 7 | Kaki | Versi aplikasi, syarat layanan dan privasi |
| 8 | Keluar | Membuka konfirmasi keluar |

Tamu melihat kartu ajakan masuk dan Pusat bantuan. Akun berperan admin melihat kartu ringkasan jumlah katalog.

| HL-19 Akun | HL-03 Masuk |
|---|---|
| ![HL-19 Akun](assets/app/hl-19-akun.png) | ![HL-03 Masuk](assets/app/hl-03-masuk.png) |

### 6.6 Aturan keluar dan hapus akun

1. Menekan **Keluar** membuka layar konfirmasi. Tidak langsung keluar.
2. Jika ada perjalanan dalam 24 jam, layar itu menyarankan menyimpan voucher sebagai PDF.
3. Setelah **Ya, keluar**, sesi di HP dihapus dan sesi di Supabase dicabut.
4. Pengguna kembali ke halaman masuk. Tombol kembali tidak membuka halaman sebelumnya.
5. Pesanan dan voucher tetap tersimpan di HP dan muncul lagi setelah masuk dengan akun yang sama. Akun lain di HP yang sama tidak bisa melihatnya.
6. **Hapus akun** menghapus akun dan profil di Supabase lebih dulu, lalu profil, penumpang, dan ulasan di HP. Pesanan yang menunggu bayar dibatalkan. Riwayat transaksi disimpan tanpa nama.
7. Jika server tidak terjangkau saat hapus akun, data di HP tidak diubah dan aplikasi meminta pengguna mencoba lagi.

---

## 7. Desain visual

Susunan layar berawal dari [wireframe di Figma](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-), lalu diolah menjadi desain UI lewat Stitch. Sumber warna dan ukuran yang berlaku sekarang adalah kode aplikasi di `ui/theme/` (`Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`). Ringkasannya ada di `design-system.md`.

### 7.1 Arah

Arahnya **langit cerah dan bersih**. Biru langit menjadi warna kepala layar, tombol utama, dan tab aktif. Latar putih membuat foto menonjol. Merah hanya untuk promo dan sisa stok, sedangkan amber untuk pesanan yang menunggu pembayaran. Pesawat menjadi identitas visual di logo, Splash, dan banner halaman masuk.

| HL-06 Beranda | HL-09 Detail hotel | HL-11 Pembayaran |
|---|---|---|
| ![HL-06 Beranda](assets/app/hl-06-beranda.png) | ![HL-09 Detail hotel](assets/app/hl-09-detail.png) | ![HL-11 Pembayaran](assets/app/hl-11-pembayaran.png) |

### 7.2 Warna

| Peran | Token | Kode | Dipakai untuk | Kontras |
|---|---|---|---|---|
| Biru langit (utama) | `Brand` | `#2C99D5` | Kepala layar, tombol utama, tab aktif, skor | Teks putih 3,2:1 |
| Biru tua | `Deep` | `#176FA3` | Harga, tautan, label tab aktif | 5,5:1 di putih |
| Langit cerah | `Sky` | `#56B4E9` | Ilustrasi dan kilau menu kaca | Hiasan |
| Kabut | `Mist` | `#E6F4FC` | Wadah pilihan aktif, label | Teks `#0E4D75` 8,0:1 |
| Merah promo | `Promo` | `#E92E33` | Promo, diskon, sisa kamar | Teks putih 4,3:1 |
| Merah muda | `PromoSoft` | `#FFEBEC` | Latar kartu promo | Teks `#B91C1C` 5,7:1 |
| Amber | `Sand` | `#F59E0B` | Penanda menunggu pembayaran | Hiasan |
| Amber muda | `SandSoft` | `#FEF3C7` | Latar label menunggu | Teks `#92400E` 6,4:1 |
| Berhasil | `Success` | `#0F8A5F` | Batal gratis, termasuk pajak | 4,4:1 di putih |
| Peringatan | `Warning` | `#D97706` | Batas waktu | 3,2:1 di putih |
| Gagal | `Error` | `#DC2626` | Pesan salah, Keluar, Hapus akun | 4,8:1 di putih |
| Tinta | `Ink` | `#0F172A` | Judul dan teks utama | 17,9:1 di putih |
| Teks kedua | `InkMuted` | `#52667A` | Keterangan dan label | 5,9:1 di putih |
| Latar | `Background` | `#F8FAFC` | Latar layar | – |
| Permukaan | `Surface` | `#FFFFFF` | Kartu dan kolom isian | – |
| Garis | `OutlineSoft` | `#D8E4EE` | Batas kartu dan kolom | Hiasan |

Teks putih di atas biru langit memenuhi 3:1 untuk teks besar, tetapi belum 4,5:1 untuk teks tombol berukuran 15 sp. Ini batas yang diketahui dari palet saat ini. Hanya mode terang yang tersedia.

### 7.3 Huruf, bentuk, dan jarak

| Elemen | Ketentuan |
|---|---|
| Huruf | Plus Jakarta Sans (font variabel) untuk semua teks, monospace sistem untuk kode |
| Skala huruf | Display 30/36 800, judul layar 28/34 700, judul bagian 22/28 700, judul kartu 18/24 700 dan 16/22 600, isi 16/24 dan 14/20, keterangan 12/18, label 15/13/11 600, kode OTP 22/28 |
| Tepi layar | 20 dp |
| Jarak | 4, 8, 12, 16, 20, 24, 32 dp |
| Sudut | Label skor 8 dp, kolom isian 16 dp, thumbnail 20 dp, kartu 24 dp, panel bawah 28 dp, tombol dan tab penuh membulat |
| Tinggi komponen | Tombol 52 dp, kolom pilih 56 dp, tab 44 dp, kotak OTP 56 dp, menu bawah 70 dp |
| Bayangan | Kartu memakai garis tipis tanpa bayangan. Bayangan hanya di menu bawah yang mengambang |
| Menu bawah | Kaca biru muda mengambang. Ikon aktif terisi warna dan sedikit membesar. Tampil di lima tab, hasil pencarian, dan peta harga |
| Status bar | Latar biru langit tetap di belakang jam dan ikon pada Beranda dan halaman masuk |
| Ikon | Material Icons Extended |

### 7.4 Perubahan dari desain awal

| Desain awal | Aplikasi sekarang | Alasan |
|---|---|---|
| Biru laut `#065F8A` dengan aksen pasir | Biru langit `#2C99D5` dengan merah promo | Lebih cerah, dan promo lebih mudah dibedakan |
| Login hanya OTP dengan kartu "Mode demo" | Kata sandi, OTP, dan Google dari Supabase | Akun nyata menggantikan kode simulasi |
| Tombol Google dan Apple berlabel "Segera" | Google aktif, Apple disembunyikan | Tombol yang belum berfungsi tidak ditampilkan |
| Pesawat terbang melintasi banner masuk | Pesawat diam di tengah, asap dan awan bergerak | Gerak lebih tenang dan pesawat selalu terlihat |
| Foto destinasi umum | Foto ikon setiap kota dengan kredit pembuat | Foto sesuai dengan nama kotanya |
| Satu foto hero | Tujuh kartu rekomendasi yang bergeser | Hotel, pesawat, dan kereta sama-sama terlihat |
| Menu bawah datar | Menu kaca mengambang | Isi halaman tetap terasa di belakang menu |
| Nama dan data contoh di layar | Data dari katalog, akun, dan pesanan | Data karangan terlihat seperti data pengguna lain |
| "Browser desktop · Terakhir aktif 12 Des" | Hanya "Perangkat ini" | Aplikasi tidak mengambil daftar sesi lain |
| Tombol zoom peta | Dihapus | Peta adalah ilustrasi |

---

## 8. Animasi

### 8.1 Aturan dasar

1. Animasi tidak menahan pengguna. Ketukan berikutnya selalu diterima.
2. Animasi berjalan di lapisan gambar (`graphicsLayer`, `Canvas`) agar tidak menyusun ulang layar.
3. Kartu rekomendasi dan promo berhenti bergeser saat Beranda sedang digulir.
4. Pengaturan **Kurangi animasi** mematikan perpindahan layar, banner, dan efek memuat.

### 8.2 Animasi yang dibangun

| Bagian | Gerak | Durasi |
|---|---|---|
| Splash | Pesawat lepas landas, lalu huruf judul berputar masuk | Sekitar 2 detik |
| Banner halaman masuk | Pesawat melayang tipis di tengah. Asap mengalir ke kiri, awan bergerak dengan kecepatan berbeda, matahari berdenyut | Berulang: asap 2,6 detik, awan 11 detik |
| Logo | Huruf berputar bergelombang | Berkala |
| Pindah layar | Geser mendatar dan pudar | 130–210 ms |
| Pindah tab utama | Langsung, tanpa jeda | – |
| Menu bawah | Penanda kaca berpindah, ikon membesar 12%, warna berubah | 140 ms dan pegas |
| Menu bawah muncul atau hilang | Geser dari bawah dan pudar | 140–180 ms |
| Rekomendasi Beranda | Kartu bergeser otomatis | Tiap 4 detik, gerak 550 ms |
| Penanda halaman | Titik aktif memanjang | 280 ms |
| Memuat | Kerangka kartu dan tiga titik memantul | Selama data dimuat |

---

## 9. Workflow

### 9.1 Masuk, keluar, dan hapus akun

```mermaid
sequenceDiagram
  actor U as Pengguna
  participant A as Aplikasi
  participant B as Browser
  participant S as Supabase Auth
  participant P as Tabel profiles
  alt Email dan kata sandi atau OTP
    U->>A: Isi email dan kata sandi atau kode
    A->>S: Verifikasi
    S-->>A: Token akses dan penyegar
  else Google
    U->>A: Lanjutkan dengan Google
    A->>B: Buka otorisasi dengan code challenge
    B->>S: Pengguna memilih akun Google
    S-->>A: holiday://auth-callback dengan kode
    A->>S: Tukar kode dan code verifier
    S-->>A: Token akses dan penyegar
  end
  S->>P: Trigger membuat profil untuk akun baru
  A->>P: Baca profil sendiri
  A->>A: Simpan sesi terenkripsi
  A-->>U: Beranda
  opt Keluar
    U->>A: Ya, keluar
    A->>A: Hapus sesi di HP
    A->>S: Cabut sesi
  end
  opt Hapus akun
    U->>A: Hapus akun
    A->>S: delete_own_account
    S->>P: Profil ikut terhapus
    A->>A: Hapus data pribadi di HP
  end
```

### 9.2 Dari pencarian sampai voucher terbit

```mermaid
sequenceDiagram
  actor U as Pengguna
  participant A as Aplikasi
  participant K as Katalog di aplikasi
  participant D as SQLite di HP
  U->>A: Cari hotel atau tiket
  A->>K: Baca produk dan hitung harga per tanggal
  A->>D: Baca sisa stok
  A-->>U: Hasil dengan harga total
  U->>A: Pilih, isi data, lanjut bayar
  A->>K: Hitung ulang harga
  alt Harga berubah
    A-->>U: Minta persetujuan harga baru
  else Harga sama
    A->>D: Satu transaksi, tahan stok dan buat pesanan
    alt Stok tidak cukup
      D-->>A: Transaksi dibatalkan
      A-->>U: Minta tanggal atau jumlah lain
    else Stok cukup
      D-->>A: Pesanan HELD, batas 15 menit
      U->>A: Pilih metode dan promo, lalu bayar (simulasi)
      A->>D: Catat pembayaran, stok menjadi terpesan
      A-->>U: Terkonfirmasi, voucher QR, notifikasi
    end
  end
```

### 9.3 Status pesanan

```mermaid
stateDiagram-v2
  [*] --> HELD: stok ditahan 15 menit
  HELD --> EXPIRED: waktu bayar habis
  HELD --> CANCELLED: tagihan dibatalkan
  HELD --> CONFIRMED: bayar simulasi atau tunai diajukan
  CONFIRMED --> CANCELLED: pengguna membatalkan
  CONFIRMED --> COMPLETED: waktu perjalanan lewat
  EXPIRED --> [*]
  CANCELLED --> [*]
  COMPLETED --> [*]
```

### 9.4 Pembatalan dan refund simulasi

```mermaid
flowchart TD
  A[Batalkan pesanan] --> B{{Sudah dibayar?}}
  B -->|Belum, atau tunai| C[Biaya Rp0]
  B -->|Sudah| D{{Kamar bisa refund?}}
  D -->|Tidak| E[Biaya 100%]
  D -->|Ya| F{{Masih masa batal gratis?}}
  F -->|Ya| C
  F -->|Tidak| G[Biaya 25%]
  C --> H[Tampilkan biaya dan pengembalian]
  E --> H
  G --> H
  H --> I{{Pengguna setuju?}}
  I -->|Tidak| J[Pesanan tetap]
  I -->|Ya| K[Lepas stok, catat refund, ubah status]
```

---

## 10. Aturan bisnis

| ID | Aturan |
|---|---|
| AB-1 | Stok tidak boleh minus. Stok semua malam ditahan dalam satu transaksi SQLite. Jika satu malam gagal, semuanya batal |
| AB-2 | Malam keluar tidak dihitung. Menginap 10–12 memakai stok tanggal 10 dan 11 |
| AB-3 | Harga, promo, dan syarat batal disalin ke pesanan saat memesan |
| AB-4 | Uang disimpan sebagai bilangan bulat rupiah, bukan *float* |
| AB-5 | Batas waktu disimpan sebagai waktu UTC dan ditampilkan menurut zona lokasi (WIB atau WITA) |
| AB-6 | Batal gratis berlaku sampai pukul 00.00 waktu setempat, sehari sebelum tanggal mulai. Setelah itu biayanya 25%. Kamar tanpa refund dikenai 100% |
| AB-7 | Setiap pesanan punya `request_key` unik per akun, sehingga ketukan ganda tidak membuat dua pesanan |
| AB-8 | Refund sama dengan total dikurangi biaya batal, dan tercatat paling banyak sekali per pesanan |
| AB-9 | Satu ulasan untuk satu pesanan hotel yang sudah selesai |
| AB-10 | Label "Sisa kamar" hanya tampil jika stok asli tersisa 3 atau kurang |
| AB-11 | Satu email untuk satu akun, diatur oleh Supabase Auth |
| AB-12 | Peran admin hanya dibaca dari data yang diatur server. Pengguna tidak bisa mengubah perannya sendiri |
| AB-13 | Tunai hanya untuk hotel. Pesanan langsung terkonfirmasi dan dibayar di resepsionis |
| AB-14 | Satu pesanan hanya memakai satu kode promo |
| AB-15 | Satu kode promo berlaku paling banyak 3 kali per akun di satu HP. Pesanan yang batal atau kedaluwarsa mengembalikan jatahnya |
| AB-16 | Paket menahan stok pesawat, hotel, dan kereta dalam satu transaksi. Jika satu bagian habis, paket tidak jadi dibuat |
| AB-17 | Log pemesanan di Supabase hanya bisa ditambah dan dibaca pemiliknya, tidak bisa diubah |

---

## 11. ERD

Data tersebar di tiga tempat: Supabase untuk akun dan log pemesanan, dua database SQLite untuk data di HP, dan SharedPreferences untuk data kecil. Cara membaca ujung garis: dua garis berarti tepat satu, lingkaran dan garis berarti nol atau satu, lingkaran dan cabang tiga berarti nol atau banyak, garis dan cabang tiga berarti satu atau banyak.

### 11.1 Gambaran besar

```mermaid
erDiagram
  AUTH_USERS ||--|| PROFILES : "Supabase"
  PROFILES ||--o| USERS : "disalin ke HP"
  USERS ||--o{ SESSIONS : "accounts.db"
  USERS ||--o{ TRAVELERS : menyimpan
  USERS ||--o{ SUPPORT : mengirim
  USERS ||--o{ ORDERS : "owner"
  ORDERS ||--|{ BOOKING_TRAVELERS : berisi
  ORDERS ||--|{ INVENTORY_HOLDS : menahan
  ROOM_INVENTORY ||--o{ INVENTORY_HOLDS : dipakai
  ORDERS ||--o| PAYMENTS : dibayar
  PAYMENTS ||--o| REFUNDS : dikembalikan
  ORDERS ||--|{ STATUS_HISTORY : riwayat
  ORDERS ||--o| REVIEWS : diulas
  PROMOS |o--o{ ORDERS : potongan
  AUTH_USERS ||--o{ BOOKING_LOGS : "Supabase"
  STATUS_HISTORY ||--o| BOOKING_LOGS : "disalin ke Supabase"
```

`ORDERS.owner` berisi id pengguna Supabase. Karena `accounts.db` dan `reservations.db` adalah dua berkas terpisah, hubungan ini dijaga oleh kode aplikasi, bukan *foreign key*. Hubungan `ORDERS.promo` ke `PROMOS.code` juga diperiksa oleh kode.

### 11.2 Supabase: akun

`AUTH_USERS`, `AUTH_IDENTITIES`, dan `AUTH_SESSIONS` adalah tabel bawaan Supabase Auth. Aplikasi hanya menulis ke `public.profiles` dan `public.booking_logs`. Trigger `on_auth_user_created` membuat profil untuk setiap akun baru. Menghapus akun ikut menghapus profil, log pemesanan, identitas, dan sesinya.

```mermaid
erDiagram
  direction LR
  AUTH_USERS ||--|| PROFILES : profil
  AUTH_USERS ||--o{ AUTH_IDENTITIES : "masuk lewat"
  AUTH_USERS ||--o{ AUTH_SESSIONS : "masuk dari"
  AUTH_USERS {
    uuid id PK
    string email UK
    json raw_user_meta_data
    json raw_app_meta_data
    timestamp last_sign_in_at
  }
  AUTH_IDENTITIES {
    uuid id PK
    uuid user_id FK
    string provider
  }
  AUTH_SESSIONS {
    uuid id PK
    uuid user_id FK
  }
  PROFILES {
    uuid id PK, FK
    text email
    text full_name
    text phone
    text avatar_url
    text role
    timestamptz created_at
    timestamptz updated_at
  }
```

### 11.3 HP: akun (`accounts.db`)

```mermaid
erDiagram
  direction LR
  USERS ||--o{ SESSIONS : masuk
  USERS ||--o{ TRAVELERS : menyimpan
  USERS ||--o{ SUPPORT : mengirim
  USERS {
    text id PK
    text email UK
    text name
    text phone
    text avatar
    text role
  }
  SESSIONS {
    text token_hash PK
    text user_id FK
    integer expires
  }
  TRAVELERS {
    text id PK
    text user_id FK
    text name
    text birth_date
    text id_type
    text id_number_enc
  }
  SUPPORT {
    integer id PK
    text user_id FK
    text order_id
    text message
    integer created_at
  }
```

### 11.4 HP: pesanan dan stok (`reservations.db`)

```mermaid
erDiagram
  direction LR
  ORDERS ||--|{ BOOKING_TRAVELERS : berisi
  ORDERS ||--|{ INVENTORY_HOLDS : menahan
  ROOM_INVENTORY ||--o{ INVENTORY_HOLDS : dipakai
  ORDERS ||--o| PAYMENTS : dibayar
  PAYMENTS ||--o| REFUNDS : dikembalikan
  ORDERS ||--|{ STATUS_HISTORY : riwayat
  ORDERS ||--o| REVIEWS : diulas
  PROMOS |o--o{ ORDERS : potongan
  ORDERS {
    text id PK
    text code UK
    text owner
    text request_key
    text title
    text detail
    text kind
    text product
    text start
    text end
    integer quantity
    integer unit_price
    integer subtotal
    integer discount
    text promo
    integer total
    text currency
    text zone
    integer free_until
    integer fee_pct
    text method
    text status
    integer deadline
    integer ends_at
    text contact
    text email
    text phone
    integer created_at
  }
  ROOM_INVENTORY {
    text product PK
    text day PK
    integer total
    integer held
    integer booked
  }
  INVENTORY_HOLDS {
    integer id PK
    text order_id FK
    text product FK
    text day FK
    integer quantity
  }
  BOOKING_TRAVELERS {
    text order_id FK
    text name
  }
  PAYMENTS {
    text order_id PK, FK
    text method
    integer amount
    integer paid_at
  }
  REFUNDS {
    text order_id PK, FK
    integer amount
    integer fee
    integer processed_at
  }
  STATUS_HISTORY {
    integer id PK
    text order_id FK
    text message
    integer time
  }
  REVIEWS {
    text order_id PK, FK
    integer score
    text body
    text photo
  }
  PROMOS {
    text code PK
    integer minimum
    integer quota
    integer ends_at
  }
```

Tabel `room_inventory` dipakai untuk kamar hotel dan juga kursi pesawat serta kereta. Baris stok dibuat saat tanggal itu pertama kali dipesan.

### 11.5 SharedPreferences dan katalog

| Tempat | Isi |
|---|---|
| `holiday_account_session` | Sesi Supabase, token lokal, dan *code verifier* Google, semuanya terenkripsi AES-GCM dengan Android Keystore. Juga status perkenalan dan pengaturan per akun |
| `holiday_ui` | Form pencarian terakhir, 3 riwayat cari, hotel tersimpan per akun, dan penanda pengingat yang sudah dikirim |
| `filesDir` | Foto profil dan foto ulasan |
| `assets/catalog.json` | Kota, hotel, kamar, bandara, stasiun, jadwal, dan contoh ulasan |

### 11.6 Batasan dan indeks penting

| Tabel | Batasan atau indeks |
|---|---|
| `room_inventory` | `CHECK (held >= 0 AND booked >= 0 AND held + booked <= total)` |
| `orders` | `UNIQUE (code)`, `UNIQUE (owner, request_key)`, indeks `(owner, start)` dan `(status, deadline)` |
| `payments`, `refunds`, `reviews` | `order_id` sebagai kunci utama, jadi paling banyak satu per pesanan |
| `reviews` | `CHECK (score BETWEEN 1 AND 10)` |
| `refunds` | `CHECK (amount >= 0)` |
| `users` (HP) | `email` unik tanpa membedakan huruf besar. Menghapus pengguna ikut menghapus sesi, penumpang, dan tiket bantuan |
| `profiles` | `id` = `auth.users.id` dengan `ON DELETE CASCADE`, `CHECK (role IN ('user','admin','super_admin'))` |

### 11.7 Cara menahan stok

```sql
-- Dijalankan untuk setiap malam dalam satu transaksi SQLite
UPDATE room_inventory
SET    held = held + :quantity
WHERE  product = :product
AND    day = :day
AND    total - held - booked >= :quantity;
-- Jika tidak ada baris yang berubah, seluruh transaksi dibatalkan
```

Tes `oneRoomCanOnlyBeReservedOnceUnderContention` memastikan satu kamar terakhir hanya bisa dipesan satu kali saat diminta bersamaan.

### 11.8 Keamanan data di Supabase

| Objek | Aturan |
|---|---|
| `public.profiles` | Row Level Security aktif. Pengguna hanya bisa membaca dan mengubah barisnya sendiri. Kolom `role` tidak bisa ditulis dari aplikasi. Tanpa login, akses ditolak |
| `private.handle_new_user()` | Fungsi trigger di skema yang tidak terbuka untuk API |
| `public.delete_own_account()` | Menghapus akun milik pemanggil saja. Tidak bisa dipanggil tanpa login |

Tabel `public.booking_logs`:

| Kolom | Tipe | Isi |
|---|---|---|
| `order_id`, `seq` | uuid, bigint | Kunci utama gabungan, dari `status_history` di HP |
| `user_id` | uuid | Pemilik, merujuk ke `auth.users` dengan `ON DELETE CASCADE` |
| `code`, `title`, `message` | text | Kode pesanan, judul, dan kejadiannya |
| `total` | bigint | Total pesanan dalam rupiah |
| `zone`, `logged_at` | text, timestamptz | Zona lokasi dan waktu kejadian |

Skripnya ada di `supabase/setup/oauth_profiles.sql`, `supabase/setup/delete_account.sql`, dan `supabase/setup/booking_logs.sql`.

---

## 12. Arsitektur teknis

```mermaid
flowchart LR
  subgraph HP[Aplikasi Android]
    UI[Layar Compose] --> VM[HolidayViewModel]
    VM --> CAT[Catalog]
    VM --> BK[BookingStore]
    VM --> AC[AccountStore]
    VM --> SC[SupabaseClient]
    VM --> DEV[Notifikasi, kamera, lokasi]
    CAT --> JS[(catalog.json)]
    BK --> R[(reservations.db)]
    AC --> U[(accounts.db)]
    AC --> SP[(SharedPreferences)]
  end
  subgraph SB[Supabase]
    AUTH[Auth]
    REST[PostgREST]
    PG[(PostgreSQL)]
  end
  SC -->|HTTPS| AUTH
  SC -->|HTTPS| REST
  AUTH --> PG
  REST --> PG
  GO[Google OAuth] --> AUTH
```

| Bagian | Yang dipakai |
|---|---|
| Aplikasi | Kotlin, Jetpack Compose, Material 3, Navigation Compose, satu `AndroidViewModel`, Coroutine |
| Jaringan | `HttpURLConnection` dan `org.json`, tanpa pustaka tambahan |
| Data di HP | `SQLiteOpenHelper`, SharedPreferences, Android Keystore |
| Server | Supabase Auth, PostgREST, satu fungsi database. Paket gratis |
| Gambar | Foto di dalam aplikasi, didekode di latar belakang dan disimpan di cache memori |
| Kode QR dan PDF | ZXing dan `PdfDocument` bawaan Android |
| Notifikasi | Notifikasi lokal (`NotificationCompat`) |
| Build release | R8 dan pemangkasan sumber daya, APK sekitar 7 MB |

**Kenapa pesanan tetap di HP.** Server gratis dipakai untuk akun saja. Voucher juga harus bisa dibuka tanpa internet. Akibatnya, riwayat pesanan tidak muncul di HP lain.

### 12.1 API yang dipakai

Setiap permintaan membawa header `apikey` berisi *publishable key*. Permintaan yang butuh login juga membawa `Authorization: Bearer <access_token>`. Client Secret Google dan kunci `service_role` tidak pernah ada di aplikasi.

| Metode | Alamat | Fungsi | Layar |
|---|---|---|---|
| GET | `/auth/v1/settings` | Memeriksa provider yang aktif | HL-03 |
| POST | `/auth/v1/signup` | Daftar dengan kata sandi | HL-03 |
| POST | `/auth/v1/token?grant_type=password` | Masuk dengan kata sandi | HL-03 |
| POST | `/auth/v1/otp` | Kirim kode OTP | HL-03, HL-04 |
| POST | `/auth/v1/verify` | Verifikasi kode OTP, pendaftaran, atau ganti email | HL-04 |
| GET | `/auth/v1/authorize?provider=google` | Mulai login Google di browser | HL-03 |
| POST | `/auth/v1/token?grant_type=pkce` | Tukar kode Google menjadi sesi | HL-03 |
| POST | `/auth/v1/token?grant_type=refresh_token` | Perpanjang sesi | HL-01, otomatis |
| PUT | `/auth/v1/user` | Ubah nama, nomor HP, atau email | HL-20 |
| POST | `/auth/v1/logout` | Keluar. `scope=global` untuk semua perangkat | HL-23, HL-25 |
| GET, POST | `/rest/v1/profiles` | Baca dan simpan profil sendiri | HL-05, HL-20 |
| POST | `/rest/v1/rpc/delete_own_account` | Hapus akun sendiri | HL-23 |

### 12.2 Keadaan gagal yang ditangani

| Keadaan | Yang tampil |
|---|---|
| Tidak ada internet saat masuk | "Tidak bisa terhubung. Periksa koneksi internet lalu coba lagi." |
| Email atau kata sandi salah | "Email atau kata sandi salah. Periksa kembali lalu coba lagi." |
| Login Google dibatalkan atau gagal | "Belum berhasil masuk. Coba lagi atau gunakan email." |
| Batas kirim email tercapai (`429`) | Saran menunggu atau masuk dengan kata sandi |
| Sesi dicabut atau tidak berlaku | Kembali ke halaman masuk |
| Hasil kosong | Penjelasan dan tombol Ubah pencarian atau Hapus filter |
| Harga berubah | Layar persetujuan harga baru |
| Waktu bayar habis | Layar Waktu pembayaran habis dengan tombol Cari ulang |
| Hapus akun gagal | "Akun belum terhapus. Periksa koneksi internet lalu coba lagi." |

---

## 13. Kebutuhan nonfungsional

| Aspek | Ketentuan | Keadaan di 0.2.6 |
|---|---|---|
| Kecepatan | Pindah tab tanpa jeda, gulir lancar di HP kelas menengah | Dicoba di HP fisik dan terasa lancar. Angka FPS tidak diukur |
| Tanpa internet | Katalog, pencarian, pesanan, dan voucher tetap berjalan | Terpenuhi. Masuk akun tetap butuh internet |
| Keamanan sesi | Token terenkripsi Android Keystore, diperpanjang otomatis | Terpenuhi |
| Keamanan server | HTTPS dan Row Level Security | Terpenuhi |
| Rahasia | Client Secret tidak ada di kode, APK, atau GitHub | Terpenuhi |
| Data pribadi | Nomor identitas terenkripsi dan tidak dikirim ke server. Data pesanan dipisah per akun | Terpenuhi |
| Izin perangkat | Notifikasi, kamera, dan lokasi diminta saat dibutuhkan. Penolakan tidak menghentikan aplikasi | Terpenuhi |
| Kartu | Tidak ada nomor kartu yang diminta atau disimpan | Terpenuhi |
| Aksesibilitas | Area ketuk minimal 44 dp, label pembaca layar, kurangi animasi | Terpenuhi, kecuali kontras teks putih di biru langit (bagian 7.2) |
| Biaya | Hanya layanan gratis | Terpenuhi |

---

## 14. Kriteria sukses

### 14.1 Syarat selesai proyek akhir

- [x] Alur cari sampai voucher berjalan untuk hotel, pesawat, dan kereta.
- [x] Permintaan bersamaan untuk satu kamar terakhir menghasilkan tepat satu pesanan.
- [x] Pembayaran dan refund yang diulang tidak tercatat dua kali.
- [x] Stok dilepas setelah 15 menit tanpa pembayaran.
- [x] Pengguna tidak bisa membuka pesanan milik akun lain di HP yang sama.
- [x] Setelah keluar, tombol kembali tidak membuka halaman akun sebelumnya.
- [x] Berganti akun menampilkan profil yang benar, dan sesi tetap ada setelah aplikasi dibuka ulang.
- [x] Akun Google tercatat di Supabase Auth dan `profiles`.
- [x] Hapus akun Google dari aplikasi ikut menghapus akun di Supabase. Diuji di HP fisik, 16 Desember 2026.
- [x] Gulir terasa lancar di HP fisik.
- [x] Ganti akun Google diuji di HP fisik.

### 14.2 Tes otomatis

Tiga belas tes instrumentasi, semuanya lulus pada 15 Desember 2026.

| Kelompok | Yang diuji |
|---|---|
| `BookingStoreTest` (11 tes) | Rebutan kamar terakhir, pembatalan transaksi, pembayaran dan refund ganda, zona waktu batal gratis, batas 15 menit, pemisahan data pemilik, aturan ulasan, stok tiket pulang-pergi, batas pemakaian promo, stok paket, pembaruan database lama |
| `HolidayRegressionTest` (5 tes) | Keluar dan tombol kembali, pergantian tiga akun uji, hapus akun, galeri foto, URL OAuth |

### 14.3 Uji keadaan gagal (P15)

| Uji | Langkah | Hasil yang diharapkan |
|---|---|---|
| Email salah format | Isi `abc@` lalu tekan Masuk | Pesan contoh format email |
| Kata sandi salah | Isi kata sandi lain | "Email atau kata sandi salah" |
| Kode OTP salah | Masukkan 6 angka acak | Pesan kode salah atau kedaluwarsa, kotak berwarna merah |
| Masuk tanpa internet | Mode pesawat, tekan Masuk | Pesan periksa koneksi, tidak crash |
| Login Google dibatalkan | Tutup halaman Google | Tetap di halaman masuk dan bisa mencoba lagi |
| Filter tanpa hasil | Aktifkan semua filter | Layar kosong dengan Hapus filter |
| Voucher tanpa internet | Mode pesawat, buka voucher | Voucher dan QR tampil |
| Izin notifikasi ditolak | Tolak izin, lalu buat pesanan | Pesanan tetap jalan |
| Izin lokasi ditolak | Pilih Sekitar saya | Pesan untuk memilih kota sendiri |
| Keluar | Keluar, tekan tombol kembali | Halaman akun tidak terbuka lagi |

---

## 15. Rencana kerja

| Minggu | Fokus | Hasil |
|---|---|---|
| P13 | Proposal | Cakupan, wireframe, dan rancangan data disusun |
| P14 | Pengembangan | Semua layar, pemesanan, voucher, notifikasi, dan akun Supabase selesai |
| P15 | Pengujian | 18 tes otomatis lulus. Login, hapus akun, dan gulir diuji di HP fisik |
| P16 | Demo | Demo ±3 menit: masuk dengan Google, cari dan pesan hotel, voucher tanpa internet, satu keadaan gagal |

---

## 16. Risiko dan keputusan terbuka

| Hal | Risiko | Yang perlu dilakukan |
|---|---|---|
| **Consent screen Google masih Testing** | Akun di luar daftar penguji bisa ditolak | Tambahkan email penguji sebelum demo, atau publikasikan consent screen |
| **Email OTP Supabase** | Server email bawaan punya batas kirim rendah | Pakai kata sandi atau Google saat demo, atau pasang SMTP sendiri |
| **Proyek Supabase gratis dijeda** | Login gagal jika proyek lama tidak dipakai | Buka dasbor beberapa hari sebelum demo |
| **Pesanan hanya di HP** | Riwayat hilang jika aplikasi dihapus | Simpan voucher sebagai PDF. Sinkronisasi masuk Lampiran A |
| **Tanda tangan APK** | Build release masih memakai kunci debug | Buat kunci distribusi sebelum publikasi |
| **Kontras tombol** | Teks putih di biru langit 3,2:1 | Pertimbangkan `#176FA3` untuk tombol berteks kecil |
| **Nama Holiday.com** | Domain ini pernah dilelang dengan perkiraan sampai £20 juta [15] | Cek WHOIS dan merek di DJKI sebelum rilis komersial |
| **Pemasok dan perizinan** | Tiket asli perlu kontrak, dan KBLI agen perjalanan berubah [16] | Selesaikan sebelum rilis komersial |

---

## 17. Sumber

1. [Baymard: Travel Site UX Best Practices](https://baymard.com/blog/travel-site-ux-best-practices)
2. [Baymard: Booking Search di Beranda](https://baymard.com/blog/travel-accommodations-booking-search)
3. [Hospitality Net: Fitur AI Booking.com](https://www.hospitalitynet.org/news/4124415/bookingcom-enhances-travel-planning-with-new-ai-powered-features-for-easier-smarter-decisions)
4. [Booking.com Genius](https://www.booking.com/genius.html?aid=315495)
5. [App Store: Traveloka](https://apps.apple.com/hk/app/id898244857)
6. [Traveloka: Reschedule](https://www.traveloka.com/en-au/help/flight/flight-managing-booking/flight-changes/reschedule/how-do-i-reschedule-my-flight)
7. [tiket.com: Hotel Reschedule](https://www.tiket.com/info/hotel-reschedule)
8. [Trustpilot: tiket.com](https://ie.trustpilot.com/review/tiket.com) (keluhan individu)
9. [PhocusWire: Penutupan API self-service Amadeus](https://www.phocuswire.com/amadeus-shut-down-self-service-apis-portal-developers) dan [panduan migrasi Ignav](https://ignav.com/docs/amadeus-self-service-shutdown)
10. [Duffel: Garuda Indonesia](https://duffel.com/flights/airlines/garuda-indonesia)
11. [Kontan: Mitra penjualan KAI](https://industri.kontan.co.id/news/kai-perpanjang-batas-waktu-pemesanan-tiket-melalui-channel-mitra-penjualan) dan [Distribusion: Kemitraan KAI](https://distribusion.com/news/distribusion-partners-with-kai-to-enable-global-sales-of-indonesia-rail-tickets)
12. [Xendit: Refund QRIS](https://docs.xendit.co/qr-codes/payment-flows/refund)
13. [Hookdeck: Webhook Xendit](https://hookdeck.com/webhooks/platforms/guide-to-xendit-webhooks-features-and-best-practices.md)
14. [JDIH Komdigi: UU 27 Tahun 2022](https://jdih.komdigi.go.id/produk_hukum/view/id/832/t/undangundang+nomor+27+tahun+2022)
15. [Inkl: Lelang domain Holiday.com](https://www.inkl.com/news/holiday-com-domain-name-could-fetch-20m)
16. [OSS: KBLI](https://oss.go.id/en/kbli/detail/7a5fa8c9-3e61-4a1e-ac7a-701fe1464935) dan [KBLI 79110](https://kbli.co.id/id/79110)
17. [Traveloka: Price Alert](https://www.traveloka.com/en-au/price-alerts)
18. [Gizmologi: Fitur baru tiket.com](https://gizmologi.id/apps/rayakan-14-tahun-tiket-com-promo-liburan/) dan [CNBC Indonesia: tiket.com](https://www.cnbcindonesia.com/lifestyle/20260306132649-33-716668/sambut-mudik-lebaran-tiketcom-beri-promo-luncurkan-fitur-baru)
19. [Agoda: Layanan](https://www.agoda.com/about-agoda/what-exactly-does-agoda-offer/)
20. [Agoda: Price Freeze](https://partnerhub.agoda.com/agoda-announces-a-new-price-freeze-function-allowing-customers-to-hold-prices-before-buying/)
21. [Trip.com: Panduan aplikasi](https://us.trip.com/ask/questions/trip.com-app.html)
22. [Trip.com: TripGenie](https://sg.trip.com/ask/questions/tripgenie-trip.com.html)
23. [Airbnb: Split Stays](https://news.airbnb.com/2022-summer-release/)
24. [Kontan: Face Recognition KAI](https://industri.kontan.co.id/news/boarding-kereta-jadi-lebih-cepat-kai-terapkan-face-recognition-di-22-stasiun) dan [detikInet: Fitur Access by KAI](https://inet.detik.com/mobile-apps/d-6869976/aplikasi-kai-access-ganti-nama-bawa-4-fitur-baru-apa-saja)
25. [TechCrunch: Hopper](https://techcrunch.com/2022/06/07/hopper-launches-offerings-more-flexibility-before-during-trips/)
26. [Trustpilot: Hopper](https://www.trustpilot.com/review/hopper.com?page=7) (keluhan individu)
27. [Android: Panduan onboarding](https://developer.android.com/design/ui/mobile/guides/patterns/onboarding)

Sumber dibaca lewat ringkasan hasil pencarian pada 11 Desember 2026. Cek kembali halaman aslinya sebelum dijadikan dasar kontrak atau keputusan hukum.

---

## 18. Galeri layar

### 18.1 Aplikasi versi 0.2.6

Tangkapan layar dari emulator Android, 16 Desember 2026. Akun yang tampil adalah akun uji lokal dan pesanannya simulasi.

| HL-01 Splash | HL-03 Masuk | HL-03 Daftar |
|---|---|---|
| ![HL-01 Splash](assets/app/hl-01-splash.png) | ![HL-03 Masuk](assets/app/hl-03-masuk.png) | ![HL-03 Daftar](assets/app/hl-03-daftar.png) |

| HL-06 Beranda | HL-06 Destinasi populer | HL-07 Pencarian |
|---|---|---|
| ![HL-06 Beranda](assets/app/hl-06-beranda.png) | ![HL-06 Destinasi populer](assets/app/hl-06-beranda-bawah.png) | ![HL-07 Pencarian](assets/app/hl-07-pencarian.png) |

| HL-08 Hasil pencarian | HL-08 Hasil pesawat | KH Kalender harga |
|---|---|---|
| ![HL-08 Hasil pencarian](assets/app/hl-08-hasil.png) | ![HL-08 Hasil pesawat](assets/app/hl-08-hasil-pesawat.png) | ![KH Kalender harga](assets/app/kalender-harga.png) |

| PH Peta harga | HL-09 Detail hotel | HL-09 Pilihan kamar |
|---|---|---|
| ![PH Peta harga](assets/app/peta-harga.png) | ![HL-09 Detail hotel](assets/app/hl-09-detail.png) | ![HL-09 Pilihan kamar](assets/app/hl-09-pilihan-kamar.png) |

| HL-10 Data pemesan | HL-11 Pembayaran | Instruksi QRIS |
|---|---|---|
| ![HL-10 Data pemesan](assets/app/hl-10-data-pemesan.png) | ![HL-11 Pembayaran](assets/app/hl-11-pembayaran.png) | ![Instruksi QRIS](assets/app/instruksi-qris.png) |

| HL-12 Konfirmasi | HL-13 Voucher | HL-14 Pesanan |
|---|---|---|
| ![HL-12 Konfirmasi](assets/app/hl-12-konfirmasi.png) | ![HL-13 Voucher](assets/app/hl-13-voucher.png) | ![HL-14 Pesanan](assets/app/hl-14-pesanan.png) |

| HL-15 Detail pesanan | HL-17 Tersimpan | HL-19 Akun |
|---|---|---|
| ![HL-15 Detail pesanan](assets/app/hl-15-detail-pesanan.png) | ![HL-17 Tersimpan](assets/app/hl-17-tersimpan.png) | ![HL-19 Akun](assets/app/hl-19-akun.png) |

| HL-23 Keamanan dan perangkat |
|---|
| ![HL-23 Keamanan dan perangkat](assets/app/hl-23-keamanan.png) |

### 18.2 Wireframe di Figma

Wireframe *low-fidelity* abu-abu ini menjadi dasar susunan layar sebelum desain dan aplikasi dibuat. Nama, hotel, dan harga di dalamnya adalah contoh. Alur masuk dan beberapa tombol sudah berubah di aplikasi; tampilan yang berlaku ada di bagian 18.1. Ketuk nama layar untuk membukanya di [Figma](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-).

#### Masuk dan profil awal

| [HL-01 · Splash](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-3) | [HL-02 · Perkenalan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-9) | [HL-03 · Masuk atau daftar](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-20) |
|---|---|---|
| ![HL-01 · Splash](assets/figma/hl-01-splash.png) | ![HL-02 · Perkenalan](assets/figma/hl-02-perkenalan.png) | ![HL-03 · Masuk atau daftar](assets/figma/hl-03-masuk-atau-daftar.png) |

| [HL-04 · Kode OTP](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-40) | [HL-05 · Lengkapi profil](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-62) |
|---|---|
| ![HL-04 · Kode OTP](assets/figma/hl-04-kode-otp.png) | ![HL-05 · Lengkapi profil](assets/figma/hl-05-lengkapi-profil.png) |

#### Beranda dan pencarian

| [HL-06 · Beranda](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=5-4) | [HL-07 · Pencarian](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=5-68) | [HL-08 · Hasil Pencarian](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=5-119) |
|---|---|---|
| ![HL-06 · Beranda](assets/figma/hl-06-beranda.png) | ![HL-07 · Pencarian](assets/figma/hl-07-pencarian.png) | ![HL-08 · Hasil Pencarian](assets/figma/hl-08-hasil-pencarian.png) |

| [HL-09 · Detail Produk](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=5-169) | [Variasi 1 · Pencarian pesawat](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-622) | [Variasi 2 · Pencarian kereta](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-666) |
|---|---|---|
| ![HL-09 · Detail Produk](assets/figma/hl-09-detail-produk.png) | ![Variasi 1 · Pencarian pesawat](assets/figma/variasi-1-pencarian-pesawat.png) | ![Variasi 2 · Pencarian kereta](assets/figma/variasi-2-pencarian-kereta.png) |

#### Pemesanan dan pembayaran

| [HL-10 · Data Pemesan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=5-216) | [HL-10 · Data Pemesan terisi](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=5-322) | [HL-10 · Pilih penumpang tersimpan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=5-287) |
|---|---|---|
| ![HL-10 · Data Pemesan](assets/figma/hl-10-data-pemesan.png) | ![HL-10 · Data Pemesan terisi](assets/figma/hl-10-data-pemesan-terisi.png) | ![HL-10 · Pilih penumpang tersimpan](assets/figma/hl-10-pilih-penumpang-tersimpan.png) |

| [HL-11 · E-wallet](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-6) | [HL-11 · Kartu debit](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-4) | [HL-11 · Pembayaran](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-277) |
|---|---|---|
| ![HL-11 · E-wallet](assets/figma/hl-11-e-wallet.png) | ![HL-11 · Kartu debit](assets/figma/hl-11-kartu-debit.png) | ![HL-11 · Pembayaran](assets/figma/hl-11-pembayaran.png) |

| [HL-11 · Transfer bank](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-8) | [HL-11 · Tunai](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-2) | [Variasi 3 · Instruksi QRIS](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-706) |
|---|---|---|
| ![HL-11 · Transfer bank](assets/figma/hl-11-transfer-bank.png) | ![HL-11 · Tunai](assets/figma/hl-11-tunai.png) | ![Variasi 3 · Instruksi QRIS](assets/figma/variasi-3-instruksi-qris.png) |

| [Instruksi · E-wallet](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-7) | [Instruksi · Kartu debit](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-5) | [Instruksi · Transfer bank](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-9) |
|---|---|---|
| ![Instruksi · E-wallet](assets/figma/instruksi-e-wallet.png) | ![Instruksi · Kartu debit](assets/figma/instruksi-kartu-debit.png) | ![Instruksi · Transfer bank](assets/figma/instruksi-transfer-bank.png) |

| [Instruksi · Tunai](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-3) | [HL-12 · Konfirmasi](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-306) | [Konfirmasi · Pesanan tunai diajukan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-235) |
|---|---|---|
| ![Instruksi · Tunai](assets/figma/instruksi-tunai.png) | ![HL-12 · Konfirmasi](assets/figma/hl-12-konfirmasi.png) | ![Konfirmasi · Pesanan tunai diajukan](assets/figma/konfirmasi-pesanan-tunai-diajukan.png) |

| [HL-13 · E-tiket / voucher](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-325) | [Variasi 4 · Harga berubah](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-725) | [Variasi 5 · Waktu bayar habis](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-742) |
|---|---|---|
| ![HL-13 · E-tiket / voucher](assets/figma/hl-13-e-tiket-voucher.png) | ![Variasi 4 · Harga berubah](assets/figma/variasi-4-harga-berubah.png) | ![Variasi 5 · Waktu bayar habis](assets/figma/variasi-5-waktu-bayar-habis.png) |

#### Pesanan dan aktivitas

| [HL-14 · Pesanan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-347) | [HL-15 · Detail pesanan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-378) | [HL-16 · Batal dan refund](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-399) |
|---|---|---|
| ![HL-14 · Pesanan](assets/figma/hl-14-pesanan.png) | ![HL-15 · Detail pesanan](assets/figma/hl-15-detail-pesanan.png) | ![HL-16 · Batal dan refund](assets/figma/hl-16-batal-dan-refund.png) |

| [HL-17 · Tersimpan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-422) | [HL-18 · Notifikasi](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-454) |
|---|---|
| ![HL-17 · Tersimpan](assets/figma/hl-17-tersimpan.png) | ![HL-18 · Notifikasi](assets/figma/hl-18-notifikasi.png) |

#### Akun dan pengaturan

| [HL-19 · Akun](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-470) | [HL-20 · Ubah profil](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-511) | [HL-21 · Penumpang tersimpan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-531) |
|---|---|---|
| ![HL-19 · Akun](assets/figma/hl-19-akun.png) | ![HL-20 · Ubah profil](assets/figma/hl-20-ubah-profil.png) | ![HL-21 · Penumpang tersimpan](assets/figma/hl-21-penumpang-tersimpan.png) |

| [HL-22 · Pengaturan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-551) | [HL-23 · Keamanan dan perangkat](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-571) | [HL-24 · Pusat bantuan](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-587) |
|---|---|---|
| ![HL-22 · Pengaturan](assets/figma/hl-22-pengaturan.png) | ![HL-23 · Keamanan dan perangkat](assets/figma/hl-23-keamanan-dan-perangkat.png) | ![HL-24 · Pusat bantuan](assets/figma/hl-24-pusat-bantuan.png) |

| [HL-25 · Konfirmasi keluar](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-607) |
|---|
| ![HL-25 · Konfirmasi keluar](assets/figma/hl-25-konfirmasi-keluar.png) |

#### Keadaan data

| [Variasi 6 · Memuat](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-752) | [Variasi 7 · Kosong](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-764) | [Variasi 8 · Gagal](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-775) |
|---|---|---|
| ![Variasi 6 · Memuat](assets/figma/variasi-6-memuat.png) | ![Variasi 7 · Kosong](assets/figma/variasi-7-kosong.png) | ![Variasi 8 · Gagal](assets/figma/variasi-8-gagal.png) |

---

## Lampiran A. Rancangan rilis komersial (belum dibangun)

Lampiran ini menyimpan rancangan server untuk penjualan tiket dan kamar yang sebenarnya. Tidak ada bagian di bawah yang berjalan di versi 0.2.6. ERD aplikasi yang sudah jadi ada di bagian 11.

### A.1 Panel mitra dan admin (web)

| ID | Fitur | Ketentuan |
|---|---|---|
| MT-1 | Pendaftaran mitra | Data usaha, rekening, dokumen. Aktif setelah disetujui admin |
| MT-2 | Properti dan kamar | Foto, fasilitas, tipe kamar, aturan |
| MT-3 | Kalender stok dan harga | Atur per tanggal, tutup penjualan |
| MT-4 | Reservasi dan pencairan | Daftar tamu, komisi, jadwal pencairan |
| AD-1 | Verifikasi dan moderasi | Mitra, properti, ulasan |
| AD-2 | Operasional pesanan | Cari pesanan, antrean tiket gagal terbit, refund manual |
| AD-3 | Promo dan konten | Promo, banner, destinasi populer |
| AD-4 | Catatan audit | Semua perubahan oleh admin tercatat |

### A.2 Alur server

#### Dari pencarian sampai tiket terbit

```mermaid
sequenceDiagram
  actor U as Pengguna
  participant A as Aplikasi
  participant B as Server
  participant S as Pemasok atau stok
  participant G as Payment gateway
  U->>A: Cari hotel atau tiket
  A->>B: Kirim kriteria
  B->>S: Minta ketersediaan
  S-->>B: Daftar penawaran
  B-->>A: Hasil dengan harga total
  U->>A: Pilih dan isi data
  A->>B: Buat pesanan
  B->>S: Cek ulang harga, tahan stok
  alt Harga berubah atau habis
    S-->>B: Penawaran berubah
    B-->>A: Minta persetujuan atau pilih lain
  else Tersedia
    S-->>B: Stok ditahan
    B->>G: Buat tagihan
    G-->>A: QRIS, VA, atau halaman kartu
    U->>G: Bayar
    G->>B: Webhook pembayaran
    B->>G: Cek ulang status bayar
    B->>S: Terbitkan tiket atau voucher
    S-->>B: Kode booking
    B-->>A: Terkonfirmasi, e-tiket
  end
```

#### Status produk dalam pesanan

```mermaid
stateDiagram-v2
  [*] --> HELD: stok ditahan
  HELD --> EXPIRED: waktu bayar habis
  HELD --> ISSUING: pembayaran valid
  ISSUING --> CONFIRMED: kode booking diterima
  ISSUING --> ISSUE_FAILED: tetap gagal setelah dicoba ulang
  ISSUE_FAILED --> CANCELLED: refund penuh
  CONFIRMED --> CANCEL_REQUESTED: pengguna batal
  CANCEL_REQUESTED --> CANCELLED: disetujui
  CANCEL_REQUESTED --> CONFIRMED: ditolak
  CONFIRMED --> COMPLETED: perjalanan selesai
  EXPIRED --> [*]
  CANCELLED --> [*]
  COMPLETED --> [*]
```

#### Pembayaran yang tidak berjalan normal

```mermaid
flowchart TD
  W[Webhook pembayaran masuk] --> I{{Event sudah pernah diproses?}}
  I -->|Ya| OK[Balas 200, berhenti]
  I -->|Belum| V{{Status dan nominal cocok di API gateway?}}
  V -->|Tidak| LOG[Catat dan beri tahu admin]
  V -->|Ya| T{{Stok masih ditahan?}}
  T -->|Ya| ISS[Terbitkan tiket]
  T -->|Tidak| R{{Harga sama masih tersedia?}}
  R -->|Ya| ISS
  R -->|Tidak| REF[Refund penuh otomatis]
  ISS --> Q{{Hasil}}
  Q -->|Berhasil| C[Terkonfirmasi]
  Q -->|Ditolak| REF
  Q -->|Tidak jelas| CEK[Cek status ke pemasok dulu]
  CEK -->|Sudah terbit| C
  CEK -->|Belum terbit, maks 3 kali| ISS
  CEK -->|Tetap gagal| REF
```

Saat hasil penerbitan tidak jelas (misalnya koneksi terputus), server **wajib mengecek status dulu**. Langsung mencoba ulang bisa menerbitkan tiket ganda.

#### Mitra hotel

```mermaid
flowchart TD
  A[Daftar mitra] --> B[Unggah dokumen dan rekening]
  B --> C{{Verifikasi admin}}
  C -->|Ditolak| B
  C -->|Disetujui| D[Isi properti dan kamar]
  D --> E[Atur harga dan stok]
  E --> F{{Tinjauan admin}}
  F -->|Perlu perbaikan| D
  F -->|Lolos| G[Properti tayang]
  G --> H[Terima reservasi]
  H --> I[Tamu selesai menginap]
  I --> J[Dana cair dipotong komisi]
```

### A.3 ERD server: gambaran besar

Tabel `users` di rancangan ini menggantikan `profiles`. Semua kunci utama bertipe UUID, kecuali tabel dengan kunci gabungan.

```mermaid
erDiagram
  USERS ||--o{ ORDERS : membuat
  USERS ||--o{ WISHLISTS : memiliki
  USERS ||--o{ REVIEWS : menulis
  USERS ||--o{ PRICE_ALERTS : memasang
  PARTNERS ||--o{ PROPERTIES : mengelola
  LOCATIONS ||--o{ PROPERTIES : lokasi
  PROPERTIES ||--o{ ROOM_TYPES : memiliki
  SUPPLIERS ||--o{ BOOKING_ITEMS : memasok
  ORDERS ||--|{ BOOKING_ITEMS : berisi
  BOOKING_ITEMS ||--o| STAY_BOOKINGS : hotel
  BOOKING_ITEMS ||--o| TRANSPORT_BOOKINGS : tiket
  ROOM_TYPES ||--o{ STAY_BOOKINGS : dipesan
  TRANSPORT_BOOKINGS ||--|{ TRANSPORT_SEGMENTS : perjalanan
  ORDERS ||--o{ PAYMENTS : dibayar
  PAYMENTS ||--o{ REFUNDS : dikembalikan
  BOOKING_ITEMS ||--o| REVIEWS : diulas
  PARTNERS ||--o{ PAYOUTS : menerima
```

### A.4 ERD server per kelompok

#### Interaksi pengguna

```mermaid
erDiagram
  direction LR
  USERS ||--o{ WISHLISTS : memiliki
  WISHLISTS ||--o{ WISHLIST_ITEMS : berisi
  USERS ||--o{ PRICE_ALERTS : memasang
  USERS ||--o{ NOTIFICATIONS : menerima
  USERS ||--o{ SUPPORT_TICKETS : mengajukan
  SUPPORT_TICKETS ||--|{ SUPPORT_MESSAGES : berisi
  WISHLISTS {
    uuid id PK
    uuid user_id FK
    string name
  }
  WISHLIST_ITEMS {
    uuid id PK
    uuid wishlist_id FK
    uuid property_id FK
    uuid location_id FK
  }
  PRICE_ALERTS {
    uuid id PK
    uuid user_id FK
    enum product_type
    json criteria
    bigint target_price
    boolean active
  }
  NOTIFICATIONS {
    uuid id PK
    uuid user_id FK
    enum type
    string title
    timestamp read_at
  }
  SUPPORT_TICKETS {
    uuid id PK
    uuid user_id FK
    uuid order_id FK
    string subject
    enum status
  }
  SUPPORT_MESSAGES {
    uuid id PK
    uuid ticket_id FK
    uuid sender_id FK
    string body
  }
  USERS {
    uuid id PK
    string email UK
  }
```

#### Mitra dan properti

```mermaid
erDiagram
  direction LR
  PARTNERS ||--|{ PARTNER_USERS : "dikelola oleh"
  PARTNERS ||--o{ PROPERTIES : memiliki
  LOCATIONS ||--o{ LOCATIONS : "induk dari"
  LOCATIONS ||--o{ PROPERTIES : lokasi
  PROPERTIES ||--o{ PROPERTY_PHOTOS : foto
  PROPERTIES ||--o{ PROPERTY_AMENITIES : fasilitas
  AMENITIES ||--o{ PROPERTY_AMENITIES : dipakai
  PARTNERS {
    uuid id PK
    string legal_name
    bytes bank_account_enc
    int commission_bps
    enum status
  }
  PARTNER_USERS {
    uuid partner_id PK, FK
    uuid user_id PK, FK
    enum role
  }
  LOCATIONS {
    uuid id PK
    uuid parent_id FK
    enum type
    string name
    string timezone
  }
  PROPERTIES {
    uuid id PK
    uuid partner_id FK
    uuid supplier_id FK
    uuid location_id FK
    string name
    enum type
    int star
    decimal lat
    decimal lng
    decimal rating_avg
    enum status
  }
  PROPERTY_PHOTOS {
    uuid id PK
    uuid property_id FK
    string url
    string alt_text
    int sort
  }
  PROPERTY_AMENITIES {
    uuid property_id PK, FK
    uuid amenity_id PK, FK
  }
  AMENITIES {
    uuid id PK
    string name
    string icon
  }
```

#### Kamar, harga, dan stok

```mermaid
erDiagram
  direction LR
  PROPERTIES ||--o{ ROOM_TYPES : kamar
  ROOM_TYPES ||--o{ RATE_PLANS : "paket harga"
  ROOM_TYPES ||--o{ ROOM_INVENTORY : "stok harian"
  RATE_PLANS ||--o{ ROOM_RATES : "harga harian"
  ROOM_TYPES {
    uuid id PK
    uuid property_id FK
    string name
    int max_guests
    string bed_type
  }
  RATE_PLANS {
    uuid id PK
    uuid room_type_id FK
    string name
    boolean breakfast
    json cancel_policy
  }
  ROOM_INVENTORY {
    uuid room_type_id PK, FK
    date stay_date PK
    int total
    int held
    int booked
  }
  ROOM_RATES {
    uuid rate_plan_id PK, FK
    date stay_date PK
    bigint price
    string currency
    boolean closed
  }
  PROPERTIES {
    uuid id PK
    string name
  }
```

#### Pesanan

```mermaid
erDiagram
  direction LR
  ORDERS ||--|{ BOOKING_ITEMS : berisi
  SUPPLIERS ||--o{ BOOKING_ITEMS : memasok
  BOOKING_ITEMS ||--o| STAY_BOOKINGS : hotel
  BOOKING_ITEMS ||--|{ BOOKING_TRAVELERS : tamu
  BOOKING_ITEMS ||--o{ INVENTORY_HOLDS : ditahan
  BOOKING_ITEMS ||--o{ STATUS_HISTORY : riwayat
  ORDERS {
    uuid id PK
    string order_code UK
    uuid user_id FK
    string contact_email
    string contact_phone
    bigint total
    string currency
    enum status
    timestamp pay_before
  }
  BOOKING_ITEMS {
    uuid id PK
    uuid order_id FK
    uuid supplier_id FK
    enum product_type
    bigint base_price
    bigint tax_fee
    json policy_snapshot
    string supplier_ref
    enum status
  }
  SUPPLIERS {
    uuid id PK
    string name
    string adapter_key UK
    boolean active
  }
  STAY_BOOKINGS {
    uuid booking_item_id PK, FK
    uuid property_id FK
    uuid room_type_id FK
    uuid rate_plan_id FK
    date check_in
    date check_out
    int rooms
    json nightly_prices
  }
  BOOKING_TRAVELERS {
    uuid id PK
    uuid booking_item_id FK
    string full_name
    enum traveler_type
    bytes id_number_enc
  }
  INVENTORY_HOLDS {
    uuid id PK
    uuid booking_item_id FK
    string supplier_hold_ref
    timestamp expires_at
    timestamp released_at
  }
  STATUS_HISTORY {
    uuid id PK
    uuid booking_item_id FK
    enum from_status
    enum to_status
    string reason
  }
```

#### Tiket pesawat dan kereta

```mermaid
erDiagram
  direction LR
  BOOKING_ITEMS ||--o| TRANSPORT_BOOKINGS : tiket
  TRANSPORT_BOOKINGS ||--|{ TRANSPORT_SEGMENTS : segmen
  TRANSPORT_SEGMENTS ||--o{ TRAVEL_TICKETS : tiket
  BOOKING_TRAVELERS ||--o{ TRAVEL_TICKETS : "atas nama"
  CARRIERS ||--o{ TRANSPORT_SEGMENTS : operator
  STATIONS ||--o{ TRANSPORT_SEGMENTS : "asal dan tujuan"
  TRANSPORT_BOOKINGS {
    uuid booking_item_id PK, FK
    enum mode
    enum trip_type
    string pnr
  }
  TRANSPORT_SEGMENTS {
    uuid id PK
    uuid booking_item_id FK
    uuid carrier_id FK
    uuid origin_id FK
    uuid destination_id FK
    int leg_no
    string service_no
    string cabin_class
    timestamp depart_at
    timestamp arrive_at
  }
  TRAVEL_TICKETS {
    uuid id PK
    uuid segment_id FK
    uuid traveler_id FK
    string ticket_no
    string seat_no
  }
  CARRIERS {
    uuid id PK
    string code UK
    string name
    enum mode
  }
  STATIONS {
    uuid id PK
    uuid location_id FK
    string code
    string name
    enum type
  }
  BOOKING_ITEMS {
    uuid id PK
    uuid order_id FK
  }
  BOOKING_TRAVELERS {
    uuid id PK
    string full_name
  }
```

#### Pembayaran dan refund

```mermaid
erDiagram
  direction LR
  ORDERS ||--o{ PAYMENTS : dibayar
  PAYMENTS ||--o{ PAYMENT_EVENTS : webhook
  PAYMENTS ||--o{ REFUNDS : dikembalikan
  BOOKING_ITEMS ||--o{ CANCELLATIONS : dibatalkan
  CANCELLATIONS ||--o{ REFUNDS : menghasilkan
  PAYMENTS {
    uuid id PK
    uuid order_id FK
    string gateway
    string gateway_ref UK
    string idempotency_key UK
    enum method
    bigint amount
    enum status
    timestamp paid_at
  }
  PAYMENT_EVENTS {
    uuid id PK
    uuid payment_id FK
    string event_key UK
    json payload
    timestamp processed_at
  }
  CANCELLATIONS {
    uuid id PK
    uuid booking_item_id FK
    uuid requested_by FK
    string reason
    bigint cancel_fee
    enum status
  }
  REFUNDS {
    uuid id PK
    uuid payment_id FK
    uuid cancellation_id FK
    bigint amount
    enum channel
    string idempotency_key UK
    enum status
  }
  ORDERS {
    uuid id PK
    string order_code UK
  }
  BOOKING_ITEMS {
    uuid id PK
    uuid order_id FK
  }
```

#### Promo, pencairan, dan ulasan

```mermaid
erDiagram
  direction LR
  ORDERS ||--o{ PROMO_REDEMPTIONS : memakai
  PROMOS ||--o{ PROMO_REDEMPTIONS : dipakai
  PARTNERS ||--o{ PAYOUTS : menerima
  PAYOUTS ||--|{ PAYOUT_ITEMS : rincian
  BOOKING_ITEMS ||--o{ PAYOUT_ITEMS : dicairkan
  BOOKING_ITEMS ||--o| REVIEWS : diulas
  PROMOS {
    uuid id PK
    string code UK
    enum type
    bigint value
    bigint min_order
    int quota
    timestamp ends_at
  }
  PROMO_REDEMPTIONS {
    uuid id PK
    uuid promo_id FK
    uuid order_id FK
    uuid user_id FK
    bigint discount
  }
  PAYOUTS {
    uuid id PK
    uuid partner_id FK
    bigint net_amount
    enum status
    timestamp paid_at
  }
  PAYOUT_ITEMS {
    uuid id PK
    uuid payout_id FK
    uuid booking_item_id FK
    bigint gross
    bigint commission
  }
  REVIEWS {
    uuid id PK
    uuid booking_item_id FK
    uuid user_id FK
    uuid property_id FK
    int score
    string body
    enum status
  }
  ORDERS {
    uuid id PK
    string order_code UK
  }
  PARTNERS {
    uuid id PK
    string legal_name
  }
  BOOKING_ITEMS {
    uuid id PK
    uuid order_id FK
  }
```

### A.5 Batasan dan indeks

Dua tabel pendukung berdiri sendiri: **AUDIT_LOGS** (`actor_id`, `action`, `entity`, `entity_id`, `before`, `after`) dan **OUTBOX_EVENTS** (`topic`, `payload`, `sent_at`) untuk mengirim notifikasi dan email secara andal.

| Tabel | Batasan |
|---|---|
| `room_inventory` | `CHECK (held >= 0 AND booked >= 0 AND held + booked <= total)` |
| `stay_bookings` | `CHECK (check_out > check_in AND rooms > 0)`. `property_id` wajib. `room_type_id` dan `rate_plan_id` kosong jika hotel berasal dari pemasok |
| `properties` | Tepat satu terisi: `partner_id` atau `supplier_id` |
| `booking_items` | Hotel wajib punya satu `stay_bookings`. Pesawat dan kereta wajib punya satu `transport_bookings`. `supplier_id` kosong untuk hotel mitra langsung |
| `wishlist_items` | Tepat satu terisi: `property_id` atau `location_id` |
| `payment_events` | `UNIQUE (event_key)` sehingga webhook ganda diabaikan |
| `reviews` | `UNIQUE (booking_item_id)`, `CHECK (score BETWEEN 1 AND 10)` |
| `promo_redemptions` | `UNIQUE (promo_id, order_id)` |
| `users` (pengganti `profiles`) | `id` = `auth.users.id`, `ON DELETE CASCADE`. Sesi, token, dan identitas login diurus Supabase Auth |
| `stations` | `UNIQUE (type, code)` |
| `refunds` | `cancellation_id` kosong untuk refund otomatis akibat tiket gagal terbit. Jumlah refund per pembayaran diperiksa dalam transaksi yang mengunci baris `payments` |

| Indeks | Untuk |
|---|---|
| `properties (location_id, status)` dan indeks geospasial `lat, lng` | Pencarian hotel dan peta |
| `orders (user_id, created_at DESC)` | Pesanan saya |
| `inventory_holds (expires_at) WHERE released_at IS NULL` | Melepas stok yang kedaluwarsa |
| `booking_items (status)` | Antrean tiket gagal terbit |

### A.6 Adaptor pemasok

Semua pemasok mengikuti fungsi yang sama: `search`, `reprice`, `hold`, `issue`, `getStatus`, dan `cancel`. Dengan begitu, pemasok bisa diganti tanpa mengubah aplikasi. Pesanan dan pembayaran ditulis lewat fungsi di server, bukan langsung dari aplikasi.
