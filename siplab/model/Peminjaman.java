package siplab.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi peminjaman.
 * - AGGREGATION ke {@link Anggota}: anggota ada lebih dulu dan tetap ada walau peminjaman dihapus.
 * - ASSOCIATION ke {@link Petugas}.
 * - COMPOSITION ke {@link DetailPeminjaman}: detail dibuat dan dimiliki oleh Peminjaman.
 */
public class Peminjaman {

    private int no;
    private LocalDate tanggal;
    private Anggota anggota;
    private Petugas petugas;
    private StatusPeminjaman status = StatusPeminjaman.DIPINJAM;
    private final List<DetailPeminjaman> details = new ArrayList<>();

    public Peminjaman() {
    }

    public Peminjaman(int no, LocalDate tanggal, Anggota anggota, Petugas petugas, StatusPeminjaman status) {
        this.no = no;
        setTanggal(tanggal);
        setAnggota(anggota);
        this.petugas = petugas;
        if (status != null) {
            this.status = status;
        }
    }

    /** Format tampilan nomor transaksi (5 digit, mis. 00010); satu-satunya tempat aturan ini ditulis. */
    public static String formatNomor(int no) {
        return String.format("%05d", no);
    }

    public int getNo() {
        return no;
    }

    public void setNo(int no) {
        this.no = no;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal peminjaman tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public void setAnggota(Anggota anggota) {
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota harus dipilih.");
        }
        this.anggota = anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public StatusPeminjaman getStatus() {
        return status;
    }

    public void setStatus(StatusPeminjaman status) {
        this.status = status;
    }

    public List<DetailPeminjaman> getDetails() {
        return Collections.unmodifiableList(details);
    }

    /**
     * Menambah alat ke peminjaman baru. Bila alat yang sama sudah ada, jumlahnya digabung.
     * (F1: overloading - ada versi lain dengan data lengkap dari database.)
     */
    public void tambahDetail(Alat alat, int jumlah) {
        if (alat == null) {
            throw new IllegalArgumentException("Alat harus dipilih.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        for (int i = 0; i < details.size(); i++) {
            DetailPeminjaman d = details.get(i);
            if (d.getAlat().getId() == alat.getId()) {
                d.setJumlah(d.getJumlah() + jumlah);
                return;
            }
        }
        details.add(new DetailPeminjaman(0, alat, jumlah, null, 0));
    }

    /** Overload: dipakai DAO ketika memuat detail dari database. */
    public void tambahDetail(int idDetail, Alat alat, int jumlah, LocalDate tglKembali, int denda) {
        details.add(new DetailPeminjaman(idDetail, alat, jumlah, tglKembali, denda));
    }

    public void hapusDetail(int indeks) {
        details.remove(indeks);
    }

    public LocalDate getJatuhTempo() {
        // lama pinjam ditentukan polimorfis oleh jenis anggota
        return tanggal.plusDays(anggota.getLamaPinjam());
    }

    public int getTotalUnit() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    /**
     * Total denda: loop atas detail; tiap detail memanggil Alat.hitungDenda()
     * lewat referensi superclass (upcasting) tanpa instanceof / if jenis.
     */
    public int getTotalDenda() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getDenda();
        }
        return total;
    }

    /** Mengembalikan semua detail yang belum kembali pada tanggal tertentu. */
    public int kembalikanSemua(LocalDate tanggalKembali) {
        int total = 0;
        for (DetailPeminjaman d : details) {
            if (!d.sudahKembali()) {
                total += d.kembalikan(getJatuhTempo(), tanggalKembali);
            }
        }
        if (semuaKembali()) {
            status = StatusPeminjaman.KEMBALI;
        }
        return total;
    }

    public boolean semuaKembali() {
        for (DetailPeminjaman d : details) {
            if (!d.sudahKembali()) {
                return false;
            }
        }
        return !details.isEmpty();
    }
}
