package siplab.model;

public class AlatElektronik extends Alat {

    public static final String JENIS = "ELEKTRONIK";
    public static final int DENDA_PER_UNIT_PER_HARI = 5000;

    public AlatElektronik() {
        super();
    }

    public AlatElektronik(int id, String kode, String nama, int stok) {
        super(id, kode, nama, stok);
    }

    @Override
    public int hitungDenda(int hari, int jumlah) {
        if (hari <= 0 || jumlah <= 0) {
            return 0;
        }
        return DENDA_PER_UNIT_PER_HARI * hari * jumlah;
    }

    @Override
    public String getJenis() {
        return JENIS;
    }
}