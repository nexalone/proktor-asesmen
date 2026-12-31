# Ruang Asesmen (Android)

Pembungkus aplikasi Android untuk browser asesmen SMP Negeri 1 Kaliwedi.

## Membuat APK (tanpa Android Studio)
1. Di GitHub buat repositori baru (boleh privat), misalnya `ruang-asesmen-apk`.
2. Unggah SEMUA isi folder ini (termasuk folder `.github` dan `app`).
3. Buka tab **Actions** > **Bangun APK** > **Run workflow**. Tunggu sekitar 3-6 menit sampai centang hijau.
4. Buka proses yang selesai, bagian **Artifacts**, unduh **Ruang-Asesmen-apk** (berkas zip berisi `app-debug.apk`).
5. Pasang `app-debug.apk` di HP siswa (izinkan "pasang dari sumber tidak dikenal").

Alamat aplikasi dan Worker ada di `app/src/main/res/values/config.xml`.

## Perlindungan
- Semua proteksi hanya aktif setelah siswa membuka tautan soal. Halaman login, jadwal, dan nilai bebas. Tombol Selesai dan Keluar (dengan kode proktor) mengembalikan siswa ke halaman jadwal dan nilai, proteksi dilepas.
- Anti screenshot dan rekam layar (FLAG_SECURE), pratinjau aplikasi terbaru juga kosong.
- Tanpa layar terbagi, jendela melayang, dan PiP; sentuhan diabaikan bila ada jendela lain menutupi.
- Penyematan layar (screen pinning); aplikasi menutup layar dan kembali ke depan bila kehilangan fokus.
- Tombol Kembali dinonaktifkan; satu-satunya jalan keluar adalah tombol Keluar di aplikasi dengan **kode dari Proktor**.

## Kode keluar
Proktor > tab **Token** > kotak "Kode keluar aplikasi ujian". Berganti tiap menit selama 30 menit pertama setelah jadwal mulai, lalu tetap.
Worker `ujian` harus sudah diperbarui (aksi `kodeKeluar` dan `cekKeluar`).

## Pemasangan pertama di HP siswa
1. Buka aplikasi, izinkan kamera.
2. Saat muncul dialog penyematan layar, pilih **Mulai**. Bila tidak muncul, aktifkan dulu di Pengaturan > Keamanan > Penyematan layar.

## Batasan Android
Tanpa mode kiosk resmi (Device Owner), siswa yang tahu caranya dapat keluar dari penyematan layar (tahan tombol Kembali + Terbaru). Aplikasi akan menutup layar dan mencoba kembali ke depan, tetapi tidak bisa mencegah sepenuhnya. Untuk kunci mutlak, HP perlu disiapkan sebagai Device Owner lewat komputer (perintah adb); bisa saya tambahkan.
