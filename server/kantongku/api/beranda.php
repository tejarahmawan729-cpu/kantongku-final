<?php // UC-09 Saldo tiap kantong + transaksi terakhir
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
$kantong = daftar_kantong($uid);
$nama = q('SELECT nama FROM pengguna WHERE id = ?', [$uid])->fetchColumn();
ok(['nama' => $nama, 'total' => array_sum(array_column($kantong, 'saldo')),
    'kantong' => $kantong, 'transaksi' => riwayat($uid, 'semua', 4)]);
