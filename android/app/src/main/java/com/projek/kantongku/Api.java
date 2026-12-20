package com.projek.kantongku;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Komunikasi JSON dengan API PHP. */
final class Api {
    interface Sukses { void terima(JSONObject data, String pesan) throws Exception; }

    private static final ExecutorService PEKERJA = Executors.newFixedThreadPool(3);
    private static final Handler UTAMA = new Handler(Looper.getMainLooper());

    static void get(BaseActivity a, String path, Sukses s) { kirim(a, path, null, null, s); }

    /** Tombol dinonaktifkan selama proses agar data tidak tersimpan dua kali. */
    static void post(BaseActivity a, String path, JSONObject body, View tombol, Sukses s) {
        kirim(a, path, body, tombol, s);
    }

    private static void kirim(BaseActivity a, String path, JSONObject body, View tombol, Sukses sukses) {
        String alamat = Sesi.server(a) + path;
        if (!aman(alamat)) {
            a.pesan("Alamat server di internet wajib memakai https://");
            return;
        }
        if (tombol != null) tombol.setEnabled(false);
        a.mulaiMuat();
        String token = Sesi.token(a);
        PEKERJA.execute(() -> {
            int kode = 0;
            JSONObject hasil = null;
            String galat = null;
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection) new URL(alamat).openConnection();
                c.setConnectTimeout(10000);
                c.setReadTimeout(15000);
                c.setRequestProperty("Accept", "application/json");
                if (!token.isEmpty()) c.setRequestProperty("X-Token", token);
                if (body != null) {
                    c.setRequestMethod("POST");
                    c.setDoOutput(true);
                    c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    try (OutputStream o = c.getOutputStream()) {
                        o.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    }
                }
                kode = c.getResponseCode();
                InputStream in = kode >= 400 ? c.getErrorStream() : c.getInputStream();
                String isi = baca(in);
                try {
                    hasil = new JSONObject(isi);
                } catch (org.json.JSONException e) {
                    galat = "Jawaban server bukan JSON (kode " + kode + "). Periksa alamat API.";
                }
            } catch (Exception e) {
                galat = "Tidak bisa terhubung ke server. Periksa koneksi internet Anda.";
            } finally {
                if (c != null) c.disconnect();
            }
            final int status = kode;
            final JSONObject json = hasil;
            final String masalah = galat;
            UTAMA.post(() -> {
                a.selesaiMuat();
                if (a.isFinishing() || a.isDestroyed()) return;
                if (tombol != null) tombol.setEnabled(true);
                if (json == null) { a.pesan(masalah); return; }
                if (status == 401 && !token.isEmpty()) {
                    a.pesan(json.optString("pesan"));
                    a.keluar();
                    return;
                }
                if (!json.optBoolean("sukses")) { a.pesan(json.optString("pesan")); return; }
                try {
                    JSONObject data = json.optJSONObject("data");
                    sukses.terima(data == null ? new JSONObject() : data, json.optString("pesan"));
                } catch (Exception e) {
                    a.pesan("Data dari server tidak sesuai.");
                }
            });
        });
    }

    /** HTTP biasa hanya boleh untuk jaringan lokal. Alamat publik wajib HTTPS agar sandi dan token tidak terkirim polos. */
    private static boolean aman(String alamat) {
        if (!alamat.startsWith("http://")) return true;
        String h = alamat.substring(7).split("[/:]")[0];
        return h.equals("localhost")
                || h.matches("10(\\.\\d{1,3}){3}")
                || h.matches("192\\.168(\\.\\d{1,3}){2}")
                || h.matches("172\\.(1[6-9]|2\\d|3[01])(\\.\\d{1,3}){2}");
    }

    private static String baca(InputStream in) throws IOException {
        if (in == null) return "";
        try (InputStream s = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] b = new byte[4096];
            for (int n; (n = s.read(b)) > 0; ) out.write(b, 0, n);
            return out.toString("UTF-8");
        }
    }
}
