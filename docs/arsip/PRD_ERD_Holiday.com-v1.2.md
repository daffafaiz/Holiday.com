# PRD dan ERD Holiday.com

**Aplikasi pemesanan hotel, tiket pesawat, dan kereta api**

Versi 1.2 (draft) · 11 Desember 2026

---

## 1. Ringkasan

Holiday.com adalah aplikasi perjalanan untuk pengguna Indonesia. Dalam satu akun, pengguna mencari, membandingkan, membayar, dan mengelola pesanan hotel, pesawat, dan kereta. Tampilannya mengikuti gaya video referensi: kartu putih membulat, foto besar, dan animasi di setiap ketukan. Warnanya diganti menjadi teal-cyan lembut dengan aksen aprikot.

| Keputusan | Isi |
|---|---|
| Platform | Aplikasi Android dan iOS dengan Flutter, sama seperti video. Website menyusul di Fase 3 |
| Produk rilis pertama | Hotel, pesawat, kereta |
| Produk berikutnya | Sewa mobil, atraksi, bus dan travel |
| Bahasa dan mata uang | Bahasa Indonesia, Rupiah |
| Warna | Teal `#0E7C86`, cyan `#17A2AE`, aprikot `#FFB27A`, latar `#EAF3F4` |
| Sumber stok | Hotel dari mitra langsung dan pemasok. Pesawat dan kereta dari pemasok |
| Pembayaran | Payment gateway: QRIS, virtual account, e-wallet, kartu |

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
| Warna hijau | Diganti teal-cyan dan aprikot |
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

---

## 5. Fitur

Prioritas: **W** wajib di Fase 1, **P** penting di Fase 2, **N** nanti di Fase 3.

### 5.1 Akun

| ID | Fitur | Ketentuan | Prio |
|---|---|---|---|
| AK-1 | Halaman login | Muncul setelah perkenalan. Email dengan kode OTP, Google, atau Apple. Login dan daftar memakai halaman yang sama | W |
| AK-2 | Lanjut sebagai tamu | Cari dan lihat detail tanpa akun. Login diminta saat memesan, menyimpan, atau membuka Pesanan dan Akun | W |
| AK-3 | Tetap masuk | Membuka aplikasi lagi langsung ke Beranda selama sesi masih berlaku | W |
| AK-4 | Profil | Ubah nama, foto, dan nomor HP. Ganti email perlu verifikasi OTP ke email baru | W |
| AK-5 | Penumpang tersimpan | Nama sesuai identitas, tanggal lahir, nomor identitas terenkripsi | W |
| AK-6 | Pengaturan | Notifikasi per jenis, ukuran gerakan animasi | W |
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
| CR-10 | Tampilan peta | Pin harga hotel di peta | W |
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
| PB-5 | Metode bayar | QRIS, virtual account, e-wallet, kartu lewat halaman gateway | W |
| PB-6 | Promo | Kode diperiksa di server: masa berlaku, kuota, minimum transaksi | W |
| PB-7 | E-tiket dan voucher | PDF dan kode QR, bisa dibuka tanpa internet | W |

### 5.5 Setelah pemesanan

