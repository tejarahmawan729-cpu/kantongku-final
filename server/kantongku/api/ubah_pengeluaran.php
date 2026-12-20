<?php // Ubah pengeluaran: POST {id, jumlah, catatan}
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
wajib_post();
$d = input();
$id = bulat($d, 'id');
$jumlah = uang($d);
$catatan = teks($d, 'catatan', 'Catatan', 255, false);

db()->beginTransaction();
kunci_kantong($uid);
$e = q('SELECT e.id, e.jumlah, e.kantong_id FROM pengeluaran e JOIN kantong k ON k.id = e.kantong_id
        WHERE e.id = ? AND k.pengguna_id = ?', [$id, $uid])->fetch();
if (!$e) gagal('Transaksi tidak ditemukan.', 404);
$kantong = cari_kantong(daftar_kantong($uid), (int) $e['kantong_id']);
$tersedia = $kantong['saldo'] + (int) $e['jumlah'];   // saldo kalau pengeluaran lama dibatalkan
if ($jumlah > $tersedia) {
    gagal('Saldo ' . $kantong['nama'] . ' tidak cukup. Maksimal ' . rupiah($tersedia) . '.');
}
q('UPDATE pengeluaran SET jumlah = ?, catatan = ? WHERE id = ?', [$jumlah, $catatan, $id]);
db()->commit();
ok(['saldo' => $tersedia - $jumlah], 'Pengeluaran diperbarui.');
