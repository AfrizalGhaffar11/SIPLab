package siplab.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import siplab.dao.LaporanDao;
import siplab.dao.PeminjamanDao;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.RekapAnggota;

/** Menyusun teks laporan (lebar 78 kolom) yang dipakai untuk preview, cetak, dan ekspor PDF. */
public class LaporanService {

    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final int LEBAR = 78;

    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final LaporanDao laporanDao = new LaporanDao();

    /** L1 - bukti peminjaman per nomor transaksi (header + detail). */
    public String buktiPeminjaman(int noTransaksi) throws SQLException {
        Peminjaman p = peminjamanDao.cariById(noTransaksi);
        if (p == null) {
            throw new IllegalArgumentException("Transaksi nomor " + noTransaksi + " tidak ditemukan.");
        }
        return formatBukti(p);
    }

    /** L2 - rekap peminjaman per anggota pada rentang tanggal. */
    public String rekapPeriode(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal == null || akhir == null) {
            throw new IllegalArgumentException("Tanggal awal dan akhir wajib diisi.");
        }
        if (akhir.isBefore(awal)) {
            throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal.");
        }
        return formatRekap(awal, akhir, laporanDao.rekapPerAnggota(awal, akhir));
    }

    // ------------------------------------------------------------------ format (tanpa database)

    public static String formatBukti(Peminjaman p) {
        StringBuilder sb = new StringBuilder();
        garisJudul(sb, "BUKTI PEMINJAMAN ALAT LABORATORIUM");
        sb.append(String.format("%-14s: %s%n", "No. Transaksi", Peminjaman.formatNomor(p.getNo())));
        sb.append(String.format("%-14s: %s%n", "Tanggal", p.getTanggal().format(TGL)));
        sb.append(String.format("%-14s: %s%n", "Jatuh tempo", p.getJatuhTempo().format(TGL)));
        sb.append(String.format("%-14s: %s (%s)%n", "Anggota", p.getAnggota().getNama(),
                p.getAnggota().getJenis()));
        sb.append(String.format("%-14s: %s%n", "NIM/NIDN", p.getAnggota().getNomorInduk()));
        sb.append(String.format("%-14s: %s%n", "Petugas", p.getPetugas().getNama()));
        sb.append(String.format("%-14s: %s%n", "Status", p.getStatus()));
        sb.append(garis('-')).append('\n');
        sb.append(String.format("%-3s %-8s %-26s %4s  %-11s %10s%n", "No", "Kode", "Nama alat", "Jml",
                "Tgl kembali", "Denda (Rp)"));
        sb.append(garis('-')).append('\n');
        int no = 1;
        for (DetailPeminjaman d : p.getDetails()) {
            String kembali = d.getTglKembali() == null ? "-" : d.getTglKembali().format(TGL);
            sb.append(String.format("%-3d %-8s %-26s %4d  %-11s %,10d%n", no++, potong(d.getAlat().getKode(), 8),
                    potong(d.getAlat().getNama(), 26), d.getJumlah(), kembali, d.getDenda()));
        }
        sb.append(garis('-')).append('\n');
        sb.append(String.format("%-14s: %d unit%n", "Total unit", p.getTotalUnit()));
        sb.append(String.format("%-14s: Rp %,d%n", "Total denda", p.getTotalDenda()));
        sb.append('\n');
        sb.append(String.format("Aturan: %s maksimal %d alat, lama pinjam %d hari.%n",
                p.getAnggota().getJenis().toLowerCase(), p.getAnggota().getBatasPinjam(),
                p.getAnggota().getLamaPinjam()));
        sb.append("\n\n");
        sb.append(String.format("%-39s%s%n", "Peminjam,", "Petugas,"));
        sb.append("\n\n\n");
        sb.append(String.format("%-39s%s%n", "(" + p.getAnggota().getNama() + ")", "(" + p.getPetugas().getNama() + ")"));
        return sb.toString();
    }

    public static String formatRekap(LocalDate awal, LocalDate akhir, List<RekapAnggota> data) {
        StringBuilder sb = new StringBuilder();
        garisJudul(sb, "REKAP PEMINJAMAN PER PERIODE");
        sb.append(String.format("Periode : %s s.d. %s%n", awal.format(TGL), akhir.format(TGL)));
        sb.append(garis('-')).append('\n');
        sb.append(String.format("%-3s %-26s %-10s %8s %8s %14s%n", "No", "Nama anggota", "Jenis",
                "Jml pjm", "Unit", "Total denda"));
        sb.append(garis('-')).append('\n');
        int no = 1;
        int sumPinjam = 0;
        int sumUnit = 0;
        long sumDenda = 0;
        for (RekapAnggota r : data) {
            sb.append(String.format("%-3d %-26s %-10s %8d %8d %,14d%n", no++, potong(r.nama(), 26),
                    r.jenis(), r.jumlahPinjam(), r.totalUnit(), r.totalDenda()));
            sumPinjam += r.jumlahPinjam();
            sumUnit += r.totalUnit();
            sumDenda += r.totalDenda();
        }
        if (data.isEmpty()) {
            sb.append("(tidak ada transaksi pada periode ini)\n");
        }
        sb.append(garis('-')).append('\n');
        sb.append(String.format("%-3s %-26s %-10s %8d %8d %,14d%n", "", "TOTAL", "", sumPinjam, sumUnit, sumDenda));
        return sb.toString();
    }

    private static void garisJudul(StringBuilder sb, String judul) {
        sb.append(tengah("UNIVERSITAS MURIA KUDUS")).append('\n');
        sb.append(tengah("LABORATORIUM SISTEM INFORMASI - SIPLab")).append('\n');
        sb.append(garis('=')).append('\n');
        sb.append(tengah(judul)).append('\n');
        sb.append(garis('=')).append('\n');
    }

    private static String garis(char c) {
        return String.valueOf(c).repeat(LEBAR);
    }

    private static String tengah(String teks) {
        int spasi = Math.max(0, (LEBAR - teks.length()) / 2);
        return " ".repeat(spasi) + teks;
    }

    private static String potong(String s, int maks) {
        return s.length() <= maks ? s : s.substring(0, maks - 1) + ".";
    }
}
