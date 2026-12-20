package siplab.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import siplab.dao.AlatDao;
import siplab.dao.AnggotaDao;
import siplab.dao.PeminjamanDao;
import siplab.model.Alat;
import siplab.model.Anggota;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.Petugas;
import siplab.service.LaporanService;
import siplab.service.PeminjamanService;
import siplab.util.Pesan;

/** Form transaksi master-detail: peminjaman (header) + beberapa alat (detail). */
public class PeminjamanPanel extends JPanel implements Segarkan {

    private final Petugas petugas;
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final AlatDao alatDao = new AlatDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PeminjamanService service = new PeminjamanService();
    private final LaporanService laporanService = new LaporanService();

    private Peminjaman draft = new Peminjaman();

    private final JComboBox<Anggota> cbAnggota = new JComboBox<>();
    private final JTextField tfTanggal = new JTextField(LocalDate.now().toString(), 12);
    private final JLabel lblInfo = new JLabel(" ");
    private final JComboBox<Alat> cbAlat = new JComboBox<>();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    {
        spJumlah.setPreferredSize(new java.awt.Dimension(72, 36));
    }

    private final DefaultTableModel model = Ui.modelTabel("Kode", "Nama alat", "Jenis", "Jumlah");
    private final JTable tabel = Ui.tabel(model);

    public PeminjamanPanel(Petugas petugas) {
        super(new BorderLayout(14, 14));
        this.petugas = petugas;
        setOpaque(false);
        lblInfo.setFont(Tema.sans(Font.BOLD, 12.5f));
        lblInfo.setForeground(Tema.AKSEN_GELAP);

        // ---- header transaksi
        JPanel header = Ui.panelForm();
        header.setBorder(Tema.kartu("Header Peminjaman"));
        Ui.tambahBaris(header, 0, "Anggota", cbAnggota);
        Ui.tambahBaris(header, 1, "Tanggal pinjam (yyyy-MM-dd)", tfTanggal);
        Ui.tambahBaris(header, 2, "Aturan", lblInfo);

        // ---- tambah detail
        JPanel tambah = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tambah.setBorder(Tema.kartu("Detail Alat"));
        JButton btnTambah = Tema.utama(new JButton("Tambah ke Daftar"));
        tambah.add(new JLabel("Alat:"));
        tambah.add(cbAlat);
        tambah.add(new JLabel("Jumlah:"));
        tambah.add(spJumlah);
        tambah.add(btnTambah);

        JPanel atas = new JPanel(new BorderLayout(0, 14));
        atas.add(header, BorderLayout.NORTH);
        atas.add(tambah, BorderLayout.SOUTH);

        // ---- tombol bawah
        JButton btnHapusBaris = Tema.bahaya(new JButton("Hapus Baris"));
        JButton btnSimpan = Tema.utama(new JButton("Simpan Peminjaman"));
        JButton btnReset = Tema.ghost(new JButton("Reset"));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        tombol.add(btnHapusBaris);
        tombol.add(btnSimpan);
        tombol.add(btnReset);

        add(atas, BorderLayout.NORTH);
        add(Ui.gulir(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahDetail());
        btnHapusBaris.addActionListener(e -> hapusBaris());
        btnSimpan.addActionListener(e -> simpan());
        btnReset.addActionListener(e -> reset());
        cbAnggota.addActionListener(e -> tampilkanAturan());
    }

    @Override
    public void segarkan() {
        try {
            // ingat pilihan sebelumnya (berdasarkan id) agar tidak hilang saat data dimuat ulang
            Anggota anggotaLama = (Anggota) cbAnggota.getSelectedItem();
            Alat alatLama = (Alat) cbAlat.getSelectedItem();
            int idAnggotaLama = anggotaLama == null ? -1 : anggotaLama.getId();
            int idAlatLama = alatLama == null ? -1 : alatLama.getId();

            cbAnggota.removeAllItems();
            for (Anggota a : anggotaDao.cariSemua()) {
                cbAnggota.addItem(a);
                if (a.getId() == idAnggotaLama) {
                    cbAnggota.setSelectedItem(a);
                }
            }
            cbAlat.removeAllItems();
            for (Alat a : alatDao.cariSemua()) {
                cbAlat.addItem(a);
                if (a.getId() == idAlatLama) {
                    cbAlat.setSelectedItem(a);
                }
            }
            tampilkanAturan();
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void tampilkanAturan() {
        Anggota a = (Anggota) cbAnggota.getSelectedItem();
        if (a == null) {
            lblInfo.setText(" ");
            return;
        }
        try {
            int dipinjam = peminjamanDao.hitungUnitDipinjam(a.getId());
            lblInfo.setText(String.format("%s: maks %d alat, lama %d hari. Sedang dipinjam: %d unit.",
                    a.getJenis(), a.getBatasPinjam(), a.getLamaPinjam(), dipinjam));
        } catch (SQLException e) {
            lblInfo.setText("(gagal membaca data pinjaman)");
        }
    }

    private void tambahDetail() {
        try {
            Alat alat = (Alat) cbAlat.getSelectedItem();
            if (alat == null) {
                throw new IllegalArgumentException("Pilih alat terlebih dahulu.");
            }
            int jumlah = (Integer) spJumlah.getValue();
            draft.tambahDetail(alat, jumlah);
            tampilkanDetail();
        } catch (RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void hapusBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            Pesan.peringatan(this, "Pilih baris yang akan dihapus dari daftar.");
            return;
        }
        draft.hapusDetail(baris);
        tampilkanDetail();
    }

    private void tampilkanDetail() {
        model.setRowCount(0);
        for (DetailPeminjaman d : draft.getDetails()) {
            model.addRow(new Object[] {d.getAlat().getKode(), d.getAlat().getNama(), d.getAlat().getJenis(),
                    d.getJumlah()});
        }
    }

    private void simpan() {
        try {
            draft.setAnggota((Anggota) cbAnggota.getSelectedItem());
            draft.setTanggal(Ui.parseTanggal(tfTanggal.getText(), "Tanggal pinjam"));
            draft.setPetugas(petugas);

            int no = service.pinjam(draft);
            reset();
            segarkan();
            if (Pesan.konfirmasi(this, "Peminjaman No. " + String.format("%05d", no)
                    + " berhasil disimpan.\nTampilkan bukti peminjaman?")) {
                new PreviewLaporanDialog(this, "Bukti Peminjaman No. " + no,
                        laporanService.buktiPeminjaman(no), "bukti-peminjaman-" + no + ".pdf").setVisible(true);
            }
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void reset() {
        draft = new Peminjaman();
        tampilkanDetail();
        spJumlah.setValue(1);
    }
}