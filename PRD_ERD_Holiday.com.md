# PRD dan ERD Holiday.com

**Aplikasi pemesanan hotel, tiket pesawat, dan kereta api**

Versi 1.4 (draft) · 13 Desember 2026

---

## 1. Ringkasan

Holiday.com adalah aplikasi perjalanan untuk pengguna Indonesia. Dalam satu akun, pengguna mencari, membandingkan, membayar, dan mengelola pesanan hotel, pesawat, dan kereta. Tampilannya mengikuti gaya video referensi: kartu putih membulat, foto besar, dan animasi di setiap ketukan. Warnanya biru laut dengan aksen pasir hangat, mengikuti UI yang disepakati tim.

| Keputusan | Isi |
|---|---|
| Platform | Aplikasi Android native: Kotlin, Jetpack Compose, Material 3, Navigation Compose. iOS dan website menyusul di Fase 3 |
| Backend | Supabase: Auth (login OTP email), PostgreSQL, Storage, dan fungsi database (RPC). Aplikasi memanggilnya lewat Retrofit |
| Data di HP | Room untuk data terstruktur (pesanan, voucher, tersimpan, riwayat cari). DataStore untuk sesi dan pengaturan |
| Produk rilis pertama | Hotel, pesawat, kereta |
| Produk berikutnya | Sewa mobil, atraksi, bus dan travel |
| Bahasa dan mata uang | Bahasa Indonesia, Rupiah |
| Warna | Biru laut `#065F8A`, biru dalam `#004668`, tinta `#0B2A3E`, pasir `#FFB968`, latar `#F3F9FC` (token UI final, bagian 7.2) |
| Sumber stok | Hotel dari mitra langsung dan pemasok. Pesawat dan kereta dari pemasok |
| Pembayaran | Fase 0–1 simulasi: QRIS, transfer bank (virtual account), e-wallet, kartu debit, dan tunai di hotel. Payment gateway asli di Fase 2 |

**Desain UI:** wireframe ada di Figma, file *Holiday.com — Wireframe Mobile (Copy)*. UI final disepakati tim pada 13 Desember 2026: layar Figma diregenerasi lewat Stitch menjadi kode HTML/Tailwind, lalu dibangun ulang sebagai Jetpack Compose. Cakupannya HL-01 sampai HL-25, variasi keadaan (memuat, kosong, gagal, harga berubah, waktu bayar habis), instruksi tiap metode bayar, kalender harga, peta harga, dan beri ulasan. Tangkapan layar aplikasi ada di bagian 18.

**Tiga hal yang perlu diputuskan sebelum koding produksi:** nama dan domain, pemasok tiket pesawat, serta kerja sama penjualan tiket kereta. Detailnya di bagian 16. Prototipe bisa langsung dikerjakan dengan data contoh.

### 1.1 Tujuan

1. Pengguna menyelesaikan pesanan hotel pertama dalam waktu kurang dari 3 menit.
2. Harga yang tampil di hasil pencarian sudah termasuk pajak dan biaya, sama dengan yang dibayar.
3. Pembatalan dan refund bisa diajukan dari aplikasi, dengan status yang terlihat.
4. Setiap ketukan memberi respons gerak, tanpa membuat aplikasi terasa lambat.

### 1.2 Pengguna

| Pengguna | Kebutuhan utama |
|---|---|
| Wisatawan (solo, pasangan) | Hotel murah, cepat pesan, banyak foto dan ulasan |
| Keluarga | Pesan untuk beberapa orang sekaligus, simpan data penumpang |
| Pekerja yang sering bepergian | Pesawat atau kereta plus hotel dalam satu perjalanan, invoice, ubah jadwal |
| Mitra hotel | Mengatur kamar, harga, dan stok. Menerima pencairan dana |
| Admin Holiday.com | Verifikasi mitra, menangani refund dan keluhan, mengatur promo |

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
| Semua animasi ketukan | Diambil, ditambah animasi untuk ikon lain (bagian 8) |
| Warna hijau | Diganti biru laut dan aprikot |
| Tombol bergradasi sampai hijau muda dengan teks putih | Diganti warna rata agar teks tetap terbaca |
| Ganti kategori ke Flights, form tetap form hotel | Form berubah sesuai kategori |
| Tombol cari langsung membuka satu hotel | Membuka daftar hasil dengan filter dan urutan |
| "Reserve Now" langsung selesai | Ada data tamu, ringkasan harga, dan pembayaran |
| Konfeti muncul setelah progres singkat | Konfeti hanya muncul setelah server menyatakan pesanan terkonfirmasi |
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
| 40% situs tidak punya filter khusus industri | Filter fasilitas, tipe kamar, dan pembatalan gratis | [1] |
| Pengguna menyukai kalender yang menampilkan harga per hari. Tanggal penuh perlu ditandai | Kalender harga dan status penuh | [2] |
| Booking.com memakai asisten AI, filter pintar, dan program loyalitas Genius | Loyalti di Fase 2, asisten AI di Fase 3 | [3], [4] |
| Traveloka menyediakan Price Alert serta Refund & Reschedule di tiap pesanan | Keduanya masuk cakupan | [5], [6] |
| tiket.com memungkinkan ubah tanggal hotel tanpa biaya. Sebagian pengguna mengeluh soal biaya refund yang tidak terlihat | Biaya batal tampil sebelum bayar dan sebelum konfirmasi batal | [7], [8] |
| Portal self-service Amadeus ditutup 17 Juli 2026. Akses baru lewat kontrak Enterprise | Amadeus self-service tidak bisa dipakai. Kode dibuat dengan adaptor agar pemasok mudah diganti | [9] |
| Duffel menyediakan Garuda Indonesia dan 300+ maskapai. Kelayakan penjual dari Indonesia belum terkonfirmasi | Kandidat pemasok pesawat, perlu ditanyakan | [10] |
| KAI menjual lewat mitra seperti Traveloka dan tiket.com. Dokumen API publik tidak ditemukan | Kereta perlu kerja sama B2B. Data contoh dipakai sampai kontrak ada | [11] |
| Kemampuan refund QRIS berbeda per penerbit, ada yang tidak mendukung | Perlu jalur refund manual ke rekening | [12] |
| Token webhook Xendit bersifat statis, sehingga permintaan bisa diputar ulang | Status bayar dicek ulang ke API gateway sebelum tiket terbit | [13] |
| UU PDP mewajibkan pemberitahuan kegagalan pelindungan data paling lambat 3×24 jam | Enkripsi data identitas dan prosedur insiden | [14] |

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

| Fitur | Terinspirasi dari | Cara kerja di Holiday.com | Fase |
|---|---|---|---|
| **Penumpang cepat** | Traveloka | Pilih penumpang tersimpan dengan satu ketukan saat memesan | 1 |
| **Harga jujur** | Temuan Baymard | Harga total termasuk pajak sejak hasil pencarian | 1 |
| **Garis waktu perjalanan** | Trip.com | Hotel dan tiket dengan tanggal berdekatan tampil berurutan dalam satu perjalanan | 1 |
| **Peta harga** | Agoda | Pin harga hotel di peta | 1 |
| **Batal transparan** | Keluhan pengguna tiket.com | Biaya batal terlihat sebelum bayar dan sebelum batal | 1 |
| **Penanda harga** | Traveloka | Label murah, wajar, atau mahal dibanding riwayat pencarian. Muncul jika datanya cukup | 2 |
| **Price alert** | Traveloka, Trip.com | Notifikasi saat harga turun di bawah target | 2 |
| **Level anggota** | Booking.com | Tiga level berdasarkan perjalanan selesai, dengan diskon di hotel mitra | 2 |
| **Saldo liburan** | Agoda | Poin dalam nilai rupiah, masuk setelah perjalanan selesai | 2 |
| **Asisten perjalanan AI** | Booking.com, Trip.com | Tanya jawab untuk menyusun rencana | 3 |
| **Kunci harga** | Agoda, Hopper, tiket.com | Baru dikerjakan jika pemasok menanggung harganya | 3 |

---

## 4. Ruang lingkup

| Fase | Isi | Selesai jika |
|---|---|---|
| **0. Prototipe** | Semua layar utama dan animasi dengan data contoh | Alur cari sampai konfirmasi bisa dicoba di HP |
| **1. Rilis pertama** | Akun, hotel, pesawat, kereta, pembayaran, pesanan, refund, wishlist, ulasan, panel mitra, panel admin | Transaksi asli berjalan dan lolos kriteria bagian 14 |
| **2. Pengembangan** | Price alert, poin loyalti, sewa mobil, atraksi, ubah jadwal mandiri, mode gelap | Sesuai rencana per fitur |
| **3. Lanjutan** | Website, bus dan travel, paket hotel plus tiket, asisten AI, multi bahasa | Sesuai rencana per fitur |

Produk pesawat atau kereta yang kontraknya belum siap disembunyikan lewat pengaturan (*feature flag*). Rilis hotel tidak perlu menunggu.

**Di luar cakupan:** visa, umrah, paylater milik sendiri, penyimpanan nomor kartu, dan media sosial antarpengguna.

### 4.1 Cakupan proyek akhir Pemrograman Mobile (P13–P16)

Proyek akhir memakai Holiday.com versi yang dipangkas. Standar minimal mata kuliah: minimal 3 layar, minimal 1 sumber data (lokal atau API), ditulis dengan Kotlin, dan bisa didemokan di HP sekitar 3 menit. Holiday.com memenuhinya dengan dua sumber data: Supabase lewat REST API dan Room di HP.

**Pengguna:** wisatawan domestik usia 18–35 tahun yang memesan hotel untuk liburan akhir pekan dari HP Android.

**Masalah:** harga hotel di banyak aplikasi baru terlihat lengkap dengan pajak di langkah terakhir, dan biaya batal sering baru diketahui setelah membayar. Akibatnya pengguna membandingkan harga yang salah dan ragu memesan.

**Solusi:** Holiday.com menampilkan harga total dan syarat batal sejak hasil pencarian, lalu menyimpan voucher di HP agar bisa dibuka tanpa internet.

| MoSCoW | Fitur |
|---|---|
| **Must have** | 1. Masuk dengan kode OTP email (Supabase Auth). 2. Cari hotel, lihat detail dan kamar, lalu pesan dengan pembayaran simulasi. 3. Pesanan saya dengan e-voucher QR yang tersimpan di Room. 4. Notifikasi lokal: pengingat batas bayar dan pengingat check-in |
| **Should have** | Tersimpan (wishlist), batal dan refund simulasi, foto profil dari kamera, hotel di sekitar saya (lokasi), penumpang tersimpan |
| **Could have** | Pesawat dan kereta dengan data contoh, ulasan dengan foto, kalender harga, peta harga |
| **Won't have (semester ini)** | Panel mitra dan admin, payment gateway asli, login Apple, price alert, poin loyalti, push notification dari server |

