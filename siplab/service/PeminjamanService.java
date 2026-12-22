package siplab.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collection;

import siplab.dao.AlatDao;
import siplab.dao.PeminjamanDao;
import siplab.model.Anggota;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.StatusPeminjaman;
import siplab.util.Koneksi;

/**
 * Aturan bisnis dan transaksi JDBC (D4).
 * Form tidak pernah menyentuh SQL; semua alur pinjam/kembali lewat class ini.
 */
public class PeminjamanService {

    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final AlatDao alatDao = new AlatDao();

    /**
     * Aturan batas pinjam. Dipisah sebagai method statis murni (tanpa database)
     * supaya mudah diuji. Batas ditentukan polimorfis oleh {@link Anggota#getBatasPinjam()}.
     *
     * @param sedangDipinjam unit milik anggota yang belum dikembalikan
     * @param unitBaru       unit pada peminjaman yang sedang dibuat
     */
    public static void periksaBatas(Anggota anggota, int sedangDipinjam, int unitBaru) {
        int batas = anggota.getBatasPinjam();
        if (sedangDipinjam + unitBaru > batas) {
            throw new IllegalArgumentException(String.format(
                    "Batas pinjam %s adalah %d alat. Sedang dipinjam %d, akan dipinjam %d (total %d).",
                    anggota.getJenis().toLowerCase(), batas, sedangDipinjam, unitBaru,
                    sedangDipinjam + unitBaru));
        }
    }

    /**
     * Menyimpan peminjaman baru: header + semua detail + pengurangan stok dalam SATU transaksi.
     * Bila ada kegagalan (stok kurang, error SQL) seluruh perubahan dibatalkan (rollback).
     *
     * @return nomor transaksi
     * @throws IllegalArgumentException bila melanggar aturan bisnis (pesan siap ditampilkan)
     */
    public int pinjam(Peminjaman p) throws SQLException {
        if (p.getAnggota() == null) {
            throw new IllegalArgumentException("Anggota harus dipilih.");
        }
        if (p.getPetugas() == null) {
            throw new IllegalArgumentException("Petugas belum login.");
        }
        if (p.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu alat.");
        }

        try (Connection koneksi = Koneksi.getConnection()) {
            koneksi.setAutoCommit(false);
            try {
                int sedangDipinjam = peminjamanDao.hitungUnitDipinjam(koneksi, p.getAnggota().getId());
                periksaBatas(p.getAnggota(), sedangDipinjam, p.getTotalUnit());

                int no = peminjamanDao.simpanHeader(koneksi, p);
                for (DetailPeminjaman d : p.getDetails()) {
                    if (!alatDao.kurangiStok(koneksi, d.getAlat().getId(), d.getJumlah())) {
                        throw new IllegalArgumentException(
                                "Stok alat " + d.getAlat().getNama() + " tidak cukup untuk " + d.getJumlah() + " unit.");
                    }
                    peminjamanDao.simpanDetail(koneksi, no, d);
                }
                koneksi.commit();
                return no;
            } catch (SQLException | RuntimeException e) {
                koneksi.rollback();
                throw e;
            }
        }
    }

    /**
     * Mencatat pengembalian: hitung denda polimorfis, tambah stok, perbarui status.
     *
     * @param idDetail id detail yang dikembalikan; null = semua yang belum kembali
     * @return total denda dari detail yang dikembalikan kali ini
     */
    public int kembalikan(int noTransaksi, LocalDate tglKembali, Collection<Integer> idDetail) throws SQLException {
        if (tglKembali == null) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh kosong.");
        }
        Peminjaman p = peminjamanDao.cariById(noTransaksi);
        if (p == null) {
            throw new IllegalArgumentException("Transaksi nomor " + noTransaksi + " tidak ditemukan.");
        }
        if (tglKembali.isBefore(p.getTanggal())) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam ("
                    + p.getTanggal() + ").");
        }

        int totalDenda = 0;
        int diproses = 0;
        try (Connection koneksi = Koneksi.getConnection()) {
            koneksi.setAutoCommit(false);
            try {
                for (DetailPeminjaman d : p.getDetails()) {
                    boolean dipilih = idDetail == null || idDetail.contains(d.getId());
                    if (!dipilih || d.sudahKembali()) {
                        continue;
                    }
                    // dynamic binding: denda dihitung oleh subclass Alat yang sesuai
                    int denda = d.kembalikan(p.getJatuhTempo(), tglKembali);
                    if (peminjamanDao.ubahPengembalian(koneksi, d.getId(), tglKembali, denda)) {
                        alatDao.tambahStok(koneksi, d.getAlat().getId(), d.getJumlah());
                        totalDenda += denda;
                        diproses++;
                    }
                }
                if (diproses == 0) {
                    throw new IllegalArgumentException("Tidak ada alat yang perlu dikembalikan.");
                }
                if (peminjamanDao.hitungDetailBelumKembali(koneksi, noTransaksi) == 0) {
                    peminjamanDao.ubahStatus(koneksi, noTransaksi, StatusPeminjaman.KEMBALI);
                }
                koneksi.commit();
                return totalDenda;
            } catch (SQLException | RuntimeException e) {
                koneksi.rollback();
                throw e;
            }
        }
    }
}
