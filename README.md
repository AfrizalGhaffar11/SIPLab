# SIPLab - Sistem Informasi Peminjaman Alat Laboratorium

Proyek UAS Pemrograman Berorientasi Objek (SOB213).
Disusun oleh: Muhammad Afrizal Ghaffar, NIM 202553101.
Java 17+, Swing, MySQL/MariaDB (JDBC).

## Cara menjalankan
1. Nyalakan MySQL (XAMPP), lalu import `sql/siplab.sql` lewat phpMyAdmin.
2. Cek `db.properties` (user `root`, password kosong, database `siplab`).
3. Pastikan `lib/mysql-connector-j-26.10.0.jar` ada.
4. Buka folder di VS Code, lalu Run `siplab/Main.java`.
5. Login: `admin` / `admin123`.

## Struktur
- `siplab/model`: class model (Anggota, Mahasiswa, Dosen, Alat, dll.)
- `siplab/dao`: akses database (JDBC)
- `siplab/util`: Koneksi, Hash, Pesan
- `siplab/view`: tampilan Swing
- `sql/siplab.sql`: DDL 5 tabel dan data contoh