#### Peta materi pertemuan ke fitur

| Pertemuan | Materi | Dipakai di Holiday.com |
|---|---|---|
| P1–P3 | Dasar Kotlin, variabel, fungsi, OOP | `data class` model (Hotel, Kamar, Pesanan), `sealed interface` untuk keadaan layar, `enum` status pesanan |
| P4 | Menyiapkan proyek Android | Proyek Gradle Kotlin, satu modul `app`, build `installDebug` ke HP |
| P5 | Merancang UI | Layar Compose dari UI final (Figma, diregenerasi Stitch), tema Material 3 dengan token di bagian 7 |
| P6 | Klik dan navigasi | Navigation Compose: route antar layar dan argumen `hotelId`, `orderId` |
| P7 | Logika dan validasi | Validasi email, kode OTP 6 digit, nama sesuai identitas, nomor HP, hitung total harga dan biaya batal, cek kode promo |
| P9 | SharedPreferences dan Room | DataStore: sesi, status perkenalan, pengaturan notifikasi. Room: pesanan, voucher, tersimpan, riwayat cari, penumpang |
| P10 | REST API dengan Retrofit | Supabase Auth dan REST: login OTP, katalog hotel, buat pesanan, profil |
| P11 | Coroutine | `viewModelScope` dan `suspend` untuk panggilan API dan Room. Keadaan memuat, kosong, gagal dengan tombol coba lagi |
| P12 | Fitur perangkat | **Notifikasi:** batas bayar dan pengingat check-in. **Kamera:** foto profil dan foto ulasan lewat aplikasi kamera bawaan. **Lokasi:** urutkan hotel terdekat dari lokasi terakhir |
| P13 | Proposal | Bagian 4.1 ini, rencana kerja bagian 15.1, dan risiko bagian 16 |

Ketiga fitur perangkat dari P12 dipakai sebagai fitur aplikasi, bukan layar latihan terpisah. Setiap fitur meminta izin saat dibutuhkan dan punya pesan jika izin ditolak (bagian 14.3).

#### Status pembangunan per 13 Desember 2026

| Bagian | Sudah | Belum |
|---|---|---|
| UI | Semua layar HL-01 sampai HL-25 dan variasinya di Jetpack Compose, Material 3, Navigation Compose | Foto profil dari kamera (AK-4) |
| Data di HP | SQLite (`SQLiteOpenHelper`) untuk pesanan, stok, refund, ulasan, akun, penumpang; SharedPreferences untuk sesi, pengaturan, riwayat cari, tersimpan | Pindah ke Room dan DataStore seperti bagian 11.12 |
| API | – | Supabase Auth dan REST lewat Retrofit (bagian 12.1). OTP saat ini dibuat di HP dan ditampilkan di kartu "Mode demo" |
| P11 | Hasil cari, kamar, kalender, dan pesanan dimuat di `Dispatchers.IO` dengan keadaan memuat, kosong, dan gagal | – |
| P12 | Notifikasi lokal (voucher terbit, pengingat check-in), kamera dan galeri untuk foto ulasan, lokasi untuk kota terdekat. Izin ditolak menampilkan pesan | Pengingat batas bayar terjadwal (butuh WorkManager) |

---

## 5. Fitur

Prioritas: **W** wajib di Fase 1, **P** penting di Fase 2, **N** nanti di Fase 3.

### 5.1 Akun

| ID | Fitur | Ketentuan | Prio |
|---|---|---|---|
| AK-1 | Halaman login | Muncul setelah perkenalan. Email dengan kode OTP lewat Supabase Auth. Login dan daftar memakai halaman yang sama. Google menyusul (P), Apple tidak dikerjakan di Android | W |
| AK-2 | Lanjut sebagai tamu | Cari dan lihat detail tanpa akun. Login diminta saat memesan, menyimpan, atau membuka Pesanan dan Akun | W |
| AK-3 | Tetap masuk | Membuka aplikasi lagi langsung ke Beranda selama sesi masih berlaku | W |
| AK-4 | Profil | Ubah nama, foto, dan nomor HP. Foto dipilih dari galeri atau diambil dengan kamera bawaan, lalu diunggah ke Supabase Storage. Ganti email perlu verifikasi OTP ke email baru | W |
| AK-5 | Penumpang tersimpan | Nama sesuai identitas, tanggal lahir, nomor identitas terenkripsi | W |
| AK-6 | Pengaturan | Notifikasi per jenis (pembayaran dan tiket, pengingat perjalanan, perubahan jadwal, promo), kurangi animasi | W |
| AK-7 | Keamanan dan perangkat | Daftar perangkat yang sedang masuk. Bisa dikeluarkan satu per satu atau semuanya | W |
| AK-8 | Logout | Tombol Keluar di halaman Akun, dengan konfirmasi (bagian 6.6) | W |
| AK-9 | Hapus akun | Data pribadi dihapus atau dianonimkan. Catatan transaksi disimpan sesuai kewajiban hukum | W |
| AK-10 | Passkey | Masuk dengan sidik jari atau wajah | P |
| AK-11 | Level dan saldo | Level anggota dan saldo liburan | P |

### 5.2 Pencarian dan hasil

| ID | Fitur | Ketentuan | Prio |
|---|---|---|---|
| CR-1 | Kategori | Hotel, Pesawat, Kereta. Form berubah sesuai kategori | W |
| CR-2 | Form hotel | Tujuan, tanggal masuk dan keluar, jumlah tamu dan kamar | W |
| CR-3 | Form pesawat | Sekali jalan atau pulang-pergi, asal, tujuan, tanggal, dewasa/anak/bayi, kelas | W |
| CR-4 | Form kereta | Stasiun asal, tujuan, tanggal, dewasa/bayi | W |
| CR-5 | Saran tujuan | Muncul setelah 2 huruf, toleran salah ketik, ada riwayat pencarian | W |
| CR-6 | Kalender harga | Harga termurah per hari. Tanggal penuh dinonaktifkan | W |
| CR-7 | Filter hotel | Harga, bintang, skor ulasan, fasilitas, tipe, pembatalan gratis | W |
| CR-8 | Filter tiket | Jam berangkat, operator, transit, kelas, harga | W |
| CR-9 | Urutan | Rekomendasi, harga terendah, skor tertinggi, durasi tersingkat | W |
| CR-10 | Tampilan peta | Pin harga hotel di peta | P |
| CR-13 | Hotel di sekitar saya | Dengan izin lokasi, hasil hotel bisa diurutkan dari yang terdekat. Izin ditolak: urutan rekomendasi tetap dipakai dan pesan menjelaskan cara mengaktifkan | W |
| CR-11 | Penanda harga | Label murah, wajar, atau mahal jika riwayat cukup | P |
| CR-12 | Price alert | Notifikasi saat harga turun di bawah target | P |

### 5.3 Detail produk

| ID | Fitur | Ketentuan | Prio |
|---|---|---|---|
| DT-1 | Detail hotel | Galeri, skor, fasilitas, peta, jam masuk/keluar, aturan, ulasan | W |
| DT-2 | Pilihan kamar | Kapasitas, kasur, sarapan, syarat batal, sisa kamar asli dari stok | W |
| DT-3 | Detail pesawat | Jadwal, transit, bagasi, aturan ubah dan batal, rincian harga | W |
| DT-4 | Detail kereta | Jadwal, kelas, sisa kursi, rincian harga | W |
| DT-5 | Pilih kursi | Denah gerbong atau kabin jika pemasok menyediakan | P |
| DT-6 | Bagikan | Tautan ke detail produk | W |

### 5.4 Pemesanan dan pembayaran

| ID | Fitur | Ketentuan | Prio |
|---|---|---|---|
| PB-1 | Cek ulang harga | Harga dan stok dicek ke pemasok sebelum bayar. Jika berubah, pengguna harus menyetujui | W |
| PB-2 | Data pemesan dan penumpang | Isi otomatis dari data tersimpan | W |
| PB-3 | Satu pesanan, banyak produk | Hotel dan tiket dalam satu pembayaran. Jika satu gagal, hanya produk itu yang direfund | P |
| PB-4 | Batas waktu bayar | Hitung mundur mengikuti batas terpendek dari pemasok. Usulan bawaan 15 menit | W |
| PB-5 | Metode bayar | QRIS, transfer bank (virtual account), e-wallet, kartu debit, dan tunai di hotel. Fase 0–1 berupa simulasi dengan halaman instruksi per metode. Tunai di hotel membuat pesanan berstatus menunggu konfirmasi hotel | W |
| PB-6 | Promo | Kode diperiksa di server: masa berlaku, kuota, minimum transaksi | W |
| PB-7 | E-tiket dan voucher | PDF dan kode QR, bisa dibuka tanpa internet | W |

### 5.5 Setelah pemesanan

| ID | Fitur | Ketentuan | Prio |
|---|---|---|---|
| PS-1 | Pesanan saya | Tab Aktif, Selesai, Dibatalkan. Garis waktu status | W |
| PS-2 | Batal dan refund | Biaya dan jumlah kembali tampil sebelum konfirmasi. Status refund terlihat | W |
| PS-3 | Ubah jadwal | Fase 1 lewat bantuan, Fase 2 mandiri | P |
| PS-4 | Ulasan | Hanya pengguna yang menginap. Skor 1–10 dan foto dari kamera bawaan atau galeri | W |
| PS-5 | Wishlist | Simpan hotel dan destinasi, dikelompokkan dalam daftar | W |
| PS-6 | Notifikasi | Fase 1 notifikasi lokal dari HP: sisa 5 menit batas bayar, voucher terbit, pengingat H-1 check-in. Promo hanya jika disetujui. Push dari server (FCM) di Fase 2 | W |
| PS-7 | Garis waktu perjalanan | Pesanan dengan tanggal berdekatan tampil berurutan sebagai satu perjalanan | W |
| PS-8 | Bantuan | FAQ dan tiket bantuan yang terhubung ke pesanan | W |

### 5.6 Panel mitra dan admin (web)

