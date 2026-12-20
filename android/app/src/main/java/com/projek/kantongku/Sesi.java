package com.projek.kantongku;

import android.content.Context;
import android.content.SharedPreferences;

/** Menyimpan token login dan alamat server. */
final class Sesi {
    private static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences("kantongku", Context.MODE_PRIVATE);
    }
    static String token(Context c) { return p(c).getString("token", ""); }
    static void simpanToken(Context c, String t) { p(c).edit().putString("token", t).apply(); }
    static void hapus(Context c) { p(c).edit().remove("token").apply(); }
    static String server(Context c) { return p(c).getString("server", BuildConfig.BASE_URL); }
    static void simpanServer(Context c, String url) {
        url = url.trim();
        if (url.isEmpty()) { p(c).edit().remove("server").apply(); return; }
        if (!url.endsWith("/")) url += "/";
        p(c).edit().putString("server", url).apply();
    }
}
