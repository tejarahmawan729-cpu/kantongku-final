<?php // UC-02 Login (dengan pembatasan percobaan)
require __DIR__ . '/bootstrap.php';
wajib_post();
$d = input();
$email = strtolower(teks($d, 'email', 'Email'));
$sandi = is_string($d['password'] ?? null) ? $d['password'] : '';
$kb = kunci_batas($email);
batas_cek($kb);
$u = q('SELECT * FROM pengguna WHERE email = ?', [$email])->fetch();
if (!$u || !password_verify($sandi, $u['password_hash'])) {
    batas_gagal($kb);
    gagal('Email atau kata sandi salah.', 401);
}
batas_hapus($kb);
ok(['token' => buat_token((int) $u['id'], $u['password_hash']),
    'pengguna' => ['id' => (int) $u['id'], 'nama' => $u['nama'], 'email' => $u['email']]], 'Berhasil masuk.');
