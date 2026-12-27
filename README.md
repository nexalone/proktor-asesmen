# Proktor Asesmen

Aplikasi pengawas ujian: jadwal, token masuk ujian, tautan soal, dan tautan hasil.
Aplikasi ini tidak memakai data siswa sama sekali, jadi aman di repositori publik.

## Memasang (sekali saja)

1. Di GitHub, buat repositori baru berstatus **Public**, misalnya `proktor-asesmen`.
2. Unggah semua berkas di paket ini ke repositori tersebut (Add file, Upload files).
3. Aktifkan GitHub Pages: Settings, Pages, Branch `main`, folder `/ (root)`, Save.
4. Buka alamat yang muncul, biasanya `https://NAMA-AKUN.github.io/proktor-asesmen/`.

## Memakai

1. Atur jadwal, token, dan tautan di aplikasi.
2. Agar siswa melihat jadwal di browser asesmen: tekan **Simpan jadwal**, unduh `jadwal-ujian.json`,
   lalu unggah ke folder `data` di repositori (menggantikan yang lama).
3. Ulangi langkah 2 setiap kali jadwal, token, atau tautan soal berubah.
   Aplikasi akan memberi tahu bila jadwal di GitHub belum sama dengan jadwal di perangkat Anda.

## Yang perlu diketahui

- **Aplikasi ini dipegang dari satu perangkat.** Jadwal, token, dan tautan soal tersimpan di peramban perangkat proktor.
  Gunakan **Cadangan perangkat ini** (di jendela Simpan jadwal) agar data bisa dipulihkan bila peramban dibersihkan atau perangkat diganti.
- **Tautan soal terkunci dengan token.** Di `jadwal-ujian.json`, tautan soal disimpan terenkripsi dan hanya terbuka dengan token yang benar
  di browser asesmen. Token sendiri tidak pernah disimpan di GitHub.
- Tautan hasil di `jadwal-ujian.json` tidak dikunci. Karena repositori publik, siapa pun bisa membacanya.
- Menu "Aplikasi lain" di bagian atas diatur di `config.js`. Isi dengan alamat Buku Kerja Guru dan Browser Asesmen.

## Kirim otomatis jadwal ke GitHub (opsional)

Proktor mengirim jadwal ke Worker `ujian` (terpisah dari Worker absensi), dan Worker yang menulis
`data/jadwal-ujian.json` ke repositori ini. Pengaturan Cloudflare ada di `PANDUAN-WORKER-UJIAN.md` pada paket browser asesmen.

Di proktor: tekan **Simpan jadwal**, isi bagian **Kirim otomatis ke GitHub** (alamat Worker dan kunci proktor), centang kirim otomatis,
lalu **Simpan dan kirim sekarang**. Aktifkan hanya di satu perangkat proktor. Cara unduh dan unggah manual tetap tersedia.
