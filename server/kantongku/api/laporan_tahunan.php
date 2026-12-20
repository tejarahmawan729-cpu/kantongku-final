<?php // UC-12 Diagram tahunan: ?tahun=2026
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
$tahun = bulat($_GET, 'tahun') ?: (int) date('Y');
if ($tahun < 2000 || $tahun > 2100) gagal('Tahun tidak valid.');
$rentang = ["$tahun-01-01", "$tahun-12-31"];

$bulan = [];
for ($i = 1; $i <= 12; $i++) $bulan[$i] = ['bulan' => $i, 'masuk' => 0, 'keluar' => 0];
$sql = [
    'masuk' => 'SELECT SUBSTR(tanggal,6,2) AS b, SUM(jumlah) AS j FROM pemasukan
        WHERE pengguna_id = ? AND tanggal BETWEEN ? AND ? GROUP BY SUBSTR(tanggal,6,2)',
    'keluar' => 'SELECT SUBSTR(e.tanggal,6,2) AS b, SUM(e.jumlah) AS j FROM pengeluaran e
        JOIN kantong k ON k.id = e.kantong_id
        WHERE k.pengguna_id = ? AND e.tanggal BETWEEN ? AND ? GROUP BY SUBSTR(e.tanggal,6,2)',
];
foreach ($sql as $jenis => $s) {
    foreach (q($s, [$uid, ...$rentang]) as $r) $bulan[(int) $r['b']][$jenis] = (int) $r['j'];
}
$rows = q('SELECT k.id, k.nama, k.warna, COALESCE(SUM(e.jumlah),0) AS jumlah
    FROM kantong k LEFT JOIN pengeluaran e ON e.kantong_id = k.id AND e.tanggal BETWEEN ? AND ?
    WHERE k.pengguna_id = ? GROUP BY k.id, k.nama, k.warna ORDER BY k.id', [...$rentang, $uid])->fetchAll();
$keluar = array_sum(array_column($bulan, 'keluar'));
ok(['tahun' => $tahun, 'total_masuk' => array_sum(array_column($bulan, 'masuk')), 'total_keluar' => $keluar,
    'per_bulan' => array_values($bulan),
    'per_kantong' => array_map(fn($r) => [
        'nama' => $r['nama'], 'warna' => $r['warna'], 'jumlah' => (int) $r['jumlah'],
        'persen' => $keluar ? (int) round($r['jumlah'] * 100 / $keluar) : 0], $rows)]);