| ID | Fitur | Ketentuan | Prio |
|---|---|---|---|
| MT-1 | Pendaftaran mitra | Data usaha, rekening, dokumen. Aktif setelah disetujui admin | W |
| MT-2 | Properti dan kamar | Foto, fasilitas, tipe kamar, aturan | W |
| MT-3 | Kalender stok dan harga | Atur per tanggal, tutup penjualan | W |
| MT-4 | Reservasi dan pencairan | Daftar tamu, komisi, jadwal pencairan | W |
| AD-1 | Verifikasi dan moderasi | Mitra, properti, ulasan | W |
| AD-2 | Operasional pesanan | Cari pesanan, antrean tiket gagal terbit, refund manual | W |
| AD-3 | Promo dan konten | Promo, banner, destinasi populer | W |
| AD-4 | Catatan audit | Semua perubahan oleh admin tercatat | W |

---

## 6. Halaman dan alur aplikasi

### 6.1 Alur lengkap, dari login sampai logout

```mermaid
flowchart TD
  S[Splash] --> Q{{Sudah login?}}
  Q -->|Ya| H[Beranda]
  Q -->|Belum| ON[Perkenalan, hanya pertama kali]
  ON --> L[Login atau daftar]
  L -->|Email| OTP[Kode OTP]
  L -->|Google, Fase 2| N{{Akun baru?}}
  OTP --> N
  N -->|Ya| PR[Lengkapi profil]
  N -->|Tidak| H
  PR --> H
  L -->|Lewati| H
  H --> R[Cari dan hasil]
  R --> D[Detail produk]
  D --> C[Data pemesan]
  C --> P[Pembayaran]
  P --> K[Konfirmasi dan e-tiket]
  H --> O[Pesanan]
  K --> O
  H --> W[Tersimpan]
  H --> A[Akun dan profil]
  A --> X{{Keluar?}}
  X -->|Batal| A
  X -->|Ya, keluar| L
```

Tamu yang menekan **Pesan** diarahkan ke login, lalu **kembali ke produk yang sama** setelah berhasil masuk. Pilihan tanggal dan kamarnya tidak hilang.

Menu bawah mengikuti susunan video: **Beranda, Pesanan, Jelajah (tombol tengah), Tersimpan, Akun**. Jelajah membuka pencarian.

### 6.2 Daftar halaman

| ID | Halaman | Isi utama | Lanjut ke |
|---|---|---|---|
| HL-01 | Splash | Logo, "Memeriksa sesi...", lapisan gelombang | HL-02, HL-06 |
| HL-02 | Perkenalan | Satu foto pantai, judul, Lewati (masuk sebagai tamu) dan Lanjut | HL-03, HL-06 |
| HL-03 | Login atau daftar | Email, Kirim kode, Google dan Apple berlabel "Segera", Lihat-lihat dulu | HL-04, HL-06 |
| HL-04 | Kode OTP | 6 kotak angka, kirim ulang setelah 60 detik, kartu "Mode demo" berisi kode | HL-05, HL-06 |
| HL-05 | Lengkapi profil | Nama dan nomor HP, hanya akun baru | HL-06 |
| HL-06 | **Beranda** | Pencarian, destinasi, promo (bagian 6.4) | HL-07, HL-08, HL-09 |
| HL-07 | Pencarian | Tab Hotel/Pesawat/Kereta, tujuan, tanggal, tamu, pencarian terakhir | HL-08, KH |
| HL-08 | Hasil pencarian | Daftar, filter, urutkan, peta, "hotel di sekitar saya" | HL-09, PH |
| HL-09 | Detail produk | Foto, fasilitas, kamar atau jadwal, ulasan | HL-10 |
| HL-10 | Data pemesan | Penumpang cepat, kontak, rincian harga | HL-11 |
| HL-11 | Pembayaran | Metode (QRIS, tunai di hotel, kartu debit, e-wallet, transfer bank), promo, hitung mundur. Tiap metode punya layar instruksi | HL-12 |
| HL-12 | Konfirmasi | Centang, kode pesanan, ajakan izin notifikasi, Lihat Pesanan, Buka voucher | HL-13, HL-14 |
| HL-13 | E-tiket | Kode QR, simpan PDF, bagikan | HL-14 |
| HL-14 | **Pesanan** | Tab Aktif, Selesai, Dibatalkan. Garis waktu perjalanan | HL-15 |
| HL-15 | Detail pesanan | Riwayat status, total, pusat bantuan, batalkan, beri ulasan | HL-13, HL-16, BU |
| HL-16 | Batal dan refund | Biaya, jumlah kembali, status | HL-14 |
| HL-17 | **Tersimpan** | Daftar hotel dan destinasi favorit | HL-08, HL-09 |
| HL-18 | Notifikasi | Pesanan, pengingat, promo | Halaman terkait |
| HL-19 | **Akun** | Profil dan menu pengaturan (bagian 6.5) | HL-20 sampai HL-25 |
| HL-20 | Ubah profil | Nama, email (ganti lewat OTP), nomor HP | HL-19, HL-04 |
| HL-21 | Penumpang tersimpan | Tambah, ubah, hapus | HL-19 |
| HL-22 | Pengaturan | Notifikasi, gerakan animasi | HL-19 |
| HL-23 | Keamanan dan perangkat | Perangkat aktif, keluar dari semua perangkat, hapus akun | HL-19, HL-03 |
| HL-24 | Bantuan | FAQ dan tiket bantuan | HL-19 |
| HL-25 | Konfirmasi keluar | Peringatan perjalanan 24 jam, Batal atau Ya, keluar | HL-06 |
| KH | Kalender harga | Harga termurah per tanggal, tanggal penuh dicoret, rentang menginap | HL-07 |
| PH | Peta harga | Pin harga per hotel, filter cepat, kartu hotel terpilih | HL-09 |
| BU | Beri ulasan | Skor 1–10, cerita, foto dari kamera atau galeri | HL-15 |
| US | Ulasan saya | Riwayat ulasan akun | HL-19 |

Variasi yang ikut dibangun: pencarian pesawat, pencarian kereta, instruksi QRIS, tunai, kartu debit, e-wallet, transfer bank, harga berubah, waktu bayar habis, memuat, kosong, gagal, pilih penumpang tersimpan, dan konfirmasi pesanan tunai.

Setiap halaman data wajib punya empat keadaan: **memuat** (kerangka abu kebiruan), **isi**, **kosong** (ilustrasi dan satu tombol lanjut), dan **gagal** (penjelasan dan tombol coba lagi).

### 6.3 Isi halaman login

| Urutan | Elemen | Ketentuan |
|---|---|---|
| 1 | Kepala biru dan judul | Logo, ilustrasi pesawat di atas gelombang, lalu panel putih "Selamat datang" |
| 2 | Kolom email | Tombol Kirim kode aktif setelah format email benar |
| 3 | Google dan Apple | Tampil sesuai desain dengan label "Segera". Mengetuknya menampilkan pesan bahwa fitur belum tersedia. Google di Fase 2; Apple belum direncanakan |
| 4 | Lewati | "Lihat-lihat dulu", langsung ke Beranda sebagai tamu |
| 5 | Persetujuan | Tautan syarat layanan dan kebijakan privasi |

Pesan salah ditulis jelas: "Kode salah. Sisa 3 percobaan" atau "Kode kedaluwarsa. Minta kode baru". Kode OTP berlaku 5 menit (diatur di Supabase Auth). Tidak ada kata sandi, sehingga tidak perlu halaman lupa kata sandi.

**Versi proyek akhir:** email belum dikirim sungguhan. Layar OTP menampilkan kartu "Mode demo" berisi kode, agar pengguna tidak menunggu email yang tidak akan datang. Kartu ini hilang begitu Supabase Auth tersambung.

### 6.4 Isi beranda

Mengikuti layar HL-06 di UI final. Isi diambil dari data asli aplikasi; tidak ada angka atau nama karangan.

| Urutan | Bagian | Isi | Tampil untuk |
|---|---|---|---|
| 1 | Kepala biru | "Halo, {nama depan}!", tombol lonceng, tombol akun | Semua. Tamu melihat "Halo, Pengguna!" dan lonceng membuka login |
| 2 | Hero | Foto kota tujuan aktif, label "KOTA, PROVINSI", judul "Mau liburan ke mana?" | Semua |
| 3 | Kolom cari | "Cari kota / hotel / stasiun", membuka tab Jelajah | Semua |
| 4 | Kategori | Tab Hotel, Pesawat, Kereta | Semua |
| 5 | Form cepat | Isian sesuai kategori dan tombol "Cari Hotel/Pesawat/Kereta" | Semua |
| 6 | Lanjutkan pencarian | Pencarian terakhir dengan tanggal dan jumlah tamu | Hanya jika ada riwayat cari |
| 7 | Promo | Kode LIBURAN10 dengan syarat asli (10%, maks Rp150.000, minimal Rp500.000). Ketuk untuk syarat lengkap | Semua |
| 8 | Hotel populer | Dua kolom, diurutkan dari jumlah ulasan | Semua |
| 9 | Destinasi populer | Kota dengan jumlah penginapan di katalog | Semua |

Bagian 1 sampai 5 terlihat tanpa menggulir di HP berukuran umum. Desain Stitch menamai bagian 8 "Hotel terlaris"; aplikasi memakai "Hotel populer" karena belum ada data penjualan untuk mendukung klaim terlaris.

### 6.5 Isi akun dan profil

| Urutan | Kartu | Isi |
|---|---|---|
| 1 | Profil | Nama, "email · Ubah profil" |
| 2 | Penumpang tersimpan | Kelola data penumpang (nomor identitas terenkripsi di HP) |
| 3 | Ulasan saya | Riwayat ulasan |
| 4 | Pengaturan | Notifikasi dan gerakan animasi |
| 5 | Keamanan dan perangkat | Sesi di HP ini, keluar dari semua perangkat, hapus akun |
| 6 | Pusat bantuan | FAQ dan tiket bantuan |
| 7 | Kaki | Versi aplikasi dan tautan syarat layanan dan privasi |
| 8 | Keluar | Tombol garis merah, membuka konfirmasi keluar |

Tamu melihat kartu ajakan masuk dan Pusat bantuan. Tombol Keluar tidak tampil. Keuntungan anggota, saldo liburan, dan price alert tetap di Fase 2.

| HL-19 Akun (aplikasi) | HL-03 Masuk (Figma) |
|---|---|
| ![HL-19 Akun](assets/app/hl-19-akun.png) | ![HL-03 Masuk atau daftar](assets/figma/hl-03-masuk.png) |

### 6.6 Aturan logout

