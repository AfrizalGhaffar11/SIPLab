package siplab.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import siplab.dao.AlatDao;
import siplab.dao.AnggotaDao;
import siplab.dao.PeminjamanDao;
import siplab.model.Alat;
import siplab.model.AlatElektronik;
import siplab.model.AlatNonElektronik;
import siplab.model.Anggota;
import siplab.model.Dosen;
import siplab.model.Mahasiswa;
import siplab.model.Peminjaman;
import siplab.model.StatusPeminjaman;
import siplab.util.Pesan;

/**
 * Beranda: ringkasan data dan aturan peminjaman. Tidak ada SQL di sini; data dibaca lewat DAO.
 * Angka aturan (batas, lama, denda) diambil dari objek model lewat overriding, bukan ditulis ulang.
 */
public class BerandaPanel extends JPanel implements Segarkan {

    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final AlatDao alatDao = new AlatDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();

    private final KartuStat statAnggota = new KartuStat("ANGGOTA", Tema.TEAL);
    private final KartuStat statAlat = new KartuStat("JENIS ALAT", Tema.BIRU);
    private final KartuStat statPinjam = new KartuStat("SEDANG DIPINJAM", Tema.AKSEN);
    private final KartuStat statDenda = new KartuStat("TOTAL DENDA", Tema.UNGU);

    private final GrafikStok grafik = new GrafikStok();
    private final DefaultTableModel modelTerbaru =
            Ui.modelTabel("No", "Tanggal", "Anggota", "Jenis", "Unit", "Status");
    private final JTable tabelTerbaru = Ui.tabel(modelTerbaru);

    public BerandaPanel() {
        super(new BorderLayout());
        setOpaque(false);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 16, 16);

        // baris 1: empat kartu statistik
        g.gridy = 0;
        g.weightx = 1;
        g.weighty = 0;
        g.gridx = 0;
        isi.add(statAnggota, g);
        g.gridx = 1;
        isi.add(statAlat, g);
        g.gridx = 2;
        isi.add(statPinjam, g);
        g.gridx = 3;
        g.insets = new Insets(0, 0, 16, 0);
        isi.add(statDenda, g);

        // baris 2: grafik stok (kiri) dan aturan (kanan)
        JPanel kartuStok = new JPanel(new BorderLayout());
        kartuStok.setBorder(Tema.kartu("Stok alat saat ini"));
        kartuStok.add(grafik, BorderLayout.CENTER);

        g.gridy = 1;
        g.gridx = 0;
        g.gridwidth = 2;
        g.weighty = 1;
        g.insets = new Insets(0, 0, 16, 16);
        isi.add(kartuStok, g);
        g.gridx = 2;
        g.gridwidth = 2;
        g.insets = new Insets(0, 0, 16, 0);
        isi.add(buatKartuAturan(), g);

        // baris 3: transaksi terbaru
        JScrollPane gulirTerbaru = new JScrollPane(tabelTerbaru);
        gulirTerbaru.setBorder(BorderFactory.createEmptyBorder());
        gulirTerbaru.getViewport().setBackground(Tema.KARTU);
        gulirTerbaru.setPreferredSize(new Dimension(100, 36 + 4 * 39 + 4));
        JPanel kartuTerbaru = new JPanel(new BorderLayout());
        kartuTerbaru.setBorder(Tema.kartu("Transaksi terbaru"));
        kartuTerbaru.add(gulirTerbaru, BorderLayout.CENTER);

        g.gridy = 2;
        g.gridx = 0;
        g.gridwidth = 4;
        g.weighty = 0;
        g.insets = new Insets(0, 0, 0, 0);
        isi.add(kartuTerbaru, g);

