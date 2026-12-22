package siplab.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Penulis PDF minimal tanpa library eksternal: teks monospaced (Courier) pada kertas A4,
 * otomatis pindah halaman. Cukup untuk laporan berbentuk teks tabel (L1 dan L2).
 */
public final class PdfSederhana {

    private static final Charset LATIN = Charset.forName("windows-1252");
    private static final int LEBAR = 595;
    private static final int TINGGI = 842;
    private static final int MARGIN = 50;
    private static final int UKURAN_FONT = 10;
    private static final int JARAK_BARIS = 12;
    private static final int BARIS_PER_HALAMAN = (TINGGI - 2 * MARGIN) / JARAK_BARIS;

    private PdfSederhana() {
    }

    public static void simpan(String teks, Path tujuan) throws IOException {
        Files.write(tujuan, buat(teks));
    }

    public static void tulis(String teks, OutputStream out) throws IOException {
        out.write(buat(teks));
    }

    public static byte[] buat(String teks) {
        List<String> baris = pecahBaris(teks);
        List<List<String>> halaman = new ArrayList<>();
        for (int i = 0; i < baris.size(); i += BARIS_PER_HALAMAN) {
            halaman.add(baris.subList(i, Math.min(i + BARIS_PER_HALAMAN, baris.size())));
        }
        if (halaman.isEmpty()) {
            halaman.add(List.of(""));
        }

        // Nomor objek: 1 katalog, 2 daftar halaman, 3 font, lalu pasangan (halaman, isi) per halaman
        int n = halaman.size();
        List<byte[]> objek = new ArrayList<>();
        objek.add(bytes("<< /Type /Catalog /Pages 2 0 R >>"));
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < n; i++) {
            kids.append(4 + 2 * i).append(" 0 R ");
        }
        objek.add(bytes("<< /Type /Pages /Kids [" + kids + "] /Count " + n + " >>"));
        objek.add(bytes("<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>"));
        for (int i = 0; i < n; i++) {
            int idIsi = 5 + 2 * i;
            objek.add(bytes("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + LEBAR + " " + TINGGI + "] "
                    + "/Resources << /Font << /F1 3 0 R >> >> /Contents " + idIsi + " 0 R >>"));
            byte[] isi = isiHalaman(halaman.get(i));
            ByteArrayOutputStream s = new ByteArrayOutputStream();
            s.writeBytes(bytes("<< /Length " + isi.length + " >>\nstream\n"));
            s.writeBytes(isi);
            s.writeBytes(bytes("\nendstream"));
            objek.add(s.toByteArray());
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(bytes("%PDF-1.4\n"));
        int[] offset = new int[objek.size() + 1];
        for (int i = 0; i < objek.size(); i++) {
            offset[i + 1] = out.size();
            out.writeBytes(bytes((i + 1) + " 0 obj\n"));
            out.writeBytes(objek.get(i));
            out.writeBytes(bytes("\nendobj\n"));
        }
        int mulaiXref = out.size();
        out.writeBytes(bytes("xref\n0 " + (objek.size() + 1) + "\n"));
        out.writeBytes(bytes("0000000000 65535 f \n"));
        for (int i = 1; i <= objek.size(); i++) {
            out.writeBytes(bytes(String.format("%010d 00000 n \n", offset[i])));
        }
        out.writeBytes(bytes("trailer\n<< /Size " + (objek.size() + 1) + " /Root 1 0 R >>\n"
                + "startxref\n" + mulaiXref + "\n%%EOF\n"));
        return out.toByteArray();
    }

    private static byte[] isiHalaman(List<String> baris) {
        StringBuilder sb = new StringBuilder();
        sb.append("BT\n/F1 ").append(UKURAN_FONT).append(" Tf\n")
                .append(JARAK_BARIS).append(" TL\n")
                .append(MARGIN).append(' ').append(TINGGI - MARGIN - UKURAN_FONT).append(" Td\n");
        for (String b : baris) {
            sb.append('(').append(escape(b)).append(") Tj\nT*\n");
        }
        sb.append("ET");
        return sb.toString().getBytes(LATIN);
    }

    private static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '\\' || c == '(' || c == ')') {
                sb.append('\\').append(c);
            } else if (c == '\t') {
                sb.append("    ");
            } else if (c < 32) {
                // karakter kontrol diabaikan
            } else if (!LATIN.newEncoder().canEncode(c)) {
                sb.append('?');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static List<String> pecahBaris(String teks) {
        List<String> hasil = new ArrayList<>();
        for (String b : teks.replace("\r\n", "\n").split("\n", -1)) {
            hasil.add(b);
        }
        return hasil;
    }

    private static byte[] bytes(String s) {
        return s.getBytes(LATIN);
    }
}