1. Menekan **Keluar** menampilkan panel konfirmasi. Tidak langsung keluar.
2. Setelah **Ya, keluar**, server mencabut sesi perangkat itu dan menghentikan notifikasinya.
3. Data pribadi dan e-tiket di HP dihapus. Panel konfirmasi memberi tahu jika ada perjalanan dalam 24 jam, karena e-tiket tidak bisa dibuka sebelum masuk lagi.
4. Pengguna kembali ke halaman login. Tombol kembali tidak membuka halaman sebelumnya.
5. Pesanan, wishlist, dan pembayaran yang menunggu tetap aman di server.
6. Tanpa internet, data di HP tetap dihapus. Pencabutan sesi di server dikirim begitu HP tersambung.
7. Jika sesi dicabut dari perangkat lain, aplikasi membuka login dengan pesan "Sesi Anda sudah berakhir".

**Versi proyek akhir (tanpa server):** keluar menghapus sesi di HP dan kembali ke Beranda sebagai tamu. Pesanan dan voucher tetap tersimpan di HP dan muncul lagi setelah masuk dengan email yang sama. Teks di layar konfirmasi mengikuti perilaku ini.

---

## 7. Desain visual

Sumber desain: kode HTML/Tailwind hasil regenerasi Stitch dari Figma, disepakati tim pada 13 Desember 2026. Wireframe tetap di Figma ([Holiday.com — Wireframe Mobile (Copy)](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=0-1)). Token di bawah dibaca langsung dari `tailwind.config` kode Stitch, bukan dari piksel gambar, dan sudah dipindahkan ke `ui/theme/` (`Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`). Ringkasannya juga ada di `design-system.md`.

### 7.1 Arah

Arahnya **laut dan langit yang tenang**. Biru laut menjadi warna aksi, biru dalam untuk kepala layar, latar biru sangat muda agar tidak silau, dan pasir hangat sebagai aksen untuk aksi kedua seperti "Lihat-lihat dulu" dan "Lihat Pesanan". Logo pesawat di kotak biru muncul di atas setiap layar. Motif ombak dan pesawat di dasar layar menjadi identitas visual dan disembunyikan dari pembaca layar.

| HL-06 Beranda | HL-09 Detail hotel | HL-11 Pembayaran |
|---|---|---|
| ![HL-06 Beranda](assets/app/hl-06-beranda.png) | ![HL-09 Detail hotel](assets/app/hl-09-detail.png) | ![HL-11 Pembayaran](assets/app/hl-11-pembayaran.png) |

### 7.2 Warna

| Peran | Token Stitch | Kode | Dipakai untuk | Kontras |
|---|---|---|---|---|
| Biru laut (utama) | `light-primary-container` | `#065F8A` | Tombol utama, tab aktif, skor, menu bawah aktif | Teks putih 6,6:1 |
| Biru dalam | `light-primary` | `#004668` | Teks tautan dan tombol kedua, panel gelap | 10,5:1 di putih |
| Tinta | `light-on-surface` | `#0B2A3E` | Judul dan teks utama | 14,6:1 di putih |
| Teks kedua | `light-on-surface-variant` | `#3D5566` | Keterangan, label | 7,6:1 di putih |
| Kabut | `light-secondary-container` | `#E0F2FE` | Latar tab bawah aktif, kartu info, label | Teks `#00344E` 11,8:1 |
| Langit | `ocean-sky` | `#38BDF8` | Ilustrasi saja, bukan teks | Hiasan |
| Pasir | `sand-warm` | `#FFB968` | Tombol hangat kedua, tombol Terapkan promo | Teks `#2B1700` 10,9:1 |
| Pasir muda | `light-tertiary-container` | `#FFEEDF` | Kartu promo, label "Sisa 2 kamar" | Teks `#482900` 12,2:1 |
| Berhasil | `success` | `#0D7A5F` | Batal gratis, termasuk pajak, centang bayar | 5,4:1 di putih |
| Peringatan | `warning` | `#B45309` | Batas waktu bayar di daftar pesanan | 5,0:1 di putih |
| Gagal | `light-error` | `#BA1A1A` | Pesan salah, hati tersimpan, Keluar, Batalkan | 6,5:1 di putih |
| Latar | `light-background` | `#F3F9FC` | Latar layar | – |
| Permukaan | `surface-container-lowest` | `#FFFFFF` | Kartu, kolom isian | – |
| Garis | `light-outline-variant` | `#B8CCD9` | Batas kartu dan kolom | Hiasan |

**Komposisi layar:** latar dan putih mendominasi, biru laut hanya untuk aksi dan status aktif, pasir paling banyak satu tombol per layar. Mode gelap ada di token Stitch tetapi belum didesain per layar, jadi belum diaktifkan.

### 7.3 Huruf, bentuk, dan jarak

| Elemen | Ketentuan |
|---|---|
| Huruf | Plus Jakarta Sans (font variabel, sudah ada di `res/font/jakarta.ttf`) untuk semua teks. Stitch memakai Instrument Sans untuk isi dan Red Hat Mono untuk kode; keduanya belum dibundel, isi memakai Jakarta dan kode memakai monospace sistem |
| Skala huruf | Display 30/36 800, judul layar 28/34 700, judul bagian 22/28 700, judul kartu 18/24 700 dan 16/22 600, isi 16/24 dan 14/20, keterangan 12/18, label 15/13/11 600, kode OTP 22/28 |
| Tepi layar | 20 dp |
| Jarak | 4, 8, 12, 16, 20, 24, 32 dp |
| Sudut | Label skor 8 dp, kolom isian 16 dp, thumbnail 20 dp, kartu 24 dp, panel bawah 28 dp, tombol dan tab penuh membulat |
| Tinggi komponen | Tombol 52 dp, kolom isian sekitar 64 dp, tab 44 dp, tombol ikon 48 dp, menu bawah 72 dp ditambah area sistem |
| Bayangan | Tidak dipakai di kartu. Kartu dibedakan dengan garis tipis; elevasi hanya untuk panel bawah sistem |
| Area ketuk | Minimal 44 dp untuk tab dan tautan, 48 dp untuk tombol ikon |
| Ikon | Material Icons Extended, versi garis. Versi terisi dengan latar kabut saat aktif di menu bawah |
| Menu bawah | Beranda, Pesanan, Jelajah, Tersimpan, Akun. Tampil di lima tab, hasil pencarian, dan peta harga |

### 7.4 Perbedaan dari kode Stitch dan alasannya

Desain diikuti apa adanya kecuali hal di bawah. Setiap perubahan menghapus elemen yang tidak berfungsi, data karangan, atau masalah aksesibilitas.

| Di Stitch | Di aplikasi | Alasan |
|---|---|---|
| Menu bawah juga tampil di detail hotel dan data pemesan, tab Jelajah aktif | Disembunyikan di alur pemesanan | Bar total harga menjadi satu-satunya aksi di bawah; menu bawah membuat dua bar bertumpuk |
| Nama dan data contoh ("Jastin", "Hotel Puri Dago", "Raka Pratama · 12 Nov") | Data asli dari katalog, akun, dan pesanan | Data karangan terlihat seperti data pengguna lain |
| "Browser desktop · Terakhir aktif 12 Des" di Keamanan | Hanya "Perangkat ini" dengan model HP | Versi ini tidak punya sesi di perangkat lain |
| Pengaturan "Perubahan jadwal" | Dihapus | Simulasi tidak punya perubahan jadwal, jadi sakelarnya tidak melakukan apa-apa |
| Tombol zoom peta | Dihapus | Peta adalah ilustrasi; zoom tidak menambah informasi |
| Chip "Termasuk pajak" di peta | Dihapus sebagai filter | Semua harga sudah termasuk pajak; chip itu tidak menyaring apa pun |
| Variasi pencarian pesawat dan kereta tanpa tombol cari | Ditambah tombol "Cari Pesawat/Kereta" | Tanpa tombol, layar menjadi jalan buntu |
| "Status pesanan: ✓ Dibayar → ✓ Voucher terbit" | Riwayat status dari database dengan ikon centang dan waktu | Simbol teks diganti ikon; isinya mengikuti status asli |
| Ulasan contoh tanpa label | Diberi label "Contoh ulasan dari katalog demo" | Ulasan asli baru ada setelah tamu menginap |
| Teks "Data pribadi dan voucher di perangkat akan dihapus" saat keluar | "Voucher dan pesanan tetap tersimpan di HP ini" | Mengikuti perilaku versi lokal |
| Teks abu `on-surface-variant/70` pada placeholder | Warna penuh `#3D5566` | Kontras placeholder 70% di bawah 4,5:1 |
| Tombol ikon 44 dp | 48 dp | Area ketuk minimal |
| Bayangan `shadow-sm` di setiap kartu | Garis tipis tanpa bayangan | Bayangan di semua kartu menghilangkan hierarki |

## 8. Animasi

**Versi proyek akhir:** aplikasi memakai pudar 220 ms antar layar, kerangka memuat yang berdenyut hanya selama data dimuat, dan efek tekan bawaan Material. Pengaturan "Kurangi animasi" mematikan keduanya. Tabel 8.2 adalah target Fase 1.

### 8.1 Aturan dasar

1. Respons pertama setiap ketukan muncul dalam 100 ms.
2. Animasi tidak menahan pengguna. Ketukan berikutnya selalu diterima.
3. Animasi proses (cari, bayar) mengikuti status asli dari server.
4. Jika pengaturan "kurangi gerakan" di HP aktif, semua gerak diganti pudar 120 ms dan konfeti dimatikan.
5. Target 60 fps di HP kelas menengah.

| Token | Nilai | Pemakaian |
|---|---|---|
| `cepat` | 120 ms, easeOut | Tekan tombol |
| `normal` | 240 ms, easeOutCubic | Ikon, kategori, baris form |
| `layar` | 420 ms, easeInOutCubic | Pindah layar |
| `pegas` | redaman 0,7, sekitar 350 ms | Hati, badge, centang |

### 8.2 Animasi tiap ikon dan fitur

