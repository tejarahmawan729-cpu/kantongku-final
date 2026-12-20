package com.projek.kantongku;

import android.os.Bundle;
import android.widget.EditText;
import org.json.JSONException;
import org.json.JSONObject;

/** Layar 2 - Registrasi (UC-01). */
public class RegisterActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_register);
        tombolKembali();
        klik(R.id.keMasuk, this::finish);
        pasangLihatSandi(R.id.btnLihat, R.id.sandi, R.id.ulangi);
        klik(R.id.btnDaftar, this::daftar);
    }

    private void daftar() {
        String nama = isi(R.id.nama);
        String email = isi(R.id.email);
        String sandi = ((EditText) findViewById(R.id.sandi)).getText().toString();
        String ulangi = ((EditText) findViewById(R.id.ulangi)).getText().toString();
        if (nama.isEmpty() || email.isEmpty()) { pesan("Isi nama dan email."); return; }
        if (sandi.length() < 8) { pesan("Kata sandi minimal 8 karakter."); return; }
        if (!sandi.equals(ulangi)) { pesan("Ulangan kata sandi tidak sama."); return; }
        try {
            JSONObject o = new JSONObject().put("nama", nama).put("email", email).put("password", sandi);
            Api.post(this, "register.php", o, findViewById(R.id.btnDaftar), (data, p) -> {
                pesan(p);
                masukAplikasi(data);
            });
        } catch (JSONException e) { pesan(e.getMessage()); }
    }
}
