// Pengaturan browser asesmen. Ubah alamat sesuai tempat aplikasi dipasang.
window.UJIAN = {
  sekolah: 'SMP NEGERI 1 KALIWEDI',
  alamat: 'Jl. Raya Ki Gesang Prajawinangun Kulon - Kaliwedi',
  // Logo sekolah (berkas logo.png di folder ini).
  logo: 'logo.png',
  // Alamat Cloudflare Worker absensi (tanpa garis miring di akhir). Data siswa dicari satu per satu
  // lewat worker, jadi berkas siswa.csv tidak perlu dipublikasikan.
  apiUrl: 'https://GANTI-DENGAN-ALAMAT-WORKER.workers.dev',
  // Cadangan tanpa worker: baca berkas siswa.csv langsung. Hanya dipakai bila apiUrl dikosongkan.
  // siswaUrl: '../data/siswa.csv',
  // Jadwal dari aplikasi proktor asesmen (repositori publik).
  jadwalUrl: 'https://nexalone.github.io/proktor-asesmen/data/jadwal-ujian.json',
  // Tombol Selesai aktif saat sisa waktu tinggal sekian menit.
  selesaiMenit: 30
};
