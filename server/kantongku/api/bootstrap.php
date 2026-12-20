<?php
// Fungsi bersama untuk semua endpoint.
declare(strict_types=1);
ini_set('display_errors', '0');
date_default_timezone_set('Asia/Jakarta');
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

set_exception_handler(function (Throwable $e) {
    error_log((string) $e);
    gagal('Terjadi kesalahan pada server. Periksa koneksi database.', 500);
});

function kirim(bool $sukses, string $pesan, $data, int $kode): void {
    // Jika ada transaksi database yang belum selesai, batalkan secara eksplisit.
    try {
        $p = db(false);
        if ($p !== null && $p->inTransaction()) $p->rollBack();
    } catch (Throwable $e) {
        error_log((string) $e);
    }
    http_response_code($kode);
    echo json_encode(['sukses' => $sukses, 'pesan' => $pesan, 'data' => $data], JSON_UNESCAPED_UNICODE);
    exit;
}
function ok($data = null, string $pesan = 'OK'): void { kirim(true, $pesan, $data, 200); }
function gagal(string $pesan, int $kode = 422): void { kirim(false, $pesan, null, $kode); }

function config(): array {
    static $c = null;
    return $c ?? ($c = require __DIR__ . '/config.php');
}
function db(bool $buat = true): ?PDO {
    static $pdo = null;
    if ($pdo === null && $buat) {
        $c = config();
        $dsn = $c['dsn'] ?? "mysql:host={$c['db_host']};port={$c['db_port']};dbname={$c['db_name']};charset=utf8mb4";
        $pdo = new PDO($dsn, $c['db_user'], $c['db_pass'], [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false,
        ]);
    }
    return $pdo;
}
function q(string $sql, array $p = []): PDOStatement {
    $s = db()->prepare($sql);
    $s->execute($p);
    return $s;
}

function metode(): string { return $_SERVER['REQUEST_METHOD'] ?? 'GET'; }
function wajib_post(): void { if (metode() !== 'POST') gagal('Gunakan metode POST.', 405); }
function input(): array {
    $d = json_decode(file_get_contents('php://input') ?: '', true);
    if (!is_array($d)) gagal('Data JSON tidak valid.', 400);
    return $d;
}
function teks(array $d, string $k, string $label, int $maks = 100, bool $wajib = true): string {
    $v = isset($d[$k]) && is_string($d[$k]) ? trim($d[$k]) : '';
    if ($wajib && $v === '') gagal("$label wajib diisi.");
    if (mb_strlen($v) > $maks) gagal("$label maksimal $maks karakter.");
    return $v;
}
function uang(array $d, string $k = 'jumlah'): int {
    $v = $d[$k] ?? null;
    if (!is_int($v) || $v <= 0 || $v > 999999999999) gagal('Jumlah harus berupa rupiah bulat lebih dari 0.');
    return $v;
}
function tanggal(array $d, string $k = 'tanggal'): string {
    $v = isset($d[$k]) && is_string($d[$k]) ? $d[$k] : '';
    $t = DateTime::createFromFormat('!Y-m-d', $v);
    if (!$t || $t->format('Y-m-d') !== $v) gagal('Tanggal tidak valid (format YYYY-MM-DD).');
    if ($v > date('Y-m-d', strtotime('+1 day'))) gagal('Tanggal tidak boleh di masa depan.');
    return $v;
}
function bulat(array $d, string $k): int {
    return isset($d[$k]) && is_numeric($d[$k]) ? (int) $d[$k] : 0;
}

