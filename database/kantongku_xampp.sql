-- Kantongku untuk XAMPP (database + data contoh). PERINGATAN: database 'kantongku' lama dihapus.
DROP DATABASE IF EXISTS kantongku;
CREATE DATABASE kantongku CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE kantongku;
SET NAMES utf8mb4;

CREATE TABLE pengguna (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE kantong (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pengguna_id INT NOT NULL,
  nama VARCHAR(100) NOT NULL,
  persentase INT NOT NULL,
  warna VARCHAR(7) NOT NULL,
  FOREIGN KEY (pengguna_id) REFERENCES pengguna(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE kategori (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pengguna_id INT NOT NULL,
  nama VARCHAR(100) NOT NULL,
  ikon VARCHAR(50) NOT NULL,
  FOREIGN KEY (pengguna_id) REFERENCES pengguna(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE pemasukan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pengguna_id INT NOT NULL,
  sumber VARCHAR(100) NOT NULL,
  jumlah BIGINT NOT NULL,
  tanggal DATE NOT NULL,
  FOREIGN KEY (pengguna_id) REFERENCES pengguna(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE alokasi (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pemasukan_id INT NOT NULL,
  kantong_id INT NOT NULL,
  jumlah BIGINT NOT NULL,
  FOREIGN KEY (pemasukan_id) REFERENCES pemasukan(id) ON DELETE CASCADE,
  FOREIGN KEY (kantong_id) REFERENCES kantong(id)
) ENGINE=InnoDB;

CREATE TABLE pengeluaran (
  id INT AUTO_INCREMENT PRIMARY KEY,
  kantong_id INT NOT NULL,
  kategori_id INT NOT NULL,
  jumlah BIGINT NOT NULL,
  tanggal DATE NOT NULL,
  catatan VARCHAR(255) NOT NULL DEFAULT '',
  FOREIGN KEY (kantong_id) REFERENCES kantong(id),
  FOREIGN KEY (kategori_id) REFERENCES kategori(id)
) ENGINE=InnoDB;

CREATE TABLE transfer (
  id INT AUTO_INCREMENT PRIMARY KEY,
  dari_kantong_id INT NOT NULL,
  ke_kantong_id INT NOT NULL,
  jumlah BIGINT NOT NULL,
  tanggal DATE NOT NULL,
  FOREIGN KEY (dari_kantong_id) REFERENCES kantong(id),
  FOREIGN KEY (ke_kantong_id) REFERENCES kantong(id)
) ENGINE=InnoDB;

-- Data contoh (kata sandi: rahasia1)
INSERT INTO pengguna (id,nama,email,password_hash) VALUES
(1,'Rina Putri','rina@email.com','$2y$10$nnOHIVXsCBOHE76XdYH8VObcLhM0WtuSNo5sfwPk8evcH1s//xfe2'),
(2,'Rina Tahunan','tahunan@email.com','$2y$10$nnOHIVXsCBOHE76XdYH8VObcLhM0WtuSNo5sfwPk8evcH1s//xfe2');

INSERT INTO kantong (id,pengguna_id,nama,persentase,warna) VALUES
(1,1,'Kebutuhan',50,'#1D9E75'),
(2,1,'Tagihan',20,'#B7791F'),
(3,1,'Keinginan',20,'#7F77DD'),
(4,1,'Investasi',10,'#D85A30'),
(11,2,'Kebutuhan',50,'#1D9E75'),
(12,2,'Tagihan',20,'#B7791F'),
(13,2,'Keinginan',20,'#7F77DD'),
(14,2,'Investasi',10,'#D85A30');

INSERT INTO kategori (id,pengguna_id,nama,ikon) VALUES
(1,1,'Makanan','M'),
(2,1,'Transport','T'),
(3,1,'Listrik','L'),
(4,1,'Internet','I'),
(5,1,'Hiburan','H'),
(11,2,'Makanan','M'),
(12,2,'Transport','T'),
(13,2,'Listrik','L'),
(14,2,'Internet','I'),
(15,2,'Hiburan','H');

INSERT INTO pemasukan (id,pengguna_id,sumber,jumlah,tanggal) VALUES
(1,2,'Gaji',5000000,'2026-01-01'),
(2,2,'Gaji',5000000,'2026-02-01'),
(3,2,'Gaji',5000000,'2026-03-01'),
(4,2,'Gaji',5000000,'2026-04-01'),
(5,2,'Gaji',5000000,'2026-05-01'),
(6,2,'Gaji',5000000,'2026-06-01'),
(7,2,'Gaji',5000000,'2026-07-01'),
(8,2,'Gaji',5000000,'2026-08-01'),
(9,2,'Gaji',5000000,'2026-09-01'),
(10,2,'Gaji',5000000,'2026-10-01'),
(11,2,'Gaji',5000000,'2026-11-25'),
(12,1,'Gaji',5000000,'2026-11-25');

INSERT INTO alokasi (pemasukan_id,kantong_id,jumlah) VALUES
(1,11,2500000),
(1,12,1000000),
(1,13,1000000),
(1,14,500000),
(2,11,2500000),
(2,12,1000000),
(2,13,1000000),
(2,14,500000),
(3,11,2500000),
(3,12,1000000),
(3,13,1000000),
(3,14,500000),
(4,11,2500000),
(4,12,1000000),
(4,13,1000000),
(4,14,500000),
(5,11,2500000),
(5,12,1000000),
(5,13,1000000),
(5,14,500000),
(6,11,2500000),
(6,12,1000000),
(6,13,1000000),
(6,14,500000),
(7,11,2500000),
(7,12,1000000),
(7,13,1000000),
(7,14,500000),
(8,11,2500000),
(8,12,1000000),
(8,13,1000000),
(8,14,500000),
(9,11,2500000),
(9,12,1000000),
(9,13,1000000),
(9,14,500000),
(10,11,2500000),
(10,12,1000000),
(10,13,1000000),
(10,14,500000),
(11,11,2500000),
(11,12,1000000),
(11,13,1000000),
(11,14,500000),
(12,1,2500000),
(12,2,1000000),
(12,3,1000000),
(12,4,500000);

INSERT INTO pengeluaran (kantong_id,kategori_id,jumlah,tanggal,catatan) VALUES
(11,11,1117000,'2026-01-20','Pengeluaran bulanan'),
(12,13,941000,'2026-01-20','Pengeluaran bulanan'),
(13,15,809000,'2026-01-20','Pengeluaran bulanan'),
(14,12,333000,'2026-01-20','Pengeluaran bulanan'),
(11,11,1222000,'2026-02-20','Pengeluaran bulanan'),
(12,13,1029000,'2026-02-20','Pengeluaran bulanan'),
(13,15,884000,'2026-02-20','Pengeluaran bulanan'),
(14,12,365000,'2026-02-20','Pengeluaran bulanan'),
(11,11,1016000,'2026-03-20','Pengeluaran bulanan'),
(12,13,855000,'2026-03-20','Pengeluaran bulanan'),
(13,15,735000,'2026-03-20','Pengeluaran bulanan'),
(14,12,304000,'2026-03-20','Pengeluaran bulanan'),
(11,11,1257000,'2026-04-20','Pengeluaran bulanan'),
(12,13,1058000,'2026-04-20','Pengeluaran bulanan'),
(13,15,910000,'2026-04-20','Pengeluaran bulanan'),
(14,12,375000,'2026-04-20','Pengeluaran bulanan'),
(11,11,1082000,'2026-05-20','Pengeluaran bulanan'),
(12,13,911000,'2026-05-20','Pengeluaran bulanan'),
(13,15,783000,'2026-05-20','Pengeluaran bulanan'),
(14,12,324000,'2026-05-20','Pengeluaran bulanan'),
(11,11,1295000,'2026-06-20','Pengeluaran bulanan'),
(12,13,1090000,'2026-06-20','Pengeluaran bulanan'),
(13,15,937000,'2026-06-20','Pengeluaran bulanan'),
(14,12,388000,'2026-06-20','Pengeluaran bulanan'),
(11,11,1047000,'2026-07-20','Pengeluaran bulanan'),
(12,13,882000,'2026-07-20','Pengeluaran bulanan'),
(13,15,758000,'2026-07-20','Pengeluaran bulanan'),
(14,12,313000,'2026-07-20','Pengeluaran bulanan'),
(11,11,1187000,'2026-08-20','Pengeluaran bulanan'),
(12,13,999000,'2026-08-20','Pengeluaran bulanan'),
(13,15,859000,'2026-08-20','Pengeluaran bulanan'),
(14,12,355000,'2026-08-20','Pengeluaran bulanan'),
(11,11,1222000,'2026-09-20','Pengeluaran bulanan'),
(12,13,1029000,'2026-09-20','Pengeluaran bulanan'),
(13,15,884000,'2026-09-20','Pengeluaran bulanan'),
(14,12,365000,'2026-09-20','Pengeluaran bulanan'),
(11,11,1360000,'2026-10-20','Pengeluaran bulanan'),
(12,13,1146000,'2026-10-20','Pengeluaran bulanan'),
(13,15,986000,'2026-10-20','Pengeluaran bulanan'),
(14,12,408000,'2026-10-20','Pengeluaran bulanan'),
(13,15,205000,'2026-11-15','Langganan musik dan game'),
(11,11,450000,'2026-11-21','Belanja bulanan'),
(11,12,75000,'2026-11-22','Isi bensin'),
(12,14,300000,'2026-11-23','Bayar internet'),
(13,15,75000,'2026-11-24','Nonton film'),
(12,13,350000,'2026-11-24','Listrik'),
(11,11,25000,'2026-11-25','Makan siang'),
(3,5,205000,'2026-11-15','Langganan musik dan game'),
(1,1,450000,'2026-11-21','Belanja bulanan'),
(1,2,75000,'2026-11-22','Isi bensin'),
(2,4,300000,'2026-11-23','Bayar internet'),
(3,5,75000,'2026-11-24','Nonton film'),
(2,3,350000,'2026-11-24','Listrik'),
(1,1,25000,'2026-11-25','Makan siang');

INSERT INTO transfer (dari_kantong_id,ke_kantong_id,jumlah,tanggal) VALUES
(1,3,100000,'2026-11-20'),
(3,1,100000,'2026-11-25'),
(11,13,100000,'2026-11-20'),
(13,11,100000,'2026-11-25');
