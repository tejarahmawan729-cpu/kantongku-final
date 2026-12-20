<?php // Cek cepat: buka http://localhost/kantongku/api/ di browser
require __DIR__ . '/bootstrap.php';
q('SELECT 1 FROM pengguna LIMIT 1');
ok(['aplikasi' => 'Kantongku'], 'API aktif dan database tersambung.');
