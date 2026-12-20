package com.projek.kantongku;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.time.LocalDate;

/** Induk semua layar. */
public abstract class BaseActivity extends Activity {
    /** Lebar rancangan mockup (dp). Semua HP diskalakan ke lebar ini agar proporsinya sama. */
    private static final float LEBAR_MOCKUP = 390f;

    @Override
    protected void attachBaseContext(Context base) {
        DisplayMetrics m = base.getResources().getDisplayMetrics();
        Configuration c = new Configuration(base.getResources().getConfiguration());
        c.densityDpi = Math.round(Math.min(m.widthPixels, m.heightPixels) * 160f / LEBAR_MOCKUP);
        c.fontScale = 1f;
        super.attachBaseContext(base.createConfigurationContext(c));
    }

    private ProgressBar barMuat;
    private int sibukMuat = 0;

    /** Pasang garis loading tipis di bagian atas setiap layar. */
    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        ViewGroup isi = findViewById(android.R.id.content);
        barMuat = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        barMuat.setIndeterminate(true);
        barMuat.setIndeterminateTintList(ColorStateList.valueOf(getColor(R.color.biru)));
        barMuat.setVisibility(View.GONE);
        isi.addView(barMuat, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4), Gravity.TOP));
    }

    void mulaiMuat() {
        sibukMuat++;
        if (barMuat != null) barMuat.setVisibility(View.VISIBLE);
    }

    void selesaiMuat() {
        if (sibukMuat > 0) sibukMuat--;
        if (sibukMuat == 0 && barMuat != null) barMuat.setVisibility(View.GONE);
    }

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    void pesan(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    String isi(int id) { return ((TextView) findViewById(id)).getText().toString().trim(); }

    void teks(int id, String s) { ((TextView) findViewById(id)).setText(s); }

    void klik(int id, Runnable aksi) { findViewById(id).setOnClickListener(v -> aksi.run()); }

    void tombolKembali() { klik(R.id.btnKembali, this::finish); }

    void buka(Class<?> layar) { startActivity(new Intent(this, layar)); }

    /** Hapus sesi dan kembali ke layar login. */
    void keluar() {
        Sesi.hapus(this);
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    /** Setelah login/daftar berhasil. */
    void masukAplikasi(JSONObject data) {
        Sesi.simpanToken(this, data.optString("token"));
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }

    static void warnaiTitik(View titik, String warna) {
        titik.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor(warna)));
    }

    /** Tombol "Lihat" pada isian kata sandi. */
    void pasangLihatSandi(int idTombol, int... idIsian) {
        TextView t = findViewById(idTombol);
        t.setOnClickListener(v -> {
            boolean tampil = t.getText().toString().equals("Lihat");
            for (int id : idIsian) {
                EditText e = findViewById(id);
                int jenis = android.text.InputType.TYPE_CLASS_TEXT | (tampil
                        ? android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        : android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                android.graphics.Typeface huruf = e.getTypeface();
                e.setInputType(jenis);
                e.setTypeface(huruf);
                e.setSelection(e.length());
            }
            t.setText(tampil ? "Tutup" : "Lihat");
        });
    }

    /** Isian uang otomatis berformat "Rp 25.000". */
    void pasangRupiah(EditText e, Runnable berubah) {
        e.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789Rp ."));
        e.setRawInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        e.addTextChangedListener(new TextWatcher() {
            private boolean sibuk;
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                if (sibuk) return;
                sibuk = true;
                long n = Format.angka(s.toString());
                s.replace(0, s.length(), n == 0 ? "" : Format.rupiah(n));
                sibuk = false;
                berubah.run();
            }
        });
    }

    /** Isian tanggal: nilai asli (yyyy-MM-dd) disimpan di tag. */
    void pasangTanggal(TextView t) {
        aturTanggal(t, LocalDate.now());
        t.setOnClickListener(v -> {
            LocalDate d = LocalDate.parse((String) t.getTag());
            new DatePickerDialog(this, (p, y, m, h) -> aturTanggal(t, LocalDate.of(y, m + 1, h)),
                    d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth()).show();
        });
    }

    private void aturTanggal(TextView t, LocalDate d) {
        t.setTag(d.toString());
        t.setText(Format.tanggalPendek(d));
    }

    interface Terpilih { void pilih(int posisi); }

    /** Daftar pilihan (kantong / kategori). */
    void pilihDari(String judul, JSONArray data, Terpilih hasil) {
        if (data == null || data.length() == 0) { pesan("Data belum tersedia."); return; }
        String[] nama = new String[data.length()];
        for (int i = 0; i < nama.length; i++) nama[i] = data.optJSONObject(i).optString("nama");
        new AlertDialog.Builder(this).setTitle(judul)
                .setItems(nama, (d, i) -> hasil.pilih(i)).show();
    }

    /** Tampilkan nama kantong beserta titik warnanya pada kotak pilihan. */
    void tampilKantong(int id, JSONObject k) {
        TextView t = findViewById(id);
        GradientDrawable titik = new GradientDrawable();
        titik.setShape(GradientDrawable.OVAL);
        titik.setColor(Color.parseColor(k.optString("warna")));
        titik.setSize(dp(12), dp(12));
        Drawable bawah = getDrawable(R.drawable.ic_bawah);
        t.setCompoundDrawablesRelativeWithIntrinsicBounds(titik, null, bawah, null);
        t.setText(k.optString("nama"));
    }
}
