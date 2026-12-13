-- =====================================================================
-- KosanPro Desktop - Skrip Basis Data Tahap 2 (DDL + Data Uji)
-- Mitra    : Kontrakan Abah, Kuningan
-- Penyusun : Zaahdania Baity Agustine (NIM 20250810019, TINFC-2025-03)
-- DBMS     : MySQL / MariaDB (InnoDB, utf8mb4)
-- =====================================================================

CREATE DATABASE IF NOT EXISTS db_kosanpro
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_kosanpro;

DROP TABLE IF EXISTS fasilitas_kerusakan;
DROP TABLE IF EXISTS pembayaran;
DROP TABLE IF EXISTS sewa;
DROP TABLE IF EXISTS penyewa;
DROP TABLE IF EXISTS kamar;
DROP TABLE IF EXISTS pengguna;

-- 1. Akun pengguna aplikasi (kata sandi disimpan sebagai hash PBKDF2WithHmacSHA256)
CREATE TABLE pengguna (
  id_pengguna   INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nama_lengkap  VARCHAR(100) NOT NULL,
  username      VARCHAR(30)  NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  peran         ENUM('pemilik','pengelola') NOT NULL DEFAULT 'pengelola',
  aktif         TINYINT(1)   NOT NULL DEFAULT 1,
  PRIMARY KEY (id_pengguna),
  UNIQUE KEY uq_pengguna_username (username)
) ENGINE=InnoDB;

-- 2. Data kamar
CREATE TABLE kamar (
  id_kamar     INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  nomor_kamar  VARCHAR(10)   NOT NULL,
  tipe_kamar   VARCHAR(30)   NOT NULL,
  harga_sewa   DECIMAL(12,2) NOT NULL,
  status_kamar ENUM('kosong','terisi','perbaikan') NOT NULL DEFAULT 'kosong',
  keterangan   VARCHAR(255)  NULL,
  PRIMARY KEY (id_kamar),
  UNIQUE KEY uq_kamar_nomor (nomor_kamar)
) ENGINE=InnoDB;

-- 3. Data penyewa
CREATE TABLE penyewa (
  id_penyewa     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nama_penyewa   VARCHAR(100) NOT NULL,
  no_ktp         VARCHAR(20)  NOT NULL,
  no_hp          VARCHAR(15)  NOT NULL,
  alamat_asal    VARCHAR(255) NULL,
  pekerjaan      VARCHAR(50)  NULL,
  kontak_darurat VARCHAR(15)  NULL,
  tanggal_daftar DATE         NOT NULL,
  PRIMARY KEY (id_penyewa),
  UNIQUE KEY uq_penyewa_ktp (no_ktp)
) ENGINE=InnoDB;

