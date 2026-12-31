package id.sch.smpn1kaliwedi.asesmen;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

/**
 * Ruang Asesmen: pembungkus (WebView) untuk browser asesmen dengan perlindungan:
 * anti screenshot/rekam layar (FLAG_SECURE), tanpa layar terbagi/melayang/PiP,
 * penyematan layar (lock task), selalu kembali ke depan, tombol keluar hanya lewat kode dari Proktor.
 */
public class MainActivity extends Activity {
    private static final int REQ_KAMERA = 11, REQ_FILE = 12;

    private final Handler h = new Handler(Looper.getMainLooper());
    private FrameLayout root;
    private WebView web;
    private LinearLayout cover;
    private TextView coverText;
    private Button keluarBtn;
    private ValueCallback<Uri[]> pilihFile;
    private PermissionRequest izinWeb;
    private boolean izinKeluar = false, dialogAktif = false, pickerAktif = false;
    /** true hanya selama siswa mengerjakan soal (setelah tautan soal dibuka). */
    private boolean proteksi = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        android.widget.Toast.makeText(this, "Ruang Asesmen v1.1", android.widget.Toast.LENGTH_LONG).show();
        // Anti screenshot, rekam layar, dan pratinjau di daftar aplikasi terbaru.
        // Anti screenshot/rekam layar baru dipasang saat ujian dimulai (lihat aturProteksi).
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#0A1A3F"));

