<?php // UC-10 Riwayat transaksi: ?jenis=semua|masuk|keluar|transfer&halaman=1
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
$jenis = is_string($_GET['jenis'] ?? null) ? $_GET['jenis'] : 'semua';
$hal = max(1, bulat($_GET, 'halaman'));
$rows = riwayat($uid, $jenis, 51, ($hal - 1) * 50);
ok(['transaksi' => array_slice($rows, 0, 50), 'halaman' => $hal, 'ada_lagi' => count($rows) > 50]);
