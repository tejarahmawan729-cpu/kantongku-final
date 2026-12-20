package com.projek.kantongku;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.time.LocalDate;
import java.time.YearMonth;

/** Layar 3 (Beranda) dan Layar 7-9 (Riwayat) dengan navigasi bawah. */
public class MainActivity extends BaseActivity {
    private boolean diRiwayat = false;
    private int tab = 0;                       // 0 transaksi, 1 bulanan, 2 tahunan
    private String filter = "semua";
    private YearMonth bulan = YearMonth.now();
    private int tahun = LocalDate.now().getYear();
    private int permintaan = 0;                // untuk mengabaikan jawaban yang sudah usang
    private int halaman = 1;
    private String tanggalTerakhir = "";
    private String teksLaporan = "";          // isi laporan bulanan untuk dibagikan

    private final int[] idTab = {R.id.tabTransaksi, R.id.tabBulanan, R.id.tabTahunan};
    private final int[] idIsi = {R.id.isiTransaksi, R.id.isiBulanan, R.id.isiTahunan};
    private final int[] idFilter = {R.id.fSemua, R.id.fMasuk, R.id.fKeluar, R.id.fTransfer};
    private final String[] namaFilter = {"semua", "masuk", "keluar", "transfer"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (b != null) {
            diRiwayat = b.getBoolean("riwayat");
            tab = b.getInt("tab");
        }
        setContentView(R.layout.activity_main);
        ((ScrollTarik) findViewById(R.id.layarBeranda)).setPendengar(this::segarkan);
        ((ScrollTarik) findViewById(R.id.gulirRiwayat)).setPendengar(this::segarkan);
        klik(R.id.navKantong, () -> { diRiwayat = false; segarkan(); });
        klik(R.id.navRiwayat, () -> { diRiwayat = true; segarkan(); });
        klik(R.id.navTransfer, () -> buka(TransferActivity.class));
        klik(R.id.navCatat, this::menuCatat);
        klik(R.id.navAtur, this::menuAtur);
        for (int i = 0; i < idTab.length; i++) {
            final int n = i;
            klik(idTab[i], () -> { tab = n; segarkan(); });
        }
        for (int i = 0; i < idFilter.length; i++) {
            final int n = i;
            klik(idFilter[i], () -> { filter = namaFilter[n]; segarkan(); });
        }
        klik(R.id.blnMundur, () -> { bulan = bulan.minusMonths(1); segarkan(); });
        klik(R.id.blnMaju, () -> { bulan = bulan.plusMonths(1); segarkan(); });
        klik(R.id.thnMundur, () -> { tahun--; segarkan(); });
        klik(R.id.thnMaju, () -> { tahun++; segarkan(); });
        klik(R.id.btnBagikan, this::bagikanLaporan);
    }

