# Proktor Asesmen

Aplikasi pengawas ujian: jadwal, token masuk ujian, tautan soal, dan tautan hasil.
Aplikasi ini tidak memakai data siswa sama sekali, jadi aman di repositori publik.

## Memasang (sekali saja)

1. Di GitHub, buat repositori baru berstatus **Public**, misalnya `proktor-asesmen`.
2. Unggah semua berkas di paket ini ke repositori tersebut (Add file, Upload files).
3. Aktifkan GitHub Pages: Settings, Pages, Branch `main`, folder `/ (root)`, Save.
4. Buka alamat yang muncul, biasanya `https://NAMA-AKUN.github.io/proktor-asesmen/`.

## Memakai

- Atur jadwal, token, dan tautan di aplikasi.
- Agar jadwal sama di semua perangkat: tekan **Simpan jadwal**, unduh `jadwal-ujian.json`,
  lalu unggah ke folder `data` di repositori (menggantikan yang lama).
- Token ujian tidak ikut tersimpan di GitHub. Token dibuat dan dipegang di perangkat proktor.

## Catatan

- Karena repositori publik, tautan soal dan tautan hasil di `jadwal-ujian.json` bisa dibaca siapa saja.
  Jangan simpan tautan yang harus dirahasiakan sebelum ujian.
- Menu "Aplikasi lain" diatur di `config.js`.
