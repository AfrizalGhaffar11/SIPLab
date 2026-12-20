package siplab.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import siplab.dao.PeminjamanDao;
import siplab.model.DetailPeminjaman;
import siplab.model.Peminjaman;
import siplab.model.StatusPeminjaman;
import siplab.service.LaporanService;
import siplab.service.PeminjamanService;
import siplab.util.Pesan;

/** Pengembalian alat: pilih transaksi, pilih detail, hitung denda polimorfis, stok bertambah. */
public class PengembalianPanel extends JPanel implements Segarkan {

    private final PeminjamanDao dao = new PeminjamanDao();
    private final PeminjamanService service = new PeminjamanService();
    private final LaporanService laporanService = new LaporanService();
    private final List<Peminjaman> data = new ArrayList<>();

    private final JComboBox<String> cbStatus = new JComboBox<>(new String[] {"Semua", "DIPINJAM", "KEMBALI"});
    private final JTextField tfTglKembali = new JTextField(LocalDate.now().toString(), 12);
    private final JLabel lblTotal = new JLabel(" ");

    private final DefaultTableModel modelHeader =
            Ui.modelTabel("No", "Tanggal", "Anggota", "Jenis", "Jatuh tempo", "Unit", "Status", "Total denda");
    private final JTable tabelHeader = Ui.tabel(modelHeader);

    private final DefaultTableModel modelDetail =
            Ui.modelTabel("Kode", "Nama alat", "Jumlah", "Tgl kembali", "Denda");
    private final JTable tabelDetail = Ui.tabel(modelDetail);

    public PengembalianPanel() {
        super(new BorderLayout(14, 14));
        setOpaque(false);
        lblTotal.setFont(Tema.sans(Font.BOLD, 13f));
        lblTotal.setForeground(Tema.MERAH);
        tabelDetail.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filter.setBorder(Tema.kartu(null));
        JButton btnMuat = new JButton("Muat Ulang");
        filter.add(new JLabel("Status:"));
        filter.add(cbStatus);
        filter.add(btnMuat);

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBorder(Tema.kartu("Daftar Transaksi"));
        panelHeader.add(Ui.gulir(tabelHeader), BorderLayout.CENTER);

        JPanel panelDetail = new JPanel(new BorderLayout());
        panelDetail.setBorder(Tema.kartu("Detail Alat (pilih baris untuk pengembalian sebagian)"));
        panelDetail.add(Ui.gulir(tabelDetail), BorderLayout.CENTER);

        JSplitPane belah = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelHeader, panelDetail);
        belah.setResizeWeight(0.5);
        belah.setOpaque(false);
        belah.setBorder(null);

        JButton btnTerpilih = Tema.utama(new JButton("Kembalikan Baris Terpilih"));
        JButton btnSemua = new JButton("Kembalikan Semua");
        JButton btnBukti = Tema.ghost(new JButton("Lihat Bukti"));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tombol.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        tombol.add(new JLabel("Tanggal kembali (yyyy-MM-dd):"));
        tombol.add(tfTglKembali);
        tombol.add(btnTerpilih);
        tombol.add(btnSemua);
        tombol.add(btnBukti);
        tombol.add(lblTotal);

        add(filter, BorderLayout.NORTH);
        add(belah, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muat());
        cbStatus.addActionListener(e -> muat());
        btnTerpilih.addActionListener(e -> kembalikan(false));
        btnSemua.addActionListener(e -> kembalikan(true));
        btnBukti.addActionListener(e -> lihatBukti());
        tabelHeader.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail();
            }
        });
    }

    @Override
    public void segarkan() {
        muat();
    }

    private void muat() {
        try {
            List<Peminjaman> hasil = switch (cbStatus.getSelectedIndex()) {
                case 1 -> dao.cari(StatusPeminjaman.DIPINJAM);
                case 2 -> dao.cari(StatusPeminjaman.KEMBALI);
                default -> dao.cariSemua();
            };
            data.clear();
            data.addAll(hasil);
            modelHeader.setRowCount(0);
            for (Peminjaman p : data) {
                modelHeader.addRow(new Object[] {String.format("%05d", p.getNo()), p.getTanggal(),
                        p.getAnggota().getNama(), p.getAnggota().getJenis(), p.getJatuhTempo(),
                        p.getTotalUnit(), p.getStatus(), p.getTotalDenda()});
            }
            modelDetail.setRowCount(0);
            lblTotal.setText(" ");
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private Peminjaman terpilih() {
        int baris = tabelHeader.getSelectedRow();
        return baris < 0 ? null : data.get(baris);
    }

    private void tampilkanDetail() {
        modelDetail.setRowCount(0);
        Peminjaman p = terpilih();
        if (p == null) {
            return;
        }
        for (DetailPeminjaman d : p.getDetails()) {
            modelDetail.addRow(new Object[] {d.getAlat().getKode(), d.getAlat().getNama(), d.getJumlah(),
                    d.getTglKembali() == null ? "-" : d.getTglKembali(), d.getDenda()});
        }
        lblTotal.setText("  Total denda transaksi: " + Ui.rupiah(p.getTotalDenda()));
    }

    private void kembalikan(boolean semua) {
        Peminjaman p = terpilih();
        if (p == null) {
            Pesan.peringatan(this, "Pilih transaksi terlebih dahulu.");
            return;
        }
        try {
            Set<Integer> idDetail = null; // null = semua yang belum kembali
            if (!semua) {
                int[] baris = tabelDetail.getSelectedRows();
                if (baris.length == 0) {
                    throw new IllegalArgumentException("Pilih satu atau lebih baris alat yang dikembalikan, "
                            + "atau gunakan tombol Kembalikan Semua.");
                }
                idDetail = new HashSet<>();
                List<DetailPeminjaman> detail = p.getDetails();
                for (int b : baris) {
                    idDetail.add(detail.get(b).getId());
                }
            }
            LocalDate tgl = Ui.parseTanggal(tfTglKembali.getText(), "Tanggal kembali");
            int denda = service.kembalikan(p.getNo(), tgl, idDetail);
            Pesan.info(this, "Pengembalian tersimpan. Denda: " + Ui.rupiah(denda));
            muat();
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void lihatBukti() {
        Peminjaman p = terpilih();
        if (p == null) {
            Pesan.peringatan(this, "Pilih transaksi terlebih dahulu.");
            return;
        }
        try {
            new PreviewLaporanDialog(this, "Bukti Peminjaman No. " + p.getNo(),
                    laporanService.buktiPeminjaman(p.getNo()), "bukti-peminjaman-" + p.getNo() + ".pdf")
                    .setVisible(true);
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }
}