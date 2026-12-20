package com.projek.kantongku;

import android.os.Bundle;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Layar 5 - Catat pengeluaran (UC-07). */
public class PengeluaranActivity extends BaseActivity {
    private JSONArray daftarKantong, daftarKategori;
    private JSONObject kantong, kategori;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_pengeluaran);
        tombolKembali();
        pasangRupiah(findViewById(R.id.jumlah), () -> { });
        pasangTanggal(findViewById(R.id.tanggal));
        klik(R.id.kantong, () -> pilihDari("Ambil dari kantong", daftarKantong,
                i -> pilihKantong(daftarKantong.optJSONObject(i))));
        klik(R.id.kategori, () -> pilihDari("Kategori", daftarKategori,
                i -> pilihKategori(daftarKategori.optJSONObject(i))));
        klik(R.id.btnSimpan, this::simpan);
        Api.get(this, "kantong.php", (data, p) -> {
            daftarKantong = data.getJSONArray("kantong");
            if (daftarKantong.length() > 0) pilihKantong(daftarKantong.getJSONObject(0));
        });
        Api.get(this, "kategori.php", (data, p) -> {
            daftarKategori = data.getJSONArray("kategori");
            if (daftarKategori.length() > 0) pilihKategori(daftarKategori.getJSONObject(0));
        });
    }

    private void pilihKantong(JSONObject k) {
        kantong = k;
        tampilKantong(R.id.kantong, k);
        teks(R.id.sisa, "Sisa saldo: " + Format.rupiah(k.optLong("saldo")));
    }

    private void pilihKategori(JSONObject k) {
        kategori = k;
        teks(R.id.kategori, k.optString("nama"));
    }

    private void simpan() {
        long jumlah = Format.angka(isi(R.id.jumlah));
        if (jumlah <= 0) { pesan("Isi jumlah pengeluaran."); return; }
        if (kantong == null || kategori == null) { pesan("Pilih kantong dan kategori."); return; }
        if (jumlah > kantong.optLong("saldo")) {
            pesan("Saldo " + kantong.optString("nama") + " tidak cukup.");
            return;
        }
        try {
            JSONObject o = new JSONObject().put("jumlah", jumlah)
                    .put("kantong_id", kantong.getInt("id"))
                    .put("kategori_id", kategori.getInt("id"))
                    .put("tanggal", findViewById(R.id.tanggal).getTag())
                    .put("catatan", isi(R.id.catatan));
            Api.post(this, "pengeluaran.php", o, findViewById(R.id.btnSimpan), (data, p) -> { pesan(p); finish(); });
        } catch (JSONException e) { pesan(e.getMessage()); }
    }
}
