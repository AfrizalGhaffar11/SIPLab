# SIPLab - Sistem Informasi Peminjaman Alat Laboratorium

Proyek UAS Praktek Pemrograman Berorientasi Objek (SOB213), Universitas Muria Kudus, Program Studi Sistem Informasi.

- Penyusun: Muhammad Afrizal Ghaffar
- NIM: 202553101 (kelas D)
- Varian soal: SIPLab (peminjaman alat laboratorium)

## Deskripsi

SIPLab membantu petugas laboratorium mencatat anggota (mahasiswa dan dosen), alat (elektronik dan non-elektronik), peminjaman banyak alat dalam satu transaksi, pengembalian beserta denda keterlambatan, dan laporan yang bisa dipratinjau, dicetak, atau diekspor ke PDF.

## Teknologi

| Komponen | Yang dipakai |
|---|---|
| Bahasa | Java (JDK 25 Temurin; kode kompatibel Java 17+) |
| Tampilan | Java Swing (kode manual, tanpa GUI builder) |
| Database | MariaDB 10.4 (XAMPP), kompatibel MySQL |
| Koneksi | JDBC dengan MySQL Connector/J 26.10.0 (jar manual di folder `lib`, tanpa Maven) |
| Editor | Visual Studio Code |

## Fitur

- **Login petugas.** Kata sandi disimpan sebagai hash (SHA-256), bukan teks biasa.
- **Master Anggota** (mahasiswa dan dosen): tambah, cari, ubah, hapus, dengan validasi nama, No. HP, dan NIM/NIDN (unik).
- **Master Alat** (elektronik dan non-elektronik): tambah, cari, ubah, hapus, dengan validasi kode unik dan stok tidak negatif.
- **Peminjaman** (transaksi master-detail): satu transaksi berisi beberapa alat. Berjalan dalam satu transaksi database (commit atau rollback), stok berkurang otomatis, dan batas pinjam diperiksa.
- **Pengembalian**: kembali sebagian atau semua, denda dihitung otomatis, stok bertambah, status berubah menjadi Kembali bila semua alat sudah kembali.
- **Laporan**: L1 Bukti Peminjaman dan L2 Rekap Peminjaman per Periode, dengan pratinjau, cetak, dan ekspor PDF.
- **Beranda**: ringkasan jumlah anggota, jenis alat, alat sedang dipinjam, total denda, stok, dan transaksi terbaru.

## Aturan bisnis

| Jenis anggota | Batas alat | Lama pinjam |
|---|---|---|
| Mahasiswa | 2 alat | 3 hari |
| Dosen | 5 alat | 7 hari |

| Jenis alat | Denda keterlambatan |
|---|---|
| Elektronik | Rp5.000 per unit per hari |
| Non-elektronik | Rp2.000 per unit per hari |

## Cara menjalankan

1. Nyalakan MySQL di XAMPP, buka phpMyAdmin, lalu impor `sql/siplab.sql` (database `siplab` dibuat oleh skrip).
2. Periksa `db.properties` (user `root`, password kosong, database `siplab`). Sesuaikan bila berbeda.
3. Pastikan `lib/mysql-connector-j-26.10.0.jar` ada.
4. Dari folder proyek, compile dan jalankan:

```
javac -cp "lib/*" -d out $(find siplab -name "*.java")
java -cp "out:lib/*" siplab.Main
```

   Di Windows, pemisah classpath adalah titik koma: `"out;lib/*"`.
   Atau di VS Code: buka `siplab/Main.java`, lalu klik **Run**.

5. Login dengan akun contoh: `admin` / `admin123`.

Demo polymorphism di konsol (tanpa database):

```
java -cp "out:lib/*" siplab.Main --demo
```

## Struktur proyek

