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

Bagian ini memuat bukti hasil uji (tangkapan layar dari aplikasi yang berjalan) sehingga hasilnya dapat dilihat tanpa menjalankan aplikasi. Semua gambar ada di folder [`docs`](docs). Kolom "Waktu uji" menunjukkan kapan tangkapan layar diambil (tanggal juga terlihat pada header aplikasi di setiap gambar).

### Tampilan utama

| Form login | Beranda |
|---|---|
| ![Form login](docs/01-login.jpg) | ![Beranda](docs/02-beranda.jpg) |

**Koneksi database mati.** Bila MySQL belum berjalan, aplikasi tidak crash dan menampilkan pesan yang menjelaskan langkah pemeriksaan.

![Pesan galat saat MySQL mati](docs/03-galat-mysql-mati.jpg)

### Uji black-box

Tabel ini sama dengan Bagian 7.1 laporan (18 kasus uji). Kolom "Bukti" menaut ke tangkapan layar di folder `docs`. Gambar bukti mencantumkan tanggal pada header aplikasi, jadi waktu pengambilannya dapat dicocokkan. Uji nomor 1 memakai data berbeda dengan Gambar 12 di laporan (hasilnya sama).

| No | Fitur | Skenario | Input | Hasil yang diharapkan | Hasil aktual | Lulus | Bukti |
|---|---|---|---|---|---|---|---|
| 1 | Anggota | Simpan data valid | Mahasiswa; Ali Akbar Jendral Nusantara; 081905066431; NIM 202553100; Sistem Informasi | Data tersimpan dan tampil di tabel | Muncul "Anggota Ali Akbar Jendral Nusantara berhasil disimpan." dan baris baru tampil di tabel | ☑ | [gambar](docs/10-anggota-simpan-berhasil.jpg), [gambar](docs/11-anggota-daftar-setelah-simpan.jpg) |
| 2 | Anggota | Simpan dengan nama kosong | Nama dikosongkan (No. HP `abc`) | Ditolak: "Nama tidak boleh kosong." | Muncul peringatan "Nama tidak boleh kosong." | ☑ | [gambar](docs/22-anggota-validasi-nama-kosong.jpg) |
| 3 | Anggota | NIM duplikat | NIM 202553101 (sudah ada) | Ditolak: "NIM/NIDN 202553101 sudah terdaftar." | Muncul peringatan "NIM/NIDN 202553101 sudah terdaftar." | ☑ | [gambar](docs/24-anggota-validasi-nim-duplikat.jpg) |
| 4 | Anggota | No. HP berisi huruf | No. HP `abc` dan `081abc` | Ditolak: "No. HP harus berupa angka 8-15 digit." | Ditolak dengan "No. HP harus berupa angka 8-15 digit." | ☑ | [gambar](docs/25-anggota-validasi-no-hp-hari3.jpg), [gambar](docs/23-anggota-validasi-no-hp.jpg) |
| 5 | Alat | Jenis tidak dipilih | Jenis dikosongkan, kode dan nama diisi | Ditolak: pilih jenis terlebih dahulu | Muncul "Pilih jenis alat terlebih dahulu (Elektronik atau Non-elektronik)." | ☑ | [gambar](docs/36-alat-validasi-jenis-hari4.jpg), [gambar](docs/30-alat-validasi-jenis.jpg) |
| 6 | Alat | Kode duplikat | Kode AL-001 (sudah ada) | Ditolak: kode sudah terdaftar | Muncul peringatan "Kode alat AL-001 sudah dipakai." | ☑ | [gambar](docs/34-alat-validasi-kode-duplikat-hari3.jpg), [gambar](docs/33-alat-validasi-kode-duplikat.jpg) |
| 7 | Alat | Stok negatif | Stok -1 | Ditolak: "Stok tidak boleh negatif." | Muncul peringatan "Stok tidak boleh negatif." | ☑ | [gambar](docs/38-alat-validasi-stok-negatif-hari3.jpg), [gambar](docs/35-alat-validasi-stok-negatif.jpg) |
| 8 | Peminjaman | Dosen melebihi batas pinjam | Hendra (Dosen); Osiloskop 6 unit | Ditolak: total 6 melebihi batas 5 alat | Ditolak dengan "Batas pinjam dosen adalah 5 alat. Sedang dipinjam 0, akan dipinjam 6 (total 6)." | ☑ | [gambar](docs/50-batas-pinjam-dosen.jpg) |
| 9 | Peminjaman | Stok kurang dan rollback | Hendra; Multimeter 1 unit lalu Osiloskop 4 unit (stok Osiloskop 3) | Ditolak; stok Multimeter tetap 10 | Muncul "Stok alat Osiloskop Digital tidak cukup untuk 4 unit."; stok Multimeter 10 dan Osiloskop 3 tidak berubah | ☑ | [gambar](docs/51-rollback-stok-kurang.jpg) |
| 10 | Pengembalian | Terlambat, denda polimorfis | Transaksi 00006 (Hendra, jatuh tempo 2026-12-17) dikembalikan 2026-12-19 | Multimeter Rp10.000 + Breadboard Rp4.000 = Rp14.000 (telat 2 hari) | Total denda Rp14.000, status Kembali | ☑ | Dicatat saat uji (tanpa tangkapan layar) |
| 11 | Peminjaman | Mahasiswa melebihi batas pinjam | Muhammad Afrizal Ghaffar (Mahasiswa); Power Supply 4 unit + Set Obeng 8 unit | Ditolak: total 12 melebihi batas 2 alat | Ditolak dengan "Batas pinjam mahasiswa adalah 2 alat. Sedang dipinjam 0, akan dipinjam 12 (total 12)." | ☑ | Dicatat saat uji (tanpa tangkapan layar) |
| 12 | Pengembalian | Kembali sebagian | Transaksi 00010: baris Breadboard dikembalikan 2026-12-23 | Denda Rp0; status tetap Dipinjam | Breadboard terisi tgl kembali 2026-12-23, denda Rp0, status 00010 masih Dipinjam | ☑ | [gambar](docs/52-pengembalian-sebagian-dan-semua.jpg) |
| 13 | Pengembalian | Kembali sisa, terlambat 1 hari | Transaksi 00010: Multimeter 2 unit dikembalikan 2026-12-30 (jatuh tempo 2026-12-29) | Denda 2 × Rp5.000 × 1 = Rp10.000; status Kembali | Denda Rp10.000, status Kembali, stok Multimeter kembali 10 | ☑ | [gambar](docs/52-pengembalian-sebagian-dan-semua.jpg) |
| 14 | Pengembalian | Kembali dua kali | Transaksi 00010 (sudah Kembali), klik Kembalikan Semua | Ditolak; stok tidak bertambah | Muncul "Tidak ada alat yang perlu dikembalikan."; stok tetap | ☑ | [gambar](docs/53-kembali-dua-kali.jpg) |
| 15 | Peminjaman | Format tanggal pinjam salah | Tanggal pinjam 22-12-2026 | Ditolak dengan pesan format | Muncul "Tanggal pinjam harus berformat yyyy-MM-dd, misalnya 2026-12-18." | ☑ | Dicatat saat uji (tanpa tangkapan layar) |
| 16 | Pengembalian | Tanggal kembali sebelum tanggal pinjam | Transaksi 00003 (pinjam 2026-12-15), tanggal kembali 2026-12-10 | Ditolak; transaksi tetap Dipinjam | Muncul "Tanggal kembali tidak boleh sebelum tanggal pinjam (2026-12-15)." | ☑ | Dicatat saat uji (tanpa tangkapan layar) |
| 17 | Laporan | Preview bukti nomor tidak ada | No. transaksi 99999 | Ditolak: "Transaksi nomor 99999 tidak ditemukan." | Muncul "Transaksi nomor 99999 tidak ditemukan." | ☑ | [gambar](docs/75-galat-transaksi-tidak-ditemukan.jpg) |
| 18 | Laporan | Rekap dengan tanggal akhir sebelum awal | Awal 2026-12-31, akhir 2026-12-01 | Ditolak: "Tanggal akhir tidak boleh sebelum tanggal awal." | Muncul "Tanggal akhir tidak boleh sebelum tanggal awal." | ☑ | [gambar](docs/76-galat-tanggal-akhir-sebelum-awal.jpg) |

