package siplab.model;

public class Mahasiswa extends Anggota {

    public static final String JENIS = "MAHASISWA";

    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp); // F3: super(...)
        setNim(nim);
        setProdi(prodi);
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong.");
        }
        if (!nim.trim().matches("\\d{5,20}")) {
            throw new IllegalArgumentException("NIM harus berupa angka (5-20 digit).");
        }
        this.nim = nim.trim();
    }

    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        if (prodi == null || prodi.isBlank()) {
            throw new IllegalArgumentException("Program studi tidak boleh kosong.");
        }
        this.prodi = prodi.trim();
    }

    @Override
    public int getBatasPinjam() {
        return 2; // mahasiswa: maksimal 2 alat
    }

    @Override
    public int getLamaPinjam() {
        return 3; // mahasiswa: 3 hari
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public String getNomorInduk() {
        return nim;
    }

    @Override
    public String getAsal() {
        return prodi;
    }
}