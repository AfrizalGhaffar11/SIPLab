package siplab.model;

/**
 * Superclass abstract untuk objek yang dipinjam (F3 - hierarki objek).
 * Perhitungan denda diserahkan ke subclass lewat overriding (F4).
 */
public abstract class Alat {

    private int id;
    private String kode;
    private String nama;
    private int stok;

    protected Alat() {
    }

    protected Alat(int id, String kode, String nama, int stok) {
        this.id = id;
        setKode(kode);
        setNama(nama);
        setStok(stok);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode alat tidak boleh kosong.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama alat tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    /**
     * Denda keterlambatan.
     *
     * @param hari   jumlah hari terlambat (nilai &lt;= 0 berarti tidak terlambat)
     * @param jumlah jumlah unit yang dipinjam
     * @return denda dalam rupiah
     */
    public abstract int hitungDenda(int hari, int jumlah);

    /** Nilai kolom alat.jenis di database. */
    public abstract String getJenis();

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}