| Ikon atau fitur | Saat diketuk | Durasi | Getaran |
|---|---|---|---|
| Semua tombol | Mengecil ke 96% lalu kembali | `cepat` | - |
| Kategori | Pil biru laut meluncur ke kategori baru, form berganti dengan geser dan pudar | `normal` | Pilih |
| Ikon Hotel | Lampu jendela menyala satu per satu | 300 ms | - |
| Ikon Pesawat | Lepas landas miring, lalu masuk dari sisi lain | 400 ms | - |
| Ikon Kereta | Melaju dari kiri dengan garis kecepatan | 400 ms | - |
| Splash | Logo tergambar, lalu melebar menjadi layar login atau beranda | `layar` | - |
| Tombol Kirim kode | Teks berganti lingkaran pemuat, lalu centang | Waktu server | Ringan |
| Kotak OTP | Kotak terisi memantul satu per satu. Salah: bergeser dua kali dan merah | `pegas` | Pilih atau Salah |
| Login berhasil | Foto hero membesar menjadi foto beranda, sapaan muncul | `layar` | Berhasil |
| Foto profil | Membesar sedikit, lalu membuka halaman Akun | `normal` | Ringan |
| Menu akun | Ikon bergeser 4 dp ke kanan, baris berlatar aqua | `cepat` | - |
| Sakelar pengaturan | Bulatan meluncur, warna berubah | `normal` | Pilih |
| Tombol Keluar | Panah bergerak keluar dari ikon pintu, panel konfirmasi naik | `normal` | Sedang |
| Logout selesai | Beranda memudar, panel login naik dari bawah | `layar` | - |
| Kolom cari | Kolom membesar menjadi layar pencarian | `layar` | - |
| Ikon lokasi | Pin jatuh dan memantul | `pegas` | Ringan |
| Ikon kalender | Lembar kalender terbalik. Rentang tanggal terisi dari kiri ke kanan | `normal` | Pilih |
| Ikon tamu (+/−) | Angka bergulir, ikon orang bertambah atau berkurang | `normal` | Pilih |
| Tukar asal dan tujuan | Panah berputar 180°, kedua teks bertukar tempat | `normal` | Ringan |
| Tombol Cari | Menyusut jadi lingkaran pemuat, lalu membuka layar hasil | `layar` + waktu server | Sedang |
| Filter | Tuas geser bergerak, panel naik dari bawah | `normal` | - |
| Kartu hasil | Muncul berurutan dengan jeda 40 ms, maksimal 6 kartu | `normal` | - |
| Kartu ke detail | Foto membesar menjadi foto utama, panel naik | `layar` | - |
| Harga dan skor | Angka bergulir seperti odometer, sekali saat masuk | 600 ms | - |
| Fasilitas | Muncul berurutan. Ikon bergerak sesuai arti: sinyal Wi-Fi naik, air kolam berombak | 300 ms | - |
| Hati | Membesar 130%, terisi merah, 6 percikan kecil | `pegas` | Ringan |
| Bagikan | Panah terangkat keluar kotak | `normal` | - |
| Tarik panel detail | Foto meregang mengikuti jari | Mengikuti jari | - |
| Pilih kamar | Garis biru laut tergambar mengelilingi kartu, centang muncul | `normal` | Pilih |
| Pilih kursi | Kursi terisi warna dan memantul | `pegas` | Pilih |
| Tombol Bayar | Garis progres berjalan selama proses server | Waktu server | Sedang |
| Pesanan terkonfirmasi | Centang tergambar, 26 konfeti biru laut dan aprikot | 900 ms | Berhasil |
| Pembayaran gagal | Tombol bergeser kecil dua kali, pesan muncul di bawahnya | 240 ms | Salah |
| E-tiket | Kartu terbalik menampilkan kode QR | `layar` | Ringan |
| Lonceng | Berayun tiga kali, titik merah muncul | 500 ms | - |
| Menu bawah | Ikon terisi warna, latar aqua mengembang | `normal` | Pilih |
| Tarik untuk muat ulang | Pesawat kecil terbang melingkar | Waktu server | Ringan |
| Memuat | Kerangka dengan kilau lembut | 1200 ms berulang | - |
| Salin kode | Ikon berubah menjadi centang selama 2 detik | `normal` | Ringan |

Alat: API animasi Jetpack Compose (`animate*AsState`, `AnimatedContent`, `updateTransition`) untuk gerak UI. Ikon kategori dan pemuat boleh memakai Lottie jika aset sudah ada. Getaran memakai `HapticFeedback` Compose.

---

## 9. Workflow

### 9.1 Login dan logout

```mermaid
sequenceDiagram
  actor U as Pengguna
  participant A as Aplikasi
  participant B as Server
  U->>A: Isi email
  A->>B: Minta kode OTP
  B-->>U: Email berisi kode
  U->>A: Masukkan kode
  A->>B: Verifikasi kode
  alt Kode salah atau kedaluwarsa
    B-->>A: Tolak, beri sisa percobaan
  else Kode benar
    B->>B: Buat akun jika baru, simpan sesi
    B-->>A: Token akses dan token penyegar
    A-->>U: Beranda
  end
  Note over U,B: Pengguna memakai aplikasi
  U->>A: Akun, lalu Keluar
  A-->>U: Panel konfirmasi
  U->>A: Ya, keluar
  A->>B: Cabut sesi
  B->>B: Sesi dan notifikasi dihentikan
  A->>A: Hapus token dan data di HP
  A-->>U: Halaman login
```

### 9.2 Dari pencarian sampai tiket terbit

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

### 9.3 Status produk dalam pesanan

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

### 9.4 Pembayaran yang tidak berjalan normal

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

### 9.5 Pembatalan dan refund

```mermaid
flowchart TD
  A[Pengguna menekan Batalkan] --> B[Hitung biaya dari syarat yang tersimpan saat memesan]
  B --> C[Tampilkan biaya dan jumlah kembali]
  C --> D{{Pengguna setuju?}}
  D -->|Tidak| E[Pesanan tetap]
  D -->|Ya| F[Ajukan ke mitra atau pemasok]
  F --> G{{Disetujui?}}
  G -->|Tidak| H[Beri tahu alasan]
  G -->|Ya| I[Kembalikan stok]
  I --> J{{Metode bayar mendukung refund otomatis?}}
  J -->|Ya| K[Refund lewat gateway]
  J -->|Tidak| L[Minta rekening, admin proses manual]
  K --> M{{Webhook refund}}
  M -->|Berhasil| N[Selesai, kirim notifikasi]
  M -->|Gagal| L
  L --> N
```

### 9.6 Mitra hotel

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

---

## 10. Aturan bisnis

| ID | Aturan |
|---|---|
| AB-1 | Stok kamar tidak boleh minus. Server mengurangi stok semua malam dalam satu transaksi database. Jika satu malam gagal, semuanya batal |
| AB-2 | Malam keluar tidak dihitung. Menginap 10–12 memakai stok tanggal 10 dan 11 |
| AB-3 | Harga, pajak, dan syarat batal disalin ke pesanan saat memesan. Perubahan setelahnya tidak memengaruhi pesanan lama |
| AB-4 | Uang disimpan sebagai bilangan bulat dalam satuan terkecil mata uang, ditambah kode mata uang. Tidak memakai desimal *float* |
| AB-5 | Waktu disimpan dalam UTC dan ditampilkan sesuai zona lokasi berangkat atau properti (WIB, WITA, WIT) |
| AB-6 | Batas batal gratis mengikuti waktu lokal properti |
| AB-7 | Permintaan bayar, pesan, dan refund memakai kunci idempoten agar ketukan ganda tidak menagih dua kali |
| AB-8 | Total refund tidak boleh melebihi total yang dibayar |
| AB-9 | Satu ulasan untuk satu pesanan hotel yang sudah selesai |
| AB-10 | "Sisa 2 kamar" dan sejenisnya hanya tampil jika sesuai stok asli |
| AB-11 | Satu email hanya untuk satu akun. Login Google (Fase 2) dengan email terverifikasi yang sama masuk ke akun tersebut. Supabase Auth menautkan identitasnya otomatis |
| AB-12 | Dana mitra cair setelah tamu selesai menginap, dikurangi komisi dan refund |

---

## 11. ERD

Database PostgreSQL yang dikelola Supabase. Data akun login (email, identitas, sesi, kode OTP) disimpan Supabase Auth di skema `auth`. Tabel aplikasi ada di skema `public` dan dilindungi Row Level Security (bagian 11.13). Kunci utama bertipe UUID, kecuali tabel dengan kunci gabungan. Semua tabel memiliki `created_at` serta `updated_at` (tidak ditulis di diagram). Diagram dipecah per kelompok agar terbaca. Tabel yang sudah dirinci di diagram lain hanya ditulis dua kolomnya. Cara membaca ujung garis: dua garis berarti tepat satu, lingkaran dan garis berarti nol atau satu, lingkaran dan cabang tiga berarti nol atau banyak, garis dan cabang tiga berarti satu atau banyak.

### 11.1 Gambaran besar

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

### 11.2 Akun, login, dan sesi

`AUTH_USERS`, `AUTH_IDENTITIES`, dan `AUTH_SESSIONS` adalah tabel bawaan Supabase Auth (`auth.users`, `auth.identities`, `auth.sessions`). Aplikasi tidak menulis ke tabel itu secara langsung. Data profil disimpan di `USERS` (`public.users`) dengan `id` yang sama dengan `auth.users.id`, dibuat otomatis oleh trigger saat akun baru terverifikasi.

```mermaid
erDiagram
  direction LR
  AUTH_USERS ||--|| USERS : profil
  AUTH_USERS ||--o{ AUTH_IDENTITIES : "masuk lewat"
  AUTH_USERS ||--o{ AUTH_SESSIONS : "masuk dari"
  USERS ||--o{ SAVED_TRAVELERS : menyimpan
  USERS ||--o{ POINT_LEDGER : mengumpulkan
  USERS ||--|| USER_PREFERENCES : mengatur
  AUTH_USERS {
    uuid id PK
    string email UK
    timestamp email_confirmed_at
  }
  AUTH_IDENTITIES {
    uuid id PK
    uuid user_id FK
    string provider
  }
  AUTH_SESSIONS {
    uuid id PK
    uuid user_id FK
    string user_agent
    timestamp not_after
  }
  USERS {
    uuid id PK, FK
    string email UK
    string full_name
    string phone
    string avatar_url
    enum role
    enum status
    timestamp deleted_at
  }
  USER_PREFERENCES {
    uuid user_id PK, FK
    boolean notify_trip
    boolean notify_promo
    boolean reduce_motion
  }
  SAVED_TRAVELERS {
    uuid id PK
    uuid user_id FK
    string full_name
    date birth_date
    enum id_type
    bytes id_number_enc
  }
  POINT_LEDGER {
    uuid id PK
    uuid user_id FK
    uuid order_id FK
    int points
    enum reason
  }
```

### 11.3 Interaksi pengguna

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

### 11.4 Katalog hotel: mitra dan properti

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

### 11.5 Katalog hotel: kamar, harga, dan stok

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

### 11.6 Pesanan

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

### 11.7 Tiket pesawat dan kereta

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

