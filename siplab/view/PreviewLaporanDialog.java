package siplab.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.sql.SQLException;

import siplab.service.LaporanService;
import siplab.util.PdfSederhana;
import siplab.util.Pesan;

/** Preview laporan (teks monospaced) dengan tombol Cetak dan Ekspor PDF. */
public class PreviewLaporanDialog extends JDialog {

    private final String teks;
    private final String namaFilePdf;
    private final JTextArea area = new JTextArea();

    /** Membuka preview bukti peminjaman (L1); dipakai bersama oleh semua form agar tidak diulang. */
    public static void tampilkanBukti(Component induk, LaporanService service, int no) throws SQLException {
        new PreviewLaporanDialog(induk, "Bukti Peminjaman No. " + no, service.buktiPeminjaman(no),
                "bukti-peminjaman-" + no + ".pdf").setVisible(true);
    }

    public PreviewLaporanDialog(Component induk, String judul, String teks, String namaFilePdf) {
        super(SwingUtilities.getWindowAncestor(induk), judul, ModalityType.APPLICATION_MODAL);
        this.teks = teks;
        this.namaFilePdf = namaFilePdf;

        area.setText(teks);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setForeground(Tema.TEKS);
        area.setBackground(Tema.KARTU);
        area.setCaretPosition(0);
        area.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JButton btnCetak = new JButton("Cetak");
        JButton btnPdf = Tema.utama(new JButton("Ekspor PDF"));
        JButton btnTutup = Tema.ghost(new JButton("Tutup"));
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        tombol.add(btnCetak);
        tombol.add(btnPdf);
        tombol.add(btnTutup);

        JLabel judulDialog = new JLabel(judul);
        judulDialog.setFont(Tema.serif(Font.BOLD, 20f));
        JScrollPane kertas = new JScrollPane(area);
        kertas.setBorder(BorderFactory.createLineBorder(Tema.GARIS_TEBAL));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        isi.add(judulDialog, BorderLayout.NORTH);
        isi.add(kertas, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);
        setContentPane(isi);
        setPreferredSize(new Dimension(760, 560));
        pack();
        setLocationRelativeTo(induk);

        btnCetak.addActionListener(e -> cetak());
        btnPdf.addActionListener(e -> eksporPdf());
        btnTutup.addActionListener(e -> dispose());
    }

    private void cetak() {
        try {
            area.print(); // membuka dialog cetak sistem
        } catch (PrinterException e) {
            Pesan.peringatan(this, "Gagal mencetak: " + e.getMessage());
        }
    }

    private void eksporPdf() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan sebagai PDF");
        fc.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        fc.setSelectedFile(new File(namaFilePdf));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        try {
            PdfSederhana.simpan(teks, file.toPath());
            Pesan.info(this, "PDF tersimpan di:\n" + file.getAbsolutePath());
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException e) {
            Pesan.peringatan(this, "Gagal menyimpan PDF: " + e.getMessage());
        }
    }
}