// ---------- Token login (tanpa tabel tambahan, agar sesuai ERD) ----------
function tanda_tangan(string $isi, string $hash): string {
    return hash_hmac('sha256', $isi . '|' . $hash, config()['secret']);
}
function buat_token(int $id, string $hash): string {
    $isi = $id . '.' . (time() + 60 * 60 * 24 * 30);
    return $isi . '.' . tanda_tangan($isi, $hash);
}
/** Mengembalikan id pengguna dari header X-Token, atau menolak dengan 401. */
function pengguna_login(): int {
    $bagian = explode('.', $_SERVER['HTTP_X_TOKEN'] ?? '');
    if (count($bagian) === 3 && (int) $bagian[1] >= time()) {
        $u = q('SELECT id, password_hash FROM pengguna WHERE id = ?', [(int) $bagian[0]])->fetch();
        if ($u && hash_equals(tanda_tangan($bagian[0] . '.' . $bagian[1], $u['password_hash']), $bagian[2])) {
            return (int) $u['id'];
        }
    }
    gagal('Sesi berakhir, silakan masuk lagi.', 401);
}

// ---------- Pembatasan percobaan (anti tebak sandi) ----------
const BATAS_GAGAL = 5;     // jumlah kegagalan yang diizinkan
const BATAS_DETIK = 300;   // dalam rentang waktu 5 menit
function batas_berkas(string $kunci): string {
    $dir = sys_get_temp_dir() . DIRECTORY_SEPARATOR . 'kantongku_batas';
    if (!is_dir($dir)) @mkdir($dir, 0700, true);
    return $dir . DIRECTORY_SEPARATOR . sha1($kunci) . '.json';
}
/** Daftar waktu kegagalan yang masih berlaku. */
function batas_waktu(string $kunci): array {
    $f = batas_berkas($kunci);
    $d = is_file($f) ? json_decode((string) @file_get_contents($f), true) : [];
    $batas = time() - BATAS_DETIK;
    return array_values(array_filter(is_array($d) ? $d : [], fn($t) => is_int($t) && $t > $batas));
}
function batas_cek(string $kunci): void {
    $w = batas_waktu($kunci);
    if (count($w) >= BATAS_GAGAL) {
        $tunggu = max(1, BATAS_DETIK - (time() - min($w)));
        gagal('Terlalu banyak percobaan. Coba lagi dalam ' . (int) ceil($tunggu / 60) . ' menit.', 429);
    }
}
function batas_gagal(string $kunci): void {
    $w = batas_waktu($kunci);
    $w[] = time();
    @file_put_contents(batas_berkas($kunci), json_encode($w), LOCK_EX);
}
function batas_hapus(string $kunci): void { @unlink(batas_berkas($kunci)); }
function kunci_batas(string $pengenal): string {
    return strtolower($pengenal) . '|' . ($_SERVER['REMOTE_ADDR'] ?? '');
}