| ID | Fitur | Ketentuan | Prio |
|---|---|---|---|
| PS-1 | Pesanan saya | Tab Aktif, Selesai, Dibatalkan. Garis waktu status | W |
| PS-2 | Batal dan refund | Biaya dan jumlah kembali tampil sebelum konfirmasi. Status refund terlihat | W |
| PS-3 | Ubah jadwal | Fase 1 lewat bantuan, Fase 2 mandiri | P |
| PS-4 | Ulasan | Hanya pengguna yang menginap. Skor 1–10 dan foto | W |
| PS-5 | Wishlist | Simpan hotel dan destinasi, dikelompokkan dalam daftar | W |
| PS-6 | Notifikasi | Pembayaran, tiket terbit, pengingat, perubahan jadwal. Promo hanya jika disetujui | W |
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
  L -->|Google atau Apple| N{{Akun baru?}}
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
| HL-01 | Splash | Logo beranimasi, cek sesi | HL-02, HL-03, HL-06 |
| HL-02 | Perkenalan | 3 gambar singkat, tombol Lewati selalu terlihat | HL-03 |
| HL-03 | Login atau daftar | Email, Google, Apple, Lewati | HL-04, HL-05, HL-06 |
| HL-04 | Kode OTP | 6 kotak angka, kirim ulang setelah 60 detik | HL-05, HL-06 |
| HL-05 | Lengkapi profil | Nama dan nomor HP, hanya akun baru | HL-06 |
| HL-06 | **Beranda** | Pencarian, destinasi, promo (bagian 6.4) | HL-07, HL-08, HL-09 |
| HL-07 | Pencarian | Saran tujuan, kalender harga, jumlah tamu | HL-08 |
| HL-08 | Hasil pencarian | Daftar, filter, urutan, peta | HL-09 |
| HL-09 | Detail produk | Foto, fasilitas, kamar atau jadwal, ulasan | HL-10 |
| HL-10 | Data pemesan | Penumpang cepat, kontak, rincian harga | HL-11 |
| HL-11 | Pembayaran | Metode, promo, hitung mundur | HL-12 |
| HL-12 | Konfirmasi | Centang, konfeti, kode pesanan | HL-13, HL-14 |
| HL-13 | E-tiket | Kode QR, simpan PDF, bagikan | HL-14 |
| HL-14 | **Pesanan** | Tab Aktif, Selesai, Dibatalkan. Garis waktu perjalanan | HL-15 |
| HL-15 | Detail pesanan | Status, e-tiket, batalkan, beri ulasan | HL-13, HL-16 |
| HL-16 | Batal dan refund | Biaya, jumlah kembali, status | HL-14 |
| HL-17 | **Tersimpan** | Daftar hotel dan destinasi favorit | HL-08, HL-09 |
| HL-18 | Notifikasi | Pesanan, pengingat, promo | Halaman terkait |
| HL-19 | **Akun** | Profil dan menu pengaturan (bagian 6.5) | HL-20 sampai HL-25 |
| HL-20 | Ubah profil | Foto, nama, email, nomor HP | HL-19 |
| HL-21 | Penumpang tersimpan | Tambah, ubah, hapus | HL-19 |
| HL-22 | Pengaturan | Notifikasi, gerakan animasi | HL-19 |
| HL-23 | Keamanan dan perangkat | Perangkat aktif, keluar dari semua perangkat, hapus akun | HL-19, HL-03 |
| HL-24 | Bantuan | FAQ dan tiket bantuan | HL-19 |
| HL-25 | Konfirmasi keluar | Batal atau Ya, keluar | HL-19, HL-03 |

Setiap halaman data wajib punya empat keadaan: **memuat** (kerangka abu kebiruan), **isi**, **kosong** (ilustrasi dan satu tombol lanjut), dan **gagal** (penjelasan dan tombol coba lagi).

### 6.3 Isi halaman login

| Urutan | Elemen | Ketentuan |
|---|---|---|
| 1 | Foto dan judul | "Selamat datang di Holiday.com" |
| 2 | Kolom email | Tombol Kirim kode aktif setelah format email benar |
| 3 | Google dan Apple | Email yang sama dan sudah terverifikasi masuk ke akun yang sama |
| 4 | Lewati | "Lihat-lihat dulu", langsung ke Beranda sebagai tamu |
| 5 | Persetujuan | Tautan syarat layanan dan kebijakan privasi |

Pesan salah ditulis jelas: "Kode salah. Sisa 3 percobaan" atau "Kode sudah kedaluwarsa. Kirim ulang". Kode OTP berlaku 5 menit. Tidak ada kata sandi, sehingga tidak perlu halaman lupa kata sandi.

### 6.4 Isi beranda

