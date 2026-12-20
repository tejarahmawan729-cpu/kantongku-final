<?php // Ganti kata sandi: POST {sandi_lama, sandi_baru}. Token lama di semua perangkat otomatis tidak berlaku.
require __DIR__ . '/bootstrap.php';
$uid = pengguna_login();
wajib_post();
$d = input();
$lama = is_string($d['sandi_lama'] ?? null) ? $d['sandi_lama'] : '';
$baru = is_string($d['sandi_baru'] ?? null) ? $d['sandi_baru'] : '';
if (strlen($baru) < 8) gagal('Kata sandi baru minimal 8 karakter.');
if (strlen($baru) > 200) gagal('Kata sandi terlalu panjang.');

$kb = kunci_batas('id' . $uid);
batas_cek($kb);
$u = q('SELECT password_hash FROM pengguna WHERE id = ?', [$uid])->fetch();
if (!$u || !password_verify($lama, $u['password_hash'])) {
    batas_gagal($kb);
    gagal('Kata sandi lama salah.');
}
batas_hapus($kb);
if ($lama === $baru) gagal('Kata sandi baru harus berbeda dari yang lama.');
$hash = password_hash($baru, PASSWORD_DEFAULT);
q('UPDATE pengguna SET password_hash = ? WHERE id = ?', [$hash, $uid]);
// Token dibuat dari hash sandi, jadi token lama mati. Kirim token baru agar perangkat ini tetap masuk.
ok(['token' => buat_token($uid, $hash)], 'Kata sandi diganti. Perangkat lain harus masuk lagi.');
