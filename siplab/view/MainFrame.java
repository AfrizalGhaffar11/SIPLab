package siplab.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import siplab.model.Petugas;
import siplab.util.Pesan;

/** Menu utama: sidebar navigasi di kiri, halaman aktif di kanan. Halaman dibuat saat pertama dibuka. */
public class MainFrame extends JFrame {

    private final Petugas petugas;
    private final CardLayout susunan = new CardLayout();
    private final JPanel isi = new JPanel(susunan);
    private final Map<String, JComponent> halaman = new HashMap<>();
    private final Map<String, NavItem> nav = new LinkedHashMap<>();
    private final JLabel lblJudul = new JLabel();
    private final JLabel lblSub = new JLabel();

    public MainFrame(Petugas petugas) {
        super("SIPLab - Peminjaman Alat Laboratorium");
        this.petugas = petugas;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1240, 800));

        JPanel akar = new JPanel(new BorderLayout());
        akar.add(buatSidebar(), BorderLayout.WEST);
        akar.add(buatKonten(), BorderLayout.CENTER);
        setContentPane(akar);

        pasangPintasan();
        pack();
        setLocationRelativeTo(null);
        buka("beranda");
    }

    // ---------- membangun layar ----------

    private JPanel buatSidebar() {
        JPanel s = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Tema.INK, 0, getHeight(), new Color(0x1E1B2B)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setPreferredSize(new Dimension(248, 100));
        s.setBorder(BorderFactory.createEmptyBorder(26, 16, 20, 16));

        s.add(new Merek());
        s.add(Box.createVerticalStrut(30));

        s.add(seksi("UMUM"));
        s.add(item("beranda", "Beranda", "Ringkasan dan aturan peminjaman", "beranda"));
        s.add(Box.createVerticalStrut(14));
        s.add(seksi("MASTER"));
        s.add(item("anggota", "Data Anggota", "Mahasiswa dan dosen", "anggota"));
        s.add(item("alat", "Data Alat", "Alat elektronik dan non-elektronik", "alat"));
        s.add(Box.createVerticalStrut(14));
        s.add(seksi("TRANSAKSI"));
        s.add(item("peminjaman", "Peminjaman", "Catat peminjaman alat", "pinjam"));
        s.add(item("pengembalian", "Pengembalian", "Kembalikan alat dan hitung denda", "kembali"));
        s.add(Box.createVerticalStrut(14));
        s.add(seksi("LAPORAN"));
        s.add(item("laporan", "Laporan", "Bukti peminjaman dan rekap periode", "laporan"));

        s.add(Box.createVerticalGlue());
        s.add(new KartuPetugas());
        s.add(Box.createVerticalStrut(10));
        NavItem logout = new NavItem("Logout", "keluar");
        logout.aksi = () -> {
            if (Pesan.konfirmasi(this, "Keluar dari akun " + petugas.getNama() + "?")) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        };
        s.add(logout);
        NavItem keluar = new NavItem("Keluar Aplikasi", "keluar");
        keluar.aksi = () -> System.exit(0);
        s.add(keluar);
        return s;
    }

    private JPanel buatKonten() {
        JPanel konten = new JPanel(new BorderLayout());

        lblJudul.setFont(Tema.serif(Font.BOLD, 30f));
        lblJudul.setForeground(Tema.TEKS);
        lblSub.setFont(Tema.sans(Font.PLAIN, 13.5f));
        lblSub.setForeground(Tema.REDUP);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(lblJudul);
        teks.add(Box.createVerticalStrut(2));
        teks.add(lblSub);

        JLabel tanggal = new JLabel(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))));
        tanggal.setFont(Tema.sans(Font.BOLD, 12.5f));
        tanggal.setForeground(Tema.REDUP);
        tanggal.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.setBorder(BorderFactory.createEmptyBorder(26, 34, 14, 34));
        atas.add(teks, BorderLayout.WEST);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setOpaque(false);
        kanan.add(tanggal, BorderLayout.SOUTH);
        atas.add(kanan, BorderLayout.EAST);

        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(4, 34, 28, 34));

        konten.add(atas, BorderLayout.NORTH);
        konten.add(isi, BorderLayout.CENTER);
        return konten;
    }

    private JLabel seksi(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.sans(Font.BOLD, 10.5f));
        l.setForeground(new Color(0x8A8799));
        l.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private NavItem item(String kunci, String judul, String sub, String ikon) {
        NavItem n = new NavItem(judul, ikon);
        n.aksi = () -> buka(kunci);
        n.judulHalaman = judul;
        n.subHalaman = sub;
        nav.put(kunci, n);
        return n;
    }

    /** Pintasan Ctrl/Cmd + 1..6 untuk berpindah halaman. */
    private void pasangPintasan() {
        int mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        String[] urutan = {"beranda", "anggota", "alat", "peminjaman", "pengembalian", "laporan"};
        for (int i = 0; i < urutan.length; i++) {
            String kunci = urutan[i];
            String nama = "nav-" + kunci;
            getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, mask), nama);
            getRootPane().getActionMap().put(nama, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    buka(kunci);
                }
            });
        }
    }

    // ---------- navigasi ----------

    private JComponent buat(String kunci) {
        return switch (kunci) {
            case "anggota" -> new AnggotaPanel();
            case "alat" -> new AlatPanel();
            case "peminjaman" -> new PeminjamanPanel(petugas);
            case "pengembalian" -> new PengembalianPanel();
            case "laporan" -> new LaporanPanel();
            default -> new BerandaPanel();
        };
    }

    private void buka(String kunci) {
        JComponent h = halaman.get(kunci);
        if (h == null) {
            h = buat(kunci);
            halaman.put(kunci, h);
            isi.add(h, kunci);
        }
        susunan.show(isi, kunci);
        for (Map.Entry<String, NavItem> e : nav.entrySet()) {
            e.getValue().aktif = e.getKey().equals(kunci);
            e.getValue().repaint();
        }
        NavItem n = nav.get(kunci);
        lblJudul.setText(n.judulHalaman);
        lblSub.setText(n.subHalaman);
        // data dimuat ulang setiap halaman dibuka (mis. stok berubah setelah transaksi)
        if (h instanceof Segarkan s) {
            s.segarkan();
        }
    }

    // ---------- komponen sidebar ----------

    /** Logo SIPLab: kotak jingga berisi ikon labu, nama, dan keterangan. */
    private static class Merek extends JComponent {
        Merek() {
            setPreferredSize(new Dimension(216, 48));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, Tema.AKSEN, 44, 44, Tema.AKSEN_GELAP));
            g2.fillRoundRect(12, 2, 44, 44, 14, 14);
            Tema.ikon(g2, "alat", 25, 14, Color.WHITE);
            g2.setColor(Color.WHITE);
            g2.setFont(Tema.serif(Font.BOLD, 23f));
            g2.drawString("SIPLab", 68, 24);
            g2.setColor(new Color(0x8A8799));
            g2.setFont(Tema.sans(Font.PLAIN, 11.5f));
            g2.drawString("Peminjaman Alat Lab", 68, 40);
            g2.dispose();
        }
    }

    /** Satu baris menu: ikon + teks, ada penanda jingga di kiri saat aktif. */
    private static class NavItem extends JComponent {
        private final String judul;
        private final String ikon;
        Runnable aksi = () -> { };
        String judulHalaman = "";
        String subHalaman = "";
        boolean aktif;
        private boolean hover;

        NavItem(String judul, String ikon) {
            this.judul = judul;
            this.ikon = ikon;
            setPreferredSize(new Dimension(216, 42));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    aksi.run();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (aktif || hover) {
                g2.setColor(aktif ? Tema.INK3 : Tema.INK2);
                g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 12, 12);
            }
            if (aktif) {
                g2.setColor(Tema.AKSEN);
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(2, 12, 2, getHeight() - 12);
            }
            Color warna = aktif ? Color.WHITE : new Color(0xB8B5C6);
            Tema.ikon(g2, ikon, 16, (getHeight() - 18) / 2, aktif ? Tema.AKSEN : warna);
            g2.setColor(warna);
            g2.setFont(Tema.sans(aktif ? Font.BOLD : Font.PLAIN, 13.5f));
            g2.drawString(judul, 46, getHeight() / 2 + 5);
            g2.dispose();
        }
    }

    /** Kartu kecil di bawah sidebar: inisial petugas, nama, dan username. */
    private class KartuPetugas extends JComponent {
        KartuPetugas() {
            setPreferredSize(new Dimension(216, 62));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(Tema.INK2);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(Tema.AKSEN);
            g2.fillOval(12, 14, 34, 34);
            String nama = petugas.getNama();
            g2.setColor(Color.WHITE);
            g2.setFont(Tema.sans(Font.BOLD, 14f));
            String inisial = nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase();
            int lebar = g2.getFontMetrics().stringWidth(inisial);
            g2.drawString(inisial, 12 + (34 - lebar) / 2, 36);
            g2.setFont(Tema.sans(Font.BOLD, 13f));
            String tampil = nama.length() > 17 ? nama.substring(0, 16) + "…" : nama;
            g2.drawString(tampil, 56, 29);
            g2.setColor(new Color(0x8A8799));
            g2.setFont(Tema.sans(Font.PLAIN, 11.5f));
            g2.drawString("@" + petugas.getUsername() + "  ·  petugas", 56, 45);
            g2.dispose();
        }
    }
}