### 11.8 Pembayaran dan refund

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

### 11.9 Promo, pencairan, dan ulasan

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

### 11.10 Batasan dan indeks penting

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
| `users` | `id` = `auth.users.id`, `ON DELETE CASCADE`. Sesi, token, dan identitas login diurus Supabase Auth |
| `stations` | `UNIQUE (type, code)` |
| `refunds` | `cancellation_id` kosong untuk refund otomatis akibat tiket gagal terbit. Jumlah refund per pembayaran diperiksa dalam transaksi yang mengunci baris `payments` |

| Indeks | Untuk |
|---|---|
| `properties (location_id, status)` dan indeks geospasial `lat, lng` | Pencarian hotel dan peta |
| `orders (user_id, created_at DESC)` | Pesanan saya |
| `inventory_holds (expires_at) WHERE released_at IS NULL` | Melepas stok yang kedaluwarsa |
| `booking_items (status)` | Antrean tiket gagal terbit |

### 11.11 Cara menahan stok kamar

```sql
-- Dijalankan untuk semua malam dalam satu transaksi
UPDATE room_inventory
SET    held = held + :rooms
WHERE  room_type_id = :room_type_id
AND    stay_date >= :check_in
AND    stay_date <  :check_out
AND    total - held - booked >= :rooms;
-- Jika jumlah baris yang berubah tidak sama dengan jumlah malam: ROLLBACK
```

Di Supabase, perintah ini dibungkus fungsi database `create_order` (bagian 12.1) agar aplikasi tidak bisa mengubah stok secara langsung.

Kode OTP dibuat, dikirim, dan diverifikasi oleh Supabase Auth, sehingga tidak perlu tabel sendiri.

Jadwal pesawat dan kereta di Fase 0–1 berasal dari tabel data contoh `transport_schedules` (asal, tujuan, operator, jam, kelas, harga, sisa kursi). Setelah pemasok resmi tersedia, jadwal diambil langsung dari pemasok dan tabel ini hanya menyimpan segmen yang dipesan.

### 11.12 Database lokal di HP (Room)

Room menyimpan salinan data yang harus tetap terbuka tanpa internet, serta data yang hanya milik HP itu. Server tetap menjadi sumber kebenaran untuk pesanan dan pembayaran. Saat online, aplikasi menarik data terbaru lalu menimpa salinan lokal.

```mermaid
erDiagram
  direction LR
  LOCAL_ORDERS ||--o{ LOCAL_VOUCHERS : berisi
  LOCAL_ORDERS {
    string id PK
    string order_code
    string title
    string status
    long total
    string check_in
    string check_out
    long pay_before
    long synced_at
  }
  LOCAL_VOUCHERS {
    string id PK
    string order_id FK
    string qr_payload
    string guest_name
    string room_name
  }
  SAVED_ITEMS {
    string id PK
    string kind
    string ref_id
    string list_name
    long saved_at
  }
  RECENT_SEARCHES {
    long id PK
    string kind
    string query_json
    long searched_at
  }
  LOCAL_TRAVELERS {
    string id PK
    string full_name
    string birth_date
    string id_type
  }
  SCHEDULED_REMINDERS {
    long id PK
    string order_id
    string type
    long trigger_at
  }
```

| Penyimpanan | Isi | Layar yang menulis | Layar yang membaca |
|---|---|---|---|
| DataStore | Status perkenalan, token sesi (terenkripsi), pengaturan notifikasi dan animasi | Perkenalan, Login, Pengaturan | Splash, semua layar |
| `local_orders`, `local_vouchers` | Salinan pesanan dan voucher | Pembayaran, sinkronisasi Pesanan | Pesanan, Detail pesanan, E-voucher, Beranda |
| `saved_items` | Hotel dan destinasi tersimpan | Detail hotel, Hasil, Tersimpan | Tersimpan, Beranda |
| `recent_searches` | 3 pencarian terakhir | Pencarian | Beranda |
| `local_travelers` | Penumpang tersimpan tanpa nomor identitas | Penumpang tersimpan | Data pemesan |
| `scheduled_reminders` | Jadwal notifikasi lokal yang sudah dipasang | Pembayaran, Detail pesanan | Logout (dibatalkan semua) |

Nomor identitas penumpang tidak disimpan di Room. Nomor itu hanya dikirim ke server saat memesan. Logout menghapus seluruh isi Room dan DataStore (bagian 6.6).

### 11.13 Row Level Security di Supabase

| Tabel | Aturan |
|---|---|
| `users`, `user_preferences`, `saved_travelers`, `wishlists`, `wishlist_items` | Baca dan ubah hanya jika `user_id = auth.uid()` |
| `orders`, `booking_items` dan turunannya | Baca hanya milik sendiri. Tidak bisa ditulis langsung; dibuat dan diubah lewat fungsi `create_order`, `simulate_payment`, dan `cancel_item` |
| `properties`, `room_types`, `rate_plans`, `locations`, `amenities`, `transport_schedules` | Baca untuk semua, termasuk tamu (kunci `anon`). Tulis hanya admin |
| `room_inventory`, `room_rates` | Baca untuk semua. Tulis hanya lewat fungsi database |
| `reviews` | Baca untuk semua jika status tayang. Tulis lewat fungsi yang memeriksa pesanan selesai |
| Storage `avatars` | Unggah dan ubah hanya di folder `avatars/{auth.uid()}/` |

---

## 12. Arsitektur teknis

```mermaid
flowchart LR
  subgraph HP[Aplikasi Android]
    UI[Layar Compose] --> VM[ViewModel]
    VM --> REPO[Repository]
    REPO --> ROOM[(Room)]
    REPO --> DS[(DataStore)]
    REPO --> RF[Retrofit + OkHttp]
    VM --> DEV[Notifikasi, kamera, lokasi]
  end
  subgraph SB[Supabase]
    AUTH[Auth: OTP email]
    REST[REST API PostgREST]
    RPC[Fungsi database]
    ST[(Storage foto)]
    PG[(PostgreSQL)]
  end
  RF --> AUTH
  RF --> REST
  RF --> RPC
  RF --> ST
  REST --> PG
  RPC --> PG
  AUTH --> PG
```

| Bagian | Fase 0–1 (proyek akhir) | Fase 2–3 |
|---|---|---|
| Aplikasi | Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, Coroutine dan Flow | Sama, ditambah modul fitur terpisah |
| Jaringan | Retrofit, OkHttp, kotlinx.serialization. Interceptor menambah header `apikey` dan `Authorization` | Sama |
| Data di HP | Room, DataStore. Token disimpan terenkripsi dengan Android Keystore | Sama |
| Server | Supabase: Auth, PostgREST, fungsi database (PL/pgSQL), Storage | Edge Functions untuk webhook gateway dan adaptor pemasok |
| Pembayaran | Simulasi lewat fungsi `simulate_payment` | Xendit atau Midtrans, status bayar dicek ulang sebelum voucher terbit |
| Notifikasi | Notifikasi lokal (`NotificationCompat`, `AlarmManager`) | Firebase Cloud Messaging |
| Gambar | Coil untuk memuat foto dari Storage | Sama |
| Panel web | Tidak dikerjakan | Next.js memakai Supabase yang sama |

**Kenapa Supabase.** Login OTP email sudah tersedia tanpa membuat server sendiri. Databasenya PostgreSQL, sehingga ERD bagian 11 bisa dipakai hampir tanpa perubahan. Semua tabel otomatis punya REST API yang bisa dipanggil dengan Retrofit seperti di P10. Paket gratisnya cukup untuk proyek akhir.

**Kenapa tetap ada Room.** E-voucher wajib bisa dibuka tanpa internet (PB-7), dan riwayat cari serta tersimpan harus tampil cepat. Room juga menjadi bukti materi P9.

**Adaptor pemasok.** Semua pemasok mengikuti fungsi yang sama: `search`, `reprice`, `hold`, `issue`, `getStatus`, `cancel`. Adaptor pertama bernama `mock` dan membaca tabel data contoh, sehingga aplikasi bisa dikembangkan sebelum kontrak ada.

**Adaptor pemasok.** Semua pemasok mengikuti fungsi yang sama: `search`, `reprice`, `hold`, `issue`, `getStatus`, `cancel`. Adaptor pertama bernama `mock` dan berisi data contoh, sehingga aplikasi bisa dikembangkan sebelum kontrak ada.

### 12.1 API utama

Base URL: `https://<project-ref>.supabase.co`. Semua permintaan membawa header `apikey: <anon key>`. Permintaan yang butuh login juga membawa `Authorization: Bearer <access_token>`. Kunci `service_role` tidak pernah dimasukkan ke aplikasi.

**Autentikasi (Supabase Auth)**

| Metode | Alamat | Fungsi | Layar |
|---|---|---|---|
| POST | `/auth/v1/otp` | Kirim kode OTP ke email. Body `{"email": "...", "create_user": true}` | HL-03 |
| POST | `/auth/v1/verify` | Verifikasi kode. Body `{"type": "email", "email": "...", "token": "123456"}`. Membalas token akses dan token penyegar | HL-04 |
| POST | `/auth/v1/token?grant_type=refresh_token` | Perpanjang sesi saat token akses habis | Otomatis |
| GET | `/auth/v1/user` | Data akun yang sedang masuk | Splash |
| POST | `/auth/v1/logout` | Keluar dari HP ini. Tambah `?scope=global` untuk keluar dari semua perangkat | HL-25, HL-23 |

Contoh respons `/auth/v1/verify` (dipotong):

```json
{
  "access_token": "eyJhbGciOi...",
  "token_type": "bearer",
  "expires_in": 3600,
  "refresh_token": "v1.Mr5...",
  "user": { "id": "7f1c...", "email": "pengguna@contoh.id" }
}
```

**Data (PostgREST dan fungsi database)**