### Uji tambahan (CRUD, laporan, dan temuan bug)

| No | Skenario | Hasil yang diharapkan | Hasil aktual | Waktu uji | Bukti |
|---|---|---|---|---|---|
| 1 | Filter jenis Mahasiswa dan Dosen | Tabel hanya menampilkan jenis yang dipilih | Sesuai | Hari 3 (21 Des) | [gambar](docs/12-anggota-filter-mahasiswa.jpg), [gambar](docs/13-anggota-filter-mahasiswa-id7.jpg), [gambar](docs/14-anggota-filter-dosen.jpg) |
| 2 | Cari anggota berdasarkan nama | Hanya data yang cocok tampil | Sesuai | Hari 5 (23 Des) | [gambar](docs/15-anggota-cari-nama.jpg) |
| 3 | Ubah data anggota | Data berubah di tabel | Sesuai | Hari 3 (21 Des) | [gambar](docs/16-anggota-ubah-berhasil.jpg), [gambar](docs/17-anggota-daftar-setelah-ubah.jpg), [gambar](docs/18-anggota-daftar-semua.jpg) |
| 4 | Hapus anggota | Ada konfirmasi, data hilang dari tabel | Sesuai | Hari 3 (21 Des) | [gambar](docs/27-anggota-pilih-baris-tampil-di-form.jpg), [gambar](docs/19-anggota-hapus-konfirmasi.jpg), [gambar](docs/20-anggota-setelah-hapus.jpg) |
| 5 | Hapus tanpa memilih baris | Ditolak: "Pilih baris anggota yang akan dihapus." | Sesuai | Hari 3 (21 Des) | [gambar](docs/26-anggota-hapus-tanpa-pilih-baris.jpg) |
| 6 | Jenis anggota belum dipilih | Ditolak: "Pilih jenis anggota terlebih dahulu (Mahasiswa atau Dosen)." | Sesuai | Hari 3 (21 Des) | [gambar](docs/21-anggota-validasi-jenis-kosong.jpg) |
| 7 | Simpan alat valid (elektronik dan non-elektronik) | Alat tersimpan dan tampil di tabel | Sesuai | Hari 3 (21 Des) | [gambar](docs/31-alat-simpan-function-generator.jpg), [gambar](docs/32-alat-simpan-set-tang-potong.jpg) |
| 8 | Nama alat kosong | Ditolak: "Nama alat tidak boleh kosong." | Sesuai | Hari 3 (21 Des) | [gambar](docs/39-alat-validasi-nama-kosong.jpg) |
| 9 | Stok bukan angka (`abc`) | Ditolak: "Stok harus berupa angka bulat." | Sesuai | Hari 3 (21 Des) | [gambar](docs/40-alat-validasi-stok-bukan-angka.jpg) |
| 10 | Jenis alat kosong ikut tersimpan (temuan bug Hari 3, sebelum diperbaiki) | Bug terbukti: data tersimpan walau jenis kosong; diperbaiki pada Bagian 8 laporan (Perbaikan 2) | Sesuai | Hari 3 (21 Des) | [gambar](docs/37-alat-bug-jenis-kosong-tersimpan.jpg) |
| 11 | Peminjaman tanpa menambah alat | Ditolak: "Tambahkan minimal satu alat." | Sesuai | Hari 4 (22 Des) | [gambar](docs/57-peminjaman-form-awal.jpg), [gambar](docs/56-peminjaman-validasi-tanpa-alat.jpg) |
| 12 | Stok akhir setelah semua uji transaksi | Stok kembali ke jumlah awal | Sesuai | Hari 4 (22 Des) | [gambar](docs/54-data-stok-akhir.jpg), [gambar](docs/55-query-transaksi-phpmyadmin.jpg) |
| 13 | Laporan L1: bukti peminjaman No. 10 | Pratinjau tampil, dapat dicetak dan diekspor PDF | Sesuai | Hari 5 (23 Des) | [gambar](docs/70-L1-preview-bukti-no10.jpg), [gambar](docs/71-L1-ekspor-pdf.jpg) |
| 14 | Laporan L2: rekap 2026-12-01 s.d. 2026-12-31 | 8 transaksi, 18 unit, denda Rp52.000 | Sesuai | Hari 5 (23 Des) | [gambar](docs/72-L2-preview-rekap-desember.jpg), [gambar](docs/73-L2-ekspor-pdf.jpg) |
| 15 | Hasil L2 dicocokkan dengan query SQL | Angka sama dengan hasil query | Sesuai | Hari 5 (23 Des) | [gambar](docs/74-L2-query-phpmyadmin.jpg) |

