<?php // UC-01 Registrasi: akun baru + empat kantong awal + kategori awal
require __DIR__ . '/bootstrap.php';
wajib_post();
$d = input();
$nama = teks($d, 'nama', 'Nama');
$email = strtolower(teks($d, 'email', 'Email'));
$sandi = is_string($d['password'] ?? null) ? $d['password'] : '';
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) gagal('Format email tidak valid.');
if (strlen($sandi) < 8) gagal('Kata sandi minimal 8 karakter.');
if (q('SELECT 1 FROM pengguna WHERE email = ?', [$email])->fetch()) gagal('Email sudah terdaftar.', 409);

$hash = password_hash($sandi, PASSWORD_DEFAULT);
db()->beginTransaction();
q('INSERT INTO pengguna (nama, email, password_hash) VALUES (?,?,?)', [$nama, $email, $hash]);
$uid = (int) db()->lastInsertId();
foreach ([['Kebutuhan', 50, '#1D9E75'], ['Tagihan', 20, '#B7791F'],
          ['Keinginan', 20, '#7F77DD'], ['Investasi', 10, '#D85A30']] as $k) {
    q('INSERT INTO kantong (pengguna_id, nama, persentase, warna) VALUES (?,?,?,?)', [$uid, ...$k]);
}
foreach (['Makanan', 'Transport', 'Listrik', 'Internet', 'Hiburan'] as $n) {
    q('INSERT INTO kategori (pengguna_id, nama, ikon) VALUES (?,?,?)', [$uid, $n, mb_substr($n, 0, 1)]);
}
db()->commit();
ok(['token' => buat_token($uid, $hash), 'pengguna' => ['id' => $uid, 'nama' => $nama, 'email' => $email]],
   'Akun berhasil dibuat.');
