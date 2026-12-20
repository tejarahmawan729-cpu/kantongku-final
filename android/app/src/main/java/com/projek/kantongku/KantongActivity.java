package com.projek.kantongku;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Layar 10 - Kelola kantong (UC-03). Ketuk nama kantong untuk ubah nama atau hapus. */
public class KantongActivity extends BaseActivity {
    private static final String[] PALET = {"#1D9E75", "#B7791F", "#7F77DD", "#D85A30",
            "#2F80C2", "#C2457A", "#5E8C31", "#8C6D5A"};
    private final List<JSONObject> daftar = new ArrayList<>();
    private boolean termuat = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_kantong);
        tombolKembali();
        klik(R.id.btnTambah, this::tambah);
        klik(R.id.btnSimpan, this::simpan);
        Api.get(this, "kantong.php", (data, p) -> {
            JSONArray a = data.getJSONArray("kantong");
            for (int i = 0; i < a.length(); i++) daftar.add(a.getJSONObject(i));
            termuat = true;
            gambar();
        });
    }

    private void gambar() {
        LinearLayout induk = findViewById(R.id.daftar);
        induk.removeAllViews();
        for (JSONObject k : daftar) {
            View v = getLayoutInflater().inflate(R.layout.baris_kantong, induk, false);
            warnaiTitik(v.findViewById(R.id.titik), k.optString("warna"));
            TextView nama = v.findViewById(R.id.nama);
            nama.setText(k.optString("nama"));
            nama.setOnClickListener(x -> ubah(k));
            EditText persen = v.findViewById(R.id.persen);
            // Semua baris memakai id yang sama, jadi jangan dipulihkan otomatis oleh Android.
            persen.setSaveEnabled(false);
            persen.setText(k.optInt("persentase") + "%");
            persen.setOnFocusChangeListener((x, fokus) -> {
                persen.setText(fokus ? String.valueOf(k.optInt("persentase")) : k.optInt("persentase") + "%");
                if (fokus) persen.selectAll();
            });
            persen.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void afterTextChanged(Editable s) {
                    set(k, "persentase", (int) Math.min(Format.angka(s.toString()), 100));
                    hitung();
                }
            });
            induk.addView(v);
        }
        hitung();
    }

    private static void set(JSONObject o, String kunci, Object nilai) {
        try { o.put(kunci, nilai); } catch (JSONException e) { throw new IllegalStateException(e); }
    }

    private int total() {
        int t = 0;
        for (JSONObject k : daftar) t += k.optInt("persentase");
        return t;
    }

    private void hitung() {
        TextView t = findViewById(R.id.total);
        t.setText(total() + "%");
        t.setTextColor(getColor(total() == 100 ? R.color.masuk : R.color.keluar));
    }

    private EditText kotakNama(String awal) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint("Nama kantong");
        e.setText(awal);
        return e;
    }

    private void tambah() {
        if (!termuat) return;
        EditText e = kotakNama("");
        new AlertDialog.Builder(this).setTitle("Tambah kantong").setView(e)
                .setPositiveButton("Tambah", (d, w) -> {
                    String nama = e.getText().toString().trim();
                    if (nama.isEmpty()) { pesan("Nama kantong wajib diisi."); return; }
                    JSONObject k = new JSONObject();
                    set(k, "nama", nama);
                    set(k, "persentase", 0);
                    set(k, "warna", PALET[daftar.size() % PALET.length]);
                    daftar.add(k);
                    gambar();
                })
                .setNegativeButton("Batal", null).show();
    }

    private void ubah(JSONObject k) {
        EditText e = kotakNama(k.optString("nama"));
        new AlertDialog.Builder(this).setTitle("Ubah kantong").setView(e)
                .setPositiveButton("OK", (d, w) -> {
                    String nama = e.getText().toString().trim();
                    if (!nama.isEmpty()) { set(k, "nama", nama); gambar(); }
                })
                .setNeutralButton("Hapus", (d, w) -> { daftar.remove(k); gambar(); })
                .setNegativeButton("Batal", null).show();
    }

    private void simpan() {
        if (!termuat) return;
        if (total() != 100) { pesan("Total persentase harus 100%."); return; }
        JSONObject o = new JSONObject();
        set(o, "kantong", new JSONArray(daftar));
        Api.post(this, "kantong.php", o, findViewById(R.id.btnSimpan), (data, p) -> { pesan(p); finish(); });
    }
}
