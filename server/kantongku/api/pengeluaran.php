<?php // UC-07 Catat pengeluaran (ditolak bila saldo kurang)
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
wajib_post();
$d = input();
$jumlah = uang($d);
$tgl = tanggal($d);
$catatan = teks($d, 'catatan', 'Catatan', 255, false);
$kid = bulat($d, 'kantong_id');
$cid = bulat($d, 'kategori_id');

db()->beginTransaction();
kunci_kantong($uid);
$k = cari_kantong(daftar_kantong($uid), $kid);
if (!q('SELECT 1 FROM kategori WHERE id = ? AND pengguna_id = ?', [$cid, $uid])->fetch()) {
    gagal('Kategori tidak ditemukan.', 404);
}
if ($jumlah > $k['saldo']) gagal("Saldo {$k['nama']} tidak cukup. Sisa " . rupiah($k['saldo']) . '.');
q('INSERT INTO pengeluaran (kantong_id, kategori_id, jumlah, tanggal, catatan) VALUES (?,?,?,?,?)',
  [$kid, $cid, $jumlah, $tgl, $catatan]);
$id = (int) db()->lastInsertId();
db()->commit();
ok(['pengeluaran_id' => $id, 'saldo' => $k['saldo'] - $jumlah], 'Pengeluaran disimpan.');
