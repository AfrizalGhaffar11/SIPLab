package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.util.Koneksi;

/** CRUD Anggota. Semua query memakai PreparedStatement dan try-with-resources. */
public class AnggotaDao implements Dao<Anggota> {

    /** Daftar kolom dengan alias, dipakai juga oleh query JOIN di PeminjamanDao (tabel di-alias "a"). */
    public static final String KOLOM = "a.id AS a_id, a.jenis AS a_jenis, a.nama AS a_nama, "
            + "a.no_hp AS a_no_hp, a.nomor_induk AS a_nomor_induk, a.asal AS a_asal";

    private static final String SELECT = "SELECT " + KOLOM + " FROM anggota a ";

    /** Membuat objek Mahasiswa/Dosen dari satu baris hasil query (kolom beralias a_*). */
    public static Anggota dariBaris(ResultSet rs) throws SQLException {
        int id = rs.getInt("a_id");
        String jenis = rs.getString("a_jenis");
        String nama = rs.getString("a_nama");
        String noHp = rs.getString("a_no_hp");
        String induk = rs.getString("a_nomor_induk");
        String asal = rs.getString("a_asal");
        return switch (jenis) {
            case Mahasiswa.JENIS -> new Mahasiswa(id, nama, noHp, induk, asal);
            case Dosen.JENIS -> new Dosen(id, nama, noHp, induk, asal);
            default -> throw new SQLException("Jenis anggota tidak dikenal: " + jenis);
        };
    }

    @Override
    public void simpan(Anggota a) throws SQLException {
        periksaDuplikat(a);
        String sql = "INSERT INTO anggota (jenis, nama, no_hp, nomor_induk, asal) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getNoHp());
            ps.setString(4, a.getNomorInduk());
            ps.setString(5, a.getAsal());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    a.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        periksaDuplikat(a);
        String sql = "UPDATE anggota SET jenis = ?, nama = ?, no_hp = ?, nomor_induk = ?, asal = ? WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getJenis());
            ps.setString(2, a.getNama());
            ps.setString(3, a.getNoHp());
            ps.setString(4, a.getNomorInduk());
            ps.setString(5, a.getAsal());
            ps.setInt(6, a.getId());
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("Data anggota tidak ditemukan (mungkin sudah dihapus).");
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM anggota WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                    "Anggota tidak dapat dihapus karena sudah dipakai pada transaksi peminjaman.");
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return cari("", null);
    }

    /** F1 overloading: pencarian berdasarkan nama atau NIM/NIDN. */
    public List<Anggota> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, null);
    }

    /** F1 overloading: pencarian + filter jenis (MAHASISWA/DOSEN; null atau kosong = semua). */
    public List<Anggota> cari(String kataKunci, String jenis) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT)
                .append("WHERE (a.nama LIKE ? OR a.nomor_induk LIKE ?)");
        boolean pakaiJenis = jenis != null && !jenis.isBlank();
        if (pakaiJenis) {
            sql.append(" AND a.jenis = ?");
        }
        sql.append(" ORDER BY a.nama");

        String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
        List<Anggota> hasil = new ArrayList<>();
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

    public Anggota cariById(int id) throws SQLException {
        String sql = SELECT + "WHERE a.id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        }
    }

    /** Menolak NIM/NIDN yang sudah dipakai anggota lain (validasi kode duplikat, D3). */
    private void periksaDuplikat(Anggota a) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota WHERE nomor_induk = ? AND id <> ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, a.getNomorInduk());
            ps.setInt(2, a.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalArgumentException(
                            "NIM/NIDN " + a.getNomorInduk() + " sudah terdaftar.");
                }
            }
        }
    }
}