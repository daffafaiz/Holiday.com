# Holiday.com

Halo ges, kami Daffa, Hakeem, dan Nisrinna. Untuk proyek akhir ini, kami membuat **Holiday.com**, aplikasi Android untuk memesan kamar penginapan serta tiket pesawat dan kereta. Pengguna bisa mencoba alurnya sampai mendapat voucher berbentuk e-tiket. Pembayaran di aplikasi ini masih berupa simulasi.

## Kenalan dengan tim kami

| Nama | NIM | Tanggung jawab |
| --- | --- | --- |
| Daffa Syafiq Faiz | 24091006 | Riset dan pengembangan (R&D), perencanaan proyek, serta pemrograman aplikasi Android |
| Hakeem Al-Faiz | 24091007 | Penyusunan proposal, desain antarmuka dan pengalaman pengguna (UI/UX) |
| Nisrinna Ramadhani | 24091011 | Pembuatan kerangka layar (*Wireframe*) dan pengujian aplikasi bersama Daffa untuk memeriksa kualitasnya (QC) |

[Coba aplikasinya](#cara-mencoba-holidaycom) · [Lihat hasilnya](#hasil-aplikasi-android) · [Buka PRD dan ERD](PRD_ERD_Holiday.com.md)

## Bagaimana kami merancang Holiday.com

### Menentukan ide dan membagi tugas

Sebelum mulai menulis kode, kami berdiskusi dulu tentang aplikasi yang ingin kami buat. Setelah sepakat memilih Holiday.com, kami mencoba Booking.com dan Traveloka untuk mempelajari cara orang memesan perjalanan. Salah satu hal yang kami perhatikan adalah bagaimana pengguna bisa membandingkan harga kamar dan mengetahui jumlah yang harus dibayar sebelum memesan.

Daffa kemudian menyusun rencana kerja dan membagi tugas bersama Hakeem dan Nisrinna. Hakeem mulai menyusun proposal, sementara Daffa merinci kebutuhan aplikasi agar Nisrinna punya acuan saat membuat rancangan layar.

### Dari kebutuhan pengguna ke rancangan data

Daffa menulis *Product Requirements Document* (PRD) untuk menjelaskan fitur yang kami perlukan dan urutan penggunaannya sejak aplikasi dibuka. Di dalamnya, kami juga menentukan kapan animasi muncul dan bagaimana menjaga agar halaman tetap lancar saat pengguna menggulir daftar hotel.

Misalnya, setelah keluar dari akun lalu masuk kembali, pengguna perlu bisa menemukan pesanan lamanya. Kalau orang lain masuk di HP yang sama, pesanan mereka harus tetap terpisah. Daffa menggambar hubungan antara akun dan data pesanan dalam *Entity Relationship Diagram* (ERD). Urutan langkah pengguna dari masuk hingga keluar kami catat secara terpisah dalam alur aplikasi.

[Kebutuhan dan fitur](PRD_ERD_Holiday.com.md#5-fitur) · [Alur aplikasi](PRD_ERD_Holiday.com.md#6-halaman-dan-alur-aplikasi) · [Animasi](PRD_ERD_Holiday.com.md#8-animasi) · [ERD](PRD_ERD_Holiday.com.md#11-erd)

### Dari wireframe Nisrinna ke desain Hakeem

Setelah PRD dan ERD selesai, Daffa menyerahkan kedua dokumen itu kepada Nisrinna. Di Figma, Nisrinna menyusun letak kolom pencarian dan informasi yang perlu terlihat ketika pengguna memilih kamar. Pada tahap ini, kami masih memakai warna abu-abu agar mudah meninjau susunan tiap layar.

| Beranda | Hasil pencarian | Detail penginapan |
| :---: | :---: | :---: |
| <img src="assets/figma/hl-06-beranda.png" width="220" alt="Wireframe Beranda"> | <img src="assets/figma/hl-08-hasil-pencarian.png" width="220" alt="Wireframe daftar hasil pencarian"> | <img src="assets/figma/hl-09-detail-produk.png" width="220" alt="Wireframe detail penginapan"> |

Hakeem memakai *wireframe* itu sebagai acuan saat merancang tampilan di Stitch. Ia juga menyusun perpindahan antarlayar, misalnya dari halaman detail kamar ke formulir pemesan. Daffa meninjau dan merevisi rancangan bersama tim sebelum mulai membuat aplikasi.

[Wireframe di Figma](https://www.figma.com/design/Ij52BRiHu6HdsuyfPACEXz/Holiday.com-%E2%80%94-Wireframe-Mobile--Copy-) · [Konsep tampilan awal](assets/ui-konsep.svg) · [Rancangan halaman akun](assets/ui-akun.svg) · [Panduan desain](design-system.md)

### Pengembangan dan pengujian

Daffa membangun aplikasi Android dengan Kotlin dan Jetpack Compose. Selama pengerjaan, kami mengikuti materi dari slide perkuliahan, termasuk cara membuat halaman masuk, menghubungkan aplikasi ke layanan melalui antarmuka pemrograman aplikasi (API), dan menyimpan data dalam basis data.

Kami memakai Supabase untuk autentikasi dan profil pengguna, termasuk saat masuk dengan Google. Data perjalanan seperti pesanan, penumpang, dan ulasan tetap tersimpan di HP. Jadi, kalau kamu ingin melihat kembali pesanan saat mencoba aplikasi, gunakan akun dan HP yang sama.

Nisrinna membantu Daffa menguji aplikasi. Salah satu alur yang kami periksa adalah pergantian akun di HP yang sama. Kami sempat menemukan layar **Keluar dari akun?** muncul lagi saat pengguna berikutnya masuk. Dalam pengujian ini, kami juga memeriksa apakah nama dan daftar pesanan sesuai dengan akun yang sedang digunakan.

## Hasil aplikasi Android

Berikut contoh pemesanan hotel di Holiday.com versi 0.2.6. Kamu bisa membandingkan tiga layar pertama dengan rancangan awal Nisrinna.

| Beranda | Hasil pencarian | Detail penginapan |
| :---: | :---: | :---: |
| <img src="assets/app/hl-06-beranda.png" width="220" alt="Beranda aplikasi Android"> | <img src="assets/app/hl-08-hasil.png" width="220" alt="Hasil pencarian hotel beserta harga"> | <img src="assets/app/hl-09-detail.png" width="220" alt="Foto dan informasi penginapan"> |
| **Pilihan kamar** | **Simulasi pembayaran** | **Voucher** |
| <img src="assets/app/hl-09-pilihan-kamar.png" width="220" alt="Pilihan kamar dan tarif"> | <img src="assets/app/hl-11-pembayaran.png" width="220" alt="Pilihan metode pembayaran"> | <img src="assets/app/hl-13-voucher.png" width="220" alt="Voucher setelah pemesanan berhasil"> |

[Lihat semua tangkapan layar](assets/app) · [Buka galeri rancangan dan aplikasi](PRD_ERD_Holiday.com.md#18-galeri-layar)

## Cara mencoba Holiday.com

Holiday.com bisa dijalankan di Android 8.0 atau versi yang lebih baru.

1. Buka aplikasi dan pilih **Lanjutkan dengan Google**. Anggota kelompok kami sudah berhasil masuk dengan Google. Selama aplikasi masih dalam mode **Testing**, gunakan alamat email yang sudah terdaftar sebagai penguji. Untuk versi *debug*, kamu juga bisa memakai [akun uji](#akun-uji).
2. Di **Beranda**, pilih **Hotel**, lalu tentukan kota tujuan, tanggal menginap, dan jumlah tamu. Ketuk **Cari Hotel**.
3. Pilih penginapan dan kamar yang sesuai. Periksa total biaya untuk seluruh masa menginap sebelum mengetuk **Pesan**.
4. Lengkapi data pemesan dan ikuti simulasi pembayaran. Setelah pesanan terkonfirmasi, buka **Pesanan** untuk melihat kembali voucher.
5. Untuk berganti akun, pilih **Akun → Keluar → Ya, keluar**, lalu masuk dengan akun lain.

## Pembaruan aplikasi

- **Masuk** tetap menampilkan tombol Google saat daftar penyedia login gagal dimuat.
- **Beranda** menyediakan tombol Simpan semua promo untuk menyimpan kode di perangkat. Tiap kode bisa dipakai 3 kali per akun, dan sisanya tampil di kartu promo.
- **Paket liburan** di Beranda menggabungkan pesawat, hotel, dan kereta dalam satu pesanan.
- **Akun → Log pemesanan** mencatat setiap pesan, bayar, dan batal.
- **Pembayaran** merinci tarif per malam atau perjalanan, diskon, dan total bayar.
- **Detail Pesanan** menampilkan QRIS atau nomor virtual account dan memungkinkan pengguna melanjutkan pembayaran dengan metode yang sudah dipilih.

## Akun uji

Masukkan email dan kata sandi secara manual pada tab **Masuk**.

| Nama | Email | Kata sandi |
| --- | --- | --- |
| Super Admin | `admin@holiday.com` | `password123` |
| Hakeem | `hakeem@holiday.com` | `password123` |
| Nisrinna | `nisrinna@holiday.com` | `password123` |

Build **debug** mencoba Supabase terlebih dahulu. Jika gagal, tiga akun ini bisa masuk secara lokal untuk menguji navigasi. Sesi lokal tidak mendapat token Supabase dan tidak menyinkronkan data ke server. Build **release** membutuhkan autentikasi Supabase. Jangan gunakan akun atau sandi contoh di produksi.

Untuk menguji pergantian akun, masuk sebagai Super Admin, pilih **Akun → Keluar → Ya, keluar**, lalu masuk sebagai Hakeem. Ulangi untuk Nisrinna dan Super Admin. Setiap login harus membuka Beranda dengan nama baru. Tombol kembali tidak boleh membuka konfirmasi keluar milik akun sebelumnya.

## Panduan untuk pengembang

<details>
<summary>Konfigurasi Supabase dan pengujian login</summary>

### Konfigurasi Supabase

Simpan `SUPABASE_URL` dan `SUPABASE_PUBLISHABLE_KEY` di `local.properties` yang diabaikan Git. Jangan masukkan secret penyedia OAuth, kunci `.p8` atau service role ke APK, kode atau README. Supabase Auth menyimpan identitas di `auth.users`. Trigger membuat data profil di `public.profiles`.

### Skrip database

| Skrip | Isi | Proyek saat ini |
| --- | --- | --- |
| [`setup/oauth_profiles.sql`](supabase/setup/oauth_profiles.sql) | Tabel `profiles`, RLS, trigger profil | Sudah dijalankan |
| [`setup/delete_account.sql`](supabase/setup/delete_account.sql) | Fungsi `delete_own_account` untuk menghapus akun sendiri | Sudah dijalankan 15 Desember 2026 |
| [`setup/booking_logs.sql`](supabase/setup/booking_logs.sql) | Tabel `booking_logs` untuk log pemesanan, RLS | Sudah dijalankan 28 Desember 2026 |
| [`migrations/…0001_holiday_auth_schema.sql`](supabase/migrations/20261214000001_holiday_auth_schema.sql) | Skema lengkap untuk proyek kosong | Jangan dijalankan |

Migrasi lengkap bertabrakan dengan skema yang sudah aktif. Skrip itu membuka kembali izin tulis pada seluruh kolom `profiles`, termasuk `role`, dan mengganti trigger profil dengan versi yang tidak menyimpan foto Google.

Supabase menyimpan akun (identitas login, nama, email, nomor HP dan alamat foto Google, di `auth.users` dan `public.profiles`) serta log pemesanan di `public.booking_logs`. Pesanan lengkap, penumpang, ulasan dan foto profil yang diunggah tetap di HP.

**Akun → Keamanan dan perangkat → Hapus akun** menghapus akun di `auth.users` beserta profilnya, lalu data di HP. Jika server tidak terjangkau, tidak ada yang dihapus dan aplikasi meminta pengguna mencoba lagi. Akun uji lokal pada build debug hanya dihapus dari HP.

### Login Google

Provider Google aktif. Klien OAuth **Holiday Supabase Auth** (Web application) ada di proyek Google Cloud `holiday-android-517804`, dengan URL callback `https://rcxdcnzelqcliywixzdc.supabase.co/auth/v1/callback`. Redirect aplikasi adalah `holiday://auth-callback`. Penagihan Google Cloud tidak diaktifkan.

Consent screen berstatus **Testing**, jadi hanya email yang terdaftar yang bisa masuk. Tambahkan penguji di [Google Auth Platform → Audience → Test users](https://console.cloud.google.com/auth/audience?project=holiday-android-517804), paling banyak 100 akun.

Client Secret hanya disimpan di Supabase. Jika perlu menggantinya, buat secret baru di Google, tempel di **Authentication → Sign In / Providers → Google**, simpan, lalu hapus secret lama.

Uji di HP:

1. Pasang APK, buka halaman masuk dan ketuk **Lanjutkan dengan Google**.
2. Pilih akun penguji. Aplikasi harus terbuka kembali di Beranda dengan nama akun itu.
3. Tutup paksa lalu buka lagi aplikasi. Sesi harus tetap aktif.
4. Pilih **Akun → Keluar**, lalu masuk lagi. Google harus menampilkan pemilih akun.
5. Masuk dengan akun penguji lain. Nama dan pesanan harus mengikuti akun baru.
6. Periksa UUID yang sama di **Authentication → Users** dan **Table Editor → profiles**.

### Login Apple

Belum aktif karena membutuhkan Apple Developer Program. Tombolnya tersembunyi dan muncul sendiri setelah provider diaktifkan, karena halaman masuk membaca daftar provider dari `/auth/v1/settings`. [Panduan Supabase](https://supabase.com/docs/guides/auth/social-login/auth-apple) menjelaskan App ID, Services ID dan secret JWT yang diperlukan.

</details>

<details>
<summary>Membuat APK dan menjalankan pengujian Android</summary>

### Build dan uji

Gunakan JDK 17 atau 21, Android SDK 35, dan Gradle Wrapper bawaan.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:assembleRelease
.\gradlew.bat :app:connectedDebugAndroidTest
```

Pada PC dengan RAM 8 GB, jalankan satu perintah dalam satu waktu. Kompilasi debug dan release bersamaan pernah gagal dengan galat `Unresolved reference` yang hilang saat dijalankan berurutan.

APK tersedia di `app/build/outputs/apk/`. Untuk mengukur kelancaran scroll gunakan build release pada perangkat fisik. Gulir Beranda beberapa kali, lalu jalankan `adb shell dumpsys gfxinfo com.holiday.travel` dan lihat baris `Janky frames`. Angka dari emulator di PC ini tidak mewakili HP. Konfigurasi release proyek ini masih memakai tanda tangan debug untuk uji lokal. Ganti dengan kunci distribusi sebelum publikasi.

</details>

## Sumber dan lisensi foto

Foto kota di Beranda menampilkan ikon setiap kota. Lisensi Creative Commons mewajibkan nama pembuat, jadi daftar ini juga tampil di **Syarat Layanan · Kebijakan Privasi** pada halaman masuk. Semua foto dipotong dan dikecilkan.

| Kota | Ikon | Pembuat | Lisensi |
| --- | --- | --- | --- |
| Labuan Bajo | [Pulau Padar](https://commons.wikimedia.org/?curid=118492773) | Yus Juliadi | CC BY-SA 4.0 |
| Ubud | [Pura Taman Saraswati](https://commons.wikimedia.org/?curid=66235868) | Jorge Láscar | CC BY 2.0 |
| Yogyakarta | [Candi Prambanan](https://commons.wikimedia.org/?curid=128501953) | Jakub Hałun | CC BY-SA 4.0 |
| Bandung | [Gedung Sate](https://www.flickr.com/photos/34472629@N04/14539636581) | leemey | CC BY 2.0 |
| Jakarta | [Monas](https://www.flickr.com/photos/52136703@N00/4698420521) | Bonar Gultom | CC BY 2.0 |
| Malang | [Kampung Warna-Warni Jodipan](https://commons.wikimedia.org/?curid=102162202) | Christophe95 | CC BY-SA 4.0 |
| Surabaya | [Tugu Pahlawan](https://commons.wikimedia.org/?curid=195968443) | P. Hughes | CC BY 4.0 |

Galeri menampilkan ilustrasi penginapan dalam katalog simulasi. Foto berasal dari [Pexels](https://www.pexels.com/license/). ID sumber foto penginapan terdapat pada nama berkas `stay_<id>.jpg` di `app/src/main/res/drawable-nodpi/`. Buka `https://www.pexels.com/photo/<id>/` untuk melihat sumbernya. Foto perjalanan meliputi [rencana perjalanan](https://www.pexels.com/photo/1051075/), [dokumen](https://www.pexels.com/photo/7235894/), [keberangkatan](https://www.pexels.com/photo/1008155/), [penerbangan](https://www.pexels.com/photo/2007401/), [kereta](https://www.pexels.com/photo/1170184/).
