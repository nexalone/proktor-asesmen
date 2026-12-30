// Service worker sederhana: agar aplikasi bisa dipasang. Selalu ambil dari jaringan lebih dulu,
// berkas cadangan hanya dipakai saat offline. Permintaan ke Worker/API tidak pernah disimpan.
var NAMA = 'proktor-v1';
self.addEventListener('install', function (e) { self.skipWaiting(); });
self.addEventListener('activate', function (e) {
  e.waitUntil(caches.keys().then(function (ks) {
    return Promise.all(ks.filter(function (k) { return k.indexOf('proktor') === 0 && k !== NAMA; }).map(function (k) { return caches.delete(k); }));
  }).then(function () { return self.clients.claim(); }));
});
self.addEventListener('fetch', function (e) {
  var r = e.request, u = new URL(r.url);
  if (r.method !== 'GET' || u.origin !== location.origin) return;
  if (u.pathname.indexOf('/data/') >= 0 || u.pathname.indexOf('config.js') >= 0 || u.pathname.indexOf('/api/') >= 0) return;
  if (u.pathname.indexOf('/ujian/') >= 0) return;
  e.respondWith(fetch(r).then(function (res) {
    if (res && res.ok) { var c = res.clone(); caches.open(NAMA).then(function (ch) { ch.put(r, c); }); }
    return res;
  }).catch(function () { return caches.match(r).then(function (m) { return m || caches.match('./'); }); }));
});
