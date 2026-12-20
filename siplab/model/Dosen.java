package siplab.model;

public class Dosen extends Anggota {

    public static final String JENIS = "DOSEN";

    private String nidn;
    private String unit;

    public Dosen() {
        super();
    }

    public Dosen(int id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        if (nidn == null || nidn.isBlank()) {
            throw new IllegalArgumentException("NIDN tidak boleh kosong.");
        }
        if (!nidn.trim().matches("\\d{5,20}")) {
            throw new IllegalArgumentException("NIDN harus berupa angka (5-20 digit).");
        }
        this.nidn = nidn.trim();
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Unit tidak boleh kosong.");
        }
        this.unit = unit.trim();
    }

    @Override
    public int getBatasPinjam() {
        return 5; // dosen: maksimal 5 alat
    }

    @Override
    public int getLamaPinjam() {
        return 7; // dosen: 7 hari
    }

    @Override
    public String getJenis() {
        return JENIS;
    }

    @Override
    public String getNomorInduk() {
        return nidn;
    }

    @Override
    public String getAsal() {
        return unit;
    }
}