### Bukti: master Anggota

**Simpan**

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

**Ubah**

| Ubah berhasil | Daftar setelah ubah |
|---|---|
| ![Ubah berhasil](docs/16-anggota-ubah-berhasil.jpg) | ![Daftar setelah ubah](docs/17-anggota-daftar-setelah-ubah.jpg) |

![Daftar semua anggota](docs/18-anggota-daftar-semua.jpg)

**Hapus**

| Baris dipilih, data tampil di form | Hapus tanpa memilih baris |
|---|---|
| ![Baris dipilih, data tampil di form](docs/27-anggota-pilih-baris-tampil-di-form.jpg) | ![Hapus tanpa memilih baris](docs/26-anggota-hapus-tanpa-pilih-baris.jpg) |

| Konfirmasi hapus | Setelah hapus |
|---|---|
| ![Konfirmasi hapus](docs/19-anggota-hapus-konfirmasi.jpg) | ![Setelah hapus](docs/20-anggota-setelah-hapus.jpg) |

**Validasi masukan**

| Jenis anggota belum dipilih | Nama kosong |
|---|---|
| ![Jenis anggota belum dipilih](docs/21-anggota-validasi-jenis-kosong.jpg) | ![Nama kosong](docs/22-anggota-validasi-nama-kosong.jpg) |

