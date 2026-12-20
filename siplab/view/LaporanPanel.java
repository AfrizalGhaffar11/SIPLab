package siplab.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import siplab.service.LaporanService;
import siplab.util.Pesan;

/** Menu laporan: L1 bukti peminjaman per nomor, L2 rekap per periode. */
public class LaporanPanel extends JPanel {

    private final LaporanService service = new LaporanService();

    private final JTextField tfNo = new JTextField(8);
    private final JTextField tfAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField tfAkhir = new JTextField(LocalDate.now().toString(), 10);

    public LaporanPanel() {
        super(new BorderLayout());
        setOpaque(false);

        JPanel l1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        l1.setBorder(Tema.kartu("L1 - Bukti Peminjaman"));
        JButton btnBukti = Tema.utama(new JButton("Preview Bukti"));
        l1.add(new JLabel("No. transaksi:"));
        l1.add(tfNo);
        l1.add(btnBukti);

        JPanel l2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        l2.setBorder(Tema.kartu("L2 - Rekap Peminjaman per Periode"));
        JButton btnRekap = Tema.utama(new JButton("Preview Rekap"));
        l2.add(new JLabel("Tanggal awal (yyyy-MM-dd):"));
        l2.add(tfAwal);
        l2.add(new JLabel("Tanggal akhir:"));
        l2.add(tfAkhir);
        l2.add(btnRekap);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        isi.add(l1);
        isi.add(javax.swing.Box.createVerticalStrut(14));
        isi.add(l2);
        isi.add(javax.swing.Box.createVerticalStrut(14));
        isi.add(catatan());
        add(isi, BorderLayout.NORTH);

        btnBukti.addActionListener(e -> previewBukti());
        btnRekap.addActionListener(e -> previewRekap());
    }

    /** Kartu keterangan singkat cara memakai laporan. */
    private JPanel catatan() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(Tema.kartu("Cara memakai laporan"));
        JLabel isi = new JLabel("<html>1. Isi nomor transaksi (L1) atau rentang tanggal (L2), lalu klik Preview.<br>"
                + "2. Pratinjau tampil dalam jendela terpisah.<br>"
                + "3. Dari pratinjau, pilih <b>Cetak</b> atau <b>Ekspor PDF</b>.</html>");
        isi.setForeground(Tema.REDUP);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    private void previewBukti() {
        try {
            int no;
            try {
                no = Integer.parseInt(tfNo.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Nomor transaksi harus berupa angka.");
            }
            String teks = service.buktiPeminjaman(no);
            new PreviewLaporanDialog(this, "Bukti Peminjaman No. " + no, teks,
                    "bukti-peminjaman-" + no + ".pdf").setVisible(true);
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    private void previewRekap() {
        try {
            LocalDate awal = Ui.parseTanggal(tfAwal.getText(), "Tanggal awal");
            LocalDate akhir = Ui.parseTanggal(tfAkhir.getText(), "Tanggal akhir");
            String teks = service.rekapPeriode(awal, akhir);
            new PreviewLaporanDialog(this, "Rekap Peminjaman " + awal + " s.d. " + akhir, teks,
                    "rekap-peminjaman-" + awal + "-" + akhir + ".pdf").setVisible(true);
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }
}