| Urutan | Bagian | Isi | Tampil untuk |
|---|---|---|---|
| 1 | Kepala | Sapaan dan nama, lonceng notifikasi, foto profil. Tamu melihat tombol Masuk | Semua |
| 2 | Judul dan foto hero | "Mau liburan ke mana?" | Semua |
| 3 | Kolom cari | Kota, hotel, bandara, atau stasiun | Semua |
| 4 | Kategori | Hotel, Pesawat, Kereta. Yang belum aktif disembunyikan | Semua |
| 5 | Form cepat | Isian sesuai kategori dan tombol Cari | Semua |
| 6 | Perjalanan berikutnya | Kartu pesanan terdekat dengan hitung hari | Yang punya pesanan aktif |
| 7 | Lanjutkan pencarian | 3 pencarian terakhir | Yang pernah mencari |
| 8 | Destinasi populer | Foto kota dan harga mulai dari | Semua |
| 9 | Promo | Kartu promo yang sedang berlaku | Jika ada promo |
| 10 | Hotel pilihan | Hotel dengan skor tinggi di kota terakhir dicari | Semua |

Bagian 1 sampai 5 harus terlihat tanpa menggulir di HP berukuran umum.

### 6.5 Isi akun dan profil

| Kelompok | Menu |
|---|---|
| Kartu profil | Foto, nama, email, tombol Ubah |
| Perjalanan | Penumpang tersimpan, Ulasan saya |
| Keuntungan (Fase 2) | Level anggota, Saldo liburan, Price alert |
| Pengaturan | Notifikasi, Gerakan animasi |
| Keamanan | Perangkat aktif, Keluar dari semua perangkat, Hapus akun |
| Bantuan | Pusat bantuan, Syarat layanan, Kebijakan privasi, versi aplikasi |
| Paling bawah | **Keluar**, berwarna merah |

Tamu melihat kartu ajakan masuk, pengaturan, dan bantuan. Tombol Keluar tidak tampil.

![Konsep login, akun, dan logout](assets/ui-akun.svg)

*Konsep tampilan: login, akun, dan konfirmasi keluar. Nama dan email hanya contoh.*

### 6.6 Aturan logout

1. Menekan **Keluar** menampilkan panel konfirmasi. Tidak langsung keluar.
2. Setelah **Ya, keluar**, server mencabut sesi perangkat itu dan menghentikan notifikasinya.
3. Data pribadi dan e-tiket di HP dihapus. Panel konfirmasi memberi tahu jika ada perjalanan dalam 24 jam, karena e-tiket tidak bisa dibuka sebelum masuk lagi.
4. Pengguna kembali ke halaman login. Tombol kembali tidak membuka halaman sebelumnya.
5. Pesanan, wishlist, dan pembayaran yang menunggu tetap aman di server.
6. Tanpa internet, data di HP tetap dihapus. Pencabutan sesi di server dikirim begitu HP tersambung.
7. Jika sesi dicabut dari perangkat lain, aplikasi membuka login dengan pesan "Sesi Anda sudah berakhir".

---

## 7. Desain visual

### 7.1 Arah

Arahnya **segar, ringan, dan seimbang**. Teal dan cyan memberi kesan air dan liburan. Aprikot memberi kehangatan seperti matahari sore. Latar sedikit kebiruan, bukan putih murni, sehingga tidak silau. Teks memakai hijau tua kebiruan, bukan hitam pekat.

![Konsep tampilan Holiday.com](assets/ui-konsep.svg)

*Konsep tampilan: beranda, hasil pencarian, dan detail hotel. Nama hotel dan harga hanya contoh.*

### 7.2 Warna

| Peran | Kode | Dipakai untuk | Kontras |
|---|---|---|---|
| Teal utama | `#0E7C86` | Tombol utama, kategori aktif | Teks putih 4,95:1 |
| Teal tua | `#0B6670` | Tautan, tombol saat ditekan | Teks putih 6,67:1 |
| Cyan | `#17A2AE` | Hiasan dan ilustrasi. Tidak untuk teks kecil | 3,08:1 terhadap putih |
| Aqua muda | `#DDF1F1` | Latar badge dan ikon | Teks teal tua 5,69:1 |
| Aprikot | `#FFB27A` | Promo, poin, bintang ulasan | Teks tua 7,67:1 |
| Latar | `#EAF3F4` | Latar layar | Lihat teks |
| Permukaan | `#FFFFFF` | Kartu dan panel | Lihat teks |
| Teks utama | `#16323A` | Judul dan isi | 12,0:1 di latar |
| Teks kedua | `#4C666D` | Keterangan | 5,43:1 di latar |
| Garis input | `#7A9198` | Batas kolom isian | 3,32:1 terhadap putih |
| Sukses | `#1F7A4D` | Terkonfirmasi, batal gratis | 5,32:1 di putih |
| Peringatan | `#8A5A00` | Menunggu bayar, di atas `#FFF3DC` | 5,39:1 |
| Gagal | `#C2473D` | Pesan salah dan ikon hati aktif | 4,93:1 di putih |