```
SIPLab/
  siplab/
    Main.java                 titik masuk aplikasi (juga mode --demo)
    DemoPolimorfisme.java     demo polymorphism di konsol
    model/                    class domain: Anggota (abstract), Mahasiswa, Dosen,
                              Alat (abstract), AlatElektronik, AlatNonElektronik,
                              Peminjaman, DetailPeminjaman, Petugas, StatusPeminjaman, RekapAnggota
    dao/                      akses database JDBC: Dao<T>, AnggotaDao, AlatDao,
                              PeminjamanDao, PetugasDao, LaporanDao
    service/                  aturan bisnis: PeminjamanService (transaksi), LaporanService
    util/                     Koneksi, Hash, Pesan, PdfSederhana
    view/                     tampilan Swing: LoginFrame, MainFrame, panel-panel, PreviewLaporanDialog, Tema, Ui
  sql/siplab.sql              DDL 5 tabel dan data contoh
  lib/                        MySQL Connector/J (jar)
  db.properties               pengaturan koneksi database
```

## Konsep PBO yang dipakai

- **Encapsulation**: atribut model `private`, setter memvalidasi nilai (misalnya stok tidak boleh negatif).
- **Inheritance**: `Mahasiswa` dan `Dosen` mewarisi `Anggota`; `AlatElektronik` dan `AlatNonElektronik` mewarisi `Alat`.
- **Polymorphism**: batas pinjam, lama pinjam, dan denda dihitung lewat method yang di-`@Override` per subclass, tanpa `instanceof`.
- **Abstract class dan interface**: `Anggota`, `Alat`, dan interface generik `Dao<T>`.
- **Overloading**: constructor dan method `cari(...)` yang diberi beberapa bentuk parameter.
- **Exception handling**: kesalahan input dan database ditangkap dan ditampilkan sebagai pesan yang mudah dipahami.

## Tampilan dan hasil pengujian

Bagian ini memuat bukti hasil uji (tangkapan layar dari aplikasi yang berjalan) sehingga hasilnya dapat dilihat tanpa menjalankan aplikasi. Semua gambar ada di folder [`docs`](docs). Kolom "Waktu uji" menunjukkan kapan tangkapan layar diambil.

### Tampilan utama

| Form login | Beranda |
|---|---|
| ![Form login](docs/01-login.jpg) | ![Beranda](docs/02-beranda.jpg) |

**Koneksi database mati.** Bila MySQL belum berjalan, aplikasi tidak crash dan menampilkan pesan yang menjelaskan langkah pemeriksaan.

![Pesan galat saat MySQL mati](docs/03-galat-mysql-mati.jpg)

### Ringkasan hasil uji

