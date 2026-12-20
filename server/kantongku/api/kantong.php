<?php // UC-03 Atur kantong dan persentase
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
if (metode() === 'GET') ok(['kantong' => daftar_kantong($uid)]);

// POST: kirim SELURUH daftar kantong. Tanpa id = baru; id yang tidak dikirim = dihapus.
wajib_post();
$daftar = input()['kantong'] ?? null;
if (!is_array($daftar) || !$daftar || count($daftar) > 20) gagal('Isi 1 sampai 20 kantong.');
$palet = ['#1D9E75', '#B7791F', '#7F77DD', '#D85A30', '#2F80C2', '#C2457A', '#5E8C31', '#8C6D5A'];
$total = 0; $bersih = [];
foreach ($daftar as $i => $k) {
    if (!is_array($k)) gagal('Data kantong tidak valid.');
    $p = $k['persentase'] ?? null;
    if (!is_int($p) || $p < 0 || $p > 100) gagal('Persentase harus 0 sampai 100.');
    $warna = is_string($k['warna'] ?? null) && preg_match('/^#[0-9A-Fa-f]{6}$/', $k['warna'])
        ? $k['warna'] : $palet[$i % count($palet)];
    $bersih[] = ['id' => bulat($k, 'id'), 'nama' => teks($k, 'nama', 'Nama kantong'),
                 'persentase' => $p, 'warna' => $warna];
    $total += $p;
}
if ($total !== 100) gagal("Total persentase harus 100% (sekarang $total%).");

db()->beginTransaction();
kunci_kantong($uid);
$lama = array_map('intval', q('SELECT id FROM kantong WHERE pengguna_id = ?', [$uid])->fetchAll(PDO::FETCH_COLUMN));
$dipakai = [];
foreach ($bersih as $k) {
    if ($k['id'] === 0) {
        q('INSERT INTO kantong (pengguna_id, nama, persentase, warna) VALUES (?,?,?,?)',
          [$uid, $k['nama'], $k['persentase'], $k['warna']]);
    } else {
        if (!in_array($k['id'], $lama, true)) gagal('Kantong tidak ditemukan.', 404);
        q('UPDATE kantong SET nama = ?, persentase = ?, warna = ? WHERE id = ?',
          [$k['nama'], $k['persentase'], $k['warna'], $k['id']]);
        $dipakai[] = $k['id'];
    }
}
foreach (array_diff($lama, $dipakai) as $id) {
    $n = q('SELECT (SELECT COUNT(*) FROM alokasi WHERE kantong_id = ?)
                 + (SELECT COUNT(*) FROM pengeluaran WHERE kantong_id = ?)
                 + (SELECT COUNT(*) FROM transfer WHERE dari_kantong_id = ? OR ke_kantong_id = ?)',
           [$id, $id, $id, $id])->fetchColumn();
    if ($n > 0) gagal('Kantong yang sudah punya transaksi tidak bisa dihapus.', 409);
    q('DELETE FROM kantong WHERE id = ?', [$id]);
}
db()->commit();
ok(['kantong' => daftar_kantong($uid)], 'Kantong berhasil disimpan.');
