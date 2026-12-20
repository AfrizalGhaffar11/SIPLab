package siplab.util;

import java.awt.Component;
import java.sql.SQLException;

import javax.swing.JOptionPane;

/**
 * Penanganan exception terpusat untuk GUI (Q1): pesan ramah, bukan stack trace.
 * - IllegalArgumentException / IllegalStateException : kesalahan input atau aturan bisnis
 * - SQLException                                      : masalah database/koneksi
 */
public final class Pesan {

    private Pesan() {
    }

    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Periksa Input", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static void galat(Component induk, Exception e) {
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            peringatan(induk, e.getMessage());
        } else if (e instanceof SQLException) {
            JOptionPane.showMessageDialog(induk, e.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(induk, "Terjadi kesalahan tak terduga: " + e,
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
}