| No | Skenario | Hasil yang diharapkan | Hasil aktual | Waktu uji | Bukti |
|---|---|---|---|---|---|
| 1 | Simpan anggota valid | Data tersimpan dan tampil di tabel | Sesuai | Hari 3 (21 Des) | [gambar](docs/10-anggota-simpan-berhasil.jpg), [gambar](docs/11-anggota-daftar-setelah-simpan.jpg) |
| 2 | Filter jenis Mahasiswa dan Dosen | Tabel hanya menampilkan jenis yang dipilih | Sesuai | Hari 3 (21 Des) | [gambar](docs/12-anggota-filter-mahasiswa.jpg), [gambar](docs/13-anggota-filter-mahasiswa-id7.jpg), [gambar](docs/14-anggota-filter-dosen.jpg) |
| 3 | Cari anggota berdasarkan nama | Hanya data yang cocok tampil | Sesuai | Hari 5 (23 Des) | [gambar](docs/15-anggota-cari-nama.jpg) |
| 4 | Ubah data anggota | Data berubah di tabel | Sesuai | Hari 3 (21 Des) | [gambar](docs/16-anggota-ubah-berhasil.jpg), [gambar](docs/17-anggota-daftar-setelah-ubah.jpg), [gambar](docs/18-anggota-daftar-semua.jpg) |
| 5 | Hapus anggota | Ada konfirmasi, data hilang dari tabel | Sesuai | Hari 5 (23 Des) | [gambar](docs/19-anggota-hapus-konfirmasi.jpg), [gambar](docs/20-anggota-setelah-hapus.jpg) |
| 6 | Jenis anggota belum dipilih | Ditolak: "Pilih jenis anggota terlebih dahulu (Mahasiswa atau Dosen)." | Sesuai | Hari 3 (21 Des) | [gambar](docs/21-anggota-validasi-jenis-kosong.jpg) |
| 7 | Nama anggota kosong | Ditolak: "Nama tidak boleh kosong." | Sesuai | Hari 3 (21 Des) | [gambar](docs/22-anggota-validasi-nama-kosong.jpg) |
| 8 | No. HP berisi huruf (`081abc`) | Ditolak: "No. HP harus berupa angka 8-15 digit." | Sesuai | Hari 5 (23 Des) | [gambar](docs/23-anggota-validasi-no-hp.jpg) |
| 9 | Jenis alat belum dipilih | Ditolak: "Pilih jenis alat terlebih dahulu (Elektronik atau Non-elektronik)." | Sesuai | Hari 5 (23 Des) | [gambar](docs/30-alat-validasi-jenis.jpg) |
| 10 | Dosen meminjam 6 unit (batas 5) | Ditolak: batas pinjam dosen 5 alat | Sesuai | Hari 4 | [gambar](docs/50-batas-pinjam-dosen.jpg) |
| 11 | Stok tidak cukup di tengah transaksi | Ditolak, seluruh transaksi di-rollback, stok tidak berubah | Sesuai | Hari 4 | [gambar](docs/51-rollback-stok-kurang.jpg) |
| 12 | Pengembalian sebagian lalu sisanya (telat 1 hari) | Status menjadi Kembali setelah semua kembali, denda Rp10.000 | Sesuai | Hari 4 | [gambar](docs/52-pengembalian-sebagian-dan-semua.jpg) |
| 13 | Mengembalikan transaksi yang sudah kembali | Ditolak: "Tidak ada alat yang perlu dikembalikan." | Sesuai | Hari 4 | [gambar](docs/53-kembali-dua-kali.jpg) |
| 14 | Stok akhir setelah semua uji | Stok kembali ke jumlah awal | Sesuai | Hari 4 | [gambar](docs/54-data-stok-akhir.jpg), [gambar](docs/55-query-transaksi-phpmyadmin.jpg) |
| 15 | Laporan L1: bukti peminjaman No. 10 | Pratinjau tampil, dapat dicetak dan diekspor PDF | Sesuai | Hari 5 (23 Des) | [gambar](docs/70-L1-preview-bukti-no10.jpg), [gambar](docs/71-L1-ekspor-pdf.jpg) |
| 16 | Laporan L2: rekap 2026-12-01 s.d. 2026-12-31 | 8 transaksi, 18 unit, denda Rp52.000 | Sesuai | Hari 5 (23 Des) | [gambar](docs/72-L2-preview-rekap-desember.jpg), [gambar](docs/73-L2-ekspor-pdf.jpg) |
| 17 | Hasil L2 dicocokkan dengan query SQL | Angka sama dengan hasil query | Sesuai | Hari 5 (23 Des) | [gambar](docs/74-L2-query-phpmyadmin.jpg) |
| 18 | Bukti peminjaman nomor yang tidak ada (99999) | Ditolak: "Transaksi nomor 99999 tidak ditemukan." | Sesuai | Hari 5 (23 Des) | [gambar](docs/75-galat-transaksi-tidak-ditemukan.jpg) |
| 19 | Rekap dengan tanggal akhir sebelum awal | Ditolak: "Tanggal akhir tidak boleh sebelum tanggal awal." | Sesuai | Hari 5 (23 Des) | [gambar](docs/76-galat-tanggal-akhir-sebelum-awal.jpg) |

### Bukti: master Anggota

**Simpan** (21 Desember 2026, Hari 3)

| Simpan berhasil | Daftar setelah simpan |
|---|---|
| ![Simpan berhasil](docs/10-anggota-simpan-berhasil.jpg) | ![Daftar setelah simpan](docs/11-anggota-daftar-setelah-simpan.jpg) |

**Filter dan cari**

| Filter Mahasiswa | Filter Mahasiswa, ID 7 tampil |
|---|---|
| ![Filter Mahasiswa](docs/12-anggota-filter-mahasiswa.jpg) | ![Filter Mahasiswa, ID 7 tampil](docs/13-anggota-filter-mahasiswa-id7.jpg) |

