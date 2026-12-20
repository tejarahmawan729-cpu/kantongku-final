<?php // UC-11 Diagram bulanan: ?bulan=11&tahun=2026
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
$bulan = bulat($_GET, 'bulan') ?: (int) date('n');
$tahun = bulat($_GET, 'tahun') ?: (int) date('Y');
if ($bulan < 1 || $bulan > 12 || $tahun < 2000 || $tahun > 2100) gagal('Bulan atau tahun tidak valid.');
$awal = sprintf('%04d-%02d-01', $tahun, $bulan);
$akhir = date('Y-m-t', strtotime($awal));

$masuk = (int) q('SELECT COALESCE(SUM(jumlah),0) FROM pemasukan
    WHERE pengguna_id = ? AND tanggal BETWEEN ? AND ?', [$uid, $awal, $akhir])->fetchColumn();
$rows = q('SELECT k.id, k.nama, k.warna, COALESCE(SUM(e.jumlah),0) AS jumlah
    FROM kantong k LEFT JOIN pengeluaran e ON e.kantong_id = k.id AND e.tanggal BETWEEN ? AND ?
    WHERE k.pengguna_id = ? GROUP BY k.id, k.nama, k.warna ORDER BY k.id', [$awal, $akhir, $uid])->fetchAll();
$keluar = array_sum(array_column($rows, 'jumlah'));
$kategori = q('SELECT c.nama, SUM(e.jumlah) AS jumlah
    FROM pengeluaran e JOIN kategori c ON c.id = e.kategori_id
    WHERE c.pengguna_id = ? AND e.tanggal BETWEEN ? AND ?
    GROUP BY c.id, c.nama ORDER BY jumlah DESC, c.nama', [$uid, $awal, $akhir])->fetchAll();
ok(['bulan' => $bulan, 'tahun' => $tahun, 'masuk' => $masuk, 'keluar' => $keluar,
    'selisih' => $masuk - $keluar,
    'per_kategori' => array_map(fn($r) => [
        'nama' => $r['nama'], 'jumlah' => (int) $r['jumlah'],
        'persen' => $keluar ? (int) round($r['jumlah'] * 100 / $keluar) : 0], $kategori),
    'per_kantong' => array_map(fn($r) => [
        'nama' => $r['nama'], 'warna' => $r['warna'], 'jumlah' => (int) $r['jumlah'],
        'persen' => $keluar ? (int) round($r['jumlah'] * 100 / $keluar) : 0], $rows)]);
