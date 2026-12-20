<?php // UC-05 Catat gaji, include UC-06 Bagi otomatis ke kantong
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
wajib_post();
$d = input();
$jumlah = uang($d);
$tgl = tanggal($d);
$sumber = teks($d, 'sumber', 'Sumber', 100, false) ?: 'Gaji';

db()->beginTransaction();
kunci_kantong($uid);
$aktif = array_values(array_filter(daftar_kantong($uid), fn($k) => $k['persentase'] > 0));
if (array_sum(array_column($aktif, 'persentase')) !== 100) gagal('Total persentase kantong harus 100%.');
q('INSERT INTO pemasukan (pengguna_id, sumber, jumlah, tanggal) VALUES (?,?,?,?)', [$uid, $sumber, $jumlah, $tgl]);
$pid = (int) db()->lastInsertId();
$sisa = $jumlah; $bagi = [];
foreach ($aktif as $i => $k) {
    // Sisa pembulatan masuk ke kantong terakhir.
    $bagian = $i === count($aktif) - 1 ? $sisa : intdiv($jumlah * $k['persentase'], 100);
    $sisa -= $bagian;
    q('INSERT INTO alokasi (pemasukan_id, kantong_id, jumlah) VALUES (?,?,?)', [$pid, $k['id'], $bagian]);
    $bagi[] = ['kantong_id' => $k['id'], 'nama' => $k['nama'], 'persentase' => $k['persentase'], 'jumlah' => $bagian];
}
db()->commit();
ok(['pemasukan_id' => $pid, 'jumlah' => $jumlah, 'tanggal' => $tgl, 'alokasi' => $bagi],
   'Gaji disimpan dan dibagi ke ' . count($bagi) . ' kantong.');
