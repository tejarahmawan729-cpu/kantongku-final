package com.projek.kantongku;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Layar 11 - Kelola kategori (UC-04). */
public class KategoriActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_kategori);
        tombolKembali();
        klik(R.id.btnTambah, () -> dialog(null));
        Api.get(this, "kategori.php", (data, p) -> gambar(data.getJSONArray("kategori")));
    }

    private void gambar(JSONArray a) throws JSONException {
        LinearLayout induk = findViewById(R.id.daftar);
        induk.removeAllViews();
        for (int i = 0; i < a.length(); i++) {
            JSONObject k = a.getJSONObject(i);
            View v = getLayoutInflater().inflate(R.layout.baris_kategori, induk, false);
            ((TextView) v.findViewById(R.id.ikon)).setText(k.getString("ikon"));
            ((TextView) v.findViewById(R.id.nama)).setText(k.getString("nama"));
            v.findViewById(R.id.ubah).setOnClickListener(x -> dialog(k));
            induk.addView(v);
        }
    }

    private void dialog(JSONObject k) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint("Nama kategori");
        if (k != null) e.setText(k.optString("nama"));
        AlertDialog.Builder d = new AlertDialog.Builder(this)
                .setTitle(k == null ? "Tambah kategori" : "Ubah kategori").setView(e)
                .setPositiveButton("Simpan", (x, w) ->
                        kirim(k == null ? "tambah" : "ubah", k, e.getText().toString().trim()))
                .setNegativeButton("Batal", null);
        if (k != null) d.setNeutralButton("Hapus", (x, w) -> kirim("hapus", k, ""));
        d.show();
    }

    private void kirim(String aksi, JSONObject k, String nama) {
        if (!aksi.equals("hapus") && nama.isEmpty()) { pesan("Nama kategori wajib diisi."); return; }
        try {
            JSONObject o = new JSONObject().put("aksi", aksi).put("nama", nama);
            if (k != null) o.put("id", k.getInt("id"));
            Api.post(this, "kategori.php", o, findViewById(R.id.btnTambah), (data, p) -> {
                pesan(p);
                gambar(data.getJSONArray("kategori"));
            });
        } catch (JSONException e) { pesan(e.getMessage()); }
    }
}
