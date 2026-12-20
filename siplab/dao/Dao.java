package siplab.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak akses data yang dipakai ulang oleh AnggotaDao dan AlatDao (F5). */
public interface Dao<T> {

    void simpan(T objek) throws SQLException;

    void ubah(T objek) throws SQLException;

    void hapus(int id) throws SQLException;

    List<T> cariSemua() throws SQLException;
}