| Filter Dosen | Cari berdasarkan nama |
|---|---|
| ![Filter Dosen](docs/14-anggota-filter-dosen.jpg) | ![Cari berdasarkan nama](docs/15-anggota-cari-nama.jpg) |

**Ubah** (21 Desember 2026, Hari 3)

| Ubah berhasil | Daftar setelah ubah |
|---|---|
| ![Ubah berhasil](docs/16-anggota-ubah-berhasil.jpg) | ![Daftar setelah ubah](docs/17-anggota-daftar-setelah-ubah.jpg) |

![Daftar semua anggota](docs/18-anggota-daftar-semua.jpg)

**Hapus**

| Konfirmasi hapus | Setelah hapus |
|---|---|
| ![Konfirmasi hapus](docs/19-anggota-hapus-konfirmasi.jpg) | ![Setelah hapus](docs/20-anggota-setelah-hapus.jpg) |

**Validasi masukan**

| Jenis anggota belum dipilih | Nama kosong |
|---|---|
| ![Jenis anggota belum dipilih](docs/21-anggota-validasi-jenis-kosong.jpg) | ![Nama kosong](docs/22-anggota-validasi-nama-kosong.jpg) |

| No. HP berhuruf | Jenis alat belum dipilih |
|---|---|
| ![No. HP berhuruf](docs/23-anggota-validasi-no-hp.jpg) | ![Jenis alat belum dipilih](docs/30-alat-validasi-jenis.jpg) |

### Bukti: transaksi peminjaman dan pengembalian

Batas pinjam dosen (5 alat) diperiksa sebelum transaksi disimpan:

![Batas pinjam dosen](docs/50-batas-pinjam-dosen.jpg)

Rollback bila stok tidak cukup (atas: sebelum, tengah: pesan galat, bawah: sesudah, stok tetap):

![Rollback](docs/51-rollback-stok-kurang.jpg)

Pengembalian sebagian, lalu pengembalian sisanya dengan denda:

![Pengembalian](docs/52-pengembalian-sebagian-dan-semua.jpg)

Pengembalian dua kali ditolak:

![Kembali dua kali](docs/53-kembali-dua-kali.jpg)

Stok akhir dan pencocokan dengan query SQL:

![Stok akhir](docs/54-data-stok-akhir.jpg)
![Query transaksi](docs/55-query-transaksi-phpmyadmin.jpg)

### Bukti: laporan

**L1 Bukti Peminjaman** (pratinjau dan hasil ekspor PDF):

![L1 pratinjau](docs/70-L1-preview-bukti-no10.jpg)
![L1 ekspor PDF](docs/71-L1-ekspor-pdf.jpg)

**L2 Rekap Peminjaman per Periode** (pratinjau, hasil ekspor PDF, dan pencocokan dengan query SQL):

![L2 pratinjau](docs/72-L2-preview-rekap-desember.jpg)
![L2 ekspor PDF](docs/73-L2-ekspor-pdf.jpg)
![L2 query](docs/74-L2-query-phpmyadmin.jpg)

### Bukti: penanganan kesalahan pada laporan

| Nomor transaksi tidak ada | Tanggal akhir sebelum awal |
|---|---|
| ![Nomor transaksi tidak ada](docs/75-galat-transaksi-tidak-ditemukan.jpg) | ![Tanggal akhir sebelum awal](docs/76-galat-tanggal-akhir-sebelum-awal.jpg) |

## Basis data

Lima tabel: `petugas`, `anggota`, `alat`, `peminjaman`, `detail_peminjaman`. Relasi `peminjaman` ke `anggota` dan `petugas` (N:1), `detail_peminjaman` ke `peminjaman` (N:1) dan ke `alat` (N:1). Diagram ER dan Class Diagram ada di laporan.

## Catatan

- Data pada `sql/siplab.sql` adalah data contoh untuk pengujian.
- Berkas hasil ekspor PDF disimpan di folder yang dipilih saat ekspor.