        web = new WebView(this);
        web.setFilterTouchesWhenObscured(true); // abaikan sentuhan bila ada jendela lain menutupi
        web.setBackgroundColor(Color.parseColor("#0A1A3F"));
        web.addJavascriptInterface(new Jembatan(), "AsesmenNative");
        web.setOnLongClickListener(v -> true);
        web.setLongClickable(false);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setSupportMultipleWindows(false);
        s.setUserAgentString(s.getUserAgentString() + " RuangAsesmenApp/1.0");
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String sk = r.getUrl().getScheme();
                return !("https".equals(sk) || "http".equals(sk)); // hanya web; aplikasi lain tidak dibuka
            }

            @Override
            public void onPageStarted(WebView v, String url, android.graphics.Bitmap f) {
                // Halaman dimuat ulang: proteksi dilepas, halaman ujian akan memintanya lagi bila ujian masih berjalan.
                if (proteksi && url != null && url.startsWith(getString(R.string.url_app))) aturProteksi(false);
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {
                    v.loadData("<html><body style='background:#0A1A3F;color:#fff;font-family:sans-serif;text-align:center;padding:40px'>"
                            + "<h2>Tidak ada koneksi</h2><p>Periksa internet lalu coba lagi.</p>"
                            + "<p><a style='color:#8db0ff;font-size:20px' href='" + getString(R.string.url_app) + "'>Coba lagi</a></p></body></html>",
                            "text/html", "utf-8");
                }
            }

            @Override
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                v.loadUrl(getString(R.string.url_app));
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(final PermissionRequest req) {
                runOnUiThread(() -> {
                    if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        req.grant(req.getResources());
                    } else {
                        izinWeb = req;
                        requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_KAMERA);
                    }
                });
            }

            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (pilihFile != null) pilihFile.onReceiveValue(null);
                pilihFile = cb;
                try {
                    pickerAktif = true;
                    startActivityForResult(p.createIntent(), REQ_FILE);
                } catch (Exception e) {
                    pickerAktif = false;
                    pilihFile = null;
                    return false;
                }
                return true;
            }
        });
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Tombol Keluar milik aplikasi (kecil, pojok kiri bawah).
        keluarBtn = new Button(this);
        keluarBtn.setText("Keluar (v1.1)");
        keluarBtn.setAllCaps(false);
        keluarBtn.setTextSize(12);
        keluarBtn.setAlpha(0.8f);
        keluarBtn.setVisibility(View.GONE);
        keluarBtn.setOnClickListener(v -> klikKeluar());
        FrameLayout.LayoutParams kp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, 110, Gravity.BOTTOM | Gravity.START);
        kp.setMargins(16, 0, 0, 16);
        root.addView(keluarBtn, kp);

        // Penutup layar penuh saat aplikasi kehilangan fokus / mode terbagi / belum disematkan.
        cover = new LinearLayout(this);
        cover.setOrientation(LinearLayout.VERTICAL);
        cover.setGravity(Gravity.CENTER);
        cover.setBackgroundColor(Color.parseColor("#0A1A3F"));
        cover.setPadding(48, 48, 48, 48);
        cover.setClickable(true);
        coverText = new TextView(this);
        coverText.setTextColor(Color.WHITE);
        coverText.setTextSize(18);
        coverText.setGravity(Gravity.CENTER);
        cover.addView(coverText);
        Button lagi = new Button(this);
        lagi.setText("Kembali ke ujian");
        lagi.setOnClickListener(v -> { aktifkanPin(); cek(); });
        cover.addView(lagi);
        cover.setVisibility(View.GONE);
        root.addView(cover, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);
        sembunyikanBar();
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_KAMERA);
        web.loadUrl(getString(R.string.url_app));
    }

    /* ---------- penguncian ---------- */
    private void sembunyikanBar() {
        if (!proteksi) { getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE); return; }
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    private boolean tersemat() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        return am != null && am.getLockTaskModeState() != ActivityManager.LOCK_TASK_MODE_NONE;
    }

    private void aktifkanPin() {
        if (!proteksi) return;
        try { if (!tersemat()) startLockTask(); } catch (Exception ignore) { }
    }

    /** Hidupkan/matikan seluruh proteksi. Dipanggil dari halaman web lewat Jembatan. */
    private void aturProteksi(boolean hidup) {
        proteksi = hidup;
        if (hidup) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            keluarBtn.setVisibility(View.VISIBLE);
            sembunyikanBar();
            aktifkanPin();
            cek();
            h.postDelayed(this::cek, 1500);
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            keluarBtn.setVisibility(View.GONE);
            try { if (tersemat()) stopLockTask(); } catch (Exception ignore) { }
            cover.setVisibility(View.GONE);
            web.setVisibility(View.VISIBLE);
            sembunyikanBar();
        }
    }

    /** Dipanggil halaman web: AsesmenNative.mulai() saat soal dibuka, AsesmenNative.selesai() saat selesai/keluar. */
    private class Jembatan {
        @JavascriptInterface public void mulai() { runOnUiThread(() -> aturProteksi(true)); }
        @JavascriptInterface public void selesai() { runOnUiThread(() -> aturProteksi(false)); }
    }

    private void tutup(String pesan) {
        coverText.setText(pesan);
        cover.setVisibility(View.VISIBLE);
        web.setVisibility(View.INVISIBLE);
    }

    /** Periksa semua syarat; tampilkan penutup bila ada yang dilanggar. */
    private void cek() {
        if (izinKeluar) return;
        if (!proteksi) { cover.setVisibility(View.GONE); web.setVisibility(View.VISIBLE); return; }
        if (isInMultiWindowMode() || isInPictureInPictureMode()) {
            tutup("Layar terbagi, jendela melayang, dan PiP tidak diizinkan saat asesmen.\nTutup mode tersebut lalu ketuk Kembali ke ujian.");
        } else if (!dialogAktif && !pickerAktif && !hasWindowFocus()) {
            tutup("Aplikasi ujian harus berada di depan.\nKetuk Kembali ke ujian.");
            h.postDelayed(this::keDepan, 300);
        } else if (!tersemat() && !dialogAktif && !pickerAktif) {
            tutup("Penyematan layar belum aktif.\nAktifkan di Pengaturan > Keamanan > Penyematan layar, lalu ketuk Kembali ke ujian dan pilih Mulai.");
        } else {
            cover.setVisibility(View.GONE);
            web.setVisibility(View.VISIBLE);
        }
    }

    private void keDepan() {
        if (!proteksi || izinKeluar || hasWindowFocus()) return;
        try {
            ((ActivityManager) getSystemService(Context.ACTIVITY_SERVICE)).moveTaskToFront(getTaskId(), 0);
        } catch (Exception ignore) { }
    }

    @Override protected void onResume() {
        super.onResume();
        sembunyikanBar();
        web.onResume();
        aktifkanPin();
        cek();
        h.postDelayed(this::cek, 1500); // beri waktu dialog penyematan sistem
    }

    @Override protected void onPause() {
        super.onPause();
        web.onPause();
    }

    @Override protected void onStop() {
        super.onStop();
        if (proteksi && !izinKeluar && !dialogAktif && !pickerAktif) h.postDelayed(this::keDepanPaksa, 400);
    }

    private void keDepanPaksa() {
        if (!proteksi || izinKeluar || isFinishing()) return;
        try {
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception ignore) { }
    }

    @Override public void onWindowFocusChanged(boolean f) {
        super.onWindowFocusChanged(f);
        if (f) sembunyikanBar();
        cek();
    }

    @Override public void onMultiWindowModeChanged(boolean m) { super.onMultiWindowModeChanged(m); cek(); }
    @Override public void onPictureInPictureModeChanged(boolean m) { super.onPictureInPictureModeChanged(m); cek(); }
    @Override public void onBackPressed() {
        if (!proteksi) super.onBackPressed(); // tombol kembali hanya dikunci saat ujian
    }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); cek(); }

    /* ---------- tombol keluar ---------- */
    /** Setelah 30 menit sejak jadwal soal dimulai keluar langsung diizinkan; sebelum itu butuh kode proktor. */
    private void klikKeluar() {
        web.evaluateJavascript("(window.bolehKeluar?window.bolehKeluar():'tidak')", v -> {
            if (v != null && v.contains("ya")) keluarKeJadwal();
            else tanyaKode();
        });
    }

    private void keluarKeJadwal() {
        aturProteksi(false);
        web.evaluateJavascript("window.keluarUjian&&window.keluarUjian()", null);
    }

    private void tanyaKode() {
        final EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        et.setHint("Kode keluar 6 digit dari proktor");
        dialogAktif = true;
        new AlertDialog.Builder(this)
                .setTitle("Keluar dari ujian")
                .setMessage("Keluar tanpa kode baru bisa 30 menit setelah soal dimulai. Sebelum itu, minta kode keluar kepada proktor.")
                .setView(et)
                .setPositiveButton("Keluar", (d, w) -> periksaKode(et.getText().toString().trim()))
                .setNegativeButton("Batal", null)
                .setOnDismissListener(d -> { dialogAktif = false; sembunyikanBar(); cek(); })
                .show();
    }

    private void periksaKode(final String kode) {
        Toast.makeText(this, "Memeriksa kode...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            String pesan = "Kode salah.";
            boolean ok = false;
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(getString(R.string.url_api) + "/api/cekKeluar").openConnection();
                c.setRequestMethod("POST");
                c.setConnectTimeout(10000);
                c.setReadTimeout(10000);
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "text/plain");
                OutputStream os = c.getOutputStream();
                os.write(new JSONObject().put("kode", kode).toString().getBytes("UTF-8"));
                os.close();
                int st = c.getResponseCode();
                InputStream is = st >= 400 ? c.getErrorStream() : c.getInputStream();
                String body = is == null ? "" : new Scanner(is, "UTF-8").useDelimiter("\\A").next();
                if (st == 200) ok = true;
                else try { pesan = new JSONObject(body).optString("galat", pesan); } catch (Exception ignore) { }
            } catch (Exception e) {
                pesan = "Tidak bisa menghubungi server. Periksa internet.";
            }
            final boolean berhasil = ok;
            final String p = pesan;
            runOnUiThread(() -> {
                if (berhasil) {
                    // Kode benar: lepas proteksi dan kembali ke halaman jadwal + daftar nilai.
                    keluarKeJadwal();
                } else {
                    Toast.makeText(this, p, Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    /* ---------- hasil izin / pemilih file ---------- */
    @Override public void onRequestPermissionsResult(int rc, String[] p, int[] r) {
        super.onRequestPermissionsResult(rc, p, r);
        if (rc == REQ_KAMERA && izinWeb != null) {
            if (r.length > 0 && r[0] == PackageManager.PERMISSION_GRANTED) izinWeb.grant(izinWeb.getResources());
            else izinWeb.deny();
            izinWeb = null;
        }
        h.postDelayed(this::cek, 300);
    }

    @Override protected void onActivityResult(int rc, int res, Intent data) {
        super.onActivityResult(rc, res, data);
        if (rc == REQ_FILE) {
            pickerAktif = false;
            if (pilihFile != null) {
                pilihFile.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
                pilihFile = null;
            }
            cek();
        }
    }

    @Override protected void onDestroy() {
        h.removeCallbacksAndMessages(null);
        if (web != null) { root.removeView(web); web.destroy(); }
        super.onDestroy();
    }
}
