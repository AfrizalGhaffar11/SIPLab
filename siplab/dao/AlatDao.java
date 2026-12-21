package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.util.Koneksi;

/** CRUD Alat + operasi stok yang ikut dalam transaksi peminjaman. */
public class AlatDao implements Dao<Alat> {

    /** Kolom dengan alias; tabel alat di-alias "al" (dipakai juga di query JOIN PeminjamanDao). */
    public static final String KOLOM = "al.id AS al_id, al.jenis AS al_jenis, al.kode AS al_kode, "
            + "al.nama AS al_nama, al.stok AS al_stok";

    private static final String SELECT = "SELECT " + KOLOM + " FROM alat al ";

    public static Alat dariBaris(ResultSet rs) throws SQLException {
        int id = rs.getInt("al_id");
        String jenis = rs.getString("al_jenis");
        String kode = rs.getString("al_kode");
        String nama = rs.getString("al_nama");
        int stok = rs.getInt("al_stok");
        return switch (jenis) {
            case AlatElektronik.JENIS -> new AlatElektronik(id, kode, nama, stok);
            case AlatNonElektronik.JENIS -> new AlatNonElektronik(id, kode, nama, stok);
            default -> throw new SQLException("Jenis alat tidak dikenal: " + jenis);
        };
    }

    @Override
    public void simpan(Alat a) throws SQLException {
        periksaKodeDuplikat(a);
        String sql = "INSERT INTO alat (jenis, kode, nama, stok) VALUES (?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getKode());
            ps.setString(3, a.getNama());
            ps.setInt(4, a.getStok());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    a.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Alat a) throws SQLException {
        periksaKodeDuplikat(a);
        String sql = "UPDATE alat SET jenis = ?, kode = ?, nama = ?, stok = ? WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getKode());
            ps.setString(3, a.getNama());
            ps.setInt(4, a.getStok());
            ps.setInt(5, a.getId());
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Data alat tidak ditemukan (mungkin sudah dihapus).");
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM alat WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                    "Alat tidak dapat dihapus karena sudah dipakai pada transaksi peminjaman.");
        }
    }

    @Override
    public List<Alat> cariSemua() throws SQLException {
        return cari("", null);
    }

    /** F1 overloading: cari berdasarkan kode atau nama. */
    public List<Alat> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, null);
    }

    /** F1 overloading: cari + filter jenis (ELEKTRONIK/NONELEKTRONIK; null atau kosong = semua). */
    public List<Alat> cari(String kataKunci, String jenis) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE (al.kode LIKE ? OR al.nama LIKE ?)");
        boolean pakaiJenis = jenis != null && !jenis.isBlank();
        if (pakaiJenis) {
            sql.append(" AND al.jenis = ?");
        }
        sql.append(" ORDER BY al.kode");

        String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        List<Alat> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (pakaiJenis) {
                ps.setString(3, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
            }
        }
        return hasil;
    }

    public Alat cariById(int id) throws SQLException {
        String sql = SELECT + "WHERE al.id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        }
    }

    /**
     * Mengurangi stok pada koneksi transaksi yang sedang berjalan.
     * Kondisi "stok >= ?" membuat pengurangan atomik: bila stok tidak cukup, tidak ada baris yang berubah.
     *
     * @return true bila stok berhasil dikurangi
     */
    public boolean kurangiStok(Connection koneksi, int idAlat, int jumlah) throws SQLException {
        String sql = "UPDATE alat SET stok = stok - ? WHERE id = ? AND stok >= ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idAlat);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() == 1;
        }
    }

    public void tambahStok(Connection koneksi, int idAlat, int jumlah) throws SQLException {
        String sql = "UPDATE alat SET stok = stok + ? WHERE id = ?";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setInt(2, idAlat);
            ps.executeUpdate();
        }
    }

    private void periksaKodeDuplikat(Alat a) throws SQLException {
        String sql = "SELECT COUNT(*) FROM alat WHERE kode = ? AND id <> ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getKode());
            ps.setInt(2, a.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalArgumentException("Kode alat " + a.getKode() + " sudah dipakai.");
                }
            }
        }
    }
}
