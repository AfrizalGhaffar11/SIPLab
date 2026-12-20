package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import siplab.dao.AnggotaDao;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.util.Pesan;

/** Form master Anggota (D3). Tidak ada SQL di sini: semua lewat AnggotaDao. */
public class AnggotaPanel extends JPanel implements Segarkan {

    private final AnggotaDao dao = new AnggotaDao();
    private final List<Anggota> data = new ArrayList<>();

    private final JTextField tfCari = new JTextField(18);
    private final JComboBox<String> cbFilter = new JComboBox<>(new String[] {"Semua", "Mahasiswa", "Dosen"});

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] {"Mahasiswa", "Dosen"});
    private final JTextField tfNama = new JTextField(24);
    private final JTextField tfNoHp = new JTextField(24);
    private final JLabel lblInduk = new JLabel("NIM");
    private final JTextField tfInduk = new JTextField(24);
    private final JLabel lblAsal = new JLabel("Program Studi");
    private final JTextField tfAsal = new JTextField(24);

    private final DefaultTableModel model =
            Ui.modelTabel("ID", "Jenis", "Nama", "No. HP", "NIM / NIDN", "Prodi / Unit");
    private final JTable tabel = Ui.tabel(model);

    public AnggotaPanel() {
        super(new BorderLayout(14, 14));
        setOpaque(false);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        cari.setBorder(Tema.kartu(null));
        JButton btnCari = Tema.utama(new JButton("Cari"));
        JButton btnReset = Tema.ghost(new JButton("Reset"));
        cari.add(new JLabel("Cari nama / NIM / NIDN:"));
        cari.add(tfCari);
        cari.add(new JLabel("Jenis:"));
        cari.add(cbFilter);
        cari.add(btnCari);
        cari.add(btnReset);

        JPanel form = Ui.panelForm();
        form.setBorder(Tema.kartu("Data Anggota"));
        Ui.tambahBaris(form, 0, "Jenis", cbJenis);
        Ui.tambahBaris(form, 1, "Nama", tfNama);
        Ui.tambahBaris(form, 2, "No. HP", tfNoHp);
        Ui.tambahBaris(form, 3, lblInduk, tfInduk);
        Ui.tambahBaris(form, 4, lblAsal, tfAsal);

        JButton btnSimpan = Tema.utama(new JButton("Simpan Baru"));
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = Tema.bahaya(new JButton("Hapus"));
        JButton btnBersih = Tema.ghost(new JButton("Bersihkan"));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(form, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);

        add(cari, BorderLayout.NORTH);
        add(Ui.gulir(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        cbJenis.addActionListener(e -> sesuaikanLabel());
        cbJenis.setSelectedIndex(-1);
        btnCari.addActionListener(e -> muat());
        tfCari.addActionListener(e -> muat());
        btnReset.addActionListener(e -> {
            tfCari.setText("");
            cbFilter.setSelectedIndex(0);
            muat();
        });
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    @Override
    public void segarkan() {
        muat();
    }

    private void sesuaikanLabel() {
    boolean dosen = cbJenis.getSelectedIndex() == 1;
    lblInduk.setText(dosen ? "NIDN" : "NIM");
    lblAsal.setText(dosen ? "Unit" : "Program Studi");
}

    private void muat() {
        try {
            String kata = tfCari.getText();
            List<Anggota> hasil;
            switch (cbFilter.getSelectedIndex()) {
                case 1 -> hasil = dao.cari(kata, Mahasiswa.JENIS); // overloading dengan filter jenis
                case 2 -> hasil = dao.cari(kata, Dosen.JENIS);
                default -> hasil = dao.cari(kata);
            }
            data.clear();
            data.addAll(hasil);
            model.setRowCount(0);
            for (Anggota a : data) {
                model.addRow(new Object[] {a.getId(), a.getJenis(), a.getNama(), a.getNoHp(),
                        a.getNomorInduk(), a.getAsal()});
            }
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    /** Membaca form menjadi objek model; validasi dilakukan oleh setter (F2). */
    private Anggota bacaForm() {
        String nama = tfNama.getText();
        String hp = tfNoHp.getText();
        String induk = tfInduk.getText();
        String asal = tfAsal.getText();
        if (cbJenis.getSelectedIndex() < 0) {                       // ← TAMBAHKAN 3 baris ini
    throw new IllegalArgumentException("Pilih jenis anggota terlebih dahulu (Mahasiswa atau Dosen).");
}
if (cbJenis.getSelectedIndex() == 0) {
    return new Mahasiswa(0, nama, hp, induk, asal);
}
return new Dosen(0, nama, hp, induk, asal);
    }

    private void simpan() {
        try {
            Anggota a = bacaForm();
            dao.simpan(a);
            Pesan.info(this, "Anggota " + a.getNama() + " berhasil disimpan.");
            bersihkan();
            muat();
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void ubah() {
        Anggota dipilih = terpilih();
        if (dipilih == null) {
            Pesan.peringatan(this, "Pilih baris anggota yang akan diubah.");
            return;
        }
        try {
            Anggota a = bacaForm();
            a.setId(dipilih.getId());
            dao.ubah(a);
            Pesan.info(this, "Data anggota berhasil diubah.");
            bersihkan();
            muat();
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void hapus() {
        Anggota dipilih = terpilih();
        if (dipilih == null) {
            Pesan.peringatan(this, "Pilih baris anggota yang akan dihapus.");
            return;
        }
        if (!Pesan.konfirmasi(this, "Hapus anggota " + dipilih.getNama() + "?")) {
            return;
        }
        try {
            dao.hapus(dipilih.getId());
            bersihkan();
            muat();
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private Anggota terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : data.get(baris);
    }

    private void isiFormDariTabel() {
        Anggota a = terpilih();
        if (a == null) {
            return;
        }
        cbJenis.setSelectedIndex(Mahasiswa.JENIS.equals(a.getJenis()) ? 0 : 1);
        tfNama.setText(a.getNama());
        tfNoHp.setText(a.getNoHp());
        tfInduk.setText(a.getNomorInduk());
        tfAsal.setText(a.getAsal());
    }

    private void bersihkan() {
        tabel.clearSelection();
        cbJenis.setSelectedIndex(-1);
        tfNama.setText("");
        tfNoHp.setText("");
        tfInduk.setText("");
        tfAsal.setText("");
        sesuaikanLabel();
    }
}