        JScrollPane luar = new JScrollPane(isi);
        luar.setBorder(BorderFactory.createEmptyBorder());
        luar.setOpaque(false);
        luar.getViewport().setOpaque(false);
        luar.getVerticalScrollBar().setUnitIncrement(16);
        add(luar, BorderLayout.CENTER);
    }

    /** Kartu aturan: angka diambil dari objek contoh lewat method yang di-override (polymorphism). */
    private JPanel buatKartuAturan() {
        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(Tema.kartu("Aturan peminjaman"));

        List<Anggota> anggotaContoh = List.of(
                new Mahasiswa(0, "Contoh", "081200000000", "20230000", "Prodi"),
                new Dosen(0, "Contoh", "081200000000", "0600000000", "Unit"));
        for (Anggota a : anggotaContoh) {
            kartu.add(baris(a.getJenis(), "maks " + a.getBatasPinjam() + " alat  ·  " + a.getLamaPinjam() + " hari"));
        }
        kartu.add(garisPemisah());

        List<Alat> alatContoh = List.of(
                new AlatElektronik(0, "AL-000", "Contoh", 0),
                new AlatNonElektronik(0, "AL-000", "Contoh", 0));
        for (Alat a : alatContoh) {
            kartu.add(baris(a.getJenis(), "denda " + Ui.rupiah(a.hitungDenda(1, 1)) + " / unit / hari"));
        }
        return kartu;
    }

    private JComponent baris(String jenis, String teks) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel kiri = new JLabel("NONELEKTRONIK".equals(jenis) ? "Non-elektronik" : jenis.charAt(0) + jenis.substring(1).toLowerCase());
        kiri.setFont(Tema.sans(Font.BOLD, 13f));
        kiri.setPreferredSize(new Dimension(120, 30));
        JLabel kanan = new JLabel(teks);
        kanan.setFont(Tema.sans(Font.PLAIN, 13f));
        kanan.setForeground(Tema.REDUP);
        p.add(kiri, BorderLayout.WEST);
        p.add(kanan, BorderLayout.CENTER);
        return p;
    }

    private JComponent garisPemisah() {
        JPanel garis = new JPanel();
        garis.setBackground(Tema.GARIS);
        garis.setPreferredSize(new Dimension(10, 1));
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return garis;
    }

    @Override
    public void segarkan() {
        try {
            List<Anggota> semuaAnggota = anggotaDao.cariSemua();
            long mhs = semuaAnggota.stream().filter(a -> Mahasiswa.JENIS.equals(a.getJenis())).count();
            statAnggota.isi(String.valueOf(semuaAnggota.size()), mhs + " mahasiswa  ·  " + (semuaAnggota.size() - mhs) + " dosen");

            List<Alat> semuaAlat = alatDao.cariSemua();
            int totalStok = semuaAlat.stream().mapToInt(Alat::getStok).sum();
            statAlat.isi(String.valueOf(semuaAlat.size()), "total stok " + totalStok + " unit");

            List<Peminjaman> semuaPinjam = peminjamanDao.cariSemua();
            List<Peminjaman> aktif = semuaPinjam.stream()
                    .filter(p -> p.getStatus() == StatusPeminjaman.DIPINJAM).toList();
            int unitAktif = aktif.stream().mapToInt(Peminjaman::getTotalUnit).sum();
            statPinjam.isi(unitAktif + " unit", aktif.size() + " transaksi aktif");

            long denda = semuaPinjam.stream().mapToLong(Peminjaman::getTotalDenda).sum();
            statDenda.isi(Ui.rupiah(denda), "dari " + semuaPinjam.size() + " transaksi");

            List<Alat> urut = new ArrayList<>(semuaAlat);
            urut.sort(Comparator.comparingInt(Alat::getStok).reversed());
            grafik.setData(urut);

            modelTerbaru.setRowCount(0);
            for (int i = 0; i < Math.min(4, semuaPinjam.size()); i++) {
                Peminjaman p = semuaPinjam.get(i);
                modelTerbaru.addRow(new Object[] {Peminjaman.formatNomor(p.getNo()), p.getTanggal(),
                        p.getAnggota().getNama(), p.getAnggota().getJenis(), p.getTotalUnit(), p.getStatus()});
            }
        } catch (SQLException | RuntimeException e) {
            Pesan.galat(this, e);
        }
    }

    /** Kartu angka besar: judul kecil, nilai berhuruf serif, keterangan di bawah. */
    private static class KartuStat extends JPanel {
        private final JLabel nilai = new JLabel("-");
        private final JLabel ket = new JLabel(" ");

        KartuStat(String judul, Color warna) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createCompoundBorder(Tema.kartu(null),
                    BorderFactory.createEmptyBorder(4, 2, 4, 2)));
            JLabel j = new JLabel("●  " + judul);
            j.setFont(Tema.sans(Font.BOLD, 11f));
            j.setForeground(warna);
            nilai.setFont(Tema.serif(Font.BOLD, 30f));
            ket.setFont(Tema.sans(Font.PLAIN, 12f));
            ket.setForeground(Tema.REDUP);
            add(j);
            add(javax.swing.Box.createVerticalStrut(6));
            add(nilai);
            add(javax.swing.Box.createVerticalStrut(2));
            add(ket);
        }

        void isi(String angka, String keterangan) {
            nilai.setText(angka);
            ket.setText(keterangan);
        }
    }

    /** Grafik batang horizontal stok per alat, digambar dengan Java2D (tanpa library). */
    private static class GrafikStok extends JComponent {
        private List<Alat> data = new ArrayList<>();

        GrafikStok() {
            setPreferredSize(new Dimension(300, 200));
        }

        void setData(List<Alat> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (data.isEmpty()) {
                g2.setColor(Tema.REDUP);
                g2.setFont(Tema.sans(Font.PLAIN, 13f));
                g2.drawString("Belum ada data alat.", 4, 24);
                g2.dispose();
                return;
            }
            int maks = data.stream().mapToInt(Alat::getStok).max().orElse(1);
            maks = Math.max(maks, 1);
            int tampil = Math.min(data.size(), 7);
            int labelLebar = 170;
            int sisi = 46;
            int tinggiBaris = Math.max(24, Math.min(34, (getHeight() - 28) / tampil));
            int lebarBatang = getWidth() - labelLebar - sisi;
            Font fLabel = Tema.sans(Font.PLAIN, 12.5f);
            Font fAngka = Tema.sans(Font.BOLD, 12.5f);
            FontMetrics fm = g2.getFontMetrics(fLabel);
            for (int i = 0; i < tampil; i++) {
                Alat a = data.get(i);
                int y = 4 + i * tinggiBaris;
                String nama = a.getNama();
                while (fm.stringWidth(nama) > labelLebar - 12 && nama.length() > 3) {
                    nama = nama.substring(0, nama.length() - 2) + "…";
                }
                g2.setFont(fLabel);
                g2.setColor(Tema.TEKS);
                g2.drawString(nama, 0, y + tinggiBaris / 2 + 4);
                int tinggiBatang = 12;
                int by = y + (tinggiBaris - tinggiBatang) / 2;
                g2.setColor(new Color(0xF0EBDD));
                g2.fillRoundRect(labelLebar, by, lebarBatang, tinggiBatang, 12, 12);
                int isi = Math.max(tinggiBatang, (int) ((long) lebarBatang * a.getStok() / maks));
                // warna batang mengikuti jenis alat
                boolean elektronik = "ELEKTRONIK".equals(a.getJenis());
                g2.setColor(elektronik ? Tema.BIRU : Tema.AKSEN);
                g2.fillRoundRect(labelLebar, by, isi, tinggiBatang, 12, 12);
                g2.setFont(fAngka);
                g2.setColor(Tema.TEKS);
                g2.drawString(String.valueOf(a.getStok()), labelLebar + lebarBatang + 10, y + tinggiBaris / 2 + 4);
            }
            // legenda
            int ly = 4 + tampil * tinggiBaris + 8;
            g2.setFont(Tema.sans(Font.PLAIN, 11.5f));
            g2.setColor(Tema.BIRU);
            g2.fillOval(labelLebar, ly - 8, 9, 9);
            g2.setColor(Tema.REDUP);
            g2.drawString("Elektronik", labelLebar + 14, ly);
            g2.setColor(Tema.AKSEN);
            g2.fillOval(labelLebar + 100, ly - 8, 9, 9);
            g2.setColor(Tema.REDUP);
            g2.drawString("Non-elektronik", labelLebar + 114, ly);
            g2.dispose();
        }
    }
}
