<?php // Pembuat file SQL: php buat_sql.php
$skema = <<<SQL
CREATE TABLE pengguna (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE kantong (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pengguna_id INT NOT NULL,
  nama VARCHAR(100) NOT NULL,
  persentase INT NOT NULL,
  warna VARCHAR(7) NOT NULL,
  FOREIGN KEY (pengguna_id) REFERENCES pengguna(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE kategori (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pengguna_id INT NOT NULL,
  nama VARCHAR(100) NOT NULL,
  ikon VARCHAR(50) NOT NULL,
  FOREIGN KEY (pengguna_id) REFERENCES pengguna(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE pemasukan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pengguna_id INT NOT NULL,
  sumber VARCHAR(100) NOT NULL,
  jumlah BIGINT NOT NULL,
  tanggal DATE NOT NULL,
  FOREIGN KEY (pengguna_id) REFERENCES pengguna(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE alokasi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pemasukan_id INT NOT NULL,
  kantong_id INT NOT NULL,
  jumlah BIGINT NOT NULL,
  FOREIGN KEY (pemasukan_id) REFERENCES pemasukan(id) ON DELETE CASCADE,
  FOREIGN KEY (kantong_id) REFERENCES kantong(id)
) ENGINE=InnoDB;

CREATE TABLE pengeluaran (
  id INT AUTO_INCREMENT PRIMARY KEY,
  kantong_id INT NOT NULL,
  kategori_id INT NOT NULL,
  jumlah BIGINT NOT NULL,
  tanggal DATE NOT NULL,
  catatan VARCHAR(255) NOT NULL DEFAULT '',
  FOREIGN KEY (kantong_id) REFERENCES kantong(id),
  FOREIGN KEY (kategori_id) REFERENCES kategori(id)
) ENGINE=InnoDB;

CREATE TABLE transfer (
  id INT AUTO_INCREMENT PRIMARY KEY,
  dari_kantong_id INT NOT NULL,
  ke_kantong_id INT NOT NULL,
  jumlah BIGINT NOT NULL,
  tanggal DATE NOT NULL,
  FOREIGN KEY (dari_kantong_id) REFERENCES kantong(id),
  FOREIGN KEY (ke_kantong_id) REFERENCES kantong(id)
) ENGINE=InnoDB;
SQL;

$d = [];
function ins(&$d, $t, $kolom, $baris) {
    $v = array_map(fn($b) => '(' . implode(',', array_map(
        fn($x) => is_int($x) ? $x : "'" . str_replace("'", "''", $x) . "'", $b)) . ')', $baris);
    $d[] = "INSERT INTO $t ($kolom) VALUES\n" . implode(",\n", $v) . ';';
}
$hash = password_hash('rahasia1', PASSWORD_DEFAULT);
ins($d, 'pengguna', 'id,nama,email,password_hash', [
    [1, 'Rina Putri', 'rina@email.com', $hash], [2, 'Rina Tahunan', 'tahunan@email.com', $hash]]);
$kantong = []; $kategori = [];
foreach ([1, 2] as $u) {
    $o = ($u - 1) * 10;
    foreach ([['Kebutuhan', 50, '#1D9E75'], ['Tagihan', 20, '#B7791F'], ['Keinginan', 20, '#7F77DD'], ['Investasi', 10, '#D85A30']] as $i => $k)
        $kantong[] = [$o + $i + 1, $u, ...$k];
    foreach (['Makanan', 'Transport', 'Listrik', 'Internet', 'Hiburan'] as $i => $n)
        $kategori[] = [$o + $i + 1, $u, $n, $n[0]];
}
ins($d, 'kantong', 'id,pengguna_id,nama,persentase,warna', $kantong);
ins($d, 'kategori', 'id,pengguna_id,nama,ikon', $kategori);

$masuk = []; $alok = []; $keluar = []; $pid = 0;
$gaji = function ($u, $tgl) use (&$masuk, &$alok, &$pid) {
    $pid++; $masuk[] = [$pid, $u, 'Gaji', 5000000, $tgl];
    foreach ([2500000, 1000000, 1000000, 500000] as $i => $j) $alok[] = [$pid, ($u - 1) * 10 + $i + 1, $j];
};
// November 2026, sama untuk kedua akun
$nov = function ($u) use (&$keluar, $gaji) {
    $o = ($u - 1) * 10;
    $gaji($u, '2026-11-25');
    foreach ([[3, 5, 205000, '15', 'Langganan musik dan game'], [1, 1, 450000, '21', 'Belanja bulanan'],
              [1, 2, 75000, '22', 'Isi bensin'], [2, 4, 300000, '23', 'Bayar internet'],
              [3, 5, 75000, '24', 'Nonton film'], [2, 3, 350000, '24', 'Listrik'],
              [1, 1, 25000, '25', 'Makan siang']] as [$k, $c, $j, $h, $n])
        $keluar[] = [$o + $k, $o + $c, $j, "2026-11-$h", $n];
};
// Akun 2: Januari-Oktober (untuk diagram tahunan, Layar 9)
$total = [3200000, 3500000, 2910000, 3600000, 3100000, 3710000, 3000000, 3400000, 3500000, 3900000];
$porsi = [1 => 11805000, 2 => 9940000, 3 => 8545000, 4 => 3530000];
$sisa = $porsi;
foreach ($total as $i => $t) {
    $b = sprintf('%02d', $i + 1);
    $gaji(2, "2026-$b-01");
    $s = $t;
    foreach ($porsi as $k => $p) {
        if ($i === 9) $j = $sisa[$k];
        else $j = $k === 4 ? $s : (int) (round($t * $p / array_sum($porsi) / 1000) * 1000);
        $s -= $j; $sisa[$k] -= $j;
        $kat = [1 => 11, 2 => 13, 3 => 15, 4 => 12][$k];
        $keluar[] = [10 + $k, $kat, $j, "2026-$b-20", 'Pengeluaran bulanan'];
    }
}
$nov(2); $nov(1);
ins($d, 'pemasukan', 'id,pengguna_id,sumber,jumlah,tanggal', $masuk);
ins($d, 'alokasi', 'pemasukan_id,kantong_id,jumlah', $alok);
ins($d, 'pengeluaran', 'kantong_id,kategori_id,jumlah,tanggal,catatan', $keluar);
$tf = [];
foreach ([1, 2] as $u) {
    $o = ($u - 1) * 10;
    $tf[] = [$o + 1, $o + 3, 100000, '2026-11-20'];
    $tf[] = [$o + 3, $o + 1, 100000, '2026-11-25'];
}
ins($d, 'transfer', 'dari_kantong_id,ke_kantong_id,jumlah,tanggal', $tf);

file_put_contents(__DIR__ . '/kantongku_xampp.sql',
    "-- Kantongku untuk XAMPP (database + data contoh). PERINGATAN: database 'kantongku' lama dihapus.\n"
  . "DROP DATABASE IF EXISTS kantongku;\nCREATE DATABASE kantongku CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;\nUSE kantongku;\nSET NAMES utf8mb4;\n\n"
  . $skema . "\n\n-- Data contoh (kata sandi: rahasia1)\n" . implode("\n\n", $d) . "\n");
file_put_contents(__DIR__ . '/kantongku_hosting.sql',
    "-- Kantongku untuk web hosting: pilih database di phpMyAdmin, lalu Import. Tanpa data contoh.\nSET NAMES utf8mb4;\n\n" . $skema . "\n");