**Komposisi layar:** 70% latar dan putih, 20% teal dan cyan, 10% aprikot. Satu layar hanya punya satu tombol teal utama.

### 7.3 Huruf, bentuk, dan jarak

| Elemen | Ketentuan |
|---|---|
| Huruf | Plus Jakarta Sans. Judul layar 28/700, judul kartu 18/600, isi 16/400, keterangan 13/500 |
| Angka harga | Angka tabular agar tidak bergeser saat beranimasi |
| Sudut | Kartu 20, kolom isian 14, panel detail 28, tombol penuh membulat |
| Bayangan | `0 8 24`, warna teal tua dengan opasitas 8% |
| Jarak | Kelipatan 4. Tepi layar 20, antarbagian 24 |
| Area ketuk | Minimal 48 × 48 dp |
| Ikon | Garis 2 dp ujung membulat. Versi terisi saat aktif |

---

## 8. Animasi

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
| Kategori | Pil teal meluncur ke kategori baru, form berganti dengan geser dan pudar | `normal` | Pilih |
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
| Pilih kamar | Garis teal tergambar mengelilingi kartu, centang muncul | `normal` | Pilih |
| Pilih kursi | Kursi terisi warna dan memantul | `pegas` | Pilih |
| Tombol Bayar | Garis progres berjalan selama proses server | Waktu server | Sedang |
| Pesanan terkonfirmasi | Centang tergambar, 26 konfeti teal dan aprikot | 900 ms | Berhasil |
| Pembayaran gagal | Tombol bergeser kecil dua kali, pesan muncul di bawahnya | 240 ms | Salah |
| E-tiket | Kartu terbalik menampilkan kode QR | `layar` | Ringan |
| Lonceng | Berayun tiga kali, titik merah muncul | 500 ms | - |
| Menu bawah | Ikon terisi warna, latar aqua mengembang | `normal` | Pilih |
| Tarik untuk muat ulang | Pesawat kecil terbang melingkar | Waktu server | Ringan |
| Memuat | Kerangka dengan kilau lembut | 1200 ms berulang | - |
| Salin kode | Ikon berubah menjadi centang selama 2 detik | `normal` | Ringan |

Alat: animasi bawaan Flutter untuk gerak UI, Rive untuk ikon kategori dan pemuat.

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
| AB-11 | Satu email hanya untuk satu akun. Login Google atau Apple dengan email terverifikasi yang sama masuk ke akun tersebut |
| AB-12 | Dana mitra cair setelah tamu selesai menginap, dikurangi komisi dan refund |

---

## 11. ERD

Database PostgreSQL. Kunci utama bertipe UUID, kecuali tabel dengan kunci gabungan. Semua tabel memiliki `created_at` serta `updated_at` (tidak ditulis di diagram). Diagram dipecah per kelompok agar terbaca. Tabel yang sudah dirinci di diagram lain hanya ditulis dua kolomnya. Cara membaca ujung garis: dua garis berarti tepat satu, lingkaran dan garis berarti nol atau satu, lingkaran dan cabang tiga berarti nol atau banyak, garis dan cabang tiga berarti satu atau banyak.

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

