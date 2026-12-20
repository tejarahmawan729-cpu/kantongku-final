<?php // Hapus transaksi: POST {jenis: masuk|keluar|transfer, id}
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
wajib_post();
$d = input();
$jenis = is_string($d['jenis'] ?? null) ? $d['jenis'] : '';
$id = bulat($d, 'id');
if ($id <= 0) gagal('Transaksi tidak ditemukan.', 404);

db()->beginTransaction();
kunci_kantong($uid);
if ($jenis === 'keluar') {
    $e = q('SELECT e.id FROM pengeluaran e JOIN kantong k ON k.id = e.kantong_id
            WHERE e.id = ? AND k.pengguna_id = ?', [$id, $uid])->fetch();
    if (!$e) gagal('Transaksi tidak ditemukan.', 404);
    q('DELETE FROM pengeluaran WHERE id = ?', [$id]);
    $pesan = 'Pengeluaran dihapus.';
} elseif ($jenis === 'transfer') {
    $t = q('SELECT t.id, t.ke_kantong_id, t.jumlah FROM transfer t
            JOIN kantong k ON k.id = t.dari_kantong_id
            WHERE t.id = ? AND k.pengguna_id = ?', [$id, $uid])->fetch();
    if (!$t) gagal('Transaksi tidak ditemukan.', 404);
    // Uang yang masuk ke kantong tujuan akan ditarik kembali, jadi saldonya harus masih cukup.
    $tujuan = cari_kantong(daftar_kantong($uid), (int) $t['ke_kantong_id']);
    if ($tujuan['saldo'] < (int) $t['jumlah']) {
        gagal('Transfer tidak bisa dihapus: saldo ' . $tujuan['nama'] . ' sudah terpakai.', 409);
    }
    q('DELETE FROM transfer WHERE id = ?', [$id]);
    $pesan = 'Transfer dihapus.';
} elseif ($jenis === 'masuk') {
    $p = q('SELECT id FROM pemasukan WHERE id = ? AND pengguna_id = ?', [$id, $uid])->fetch();
    if (!$p) gagal('Transaksi tidak ditemukan.', 404);
    // Setiap bagian gaji akan ditarik dari kantongnya, jadi saldo tiap kantong harus masih cukup.
    $saldo = array_column(daftar_kantong($uid), 'saldo', 'id');
    foreach (q('SELECT kantong_id, jumlah FROM alokasi WHERE pemasukan_id = ?', [$id])->fetchAll() as $a) {
        if (($saldo[(int) $a['kantong_id']] ?? 0) < (int) $a['jumlah']) {
            gagal('Pemasukan tidak bisa dihapus: sebagian uangnya sudah terpakai atau dipindahkan.', 409);
        }
    }
    q('DELETE FROM alokasi WHERE pemasukan_id = ?', [$id]);
    q('DELETE FROM pemasukan WHERE id = ?', [$id]);
    $pesan = 'Pemasukan dihapus.';
} else {
    gagal('Jenis transaksi tidak dikenal.');
}
db()->commit();
ok(['kantong' => daftar_kantong($uid)], $pesan);
