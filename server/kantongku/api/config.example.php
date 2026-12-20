<?php
// CONTOH pengaturan. Salin file ini menjadi config.php lalu sesuaikan.
// Saat pindah ke web server, HANYA file config.php yang perlu diubah.
return [
    'db_host' => '127.0.0.1',
    'db_port' => 3306,
    'db_name' => 'kantongku',
    'db_user' => 'root',      // bawaan XAMPP
    'db_pass' => '',          // bawaan XAMPP: kosong
    // Kunci untuk menandatangani token login. WAJIB diganti saat online.
    'secret'  => 'ganti-dengan-teks-acak-yang-panjang',
];
