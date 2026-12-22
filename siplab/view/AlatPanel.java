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

import siplab.dao.AlatDao;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.util.Pesan;

/** Form master Alat (D3). */
public class AlatPanel extends JPanel implements Segarkan {

    private final AlatDao dao = new AlatDao();
    private final List<Alat> data = new ArrayList<>();

    private final JTextField tfCari = new JTextField(18);
    private final JComboBox<String> cbFilter =
            new JComboBox<>(new String[] {"Semua", "Elektronik", "Non-elektronik"});

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[] {"Elektronik", "Non-elektronik"});
    private final JTextField tfKode = new JTextField(24);
    private final JTextField tfNama = new JTextField(24);
    private final JTextField tfStok = new JTextField(24);

    private final DefaultTableModel model = Ui.modelTabel("ID", "Jenis", "Kode", "Nama alat", "Stok");
    private final JTable tabel = Ui.tabel(model);

    public AlatPanel() {
        super(new BorderLayout(14, 14));
        setOpaque(false);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        cari.setBorder(Tema.kartu(null));
        JButton btnCari = Tema.utama(new JButton("Cari"));
        JButton btnReset = Tema.ghost(new JButton("Reset"));
        cari.add(new JLabel("Cari kode / nama:"));
        cari.add(tfCari);
        cari.add(new JLabel("Jenis:"));
        cari.add(cbFilter);
        cari.add(btnCari);
        cari.add(btnReset);

        JPanel form = Ui.panelForm();
        form.setBorder(Tema.kartu("Data Alat"));
        Ui.tambahBaris(form, 0, "Jenis", cbJenis);
        cbJenis.setSelectedIndex(-1);
        Ui.tambahBaris(form, 1, "Kode", tfKode);
        Ui.tambahBaris(form, 2, "Nama alat", tfNama);
        Ui.tambahBaris(form, 3, "Stok", tfStok);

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

    private void muat() {
        try {
            String kata = tfCari.getText();
            List<Alat> hasil;
            switch (cbFilter.getSelectedIndex()) {
                case 1 -> hasil = dao.cari(kata, AlatElektronik.JENIS);
                case 2 -> hasil = dao.cari(kata, AlatNonElektronik.JENIS);
                default -> hasil = dao.cari(kata);
            }
            data.clear();
            data.addAll(hasil);
            model.setRowCount(0);
            for (Alat a : data) {
                model.addRow(new Object[] {a.getId(), a.getJenis(), a.getKode(), a.getNama(), a.getStok()});
            }
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

        private Alat bacaForm() {
        int stok;
        try {
            stok = Integer.parseInt(tfStok.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa angka bulat.");
        }
        if (cbJenis.getSelectedIndex() < 0) {
            throw new IllegalArgumentException("Pilih jenis alat terlebih dahulu (Elektronik atau Non-elektronik).");
        }
        if (cbJenis.getSelectedIndex() == 0) {
            return new AlatElektronik(0, tfKode.getText(), tfNama.getText(), stok);
        }
        return new AlatNonElektronik(0, tfKode.getText(), tfNama.getText(), stok);
    }

    private void simpan() {
        try {
            Alat a = bacaForm();
            dao.simpan(a);
            Pesan.info(this, "Alat " + a.getNama() + " berhasil disimpan.");
            bersihkan();
            muat();
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void ubah() {
        Alat dipilih = terpilih();
        if (dipilih == null) {
            Pesan.peringatan(this, "Pilih baris alat yang akan diubah.");
            return;
        }
        try {
            Alat a = bacaForm();
            a.setId(dipilih.getId());
            dao.ubah(a);
            Pesan.info(this, "Data alat berhasil diubah.");
            bersihkan();
            muat();
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void hapus() {
        Alat dipilih = terpilih();
        if (dipilih == null) {
            Pesan.peringatan(this, "Pilih baris alat yang akan dihapus.");
            return;
        }
        if (!Pesan.konfirmasi(this, "Hapus alat " + dipilih.getNama() + "?")) {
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

    private Alat terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : data.get(baris);
    }

    private void isiFormDariTabel() {
        Alat a = terpilih();
        if (a == null) {
            return;
        }
        cbJenis.setSelectedIndex(AlatElektronik.JENIS.equals(a.getJenis()) ? 0 : 1);
        tfKode.setText(a.getKode());
        tfNama.setText(a.getNama());
        tfStok.setText(String.valueOf(a.getStok()));
    }

    private void bersihkan() {
        tabel.clearSelection();
        cbJenis.setSelectedIndex(-1);
        tfKode.setText("");
        tfNama.setText("");
        tfStok.setText("");
    }
}
