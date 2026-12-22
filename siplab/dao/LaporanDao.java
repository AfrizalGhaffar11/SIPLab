package siplab.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import siplab.model.RekapAnggota;
import siplab.util.Koneksi;

public class LaporanDao {

    /**
     * L2 - Rekap per periode: JOIN 3 tabel (peminjaman, anggota, detail_peminjaman)
     * + agregasi COUNT/SUM dengan GROUP BY.
     */
    public List<RekapAnggota> rekapPerAnggota(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.nama, a.jenis, "
                + "COUNT(DISTINCT p.no_transaksi) AS jumlah_pinjam, "
                + "COALESCE(SUM(d.jumlah), 0) AS total_unit, "
                + "COALESCE(SUM(d.denda), 0) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.no_transaksi = p.no_transaksi "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id, a.nama, a.jenis "
                + "ORDER BY jumlah_pinjam DESC, a.nama";
        List<RekapAnggota> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapAnggota(rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jumlah_pinjam"), rs.getInt("total_unit"), rs.getLong("total_denda")));
                }
            }
        }
        return hasil;
    }
}
