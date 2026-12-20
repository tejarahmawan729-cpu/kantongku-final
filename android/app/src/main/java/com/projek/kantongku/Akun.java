package com.projek.kantongku;

import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import org.json.JSONException;
import org.json.JSONObject;

/** Dialog ganti kata sandi dan hapus akun. */
final class Akun {
    private Akun() { }

    private static EditText isianSandi(BaseActivity a, String petunjuk) {
        EditText e = new EditText(a);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        e.setHint(petunjuk);
        return e;
    }

    private static LinearLayout kotak(BaseActivity a, EditText... isian) {
        LinearLayout k = new LinearLayout(a);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(a.dp(20), a.dp(8), a.dp(20), 0);
        for (EditText e : isian) k.addView(e);
        return k;
    }

    static void gantiSandi(BaseActivity a) {
        EditText lama = isianSandi(a, "Kata sandi lama");
        EditText baru = isianSandi(a, "Kata sandi baru (minimal 8 karakter)");
        EditText ulang = isianSandi(a, "Ulangi kata sandi baru");
        new AlertDialog.Builder(a).setTitle("Ganti kata sandi").setView(kotak(a, lama, baru, ulang))
                .setPositiveButton("Simpan", (d, w) -> {
                    String sl = lama.getText().toString();
                    String sb = baru.getText().toString();
                    if (sl.isEmpty()) { a.pesan("Isi kata sandi lama."); return; }
                    if (sb.length() < 8) { a.pesan("Kata sandi baru minimal 8 karakter."); return; }
                    if (!sb.equals(ulang.getText().toString())) { a.pesan("Ulangi kata sandi tidak sama."); return; }
                    try {
                        JSONObject b = new JSONObject().put("sandi_lama", sl).put("sandi_baru", sb);
                        Api.post(a, "ganti_sandi.php", b, null, (data, p) -> {
                            Sesi.simpanToken(a, data.getString("token"));
                            a.pesan(p);
                        });
                    } catch (JSONException e) { a.pesan(e.getMessage()); }
                })
                .setNegativeButton("Batal", null).show();
    }

    static void hapusAkun(BaseActivity a) {
        EditText sandi = isianSandi(a, "Masukkan kata sandi");
        new AlertDialog.Builder(a).setTitle("Hapus akun?")
                .setMessage("Semua kantong dan transaksi Anda akan dihapus permanen dan tidak bisa dikembalikan.")
                .setView(kotak(a, sandi))
                .setPositiveButton("Hapus akun", (d, w) -> {
                    String s = sandi.getText().toString();
                    if (s.isEmpty()) { a.pesan("Masukkan kata sandi untuk melanjutkan."); return; }
                    try {
                        JSONObject b = new JSONObject().put("password", s);
                        Api.post(a, "hapus_akun.php", b, null, (data, p) -> {
                            a.pesan(p);
                            a.keluar();
                        });
                    } catch (JSONException e) { a.pesan(e.getMessage()); }
                })
                .setNegativeButton("Batal", null).show();
    }
}
