-- Kantongku untuk web hosting: pilih database di phpMyAdmin, lalu Import. Tanpa data contoh.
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
