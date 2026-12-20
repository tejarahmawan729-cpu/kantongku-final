# API JSON Kantongku

Alamat dasar (XAMPP): `http://localhost/kantongku/api/`

Format semua jawaban:

```json
{ "sukses": true, "pesan": "OK", "data": { } }
```

Selain registrasi, login, dan index.php, setiap permintaan wajib membawa header `X-Token` (didapat dari login).
Body permintaan POST berupa JSON. Uang = bilangan bulat rupiah, tanggal = `YYYY-MM-DD`.

| Use case | Metode | Endpoint |
|---|---|---|
| UC-01 Registrasi | POST | register.php |
| UC-02 Login | POST | login.php |
| UC-03 Atur kantong | GET, POST | kantong.php (POST mengirim seluruh daftar) |
| UC-04 Kategori | GET, POST | kategori.php (`aksi`: tambah, ubah, hapus) |
| UC-05 & 06 Gaji + bagi otomatis | POST | pemasukan.php |
| UC-07 Pengeluaran | POST | pengeluaran.php |
| UC-08 Transfer | POST | transfer.php |
| UC-09 Saldo | GET | beranda.php |
| UC-10 Riwayat | GET | riwayat.php?jenis=semua&halaman=1 |
| UC-11 Bulanan | GET | laporan_bulanan.php?bulan=11&tahun=2026 |
| UC-12 Tahunan | GET | laporan_tahunan.php?tahun=2026 |

Kode status: 200 berhasil, 400 JSON rusak, 401 belum login, 404 tidak ditemukan, 405 metode salah, 409 bentrok, 422 data ditolak, 500 kesalahan server.

Contoh permintaan dan jawaban ada di folder `contoh-json/`.
