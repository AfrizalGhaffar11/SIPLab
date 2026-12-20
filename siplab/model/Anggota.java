package siplab.model;

/**
 * Superclass abstract untuk aktor peminjam (F3 - hierarki aktor).
 * Aturan batas dan lama pinjam TIDAK ditulis di sini, melainkan di-override
 * oleh subclass (F4 - polymorphism).
 */
public abstract class Anggota {

    // F2: semua atribut private
    private int id;
    private String nama;
    private String noHp;

    // F1: constructor kosong dan berparameter
    protected Anggota() {
    }

    protected Anggota(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    // F2: setter menolak nilai tidak sah
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            throw new IllegalArgumentException("No. HP tidak boleh kosong.");
        }
        String bersih = noHp.trim();
        if (!bersih.matches("\\+?\\d{8,15}")) {
            throw new IllegalArgumentException("No. HP harus berupa angka 8-15 digit.");
        }
        this.noHp = bersih;
    }

    /** Aturan bisnis: jumlah unit maksimum yang boleh dipinjam sekaligus. */
    public abstract int getBatasPinjam();

    /** Aturan bisnis: lama pinjam dalam hari. */
    public abstract int getLamaPinjam();

    /** Nilai kolom anggota.jenis di database. */
    public abstract String getJenis();

    /** NIM atau NIDN. */
    public abstract String getNomorInduk();

    /** Prodi atau unit. */
    public abstract String getAsal();

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}