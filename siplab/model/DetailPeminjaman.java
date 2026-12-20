package siplab.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Satu baris alat pada sebuah peminjaman.
 * COMPOSITION: objek ini hanya hidup di dalam {@link Peminjaman}
 * (dibuat lewat Peminjaman.tambahDetail dan ikut terhapus bersama induknya,
 * ON DELETE CASCADE di database).
 */
public class DetailPeminjaman {

    private int id;
    private Alat alat;           // diketik sebagai superclass -> upcasting (F4)
    private int jumlah;
    private LocalDate tglKembali; // null = belum dikembalikan
    private int denda;

    DetailPeminjaman(int id, Alat alat, int jumlah, LocalDate tglKembali, int denda) {
        this.id = id;
        setAlat(alat);
        setJumlah(jumlah);
        this.tglKembali = tglKembali;
        this.denda = denda;
    }

    public int getId() {
        return id;
    }

    public Alat getAlat() {
        return alat;
    }

    private void setAlat(Alat alat) {
        if (alat == null) {
            throw new IllegalArgumentException("Alat tidak boleh kosong.");
        }
        this.alat = alat;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public int getDenda() {
        return denda;
    }

    public boolean sudahKembali() {
        return tglKembali != null;
    }

    /**
     * Mencatat pengembalian dan menghitung denda.
     * Perhitungan denda dipanggil lewat alat.hitungDenda(...) -> dynamic binding:
     * tidak ada instanceof atau if jenis di sini.
     */
    public int kembalikan(LocalDate jatuhTempo, LocalDate tanggalKembali) {
        long terlambat = ChronoUnit.DAYS.between(jatuhTempo, tanggalKembali);
        int hari = (int) Math.max(0, terlambat);
        this.tglKembali = tanggalKembali;
        this.denda = alat.hitungDenda(hari, jumlah);
        return denda;
    }
}