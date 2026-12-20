package siplab.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import siplab.model.Petugas;
import siplab.util.Hash;
import siplab.util.Koneksi;

public class PetugasDao {

    /** @return objek Petugas bila username dan password cocok, selain itu null. */
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nama FROM petugas WHERE username = ? AND password = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Hash.sha256(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Petugas(rs.getInt("id"), rs.getString("username"), null, rs.getString("nama"));
                }
                return null;
            }
        }
    }
}