```mermaid
erDiagram
  direction LR
  USERS ||--o{ USER_IDENTITIES : "masuk lewat"
  USERS ||--o{ SAVED_TRAVELERS : menyimpan
  USERS ||--o{ POINT_LEDGER : mengumpulkan
  USERS ||--o{ USER_SESSIONS : "masuk dari"
  USERS ||--|| USER_PREFERENCES : mengatur
  USERS {
    uuid id PK
    string email UK
    string full_name
    string phone
    string avatar_url
    enum role
    enum status
    timestamp deleted_at
  }
  USER_IDENTITIES {
    uuid id PK
    uuid user_id FK
    enum provider
    string provider_uid UK
  }
  USER_SESSIONS {
    uuid id PK
    uuid user_id FK
    string device_name
    string refresh_token_hash UK
    string push_token
    timestamp last_seen_at
    timestamp expires_at
    timestamp revoked_at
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
| `user_sessions` | Token disimpan sebagai hash. Logout mengisi `revoked_at`. Sesi yang dicabut atau kedaluwarsa ditolak |
| `user_identities` | `UNIQUE (provider, provider_uid)` |
| `stations` | `UNIQUE (type, code)` |
| `refunds` | `cancellation_id` kosong untuk refund otomatis akibat tiket gagal terbit. Jumlah refund per pembayaran diperiksa dalam transaksi yang mengunci baris `payments` |

| Indeks | Untuk |
|---|---|
| `properties (location_id, status)` dan indeks geospasial `lat, lng` | Pencarian hotel dan peta |
| `orders (user_id, created_at DESC)` | Pesanan saya |
| `inventory_holds (expires_at) WHERE released_at IS NULL` | Melepas stok yang kedaluwarsa |
| `user_sessions (user_id) WHERE revoked_at IS NULL` | Daftar perangkat aktif |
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

Kode OTP disimpan sebagai hash di Redis selama 5 menit, sehingga tidak perlu tabel.

Jadwal pesawat dan kereta tidak disimpan permanen karena harga dan kursinya terus berubah. Hasil pencarian disimpan sementara di Redis. Yang masuk database hanya segmen yang dipesan.

---

## 12. Arsitektur teknis

```mermaid
flowchart LR
  subgraph K[Klien]
    M[Aplikasi Flutter]
    W[Panel mitra dan admin]
  end
  subgraph S[Server]
    API[API NestJS]
    JOB[Pekerja antrean]
  end
  M --> API
  W --> API
  API --> PG[(PostgreSQL)]
  API --> RD[(Redis)]
  API --> OBJ[(Penyimpanan foto)]
  RD --> JOB
  JOB --> PG
  API --> AD[Adaptor pemasok]
  JOB --> AD
  AD --> H[Hotel]
  AD --> P[Pesawat]
  AD --> T[Kereta]
  API --> PAY[Payment gateway]
  JOB --> N[Email dan push]