| Metode | Alamat | Fungsi | Layar |
|---|---|---|---|
| GET, PATCH | `/rest/v1/users?id=eq.{uid}` | Lihat dan ubah profil | HL-05, HL-19, HL-20 |
| GET | `/rest/v1/locations?name=ilike.*{q}*&limit=8` | Saran tujuan | HL-07 |
| POST | `/rest/v1/rpc/search_stays` | Cari hotel dengan harga total per tanggal dan tamu. Body berisi `location_id`, `check_in`, `check_out`, `guests`, `rooms`, dan opsional `lat`, `lng` untuk urutan terdekat | HL-08 |
| GET | `/rest/v1/properties?id=eq.{id}&select=*,property_photos(*),room_types(*,rate_plans(*))` | Detail hotel dan kamar | HL-09 |
| POST | `/rest/v1/rpc/search_transport` | Cari jadwal pesawat atau kereta dari data contoh | HL-08 |
| POST | `/rest/v1/rpc/create_order` | Cek ulang harga, tahan stok, buat pesanan. Header `Idempotency-Key` disalin ke body | HL-10 |
| POST | `/rest/v1/rpc/simulate_payment` | Tandai pesanan dibayar dan terbitkan voucher (simulasi) | HL-11 |
| GET | `/rest/v1/orders?select=*,booking_items(*)&order=created_at.desc` | Pesanan saya | HL-14, HL-15 |
| POST | `/rest/v1/rpc/cancel_quote`, `/rest/v1/rpc/cancel_item` | Hitung biaya batal, lalu batalkan | HL-16 |
| GET, POST, DELETE | `/rest/v1/wishlist_items` | Tersimpan | HL-17 |
| POST | `/rest/v1/rpc/submit_review` | Kirim ulasan setelah menginap | Ulasan |
| POST | `/storage/v1/object/avatars/{uid}/profil.jpg` | Unggah foto profil dari kamera atau galeri | HL-20 |

Contoh respons `search_stays` (dipotong):

```json
[
  {
    "property_id": "b2e0...",
    "name": "Hotel Puri Dago",
    "area": "Dago, Bandung",
    "star": 4,
    "rating_avg": 8.7,
    "photo_url": "https://<project-ref>.supabase.co/storage/v1/object/public/properties/puri-dago.jpg",
    "total_price": 900000,
    "currency": "IDR",
    "free_cancel_until": "2026-12-17T12:00:00+07:00",
    "distance_km": null
  }
]
```

**Keadaan gagal yang ditangani aplikasi**

| Keadaan | Yang tampil |
|---|---|
| Tidak ada internet atau server tidak menjawab dalam 15 detik | Layar gagal (Variasi 8) dengan tombol Coba lagi. Pesanan dan voucher tetap terbuka dari Room |
| Hasil kosong | Layar kosong (Variasi 7) dengan tombol Cari tujuan lain |
| `401` token kedaluwarsa | Aplikasi memperpanjang sesi sekali. Jika gagal, kembali ke login dengan pesan "Sesi Anda sudah berakhir" |
| `429` terlalu banyak permintaan OTP | "Tunggu sebentar sebelum meminta kode baru" |
| Harga berubah saat `create_order` | Layar Harga berubah (Variasi 4) |
| Waktu bayar habis | Layar Waktu bayar habis (Variasi 5) |

---

## 13. Kebutuhan nonfungsional

Angka berikut adalah target usulan.

| Aspek | Target |
|---|---|
| Kecepatan | Beranda tampil < 2 detik di 4G. Hasil hotel < 2 detik, tiket < 5 detik dan tampil bertahap (p95) |
| Ketersediaan | 99,5% per bulan. Jika satu pemasok mati, pemasok lain tetap tampil |
| Keamanan | HTTPS, OTP dibatasi percobaannya oleh Supabase Auth, Row Level Security di semua tabel `public`, kunci `service_role` hanya di server, 2 langkah verifikasi untuk admin |
| Sesi login | Token akses Supabase berlaku 1 jam dan diperpanjang otomatis dengan token penyegar. Token disimpan terenkripsi dengan Android Keystore |
| Tanpa internet | Pesanan, voucher, tersimpan, dan riwayat cari tetap terbuka dari Room |
| Izin perangkat | Notifikasi, kamera, dan lokasi diminta saat dibutuhkan, bukan saat aplikasi dibuka. Izin ditolak tidak membuat aplikasi berhenti |
| Data pribadi | Nomor identitas dan rekening terenkripsi. Tidak muncul di log. Persetujuan promo terpisah. Prosedur insiden 3×24 jam |
| Kartu | Nomor kartu tidak pernah menyentuh server Holiday.com |
| Aksesibilitas | Kontras minimal 4,5:1, label pembaca layar, ukuran huruf sampai 200%, dukungan kurangi gerakan |
| Cadangan | Backup harian, pemulihan diuji sebelum rilis |

---

## 14. Kriteria sukses

### 14.1 Syarat rilis Fase 1

- [ ] Alur cari sampai e-tiket berhasil untuk setiap produk yang diaktifkan.
- [ ] 100 permintaan bersamaan untuk 1 kamar terakhir menghasilkan tepat 1 pesanan.
- [ ] Webhook yang dikirim 5 kali hanya menerbitkan 1 tiket.
- [ ] Pembayaran setelah waktu habis berakhir terkonfirmasi atau direfund, tanpa status menggantung.
- [ ] Total di hasil pencarian sama dengan tagihan, kecuali pengguna menyetujui perubahan harga.
- [ ] Jumlah refund yang tampil sama dengan yang diproses.
- [ ] Semua animasi bagian 8 berjalan, dan mode kurangi gerakan mematikannya.
- [ ] Semua layar data punya keadaan memuat, kosong, dan gagal.
- [ ] Tamu yang login saat memesan kembali ke produk dan pilihan yang sama.
- [ ] Setelah logout, token lama ditolak server, tombol kembali tidak membuka data, dan notifikasi berhenti.
- [ ] Keluar dari semua perangkat membuat perangkat lain kembali ke login.
- [ ] Pengguna tidak bisa membuka pesanan milik orang lain.

### 14.2 Metrik 3 bulan setelah rilis

| Metrik | Target usulan |
|---|---|
| Pencarian yang berlanjut ke pesanan terbayar | ≥ 2% |
| Pesanan dibayar yang gagal terbit | < 1% |
| Refund selesai tepat waktu sesuai janji di aplikasi | ≥ 95% |
| Sesi tanpa crash | ≥ 99,5% |
| Rating di toko aplikasi | ≥ 4,5 |

### 14.3 Uji keadaan gagal proyek akhir (P15)

| Uji | Langkah | Hasil yang diharapkan |
|---|---|---|
| Email salah format | Isi `abc@` di login | Tombol Kirim kode nonaktif, pesan format email |
| Kode OTP salah | Masukkan 6 angka acak | "Kode salah. Sisa N percobaan", kotak bergetar merah |
| Koneksi mati saat mencari | Mode pesawat, tekan Cari | Layar gagal dengan Coba lagi, tidak crash |
| Hasil kosong | Cari tanggal yang semua kamarnya penuh | Layar kosong dengan saran cari tujuan lain |
| Voucher tanpa internet | Mode pesawat, buka voucher | Voucher dan QR tampil dari Room |
| Izin notifikasi ditolak | Tolak izin, lalu buat pesanan | Pesanan tetap jalan, pesan cara mengaktifkan notifikasi |
| Kamera dibatalkan | Buka kamera di Ubah profil lalu kembali | Foto lama tidak berubah, pesan "Pengambilan foto dibatalkan" |
| Izin lokasi ditolak atau GPS mati | Pilih urutan Terdekat | Urutan Rekomendasi dipakai, pesan penyebab dan cara mengaktifkan |
| Logout | Keluar, tekan tombol kembali | Kembali ke login, data Room terhapus, pengingat lokal dibatalkan |

---

## 15. Rencana kerja

### 15.1 Proyek akhir mata kuliah (P13–P16)

| Minggu | Fokus | Target | Bukti selesai |
|---|---|---|---|
| P13 | Proposal | Bagian 4.1 disetujui, proyek Supabase dibuat, tabel inti dan data contoh hotel terisi, repository dan commit awal | Proposal disetujui, aplikasi kosong jalan di HP |
| P14 | Pengembangan | Login OTP, Beranda, Cari, Hasil, Detail, Data pemesan, Pembayaran simulasi, Pesanan, Voucher. Room dan notifikasi lokal jalan | APK terpasang di HP, alur pesan sampai voucher berhasil |
| P15 | Pengujian | Semua uji bagian 14.3. Should have (tersimpan, kamera, lokasi, batal) hanya jika Must have lolos | Catatan uji lolos/gagal dan perbaikan ter-commit |
| P16 | Demo | Demo ±3 menit: masalah, cari dan pesan hotel, voucher tanpa internet, satu keadaan gagal | Demo di HP dan laporan akhir |

### 15.2 Rencana produk jangka panjang

Perkiraan untuk tim kecil: 1 desainer, 2 developer Android, 2 developer server, 1 penguji. Kontrak pemasok berjalan paralel dan waktunya tidak bisa dipastikan.

| Minggu | Pekerjaan |
|---|---|
| 1–2 | Desain layar, komponen, dan prototipe animasi |
| 3–4 | Kerangka aplikasi, server, database, masuk akun |
| 5–8 | Hotel: pencarian, detail, panel mitra, stok |
| 9–11 | Pesanan, pembayaran, e-tiket |
| 12–14 | Pesawat dan kereta lewat adaptor |
| 15–16 | Refund, ulasan, wishlist, notifikasi, panel admin |
| 17–18 | Uji beban, keamanan, perbaikan |
| 19–20 | Uji terbatas dan rilis |

---

## 16. Risiko dan keputusan terbuka

| Hal | Risiko | Yang perlu dilakukan |
|---|---|---|
| **Nama Holiday.com** | Domain ini pernah dilelang dengan perkiraan sampai £20 juta [15]. Pemilik sekarang belum diketahui | Cek WHOIS dan merek di DJKI. Siapkan nama cadangan |
| **Pemasok pesawat** | Tanpa kontrak, tiket tidak bisa dijual | Tanyakan ke Duffel soal penjual dari Indonesia. Bandingkan dengan konsolidator lokal |
| **Tiket kereta** | Perlu kerja sama resmi | Hubungi KAI atau agregator seperti Distribusion yang sudah bermitra dengan KAI [11] |
| **Perizinan** | Kode KBLI agen perjalanan berubah di KBLI 2025, dan sumbernya tidak seragam [16] | Pastikan KBLI, NIB, pendaftaran PSE, dan pajak dengan konsultan hukum |
| **Stok hotel awal** | Aplikasi kosong saat rilis | Pilih 1–2 kota awal dan satu pemasok hotel |
| **Modal refund** | Uang keluar sebelum dana kembali dari pemasok | Siapkan dana talangan dan batas harian |
| **Komisi** | Belum ditentukan | Tentukan persentase per produk |
| **Pengiriman email OTP** | Server email bawaan Supabase hanya untuk uji dan batas kirimnya rendah, sehingga kode bisa tidak terkirim saat demo | Pasang SMTP sendiri (misalnya Resend atau Brevo) di pengaturan Auth. Cadangan demo: akun uji yang sudah login sebelumnya |
| **Proyek Supabase gratis dijeda** | Proyek paket gratis dijeda jika lama tidak dipakai, dan API berhenti menjawab | Buka dasbor atau jalankan aplikasi beberapa hari sebelum demo. Katalog cadangan dari `catalog.json` di aset aplikasi |
| **Fitur perangkat di HP penguji** | Lokasi terakhir bisa kosong, kamera bisa tidak tersedia | Pesan yang menjelaskan langkah berikutnya, fitur tetap opsional (bagian 14.3) |
| **Ruang lingkup terlalu besar untuk 3 minggu** | Fitur setengah jadi saat demo | Kerjakan Must have dulu. Pesawat, kereta, dan peta turun ke Could have |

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

