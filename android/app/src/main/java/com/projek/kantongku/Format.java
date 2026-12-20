package com.projek.kantongku;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Locale;

/** Format rupiah dan tanggal Indonesia. */
final class Format {
    static final String[] BULAN = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};

    static String ribuan(long n) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.US);
        s.setGroupingSeparator('.');
        return new DecimalFormat("#,###", s).format(n);
    }
    static String rupiah(long n) { return "Rp " + ribuan(n); }
    /** 1480000 menjadi "1,48 jt". */
    static String juta(long n) {
        if (n < 1000000) return ribuan(n);
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.US);
        s.setDecimalSeparator(',');
        s.setGroupingSeparator('.');
        return new DecimalFormat("#,##0.##", s).format(n / 1000000.0) + " jt";
    }
    /** Ambil angka saja, maksimal 12 digit. */
    static long angka(String s) {
        String d = s.replaceAll("[^0-9]", "");
        if (d.length() > 12) d = d.substring(0, 12);
        return d.isEmpty() ? 0 : Long.parseLong(d);
    }
    static String tanggalPendek(LocalDate d) {
        return d.getDayOfMonth() + " " + BULAN[d.getMonthValue() - 1].substring(0, 3) + " " + d.getYear();
    }
    static String tanggalPanjang(String iso) {
        LocalDate d = LocalDate.parse(iso);
        return d.getDayOfMonth() + " " + BULAN[d.getMonthValue() - 1] + " " + d.getYear();
    }
}