```

| Bagian | Usulan |
|---|---|
| Aplikasi | Flutter, Riverpod, go_router, Rive |
| Panel web | Next.js |
| Server | NestJS (TypeScript), satu aplikasi yang dibagi per modul |
| Data | PostgreSQL dengan PostGIS, Redis untuk cache dan antrean |
| Lainnya | Penyimpanan objek untuk foto, Firebase Cloud Messaging, Sentry |

**Adaptor pemasok.** Semua pemasok mengikuti fungsi yang sama: `search`, `reprice`, `hold`, `issue`, `getStatus`, `cancel`. Adaptor pertama bernama `mock` dan berisi data contoh, sehingga aplikasi bisa dikembangkan sebelum kontrak ada.

### 12.1 API utama

| Metode | Alamat | Fungsi |
|---|---|---|
| POST | `/v1/auth/otp`, `/v1/auth/verify` | Login dengan kode OTP |
| POST | `/v1/auth/google`, `/v1/auth/apple` | Login Google dan Apple |
| POST | `/v1/auth/refresh` | Perpanjang sesi |
| POST | `/v1/auth/logout` | Logout perangkat ini |
| POST | `/v1/auth/logout-all` | Logout semua perangkat |
| GET, PATCH, DELETE | `/v1/me` | Lihat, ubah, hapus akun |
| GET, DELETE | `/v1/me/sessions/{id}` | Perangkat aktif |
| GET | `/v1/home` | Isi beranda |
| GET | `/v1/locations?q=` | Saran tujuan |
| GET | `/v1/stays/search` | Cari hotel |
| GET | `/v1/stays/{id}` | Detail dan kamar |
| GET | `/v1/flights/search`, `/v1/trains/search` | Cari tiket |
| POST | `/v1/offers/{id}/reprice` | Cek ulang harga |
| POST | `/v1/orders` | Buat pesanan (`Idempotency-Key`) |
| POST | `/v1/orders/{id}/payments` | Buat tagihan (`Idempotency-Key`) |
| POST | `/v1/webhooks/payments/{gateway}` | Webhook pembayaran |
| GET | `/v1/orders`, `/v1/orders/{id}` | Pesanan saya |
| POST | `/v1/booking-items/{id}/cancel-quote` | Hitung biaya batal |
| POST | `/v1/booking-items/{id}/cancel` | Batalkan (`Idempotency-Key`) |
| POST | `/v1/wishlists/{id}/items` | Simpan ke wishlist |
| POST | `/v1/reviews` | Kirim ulasan |

---

## 13. Kebutuhan nonfungsional

Angka berikut adalah target usulan.

| Aspek | Target |
|---|---|
| Kecepatan | Beranda tampil < 2 detik di 4G. Hasil hotel < 2 detik, tiket < 5 detik dan tampil bertahap (p95) |
| Ketersediaan | 99,5% per bulan. Jika satu pemasok mati, pemasok lain tetap tampil |
| Keamanan | HTTPS, OTP dibatasi 5 percobaan, akses berdasarkan peran, 2 langkah verifikasi untuk admin |
| Sesi login | Token akses berlaku 15 menit, sesi 30 hari sejak terakhir dipakai. Token disimpan di Keychain atau Keystore |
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

---

## 15. Rencana kerja

Perkiraan untuk tim kecil: 1 desainer, 2 developer Flutter, 2 developer server, 1 penguji. Kontrak pemasok berjalan paralel dan waktunya tidak bisa dipastikan.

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

Semua layar di bawah ini diambil dari prototipe yang bisa diklik di `prototipe/index.html`. Nama, harga, dan ulasan adalah data contoh. Pembayaran hanya simulasi.

### 18.1 Masuk

![Layar Masuk: Pembuka, Perkenalan, Login, Kode verifikasi, Lengkapi profil](assets/galeri/masuk-1.jpg)

### 18.2 Beranda

![Layar Beranda: Beranda, Beranda, tiket pesawat, Beranda, tiket kereta, Notifikasi](assets/galeri/beranda-1.jpg)

### 18.3 Jelajah

![Layar Jelajah: Jelajah, Peta destinasi, Cari tujuan, Pilih tanggal, Tamu dan kamar, Hasil hotel, Filter, Peta harga](assets/galeri/jelajah-1.jpg)

![Layar Jelajah: Detail hotel, Galeri foto, Ulasan hotel, Hasil pesawat, Detail pesawat, Hasil kereta, Detail kereta](assets/galeri/jelajah-2.jpg)

### 18.4 Pemesanan dan bayar

![Layar Pemesanan dan bayar: Data pemesan, Pilih penumpang, Pilih kursi, Checkout, Kode promo, Bayar, QRIS, Bayar, Virtual account, Bayar, E-wallet](assets/galeri/pemesanan-dan-bayar-1.jpg)

![Layar Pemesanan dan bayar: Bayar, Kartu kredit atau debit, Memproses pembayaran, Pembayaran berhasil, Pembayaran gagal, E-tiket, E-tiket, kode QR](assets/galeri/pemesanan-dan-bayar-2.jpg)

### 18.5 Pesanan

![Layar Pesanan: Pesanan aktif, Pesanan selesai, Pesanan dibatalkan, Detail pesanan, Ubah jadwal, Batalkan pesanan, Status refund, Tulis ulasan](assets/galeri/pesanan-1.jpg)

### 18.6 Tersimpan

![Layar Tersimpan: Tersimpan, Isi daftar, Buat daftar](assets/galeri/tersimpan-1.jpg)

### 18.7 Akun

![Layar Akun: Akun, Akun, belum masuk, Level dan saldo, Ubah profil, Penumpang tersimpan, Ulasan saya, Pengaturan, Keamanan dan perangkat](assets/galeri/akun-1.jpg)

![Layar Akun: Bantuan, Chat bantuan, Syarat dan privasi, Keluar](assets/galeri/akun-2.jpg)
