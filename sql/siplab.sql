-- ============================================================
-- SIPLab - Sistem Informasi Peminjaman Alat Laboratorium
-- DDL 5 tabel + data contoh. MySQL 8 / MariaDB, engine InnoDB.
-- Jalankan:  mysql -u root -p < sql/siplab.sql
-- ============================================================

DROP DATABASE IF EXISTS siplab;
CREATE DATABASE siplab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE siplab;

-- ------------------------------------------------------------
-- 1. petugas (password disimpan sebagai hash SHA-256)
-- ------------------------------------------------------------
CREATE TABLE petugas (
    id        INT          NOT NULL AUTO_INCREMENT,
    username  VARCHAR(30)  NOT NULL,
    password  CHAR(64)     NOT NULL,
    nama      VARCHAR(80)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_petugas_username (username)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- 2. anggota (kolom jenis membedakan Mahasiswa / Dosen)
--    nomor_induk = NIM (mahasiswa) atau NIDN (dosen)
--    asal        = program studi (mahasiswa) atau unit (dosen)
-- ------------------------------------------------------------
CREATE TABLE anggota (
    id           INT          NOT NULL AUTO_INCREMENT,
    jenis        ENUM('MAHASISWA', 'DOSEN') NOT NULL,
    nama         VARCHAR(80)  NOT NULL,
    no_hp        VARCHAR(20)  NOT NULL,
    nomor_induk  VARCHAR(20)  NOT NULL,
    asal         VARCHAR(60)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_anggota_nomor_induk (nomor_induk)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- 3. alat (kolom jenis membedakan Elektronik / Non-elektronik)
-- ------------------------------------------------------------
CREATE TABLE alat (
    id     INT          NOT NULL AUTO_INCREMENT,
    jenis  ENUM('ELEKTRONIK', 'NONELEKTRONIK') NOT NULL,
    kode   VARCHAR(20)  NOT NULL,
    nama   VARCHAR(80)  NOT NULL,
    stok   INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uq_alat_kode (kode),
    CONSTRAINT ck_alat_stok CHECK (stok >= 0)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- 4. peminjaman (header transaksi)
-- ------------------------------------------------------------
CREATE TABLE peminjaman (
    no_transaksi  INT   NOT NULL AUTO_INCREMENT,
    tanggal       DATE  NOT NULL,
    id_anggota    INT   NOT NULL,
    id_petugas    INT   NOT NULL,
    status        ENUM('DIPINJAM', 'KEMBALI') NOT NULL DEFAULT 'DIPINJAM',
    PRIMARY KEY (no_transaksi),
    KEY idx_peminjaman_tanggal (tanggal),
    CONSTRAINT fk_peminjaman_anggota FOREIGN KEY (id_anggota) REFERENCES anggota (id),
    CONSTRAINT fk_peminjaman_petugas FOREIGN KEY (id_petugas) REFERENCES petugas (id)
) ENGINE = InnoDB;

-- ------------------------------------------------------------
-- 5. detail_peminjaman (composition: ikut terhapus bersama headernya)
-- ------------------------------------------------------------
CREATE TABLE detail_peminjaman (
    id            INT  NOT NULL AUTO_INCREMENT,
    no_transaksi  INT  NOT NULL,
    id_alat       INT  NOT NULL,
    jumlah        INT  NOT NULL,
    tgl_kembali   DATE NULL,
    denda         INT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (no_transaksi)
        REFERENCES peminjaman (no_transaksi) ON DELETE CASCADE,
    CONSTRAINT fk_detail_alat FOREIGN KEY (id_alat) REFERENCES alat (id),
    CONSTRAINT ck_detail_jumlah CHECK (jumlah > 0)
) ENGINE = InnoDB;

-- ============================================================
-- DATA CONTOH
-- ============================================================

-- Petugas  (admin / admin123  dan  petugas1 / petugas123)
INSERT INTO petugas (id, username, password, nama) VALUES
(1, 'admin',    SHA2('admin123', 256),    'Afrizal Ghaffar'),
(2, 'petugas1', SHA2('petugas123', 256),  'Ali Petugas');

-- Anggota (4 mahasiswa, 2 dosen)
INSERT INTO anggota (id, jenis, nama, no_hp, nomor_induk, asal) VALUES
(1, 'MAHASISWA', 'Muhammad Afrizal Ghaffar',              '081804117913', '202553101',  'Sistem Informasi'),
(2, 'MAHASISWA', 'Devi Meylani ',                         '081999502570', '202553102',  'Sistem Informasi'),
(3, 'MAHASISWA', 'David At Thoriq',                       '081234567803', '202551108',  'Teknik Informatika'),
(4, 'MAHASISWA', 'Muhammad Adib Rifan',                   '081234567804', '202452040',  'Teknik Elektro'),
(5, 'DOSEN',     'Dr. Eko Darmanto, S.Kom., M.Cs. MTA.',  '081234567805', '0608047901', 'Sistem Informasi'),
(6, 'DOSEN',     'Ir. Hendra Pratama, M.T.',              '081234567806', '0615057802', 'Teknik Elektro');

-- Alat (3 elektronik, 3 non-elektronik). Stok = stok saat ini setelah 3 transaksi contoh di bawah.
INSERT INTO alat (id, jenis, kode, nama, stok) VALUES
(1, 'ELEKTRONIK',    'AL-001', 'Osiloskop Digital',   3),   -- total 5, dipinjam 2 (transaksi 2)
(2, 'ELEKTRONIK',    'AL-002', 'Multimeter Digital', 10),   -- sudah dikembalikan (transaksi 1)
(3, 'ELEKTRONIK',    'AL-003', 'Power Supply DC',     5),   -- total 6, dipinjam 1 (transaksi 2)
(4, 'NONELEKTRONIK', 'AL-004', 'Breadboard',         15),   -- sudah dikembalikan (transaksi 1)
(5, 'NONELEKTRONIK', 'AL-005', 'Set Obeng Presisi',   7),   -- total 8, dipinjam 1 (transaksi 3)
(6, 'NONELEKTRONIK', 'AL-006', 'Set Kabel Jumper',   19);   -- total 20, dipinjam 1 (transaksi 3)

-- Transaksi 1: Mahasiswa (lama pinjam 3 hari), pinjam 1 Des, jatuh tempo 4 Des,
--              dikembalikan 6 Des -> terlambat 2 hari.
--              Denda: Multimeter 2 x 5.000 x 1 = 10.000 ; Breadboard 2 x 2.000 x 1 = 4.000
INSERT INTO peminjaman (no_transaksi, tanggal, id_anggota, id_petugas, status) VALUES
(1, '2026-12-01', 1, 1, 'KEMBALI');
INSERT INTO detail_peminjaman (no_transaksi, id_alat, jumlah, tgl_kembali, denda) VALUES
(1, 2, 1, '2026-12-06', 10000),
(1, 4, 1, '2026-12-06',  4000);

-- Transaksi 2: Dosen (lama pinjam 7 hari), pinjam 10 Des, jatuh tempo 17 Des, masih dipinjam.
INSERT INTO peminjaman (no_transaksi, tanggal, id_anggota, id_petugas, status) VALUES
(2, '2026-12-10', 5, 1, 'DIPINJAM');
INSERT INTO detail_peminjaman (no_transaksi, id_alat, jumlah, tgl_kembali, denda) VALUES
(2, 1, 2, NULL, 0),
(2, 3, 1, NULL, 0);

-- Transaksi 3: Mahasiswa, pinjam 15 Des, jatuh tempo 18 Des, masih dipinjam.
INSERT INTO peminjaman (no_transaksi, tanggal, id_anggota, id_petugas, status) VALUES
(3, '2026-12-15', 2, 2, 'DIPINJAM');
INSERT INTO detail_peminjaman (no_transaksi, id_alat, jumlah, tgl_kembali, denda) VALUES
(3, 6, 1, NULL, 0),
(3, 5, 1, NULL, 0);
