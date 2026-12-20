<?php // UC-08 Transfer antar kantong (ditolak bila saldo asal kurang)
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
wajib_post();
$d = input();
$jumlah = uang($d);
$tgl = tanggal($d);
$dari = bulat($d, 'dari_kantong_id');
$ke = bulat($d, 'ke_kantong_id');
if ($dari === $ke) gagal('Kantong asal dan tujuan harus berbeda.');

db()->beginTransaction();
kunci_kantong($uid);
$daftar = daftar_kantong($uid);
$a = cari_kantong($daftar, $dari);
$b = cari_kantong($daftar, $ke);
if ($jumlah > $a['saldo']) gagal("Saldo {$a['nama']} tidak cukup. Sisa " . rupiah($a['saldo']) . '.');
q('INSERT INTO transfer (dari_kantong_id, ke_kantong_id, jumlah, tanggal) VALUES (?,?,?,?)',
  [$dari, $ke, $jumlah, $tgl]);
$id = (int) db()->lastInsertId();
db()->commit();
ok(['transfer_id' => $id, 'saldo_asal' => $a['saldo'] - $jumlah, 'saldo_tujuan' => $b['saldo'] + $jumlah],
   'Transfer berhasil.');
