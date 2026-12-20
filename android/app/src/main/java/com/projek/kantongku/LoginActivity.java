package com.projek.kantongku;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import org.json.JSONException;
import org.json.JSONObject;

/** Layar 1 - Login (UC-02). Tekan lama logo untuk mengubah alamat server. */
public class LoginActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!Sesi.token(this).isEmpty()) {
            buka(MainActivity.class);
            finish();
            return;
        }
        setContentView(R.layout.activity_login);
        pasangLihatSandi(R.id.btnLihat, R.id.sandi);
        klik(R.id.keDaftar, () -> buka(RegisterActivity.class));
        klik(R.id.btnMasuk, this::masuk);
        findViewById(R.id.logo).setOnLongClickListener(v -> { aturServer(); return true; });
    }

    private void masuk() {
        String email = isi(R.id.email);
        String sandi = ((EditText) findViewById(R.id.sandi)).getText().toString();
        if (email.isEmpty() || sandi.isEmpty()) { pesan("Isi email dan kata sandi."); return; }
        try {
            JSONObject o = new JSONObject().put("email", email).put("password", sandi);
            Api.post(this, "login.php", o, findViewById(R.id.btnMasuk), (data, p) -> masukAplikasi(data));
        } catch (JSONException e) { pesan(e.getMessage()); }
    }

    private void aturServer() {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setText(Sesi.server(this));
        new AlertDialog.Builder(this).setTitle("Alamat API server").setView(e)
                .setPositiveButton("Simpan", (d, w) -> Sesi.simpanServer(this, e.getText().toString()))
                .setNeutralButton("Bawaan", (d, w) -> Sesi.simpanServer(this, ""))
                .setNegativeButton("Batal", null).show();
    }
}