| No. HP berhuruf (`abc`) | No. HP berhuruf (`081abc`) |
|---|---|
| ![No. HP berhuruf (`abc`)](docs/25-anggota-validasi-no-hp-hari3.jpg) | ![No. HP berhuruf (`081abc`)](docs/23-anggota-validasi-no-hp.jpg) |

![NIM sudah terdaftar](docs/24-anggota-validasi-nim-duplikat.jpg)

### Bukti: master Alat

**Simpan** (alat elektronik dan non-elektronik)

| Simpan alat elektronik | Simpan alat non-elektronik |
|---|---|
| ![Simpan alat elektronik](docs/31-alat-simpan-function-generator.jpg) | ![Simpan alat non-elektronik](docs/32-alat-simpan-set-tang-potong.jpg) |

**Validasi masukan**

| Jenis alat belum dipilih | Stok negatif |
|---|---|
| ![Jenis alat belum dipilih](docs/30-alat-validasi-jenis.jpg) | ![Stok negatif](docs/35-alat-validasi-stok-negatif.jpg) |

| Kode duplikat (21 Des) | Kode duplikat (24 Des) |
|---|---|
| ![Kode duplikat (21 Des)](docs/34-alat-validasi-kode-duplikat-hari3.jpg) | ![Kode duplikat (24 Des)](docs/33-alat-validasi-kode-duplikat.jpg) |

**Validasi lain dan perbaikan bug**

| Nama alat kosong | Stok bukan angka |
|---|---|
| ![Nama alat kosong](docs/39-alat-validasi-nama-kosong.jpg) | ![Stok bukan angka](docs/40-alat-validasi-stok-bukan-angka.jpg) |

Temuan bug Hari 3: jenis alat yang dikosongkan ikut tersimpan (kiri), lalu diperbaiki sehingga ditolak (kanan, 22 Desember):

| Sebelum perbaikan | Sesudah perbaikan |
|---|---|
| ![Sebelum perbaikan](docs/37-alat-bug-jenis-kosong-tersimpan.jpg) | ![Sesudah perbaikan](docs/36-alat-validasi-jenis-hari4.jpg) |

| Stok negatif (21 Des) | Stok negatif (24 Des) |
|---|---|
| ![Stok negatif (21 Des)](docs/38-alat-validasi-stok-negatif-hari3.jpg) | ![Stok negatif (24 Des)](docs/35-alat-validasi-stok-negatif.jpg) |

### Bukti: transaksi peminjaman dan pengembalian

Form Peminjaman dan validasi bila belum ada alat yang ditambahkan:

| Form Peminjaman | Tanpa alat ditolak |
|---|---|
| ![Form Peminjaman](docs/57-peminjaman-form-awal.jpg) | ![Tanpa alat ditolak](docs/56-peminjaman-validasi-tanpa-alat.jpg) |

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
