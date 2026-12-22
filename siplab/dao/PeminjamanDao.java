package siplab.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import siplab.model.Alat;
import siplab.model.Anggota;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.model.StatusPeminjaman;
import siplab.util.Koneksi;

/**
 * Akses data peminjaman (header + detail).
 * Method yang menerima Connection dipakai di dalam transaksi yang dikelola PeminjamanService.
 */
public class PeminjamanDao {

    private static final String SELECT_HEADER =
            "SELECT p.no_transaksi, p.tanggal, p.status, " + AnggotaDao.KOLOM + ", "
                    + "t.id AS t_id, t.username AS t_username, t.nama AS t_nama "
                    + "FROM peminjaman p "
                    + "JOIN anggota a ON a.id = p.id_anggota "
                    + "JOIN petugas t ON t.id = p.id_petugas ";

    private static final String SELECT_DETAIL =
            "SELECT d.id AS d_id, d.jumlah AS d_jumlah, d.tgl_kembali AS d_tgl_kembali, d.denda AS d_denda, "
                    + AlatDao.KOLOM + " "
                    + "FROM detail_peminjaman d "
                    + "JOIN alat al ON al.id = d.id_alat "
                    + "WHERE d.no_transaksi = ? ORDER BY d.id";

    // ------------------------------------------------------------------ tulis (dalam transaksi)

    /** Menyimpan header; nomor transaksi hasil auto-increment diisikan ke objek dan dikembalikan. */
    public int simpanHeader(Connection koneksi, Peminjaman p) throws SQLException {
        String sql = "INSERT INTO peminjaman (tanggal, id_anggota, id_petugas, status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(p.getTanggal()));
            ps.setInt(2, p.getAnggota().getId());
            ps.setInt(3, p.getPetugas().getId());
            ps.setString(4, p.getStatus().name());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (!kunci.next()) {
                    throw new SQLException("Nomor transaksi tidak diperoleh dari database.");
                }
                p.setNo(kunci.getInt(1));
                return p.getNo();
            }
        }
    }

    public void simpanDetail(Connection koneksi, int noTransaksi, DetailPeminjaman d) throws SQLException {
        String sql = "INSERT INTO detail_peminjaman (no_transaksi, id_alat, jumlah) VALUES (?, ?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, noTransaksi);
            ps.setInt(2, d.getAlat().getId());
            ps.setInt(3, d.getJumlah());
            ps.executeUpdate();
        }
    }

    /**
     * Mencatat pengembalian satu detail. Kondisi "tgl_kembali IS NULL" mencegah detail
     * yang sama dikembalikan dua kali (stok tidak akan bertambah ganda).
     *
     * @return true bila baris benar-benar berubah
     */
    public boolean ubahPengembalian(Connection koneksi, int idDetail, LocalDate tglKembali, int denda)
            throws SQLException {
        String sql = "UPDATE detail_peminjaman SET tgl_kembali = ?, denda = ? "
                + "WHERE id = ? AND tgl_kembali IS NULL";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tglKembali));
            ps.setInt(2, denda);
            ps.setInt(3, idDetail);
            return ps.executeUpdate() == 1;
        }
    }

    public int hitungDetailBelumKembali(Connection koneksi, int noTransaksi) throws SQLException {
        String sql = "SELECT COUNT(*) FROM detail_peminjaman WHERE no_transaksi = ? AND tgl_kembali IS NULL";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, noTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void ubahStatus(Connection koneksi, int noTransaksi, StatusPeminjaman status) throws SQLException {
        String sql = "UPDATE peminjaman SET status = ? WHERE no_transaksi = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, noTransaksi);
            ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ baca

    /** Jumlah unit milik anggota yang masih dipinjam (belum dikembalikan). */
    public int hitungUnitDipinjam(Connection koneksi, int idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah), 0) "
                + "FROM detail_peminjaman d "
                + "JOIN peminjaman p ON p.no_transaksi = d.no_transaksi "
                + "WHERE p.id_anggota = ? AND d.tgl_kembali IS NULL";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** F1 overloading: versi yang membuka koneksi sendiri. */
    public int hitungUnitDipinjam(int idAnggota) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return hitungUnitDipinjam(c, idAnggota);
        }
    }

    public Peminjaman cariById(int noTransaksi) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            List<Peminjaman> hasil = muat(c, "WHERE p.no_transaksi = ? ", noTransaksi, null);
            return hasil.isEmpty() ? null : hasil.get(0);
        }
    }

    /** Semua transaksi, terbaru di atas. */
    public List<Peminjaman> cariSemua() throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return muat(c, "", 0, null);
        }
    }

    /** F1 overloading: filter berdasarkan status. */
    public List<Peminjaman> cari(StatusPeminjaman status) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return muat(c, "WHERE p.status = ? ", 0, status.name());
        }
    }

    private List<Peminjaman> muat(Connection koneksi, String where, int noTransaksi, String status)
            throws SQLException {
        List<Peminjaman> hasil = new ArrayList<>();
        String sql = SELECT_HEADER + where + "ORDER BY p.no_transaksi DESC";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            if (noTransaksi > 0) {
                ps.setInt(1, noTransaksi);
            } else if (status != null) {
                ps.setString(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Anggota anggota = AnggotaDao.dariBaris(rs);
                    Petugas petugas = new Petugas(rs.getInt("t_id"), rs.getString("t_username"), null,
                            rs.getString("t_nama"));
                    Peminjaman p = new Peminjaman(rs.getInt("no_transaksi"),
                            rs.getDate("tanggal").toLocalDate(), anggota, petugas,
                            StatusPeminjaman.valueOf(rs.getString("status")));
                    hasil.add(p);
                }
            }
        }
        for (Peminjaman p : hasil) {
            muatDetail(koneksi, p);
        }
        return hasil;
    }

    private void muatDetail(Connection koneksi, Peminjaman p) throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(SELECT_DETAIL)) {
            ps.setInt(1, p.getNo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Alat alat = AlatDao.dariBaris(rs);
                    Date kembali = rs.getDate("d_tgl_kembali");
                    p.tambahDetail(rs.getInt("d_id"), alat, rs.getInt("d_jumlah"),
                            kembali == null ? null : kembali.toLocalDate(), rs.getInt("d_denda"));
                }
            }
        }
    }
}
