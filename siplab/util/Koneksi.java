package siplab.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya class yang membuka koneksi JDBC (D2).
 * Konfigurasi dibaca dari db.properties: pertama dari folder kerja (root proyek),
 * bila tidak ada dari classpath (src/main/resources).
 */
public final class Koneksi {

    private static Properties config;

    private Koneksi() {
    }

    private static synchronized Properties muatKonfigurasi() throws SQLException {
        if (config != null) {
            return config;
        }
        Properties p = new Properties();
        Path file = Path.of("db.properties");
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    p.load(in);
                }
            } else {
                try (InputStream in = Koneksi.class.getResourceAsStream("/db.properties")) {
                    if (in == null) {
                        throw new SQLException("File db.properties tidak ditemukan. "
                                + "Salin db.properties ke folder tempat aplikasi dijalankan.");
                    }
                    p.load(in);
                }
            }
        } catch (IOException e) {
            throw new SQLException("Gagal membaca db.properties: " + e.getMessage(), e);
        }
        config = p;
        return p;
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = muatKonfigurasi();
        String url = p.getProperty("db.url");
        String user = p.getProperty("db.user");
        String pass = p.getProperty("db.password", "");
        if (url == null || url.isBlank()) {
            throw new SQLException("db.url belum diisi di db.properties.");
        }
        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke database MySQL.\n"
                    + "Periksa: (1) MySQL sudah berjalan, (2) database 'siplab' sudah dibuat "
                    + "dari script sql/siplab.sql, (3) user dan password di db.properties benar.\n"
                    + "Detail: " + e.getMessage(), e);
        }
    }

    /** Dipakai form login untuk mengecek koneksi lebih awal. */
    public static boolean bisaTerhubung() {
        try (Connection c = getConnection()) {
            return c.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }
}