-- 4. Transaksi sewa (relasi kamar dan penyewa)
CREATE TABLE sewa (
  id_sewa          INT UNSIGNED     NOT NULL AUTO_INCREMENT,
  id_kamar         INT UNSIGNED     NOT NULL,
  id_penyewa       INT UNSIGNED     NOT NULL,
  tanggal_masuk    DATE             NOT NULL,
  tanggal_keluar   DATE             NULL,
  tgl_jatuh_tempo  TINYINT UNSIGNED NOT NULL,
  harga_disepakati DECIMAL(12,2)    NOT NULL,
  deposit          DECIMAL(12,2)    NOT NULL DEFAULT 0,
  status_sewa      ENUM('aktif','selesai') NOT NULL DEFAULT 'aktif',
  PRIMARY KEY (id_sewa),
  KEY idx_sewa_kamar (id_kamar),
  KEY idx_sewa_penyewa (id_penyewa),
  CONSTRAINT fk_sewa_kamar FOREIGN KEY (id_kamar)
    REFERENCES kamar(id_kamar)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_sewa_penyewa FOREIGN KEY (id_penyewa)
    REFERENCES penyewa(id_penyewa)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 5. Pembayaran sewa bulanan
CREATE TABLE pembayaran (
  id_pembayaran  INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  id_sewa        INT UNSIGNED  NOT NULL,
  id_pengguna    INT UNSIGNED  NOT NULL,
  periode        DATE          NOT NULL COMMENT 'diisi tanggal 1 pada bulan tagihan',
  jumlah_tagihan DECIMAL(12,2) NOT NULL,
  jumlah_bayar   DECIMAL(12,2) NOT NULL DEFAULT 0,
  tanggal_bayar  DATE          NULL,
  metode_bayar   ENUM('tunai','transfer') NULL,
  status_bayar   ENUM('belum','sebagian','lunas') NOT NULL DEFAULT 'belum',
  PRIMARY KEY (id_pembayaran),
  UNIQUE KEY uq_pembayaran_periode (id_sewa, periode),
  KEY idx_pembayaran_pengguna (id_pengguna),
  CONSTRAINT fk_pembayaran_sewa FOREIGN KEY (id_sewa)
    REFERENCES sewa(id_sewa)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_pembayaran_pengguna FOREIGN KEY (id_pengguna)
    REFERENCES pengguna(id_pengguna)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. Fasilitas dan kerusakan kamar
CREATE TABLE fasilitas_kerusakan (
  id_laporan       INT UNSIGNED  NOT NULL AUTO_INCREMENT,
  id_kamar         INT UNSIGNED  NOT NULL,
  nama_fasilitas   VARCHAR(100)  NOT NULL,
  jenis_catatan    ENUM('fasilitas','kerusakan') NOT NULL,
  kondisi          ENUM('baik','rusak ringan','rusak berat') NOT NULL DEFAULT 'baik',
  tanggal_lapor    DATE          NOT NULL,
  deskripsi        VARCHAR(255)  NULL,
  status_perbaikan ENUM('menunggu','diproses','selesai') NOT NULL DEFAULT 'menunggu',
  biaya_perbaikan  DECIMAL(12,2) NOT NULL DEFAULT 0,
  PRIMARY KEY (id_laporan),
  KEY idx_fk_kamar (id_kamar),
  CONSTRAINT fk_fasilitas_kamar FOREIGN KEY (id_kamar)
    REFERENCES kamar(id_kamar)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =====================================================================
-- DATA UJI KONTRAKAN ABAH
-- Akun uji:
--   1) username: abah      | password: pemilik123   | peran: pemilik
--   2) username: pengelola | password: pengelola123 | peran: pengelola
-- =====================================================================

INSERT INTO pengguna (id_pengguna, nama_lengkap, username, password_hash, peran, aktif) VALUES
(1, 'Abah Udin (Pemilik)', 'abah', 'PBKDF2$65536$4vXnpF7l9UfqcvmZJJ0iqA==$84Inoa1O6+fvwg96w3MhYQ3elbNAVgoWt5RqZgc+nvQ=', 'pemilik', 1),
(2, 'Rudi Petugas', 'pengelola', 'PBKDF2$65536$24fPTVf7uV+yB2mlj6bAGg==$oxbiGz06czc9qKFXybiaeptN5zoAfdP+Uk+aOX7U8k4=', 'pengelola', 1),
(3, 'Dede (Nonaktif)', 'dede_lama', 'PBKDF2$65536$24fPTVf7uV+yB2mlj6bAGg==$oxbiGz06czc9qKFXybiaeptN5zoAfdP+Uk+aOX7U8k4=', 'pengelola', 0);

INSERT INTO kamar (id_kamar, nomor_kamar, tipe_kamar, harga_sewa, status_kamar, keterangan) VALUES
(1, 'A-01', 'Standar', 550000.00, 'terisi', 'Kasur busa, lemari kayu, kamar mandi dalam'),
(2, 'A-02', 'Standar', 550000.00, 'terisi', 'Kasur busa, lemari kayu, kamar mandi dalam'),
(3, 'A-03', 'Standar', 550000.00, 'terisi', 'Dekat gerbang depan'),
(4, 'A-04', 'Standar', 550000.00, 'kosong', 'Siap huni, baru dicat'),
(5, 'B-01', 'Besar', 700000.00, 'terisi', 'Ruang lebih luas, meja belajar, kipas angin'),
(6, 'B-02', 'Besar', 700000.00, 'terisi', 'Ruang lebih luas, jendela menghadap taman'),
(7, 'B-03', 'Besar', 700000.00, 'kosong', 'Siap huni'),
(8, 'B-04', 'Besar', 700000.00, 'perbaikan', 'Sedang perbaikan keran air kamar mandi');

INSERT INTO penyewa (id_penyewa, nama_penyewa, no_ktp, no_hp, alamat_asal, pekerjaan, kontak_darurat, tanggal_daftar) VALUES
(1, 'Ahmad Fauzi', '3208011205010001', '081234567801', 'Cirebon, Jawa Barat', 'Mahasiswa UNIKU', '081234567891', '2026-08-01'),
(2, 'Siti Rahmawati', '3208022408020002', '081345678902', 'Majalengka, Jawa Barat', 'Karyawan Swasta', '081345678992', '2026-08-15'),
(3, 'Budi Santoso', '3208031503000003', '085234567803', 'Indramayu, Jawa Barat', 'Teknisi Jaringan', '085234567893', '2026-09-01'),
(4, 'Dewi Lestari', '3208040811030004', '087712345604', 'Ciamis, Jawa Barat', 'Mahasiswa UNIKU', '087712345694', '2026-09-10'),
(5, 'Rizky Pratama', '3208051907990005', '082112345605', 'Tasikmalaya, Jawa Barat', 'Pegawai Toko', '082112345695', '2026-10-05'),
(6, 'Hendra Wijaya', '3208060304980006', '085712345606', 'Brebes, Jawa Tengah', 'Pedagang', '085712345696', '2026-05-01');

INSERT INTO sewa (id_sewa, id_kamar, id_penyewa, tanggal_masuk, tanggal_keluar, tgl_jatuh_tempo, harga_disepakati, deposit, status_sewa) VALUES
(1, 1, 1, '2026-08-01', NULL, 5, 550000.00, 200000.00, 'aktif'),
(2, 2, 2, '2026-08-15', NULL, 15, 550000.00, 200000.00, 'aktif'),
(3, 3, 3, '2026-09-01', NULL, 5, 550000.00, 200000.00, 'aktif'),
(4, 5, 4, '2026-09-10', NULL, 10, 700000.00, 250000.00, 'aktif'),
(5, 6, 5, '2026-10-05', NULL, 5, 700000.00, 250000.00, 'aktif'),
(6, 4, 6, '2026-05-01', '2026-09-30', 5, 500000.00, 200000.00, 'selesai');

INSERT INTO pembayaran (id_pembayaran, id_sewa, id_pengguna, periode, jumlah_tagihan, jumlah_bayar, tanggal_bayar, metode_bayar, status_bayar) VALUES
(1, 1, 1, '2026-10-01', 550000.00, 550000.00, '2026-10-04', 'tunai', 'lunas'),
(2, 1, 2, '2026-11-01', 550000.00, 550000.00, '2026-11-05', 'transfer', 'lunas'),
(3, 1, 2, '2026-12-01', 550000.00, 0.00, NULL, NULL, 'belum'),
(4, 2, 1, '2026-11-01', 550000.00, 550000.00, '2026-11-14', 'tunai', 'lunas'),
(5, 2, 2, '2026-12-01', 550000.00, 300000.00, '2026-12-10', 'tunai', 'sebagian'),
(6, 3, 2, '2026-11-01', 550000.00, 550000.00, '2026-11-05', 'transfer', 'lunas'),
(7, 3, 2, '2026-12-01', 550000.00, 0.00, NULL, NULL, 'belum'),
(8, 4, 1, '2026-11-01', 700000.00, 700000.00, '2026-11-09', 'transfer', 'lunas'),
(9, 4, 1, '2026-12-01', 700000.00, 700000.00, '2026-12-09', 'transfer', 'lunas'),
(10, 5, 2, '2026-12-01', 700000.00, 0.00, NULL, NULL, 'belum'),
(11, 6, 1, '2026-09-01', 500000.00, 500000.00, '2026-09-04', 'tunai', 'lunas');

INSERT INTO fasilitas_kerusakan (id_laporan, id_kamar, nama_fasilitas, jenis_catatan, kondisi, tanggal_lapor, deskripsi, status_perbaikan, biaya_perbaikan) VALUES
(1, 1, 'Kasur Busa & Dipan', 'fasilitas', 'baik', '2026-08-01', 'Kondisi baru terpasang sebelum penyewa masuk', 'selesai', 0.00),
(2, 2, 'Lampu Kamar 12W', 'kerusakan', 'rusak ringan', '2026-11-12', 'Lampu utama berkedip dan perlu diganti', 'selesai', 35000.00),
(3, 5, 'Kunci Pintu Utama', 'kerusakan', 'rusak ringan', '2026-11-28', 'Anak kunci agak macet saat diputar', 'diproses', 50000.00),
(4, 8, 'Keran Air Kamar Mandi', 'kerusakan', 'rusak berat', '2026-12-02', 'Keran patah sehingga air bocor terus-menerus', 'menunggu', 85000.00),
(5, 4, 'Lemari Kayu 2 Pintu', 'fasilitas', 'baik', '2026-12-05', 'Sudah dibersihkan dan siap digunakan penghuni baru', 'selesai', 0.00);