    @Override
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        b.putBoolean("riwayat", diRiwayat);
        b.putInt("tab", tab);
    }

    @Override
    protected void onResume() {
        super.onResume();
        segarkan();
    }

    private void menuCatat() {
        new AlertDialog.Builder(this).setTitle("Catat")
                .setItems(new String[]{"Catat gaji", "Catat pengeluaran"}, (d, i) ->
                        buka(i == 0 ? GajiActivity.class : PengeluaranActivity.class)).show();
    }

    private void menuAtur() {
        new AlertDialog.Builder(this).setTitle("Atur")
                .setItems(new String[]{"Kelola kantong", "Kategori pengeluaran", "Ganti kata sandi",
                        "Hapus akun", "Keluar akun"}, (d, i) -> {
                    if (i == 0) buka(KantongActivity.class);
                    else if (i == 1) buka(KategoriActivity.class);
                    else if (i == 2) Akun.gantiSandi(this);
                    else if (i == 3) Akun.hapusAkun(this);
                    else keluar();
                }).show();
    }

    private void tandaiNav(int ikon, int tulisan, boolean aktif) {
        int warna = getColor(aktif ? R.color.biru : R.color.abu);
        ((ImageView) findViewById(ikon)).setImageTintList(ColorStateList.valueOf(warna));
        TextView t = findViewById(tulisan);
        t.setTextColor(warna);
        t.setTypeface(getResources().getFont(R.font.sans), aktif ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void segarkan() {
        permintaan++;
        tandaiNav(R.id.navKantongIkon, R.id.navKantongTeks, !diRiwayat);
        tandaiNav(R.id.navCatatIkon, R.id.navCatatTeks, false);
        tandaiNav(R.id.navTransferIkon, R.id.navTransferTeks, false);
        tandaiNav(R.id.navRiwayatIkon, R.id.navRiwayatTeks, diRiwayat);
        tandaiNav(R.id.navAturIkon, R.id.navAturTeks, false);
        findViewById(R.id.layarBeranda).setVisibility(diRiwayat ? View.GONE : View.VISIBLE);
        findViewById(R.id.layarRiwayat).setVisibility(diRiwayat ? View.VISIBLE : View.GONE);
        if (!diRiwayat) { muatBeranda(); return; }

        for (int i = 0; i < idTab.length; i++) {
            TextView t = findViewById(idTab[i]);
            t.setBackgroundResource(i == tab ? R.drawable.segmen_aktif : 0);
            t.setTextColor(getColor(i == tab ? R.color.teks : R.color.abu));
            t.setTypeface(getResources().getFont(R.font.sans), i == tab ? Typeface.BOLD : Typeface.NORMAL);
            findViewById(idIsi[i]).setVisibility(i == tab ? View.VISIBLE : View.GONE);
        }
        if (tab == 0) {
            for (int i = 0; i < idFilter.length; i++) {
                TextView t = findViewById(idFilter[i]);
                boolean aktif = namaFilter[i].equals(filter);
                t.setSelected(aktif);
                t.setTextColor(getColor(aktif ? R.color.biru : R.color.abu));
                t.setTypeface(getResources().getFont(R.font.sans), aktif ? Typeface.BOLD : Typeface.NORMAL);
            }
            halaman = 1;
            tanggalTerakhir = "";
            ((LinearLayout) findViewById(R.id.daftarRiwayat)).removeAllViews();
            muatRiwayat();
        } else if (tab == 1) {
            muatBulanan();
        } else {
            muatTahunan();
        }
    }

    // ---------- Beranda (UC-09) ----------
    private void muatBeranda() {
        final int no = permintaan;
        Api.get(this, "beranda.php", (data, p) -> {
            if (no != permintaan) return;
            teks(R.id.halo, "Halo, " + data.getString("nama").split(" ")[0]);
            teks(R.id.totalSaldo, Format.rupiah(data.getLong("total")));
            GridLayout grid = findViewById(R.id.grid);
            grid.removeAllViews();
            JSONArray k = data.getJSONArray("kantong");
            for (int i = 0; i < k.length(); i++) {
                JSONObject o = k.getJSONObject(i);
                View v = getLayoutInflater().inflate(R.layout.kartu_kantong, grid, false);
                warnaiTitik(v.findViewById(R.id.titik), o.getString("warna"));
                ((TextView) v.findViewById(R.id.nama)).setText(o.getString("nama"));
                ((TextView) v.findViewById(R.id.saldo)).setText(Format.ribuan(o.getLong("saldo")));
                long dasar = o.getLong("alokasi_terakhir");
                float porsi = dasar > 0 ? (float) o.getLong("saldo") / dasar : (o.getLong("saldo") > 0 ? 1 : 0);
                ((ProgresView) v.findViewById(R.id.progres)).atur(porsi, o.getString("warna"));
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                        GridLayout.spec(i / 2), GridLayout.spec(i % 2, 1, 1f));
                lp.width = 0;
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                lp.setMargins(dp(6), dp(12), dp(6), 0);
                grid.addView(v, lp);
            }
            LinearLayout daftar = findViewById(R.id.terakhir);
            daftar.removeAllViews();
            JSONArray t = data.getJSONArray("transaksi");
            for (int i = 0; i < t.length(); i++) tambahBaris(daftar, t.getJSONObject(i));
            if (t.length() == 0) daftar.addView(tulisanKosong("Belum ada transaksi."));
        });
    }

    private void tambahBaris(LinearLayout induk, JSONObject o) throws JSONException {
        View v = getLayoutInflater().inflate(R.layout.baris_transaksi, induk, false);
        String jenis = o.getString("jenis");
        long n = o.getLong("jumlah");
        ((TextView) v.findViewById(R.id.judul)).setText(o.getString("judul"));
        ((TextView) v.findViewById(R.id.ket)).setText(o.getString("keterangan"));
        TextView jumlah = v.findViewById(R.id.jumlah);
        String awalan = jenis.equals("masuk") ? "+" : jenis.equals("keluar") ? "-" : "";
        jumlah.setText(awalan + Format.ribuan(n));
        jumlah.setTextColor(getColor(jenis.equals("masuk") ? R.color.masuk
                : jenis.equals("keluar") ? R.color.keluar : R.color.teks));
        View titik = v.findViewById(R.id.titik);
        if (o.isNull("warna")) titik.setVisibility(View.GONE);
        else warnaiTitik(titik, o.getString("warna"));
        v.setOnClickListener(x -> menuTransaksi(o));
        induk.addView(v);
    }

    // ---------- Ubah / hapus transaksi ----------
    private void menuTransaksi(JSONObject o) {
        final boolean bisaUbah = o.optString("jenis").equals("keluar");
        final String[] pilihan = bisaUbah ? new String[]{"Ubah", "Hapus"} : new String[]{"Hapus"};
        new AlertDialog.Builder(this)
                .setTitle(o.optString("judul") + " · " + Format.rupiah(o.optLong("jumlah")))
                .setItems(pilihan, (d, i) -> {
                    if (pilihan[i].equals("Ubah")) dialogUbah(o); else konfirmasiHapus(o);
                }).show();
    }

    private void konfirmasiHapus(JSONObject o) {
        new AlertDialog.Builder(this).setTitle("Hapus transaksi?")
                .setMessage("Saldo kantong akan disesuaikan. Tindakan ini tidak bisa dibatalkan.")
                .setPositiveButton("Hapus", (d, w) -> {
                    try {
                        JSONObject b = new JSONObject().put("jenis", o.getString("jenis")).put("id", o.getInt("id"));
                        Api.post(this, "hapus_transaksi.php", b, null, (data, p) -> { pesan(p); segarkan(); });
                    } catch (JSONException e) { pesan(e.getMessage()); }
                })
                .setNegativeButton("Batal", null).show();
    }

    private void dialogUbah(JSONObject o) {
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setPadding(dp(20), dp(8), dp(20), 0);
        EditText jumlah = new EditText(this);
        jumlah.setHint("Jumlah");
        pasangRupiah(jumlah, () -> { });
        jumlah.setText(Format.rupiah(o.optLong("jumlah")));
        EditText catatan = new EditText(this);
        catatan.setSingleLine(true);
        catatan.setHint("Catatan (boleh kosong)");
        catatan.setText(o.optString("catatan", ""));
        kotak.addView(jumlah);
        kotak.addView(catatan);
        new AlertDialog.Builder(this).setTitle("Ubah pengeluaran").setView(kotak)
                .setPositiveButton("Simpan", (d, w) -> {
                    long n = Format.angka(jumlah.getText().toString());
                    if (n <= 0) { pesan("Jumlah harus lebih dari 0."); return; }
                    try {
                        JSONObject b = new JSONObject().put("id", o.getInt("id")).put("jumlah", n)
                                .put("catatan", catatan.getText().toString().trim());
                        Api.post(this, "ubah_pengeluaran.php", b, null, (data, p) -> { pesan(p); segarkan(); });
                    } catch (JSONException e) { pesan(e.getMessage()); }
                })
                .setNegativeButton("Batal", null).show();
    }

    private TextView tulisanKosong(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(getColor(R.color.abu));
        t.setPadding(0, dp(16), 0, dp(16));
        return t;
    }

    // ---------- Riwayat (UC-10) ----------
    private void muatRiwayat() {
        final int no = permintaan;
        Api.get(this, "riwayat.php?jenis=" + filter + "&halaman=" + halaman, (data, p) -> {
            if (no != permintaan) return;
            LinearLayout daftar = findViewById(R.id.daftarRiwayat);
            JSONArray t = data.getJSONArray("transaksi");
            for (int i = 0; i < t.length(); i++) {
                JSONObject o = t.getJSONObject(i);
                String tgl = o.getString("tanggal");
                if (!tgl.equals(tanggalTerakhir)) {
                    TextView h = tulisanKosong(Format.tanggalPanjang(tgl));
                    h.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 11.5f);
                    h.setTypeface(getResources().getFont(R.font.sans), Typeface.BOLD);
                    h.setPadding(0, dp(tanggalTerakhir.isEmpty() ? 22 : 30), 0, dp(4));
                    daftar.addView(h);
                    tanggalTerakhir = tgl;
                }
                tambahBaris(daftar, o);
            }
            if (daftar.getChildCount() == 0) daftar.addView(tulisanKosong("Belum ada transaksi."));
            if (data.getBoolean("ada_lagi")) {
                TextView lagi = tulisanKosong("Muat lagi");
                lagi.setTextColor(getColor(R.color.biru));
                lagi.setOnClickListener(v -> {
                    daftar.removeView(v);
                    halaman++;
                    muatRiwayat();
                });
                daftar.addView(lagi);
            }
        });
    }

    // ---------- Diagram bulanan (UC-11) ----------
    private void muatBulanan() {
        final int no = permintaan;
        teks(R.id.blnJudul, Format.BULAN[bulan.getMonthValue() - 1] + " " + bulan.getYear());
        LinearLayout legenda = findViewById(R.id.legendaBulan);
        DonatView donat = findViewById(R.id.donat);
        // Kosongkan dulu supaya data bulan lain tidak tertinggal.
        legenda.removeAllViews();
        ((LinearLayout) findViewById(R.id.legendaKategori)).removeAllViews();
        donat.atur(new long[0], new String[0], "0");
        teks(R.id.blnMasuk, "-");
        teks(R.id.blnKeluar, "-");
        teks(R.id.blnSelisih, "-");
        teksLaporan = "";
        Api.get(this, "laporan_bulanan.php?bulan=" + bulan.getMonthValue() + "&tahun=" + bulan.getYear(), (data, p) -> {
            if (no != permintaan) return;
            long masuk = data.getLong("masuk");
            long keluar = data.getLong("keluar");
            long selisih = data.getLong("selisih");
            teks(R.id.blnMasuk, Format.ribuan(masuk));
            teks(R.id.blnKeluar, Format.ribuan(keluar));
            teks(R.id.blnSelisih, (selisih < 0 ? "-" : "+") + Format.rupiah(Math.abs(selisih)));
            ((TextView) findViewById(R.id.blnSelisih))
                    .setTextColor(getColor(selisih < 0 ? R.color.keluar : R.color.masuk));
            StringBuilder lap = new StringBuilder();
            lap.append("Laporan Kantongku - ").append(Format.BULAN[bulan.getMonthValue() - 1])
                    .append(' ').append(bulan.getYear()).append("\n\n")
                    .append("Pemasukan  : ").append(Format.rupiah(masuk)).append('\n')
                    .append("Pengeluaran: ").append(Format.rupiah(keluar)).append('\n')
                    .append("Selisih    : ").append(selisih < 0 ? "-" : "").append(Format.rupiah(Math.abs(selisih)))
                    .append("\n\nPengeluaran per kantong\n");
            JSONArray k = data.getJSONArray("per_kantong");
            long[] nilai = new long[k.length()];
            String[] warna = new String[k.length()];
            for (int i = 0; i < k.length(); i++) {
                JSONObject o = k.getJSONObject(i);
                nilai[i] = o.getLong("jumlah");
                warna[i] = o.getString("warna");
                View v = getLayoutInflater().inflate(R.layout.baris_bagian, legenda, false);
                warnaiTitik(v.findViewById(R.id.titik), warna[i]);
                ((TextView) v.findViewById(R.id.nama)).setText(o.getString("nama"));
                ((TextView) v.findViewById(R.id.nilai)).setText(
                        Format.rupiah(nilai[i]) + " · " + o.getInt("persen") + "%");
                legenda.addView(v);
                lap.append("- ").append(o.getString("nama")).append(": ").append(Format.rupiah(nilai[i]))
                        .append(" (").append(o.getInt("persen")).append("%)\n");
            }
            donat.atur(nilai, warna, Format.juta(data.getLong("keluar")));
            LinearLayout kategori = findViewById(R.id.legendaKategori);
            JSONArray kt = data.getJSONArray("per_kategori");
            lap.append("\nPengeluaran per kategori\n");
            for (int i = 0; i < kt.length(); i++) {
                JSONObject o = kt.getJSONObject(i);
                View v = getLayoutInflater().inflate(R.layout.baris_bagian, kategori, false);
                v.findViewById(R.id.titik).setVisibility(View.GONE);
                ((TextView) v.findViewById(R.id.nama)).setText(o.getString("nama"));
                ((TextView) v.findViewById(R.id.nilai)).setText(
                        Format.rupiah(o.getLong("jumlah")) + " · " + o.getInt("persen") + "%");
                kategori.addView(v);
                lap.append("- ").append(o.getString("nama")).append(": ").append(Format.rupiah(o.getLong("jumlah")))
                        .append(" (").append(o.getInt("persen")).append("%)\n");
            }
            if (kt.length() == 0) {
                kategori.addView(tulisanKosong("Belum ada pengeluaran."));
                lap.append("- Belum ada pengeluaran\n");
            }
            teksLaporan = lap.toString();
        });
    }

    private void bagikanLaporan() {
        if (teksLaporan.isEmpty()) { pesan("Laporan belum dimuat. Coba lagi sebentar."); return; }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, "Laporan Kantongku");
        i.putExtra(Intent.EXTRA_TEXT, teksLaporan);
        startActivity(Intent.createChooser(i, "Bagikan laporan"));
    }

    // ---------- Diagram tahunan (UC-12) ----------
    private void muatTahunan() {
        final int no = permintaan;
        teks(R.id.thnJudul, String.valueOf(tahun));
        BatangView batang = findViewById(R.id.batang);
        PorsiView porsi = findViewById(R.id.porsi);
        batang.atur(new long[12], new long[12]);
        porsi.atur(new long[0], new String[0]);
        teks(R.id.thnMasuk, "-");
        teks(R.id.thnKeluar, "-");
        teks(R.id.porsiTeks, "");
        Api.get(this, "laporan_tahunan.php?tahun=" + tahun, (data, p) -> {
            if (no != permintaan) return;
            teks(R.id.thnMasuk, Format.juta(data.getLong("total_masuk")));
            teks(R.id.thnKeluar, Format.juta(data.getLong("total_keluar")));
            long[] masuk = new long[12], keluar = new long[12];
            JSONArray b = data.getJSONArray("per_bulan");
            for (int i = 0; i < b.length() && i < 12; i++) {
                masuk[i] = b.getJSONObject(i).getLong("masuk");
                keluar[i] = b.getJSONObject(i).getLong("keluar");
            }
            batang.atur(masuk, keluar);
            JSONArray k = data.getJSONArray("per_kantong");
            long[] nilai = new long[k.length()];
            String[] warna = new String[k.length()];
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < k.length(); i++) {
                JSONObject o = k.getJSONObject(i);
                nilai[i] = o.getLong("jumlah");
                warna[i] = o.getString("warna");
                if (i > 0) s.append(i % 2 == 0 ? "\n" : " · ");
                s.append(o.getString("nama")).append(' ').append(o.getInt("persen")).append('%');
            }
            porsi.atur(nilai, warna);
            teks(R.id.porsiTeks, s.toString());
        });
    }
}