// ---------- Aturan bisnis ----------
/** Saldo = alokasi + transfer masuk - transfer keluar - pengeluaran (tidak disimpan). */
function daftar_kantong(int $uid): array {
    $rows = q(
        'SELECT k.id, k.nama, k.persentase, k.warna,
          (SELECT COALESCE(SUM(jumlah),0) FROM alokasi WHERE kantong_id = k.id) AS alokasi,
          (SELECT COALESCE(SUM(jumlah),0) FROM transfer WHERE ke_kantong_id = k.id) AS masuk,
          (SELECT COALESCE(SUM(jumlah),0) FROM transfer WHERE dari_kantong_id = k.id) AS keluar,
          (SELECT COALESCE(SUM(jumlah),0) FROM pengeluaran WHERE kantong_id = k.id) AS belanja,
          (SELECT a.jumlah FROM alokasi a JOIN pemasukan p ON p.id = a.pemasukan_id
            WHERE a.kantong_id = k.id ORDER BY p.tanggal DESC, p.id DESC LIMIT 1) AS alokasi_terakhir
         FROM kantong k WHERE k.pengguna_id = ? ORDER BY k.id', [$uid])->fetchAll();
    return array_map(fn($r) => [
        'id' => (int) $r['id'],
        'nama' => $r['nama'],
        'persentase' => (int) $r['persentase'],
        'warna' => $r['warna'],
        'saldo' => $r['alokasi'] + $r['masuk'] - $r['keluar'] - $r['belanja'],
        'alokasi_terakhir' => (int) $r['alokasi_terakhir'],
    ], $rows);
}
/** Kunci baris kantong (MySQL) supaya dua transaksi bersamaan tidak membuat saldo minus. */
function kunci_kantong(int $uid): void {
    $kunci = db()->getAttribute(PDO::ATTR_DRIVER_NAME) === 'mysql' ? ' FOR UPDATE' : '';
    q('SELECT id FROM kantong WHERE pengguna_id = ? ORDER BY id' . $kunci, [$uid])->fetchAll();
}
function cari_kantong(array $daftar, int $id): array {
    foreach ($daftar as $k) if ($k['id'] === $id) return $k;
    gagal('Kantong tidak ditemukan.', 404);
}
function rupiah(int $n): string { return 'Rp ' . number_format($n, 0, ',', '.'); }

/** Gabungan uang masuk, keluar, dan transfer; terbaru di atas. */
function riwayat(int $uid, string $jenis = 'semua', int $batas = 200, int $offset = 0): array {
    $bagian = [
        'masuk' => "SELECT 'masuk' AS jenis, 1 AS urut, p.id, p.tanggal, p.jumlah, p.sumber AS judul,
              (SELECT COUNT(*) FROM alokasi WHERE pemasukan_id = p.id) AS n,
              NULL AS kantong, NULL AS warna, NULL AS kategori, NULL AS ke
            FROM pemasukan p WHERE p.pengguna_id = ?",
        'keluar' => "SELECT 'keluar', 2, e.id, e.tanggal, e.jumlah, e.catatan, 0, k.nama, k.warna, c.nama, NULL
            FROM pengeluaran e JOIN kantong k ON k.id = e.kantong_id JOIN kategori c ON c.id = e.kategori_id
            WHERE k.pengguna_id = ?",
        'transfer' => "SELECT 'transfer', 3, t.id, t.tanggal, t.jumlah, 'Transfer', 0, a.nama, a.warna, NULL, b.nama
            FROM transfer t JOIN kantong a ON a.id = t.dari_kantong_id JOIN kantong b ON b.id = t.ke_kantong_id
            WHERE a.pengguna_id = ?",
    ];
    if ($jenis !== 'semua') {
        if (!isset($bagian[$jenis])) gagal('Filter tidak dikenal.');
        // Kolom diberi nama oleh SELECT pertama, jadi bungkus dengan baris kosong bernama sama.
        $bagian = $jenis === 'masuk' ? [$bagian['masuk']] : [
            $bagian['masuk'] . ' AND 1 = 0', $bagian[$jenis]];
    }
    $sql = implode(' UNION ALL ', $bagian)
         . ' ORDER BY tanggal DESC, urut ASC, id DESC LIMIT ' . $batas . ' OFFSET ' . $offset;
    $rows = q($sql, array_fill(0, count($bagian), $uid))->fetchAll();
    return array_map(function ($r) {
        if ($r['jenis'] === 'masuk') {
            $judul = $r['judul']; $ket = 'Dibagi ke ' . $r['n'] . ' kantong';
        } elseif ($r['jenis'] === 'keluar') {
            $judul = $r['judul'] !== '' && $r['judul'] !== null ? $r['judul'] : $r['kategori'];
            $ket = $r['kantong'] . ' · ' . $r['kategori'];
        } else {
            $judul = 'Transfer'; $ket = $r['kantong'] . ' ke ' . $r['ke'];
        }
        return [
            'jenis' => $r['jenis'], 'id' => (int) $r['id'], 'tanggal' => $r['tanggal'],
            'judul' => $judul, 'keterangan' => $ket, 'jumlah' => (int) $r['jumlah'],
            'warna' => $r['jenis'] === 'keluar' ? $r['warna'] : null,
            'catatan' => $r['jenis'] === 'keluar' ? (string) $r['judul'] : null,
        ];
    }, $rows);
}
