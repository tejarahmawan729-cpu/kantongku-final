package com.projek.kantongku;

import android.os.Bundle;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Layar 6 - Transfer antar kantong (UC-08). */
public class TransferActivity extends BaseActivity {
    private JSONArray daftar;
    private JSONObject dari, ke;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_transfer);
        tombolKembali();
        pasangRupiah(findViewById(R.id.jumlah), this::perbarui);
        pasangTanggal(findViewById(R.id.tanggal));
        klik(R.id.dari, () -> pilihDari("Dari kantong", daftar, i -> { dari = daftar.optJSONObject(i); perbarui(); }));
        klik(R.id.ke, () -> pilihDari("Ke kantong", daftar, i -> { ke = daftar.optJSONObject(i); perbarui(); }));
        klik(R.id.btnTukar, () -> { JSONObject t = dari; dari = ke; ke = t; perbarui(); });
        klik(R.id.btnTransfer, this::simpan);
        Api.get(this, "kantong.php", (data, p) -> {
            daftar = data.getJSONArray("kantong");
            dari = daftar.optJSONObject(0);
            ke = daftar.optJSONObject(1);
            perbarui();
        });
    }

    private void perbarui() {
        long n = Format.angka(isi(R.id.jumlah));
        if (dari != null) {
            tampilKantong(R.id.dari, dari);
            teks(R.id.sisa, "Sisa saldo: " + Format.rupiah(dari.optLong("saldo")));
            long hasil = dari.optLong("saldo") - n;
            teks(R.id.infoDari, hasil < 0 ? "Saldo " + dari.optString("nama") + " tidak cukup"
                    : "Sisa " + dari.optString("nama") + ": " + Format.rupiah(hasil));
        }
        if (ke != null) {
            tampilKantong(R.id.ke, ke);
            teks(R.id.infoKe, "Saldo " + ke.optString("nama") + ": " + Format.rupiah(ke.optLong("saldo") + n));
        }
    }

    private void simpan() {
        long n = Format.angka(isi(R.id.jumlah));
        if (dari == null || ke == null) { pesan("Perlu minimal dua kantong."); return; }
        if (n <= 0) { pesan("Isi jumlah transfer."); return; }
        if (dari.optInt("id") == ke.optInt("id")) { pesan("Kantong asal dan tujuan harus berbeda."); return; }
        if (n > dari.optLong("saldo")) { pesan("Saldo " + dari.optString("nama") + " tidak cukup."); return; }
        try {
            JSONObject o = new JSONObject().put("jumlah", n)
                    .put("dari_kantong_id", dari.getInt("id"))
                    .put("ke_kantong_id", ke.getInt("id"))
                    .put("tanggal", findViewById(R.id.tanggal).getTag());
            Api.post(this, "transfer.php", o, findViewById(R.id.btnTransfer), (data, p) -> { pesan(p); finish(); });
        } catch (JSONException e) { pesan(e.getMessage()); }
    }
}