## 18. Galeri layar

### 18.0 Aplikasi yang sudah dibangun

Tangkapan layar aplikasi Compose versi 0.2.0 di emulator Android (Pixel, API 37), 13 Desember 2026. Data berasal dari katalog demo dan akun uji; tidak ada data pengguna asli. Layar dibangun dari kode Stitch dengan perubahan di bagian 7.4.

| HL-01 Splash | HL-02 Perkenalan | HL-04 Kode OTP |
|---|---|---|
| ![HL-01](assets/app/hl-01-splash.png) | ![HL-02](assets/app/hl-02-perkenalan.png) | ![HL-04](assets/app/hl-04-otp.png) |

| HL-05 Lengkapi profil | HL-06 Beranda | HL-06 Beranda (digulir) |
|---|---|---|
| ![HL-05](assets/app/hl-05-lengkapi-profil.png) | ![HL-06](assets/app/hl-06-beranda.png) | ![HL-06 bawah](assets/app/hl-06-beranda-bawah.png) |

| HL-08 Hasil pencarian | HL-09 Detail hotel | HL-09 Pilihan kamar |
|---|---|---|
| ![HL-08](assets/app/hl-08-hasil.png) | ![HL-09](assets/app/hl-09-detail.png) | ![HL-09 kamar](assets/app/hl-09-pilihan-kamar.png) |

| HL-10 Data pemesan | HL-11 Pembayaran | Instruksi QRIS |
|---|---|---|
| ![HL-10](assets/app/hl-10-data-pemesan.png) | ![HL-11](assets/app/hl-11-pembayaran.png) | ![QRIS](assets/app/instruksi-qris.png) |

| HL-12 Konfirmasi | HL-13 Voucher | HL-14 Pesanan |
|---|---|---|
| ![HL-12](assets/app/hl-12-konfirmasi.png) | ![HL-13](assets/app/hl-13-voucher.png) | ![HL-14](assets/app/hl-14-pesanan.png) |

| HL-17 Tersimpan | HL-19 Akun |
|---|---|
| ![HL-17](assets/app/hl-17-tersimpan.png) | ![HL-19](assets/app/hl-19-akun.png) |

Layar lain (HL-03, HL-07, HL-15, HL-16, HL-18, HL-20 sampai HL-25, kalender harga, peta harga, beri ulasan, instruksi metode lain, dan semua variasi) sudah dibangun tetapi belum difoto. Tambahkan ke `assets/app/` dengan pola nama yang sama.

### 18.1–18.7 Wireframe Figma

Gambar di bawah adalah wireframe Figma sebelum regenerasi Stitch, page *Wireframe mobile*, ukuran frame 390 × 844. Nama hotel, harga, dan pengguna adalah data contoh. Setiap nama layar bisa diklik untuk membuka frame-nya di Figma. Untuk tampilan final, pakai bagian 18.0.

Gambar yang belum ada di folder `assets/figma/` belum sempat diekspor karena batas pemakaian Figma MCP paket Starter.

### 18.1 Masuk

| [HL-01 · Splash](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-3) | [HL-02 · Perkenalan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-9) | [HL-03 · Masuk atau daftar](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-20) |
|---|---|---|
| ![HL-01 Splash](assets/figma/hl-01-splash.png) | ![HL-02 Perkenalan](assets/figma/hl-02-perkenalan.png) | ![HL-03 Masuk atau daftar](assets/figma/hl-03-masuk.png) |

| [HL-04 · Kode OTP](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-40) | [HL-05 · Lengkapi profil](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-62) |
|---|---|
| ![HL-04 Kode OTP](assets/figma/hl-04-otp.png) | ![HL-05 Lengkapi profil](assets/figma/hl-05-lengkapi-profil.png) |

| Layar | Berkas yang diharapkan |
|---|---|
| [Login · Animasi gelombang biru laut](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=96-22) | `assets/figma/login-animasi-gelombang-biru-laut.png` |

### 18.2 Beranda dan pencarian

| [HL-06 · Beranda](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-77) | [HL-07 · Pencarian](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-137) | [HL-08 · Hasil pencarian](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-200) |
|---|---|---|
| ![HL-06 Beranda](assets/figma/hl-06-beranda.png) | ![HL-07 Pencarian](assets/figma/hl-07-pencarian.png) | ![HL-08 Hasil pencarian](assets/figma/hl-08-hasil.png) |

| [HL-09 · Detail produk](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-224) |
|---|
| ![HL-09 Detail produk](assets/figma/hl-09-detail.png) |

| Layar | Berkas yang diharapkan |
|---|---|
| [Variasi 1 · Pencarian pesawat](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-622) | `assets/figma/variasi-1-pencarian-pesawat.png` |
| [Variasi 2 · Pencarian kereta](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-666) | `assets/figma/variasi-2-pencarian-kereta.png` |
| [Rekomendasi · Vila Sawah Ubud](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=84-40) | `assets/figma/rekomendasi-vila-sawah-ubud.png` |
| [Rekomendasi · Hotel Pesisir Bali](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=84-83) | `assets/figma/rekomendasi-hotel-pesisir-bali.png` |
| [Rekomendasi · Vila Tebing Uluwatu](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=84-128) | `assets/figma/rekomendasi-vila-tebing-uluwatu.png` |

### 18.3 Pemesanan dan pembayaran

| [HL-10 · Data pemesan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-251) | [HL-11 · Pembayaran (QRIS)](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-277) | [HL-12 · Konfirmasi](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-306) |
|---|---|---|
| ![HL-10 Data pemesan](assets/figma/hl-10-data-pemesan.png) | ![HL-11 Pembayaran (QRIS)](assets/figma/hl-11-pembayaran.png) | ![HL-12 Konfirmasi](assets/figma/hl-12-konfirmasi.png) |

| [HL-13 · E-tiket / voucher](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-325) |
|---|
| ![HL-13 E-tiket / voucher](assets/figma/hl-13-voucher.png) |

| Layar | Berkas yang diharapkan |
|---|---|
| [HL-10 · Pilih penumpang tersimpan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=11-280) | `assets/figma/hl-10-pilih-penumpang-tersimpan.png` |
| [HL-10 · Data pemesan terisi](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=11-315) | `assets/figma/hl-10-data-pemesan-terisi.png` |
| [Variasi 3 · Instruksi QRIS](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-706) | `assets/figma/variasi-3-instruksi-qris.png` |
| [HL-11 · Tunai](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-2) | `assets/figma/hl-11-tunai.png` |
| [Instruksi · Tunai](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-3) | `assets/figma/instruksi-tunai.png` |
| [Konfirmasi · Pesanan tunai diajukan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-235) | `assets/figma/konfirmasi-pesanan-tunai-diajukan.png` |
| [HL-11 · Kartu debit](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-4) | `assets/figma/hl-11-kartu-debit.png` |
| [Instruksi · Kartu debit](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-5) | `assets/figma/instruksi-kartu-debit.png` |
| [HL-11 · E-wallet](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-6) | `assets/figma/hl-11-e-wallet.png` |
| [Instruksi · E-wallet](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-7) | `assets/figma/instruksi-e-wallet.png` |
| [HL-11 · Transfer bank](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-8) | `assets/figma/hl-11-transfer-bank.png` |
| [Instruksi · Transfer bank](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=27-9) | `assets/figma/instruksi-transfer-bank.png` |
| [Variasi 4 · Harga berubah](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-725) | `assets/figma/variasi-4-harga-berubah.png` |
| [Variasi 5 · Waktu bayar habis](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-742) | `assets/figma/variasi-5-waktu-bayar-habis.png` |

### 18.4 Pesanan

| [HL-14 · Pesanan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-347) | [HL-16 · Batal dan refund](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-399) |
|---|---|
| ![HL-14 Pesanan](assets/figma/hl-14-pesanan.png) | ![HL-16 Batal dan refund](assets/figma/hl-16-batal-refund.png) |

| Layar | Berkas yang diharapkan |
|---|---|
| [HL-15 · Detail pesanan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-378) | `assets/figma/hl-15-detail-pesanan.png` |

### 18.5 Tersimpan dan notifikasi

| Layar | Berkas yang diharapkan |
|---|---|
| [HL-17 · Tersimpan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-422) | `assets/figma/hl-17-tersimpan.png` |
| [HL-18 · Notifikasi](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-454) | `assets/figma/hl-18-notifikasi.png` |

### 18.6 Akun

| [HL-19 · Akun](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-470) |
|---|
| ![HL-19 Akun](assets/figma/hl-19-akun.png) |

| Layar | Berkas yang diharapkan |
|---|---|
| [HL-20 · Ubah profil](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-511) | `assets/figma/hl-20-ubah-profil.png` |
| [HL-21 · Penumpang tersimpan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-531) | `assets/figma/hl-21-penumpang-tersimpan.png` |
| [HL-22 · Pengaturan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-551) | `assets/figma/hl-22-pengaturan.png` |
| [HL-23 · Keamanan dan perangkat](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-571) | `assets/figma/hl-23-keamanan-dan-perangkat.png` |
| [HL-24 · Pusat bantuan](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-587) | `assets/figma/hl-24-pusat-bantuan.png` |
| [HL-25 · Konfirmasi keluar](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-607) | `assets/figma/hl-25-konfirmasi-keluar.png` |

### 18.7 Keadaan layar

| Layar | Berkas yang diharapkan |
|---|---|
| [Variasi 6 · Memuat](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-752) | `assets/figma/variasi-6-memuat.png` |
| [Variasi 7 · Kosong](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-764) | `assets/figma/variasi-7-kosong.png` |
| [Variasi 8 · Gagal](https://www.figma.com/design/uA7crJ6VwWLpZMgUlH64Gz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-?node-id=2-775) | `assets/figma/variasi-8-gagal.png` |
