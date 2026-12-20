package com.projek.kantongku;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

/** Layar 4 - Catat gaji (UC-05 dan UC-06). */
public class GajiActivity extends BaseActivity {
    private final List<JSONObject> kantong = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_gaji);
        tombolKembali();
        pasangRupiah(findViewById(R.id.jumlah), this::hitung);
        pasangTanggal(findViewById(R.id.tanggal));
        klik(R.id.btnSimpan, this::simpan);
        Api.get(this, "kantong.php", (data, p) -> {
            JSONArray a = data.getJSONArray("kantong");
            for (int i = 0; i < a.length(); i++) {
                if (a.getJSONObject(i).getInt("persentase") > 0) kantong.add(a.getJSONObject(i));
            }
            hitung();
        });
    }

    /** Pratinjau pembagian; rumusnya sama dengan di server. */
    private void hitung() {
        long jumlah = Format.angka(isi(R.id.jumlah));
        long sisa = jumlah;
        LinearLayout daftar = findViewById(R.id.daftar);
        daftar.removeAllViews();
        for (int i = 0; i < kantong.size(); i++) {
            JSONObject k = kantong.get(i);
            long bagian = i == kantong.size() - 1 ? sisa : jumlah * k.optInt("persentase") / 100;
            sisa -= bagian;
            View v = getLayoutInflater().inflate(R.layout.baris_bagian, daftar, false);
            warnaiTitik(v.findViewById(R.id.titik), k.optString("warna"));
            ((TextView) v.findViewById(R.id.nama)).setText(k.optString("nama") + " " + k.optInt("persentase") + "%");
            ((TextView) v.findViewById(R.id.nilai)).setText(Format.ribuan(bagian));
            daftar.addView(v);
        }
        teks(R.id.total, Format.ribuan(jumlah));
    }

    private void simpan() {
        long jumlah = Format.angka(((EditText) findViewById(R.id.jumlah)).getText().toString());
        if (jumlah <= 0) { pesan("Isi jumlah gaji."); return; }
        try {
            JSONObject o = new JSONObject().put("jumlah", jumlah).put("sumber", "Gaji")
                    .put("tanggal", findViewById(R.id.tanggal).getTag());
            Api.post(this, "pemasukan.php", o, findViewById(R.id.btnSimpan), (data, p) -> { pesan(p); finish(); });
        } catch (JSONException e) { pesan(e.getMessage()); }
    }
}
