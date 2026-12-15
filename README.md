# Holiday.com untuk Android

Aplikasi Kotlin dan Jetpack Compose. Gunakan JDK 17 atau 21, Android SDK 35 dan Gradle Wrapper bawaan. Versi minimum Android 8.0.

## Akun uji

Masukkan email dan kata sandi secara manual pada tab **Masuk**.

| Nama | Email | Kata sandi |
| --- | --- | --- |
| Super Admin | `admin@holiday.com` | `password123` |
| Hakeem | `hakeem@holiday.com` | `password123` |
| Nisrinna | `nisrinna@holiday.com` | `password123` |

Build **debug** mencoba Supabase terlebih dahulu. Jika gagal, tiga akun ini bisa masuk secara lokal untuk menguji navigasi. Sesi lokal tidak mendapat token Supabase dan tidak menyinkronkan data ke server. Build **release** membutuhkan autentikasi Supabase. Jangan gunakan akun atau sandi contoh di produksi. Skrip `20261214000002_seed_test_accounts.sql` hanya untuk proyek uji terpisah.

Untuk menguji pergantian akun, masuk sebagai Super Admin, pilih **Akun → Keluar → Ya, keluar**, lalu masuk sebagai Hakeem. Ulangi untuk Nisrinna dan Super Admin. Setiap login harus membuka Beranda dengan nama baru. Tombol kembali tidak boleh membuka konfirmasi keluar milik akun sebelumnya.

## Konfigurasi Supabase

Simpan `SUPABASE_URL` dan `SUPABASE_PUBLISHABLE_KEY` di `local.properties` yang diabaikan Git. Jangan masukkan secret penyedia OAuth, kunci `.p8` atau service role ke APK, kode atau README. Supabase Auth menyimpan identitas di `auth.users`. Trigger membuat data profil di `public.profiles`.

### Skrip database

| Skrip | Isi | Proyek saat ini |
| --- | --- | --- |
| [`setup/oauth_profiles.sql`](supabase/setup/oauth_profiles.sql) | Tabel `profiles`, RLS, trigger profil | Sudah dijalankan |
| [`setup/delete_account.sql`](supabase/setup/delete_account.sql) | Fungsi `delete_own_account` untuk menghapus akun sendiri | Sudah dijalankan 15 Desember 2026 |
| [`migrations/…0001_holiday_auth_schema.sql`](supabase/migrations/20261214000001_holiday_auth_schema.sql) | Skema lengkap untuk proyek kosong | Jangan dijalankan |

Migrasi lengkap bertabrakan dengan skema yang sudah aktif. Skrip itu membuka kembali izin tulis pada seluruh kolom `profiles`, termasuk `role`, dan mengganti trigger profil dengan versi yang tidak menyimpan foto Google.

Supabase hanya menyimpan akun: identitas login, nama, email, nomor HP dan alamat foto Google, di `auth.users` dan `public.profiles`. Pesanan, penumpang, ulasan dan foto profil yang diunggah tetap di HP.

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

## Build dan uji

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:assembleRelease
.\gradlew.bat :app:connectedDebugAndroidTest
```

Pada PC dengan RAM 8 GB, jalankan satu perintah dalam satu waktu. Kompilasi debug dan release bersamaan pernah gagal dengan galat `Unresolved reference` yang hilang saat dijalankan berurutan.

APK tersedia di `app/build/outputs/apk/`. Untuk mengukur kelancaran scroll gunakan build release pada perangkat fisik. Gulir Beranda beberapa kali, lalu jalankan `adb shell dumpsys gfxinfo com.holiday.travel` dan lihat baris `Janky frames`. Angka dari emulator di PC ini tidak mewakili HP. Konfigurasi release proyek ini masih memakai tanda tangan debug untuk uji lokal. Ganti dengan kunci distribusi sebelum publikasi.

## Foto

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
