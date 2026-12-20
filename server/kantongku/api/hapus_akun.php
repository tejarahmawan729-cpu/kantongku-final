<?php // Hapus akun beserta seluruh datanya: POST {password}
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
wajib_post();
$d = input();
$sandi = is_string($d['password'] ?? null) ? $d['password'] : '';

$kb = kunci_batas('id' . $uid);
batas_cek($kb);
$u = q('SELECT password_hash FROM pengguna WHERE id = ?', [$uid])->fetch();
if (!$u || !password_verify($sandi, $u['password_hash'])) {
    batas_gagal($kb);
    gagal('Kata sandi salah.');
}
batas_hapus($kb);

db()->beginTransaction();
$punya = 'SELECT id FROM kantong WHERE pengguna_id = ?';
q('DELETE FROM alokasi WHERE pemasukan_id IN (SELECT id FROM pemasukan WHERE pengguna_id = ?)', [$uid]);
q('DELETE FROM pemasukan WHERE pengguna_id = ?', [$uid]);
q("DELETE FROM pengeluaran WHERE kantong_id IN ($punya)", [$uid]);
q("DELETE FROM transfer WHERE dari_kantong_id IN ($punya) OR ke_kantong_id IN ($punya)", [$uid, $uid]);
q('DELETE FROM kategori WHERE pengguna_id = ?', [$uid]);
q('DELETE FROM kantong WHERE pengguna_id = ?', [$uid]);
q('DELETE FROM pengguna WHERE id = ?', [$uid]);
db()->commit();
ok(null, 'Akun dihapus.');
