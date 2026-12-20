package siplab.model;

public class AlatNonElektronik extends Alat {

    public static final String JENIS = "NONELEKTRONIK";
    public static final int DENDA_PER_UNIT_PER_HARI = 2000;

    public AlatNonElektronik() {
        super();
    }

    public AlatNonElektronik(int id, String kode, String nama, int stok) {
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