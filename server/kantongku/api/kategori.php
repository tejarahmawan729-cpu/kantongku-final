<?php // UC-04 Kelola kategori pengeluaran
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();

function semua_kategori(int $uid): array {
    $r = q('SELECT id, nama, ikon FROM kategori WHERE pengguna_id = ? ORDER BY id', [$uid])->fetchAll();
    return array_map(fn($x) => ['id' => (int) $x['id'], 'nama' => $x['nama'], 'ikon' => $x['ikon']], $r);
}
if (metode() === 'GET') ok(['kategori' => semua_kategori($uid)]);

wajib_post();
$d = input();
$aksi = $d['aksi'] ?? '';
$id = bulat($d, 'id');
if ($aksi !== 'tambah' && !q('SELECT 1 FROM kategori WHERE id = ? AND pengguna_id = ?', [$id, $uid])->fetch()) {
    gagal('Kategori tidak ditemukan.', 404);
}
if ($aksi === 'hapus') {
    if (q('SELECT COUNT(*) FROM pengeluaran WHERE kategori_id = ?', [$id])->fetchColumn() > 0) {
        gagal('Kategori yang sudah dipakai transaksi tidak bisa dihapus.', 409);
    }
    q('DELETE FROM kategori WHERE id = ?', [$id]);
    ok(['kategori' => semua_kategori($uid)], 'Kategori dihapus.');
}
if ($aksi !== 'tambah' && $aksi !== 'ubah') gagal('Aksi tidak dikenal.');
$nama = teks($d, 'nama', 'Nama kategori');
$ikon = mb_strtoupper(mb_substr($nama, 0, 1));
if ($aksi === 'tambah') {
    q('INSERT INTO kategori (pengguna_id, nama, ikon) VALUES (?,?,?)', [$uid, $nama, $ikon]);
} else {
    q('UPDATE kategori SET nama = ?, ikon = ? WHERE id = ?', [$nama, $ikon, $id]);
}
ok(['kategori' => semua_kategori($uid)], 'Kategori disimpan.');
