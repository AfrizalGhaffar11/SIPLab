package siplab.model;

/** Satu baris laporan rekap per periode (L2). */
public record RekapAnggota(String nama, String jenis, int jumlahPinjam, int totalUnit, long totalDenda) {
}