package siplab.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Tema tampilan SIPLab "Tinta dan Jingga": palet warna, huruf, dan beberapa komponen yang
 * digambar sendiri (tombol, combo box, scrollbar, kartu). Hanya urusan tampilan; tidak ada
 * logika bisnis dan tidak ada SQL di sini.
 */
public final class Tema {

    private Tema() {
    }

    // ---------- palet warna ----------
    public static final Color INK = new Color(0x17181F);          // sidebar
    public static final Color INK2 = new Color(0x242632);
    public static final Color INK3 = new Color(0x333646);
    public static final Color KERTAS = new Color(0xF5F1E8);       // latar halaman
    public static final Color KARTU = Color.WHITE;
    public static final Color GARIS = new Color(0xE6E0D0);
    public static final Color GARIS_TEBAL = new Color(0xD3CBB6);
    public static final Color AKSEN = new Color(0xF2762E);        // jingga
    public static final Color AKSEN_GELAP = new Color(0xD4591A);
    public static final Color AKSEN_MUDA = new Color(0xFDE9DB);
    public static final Color TEAL = new Color(0x0E9384);
    public static final Color TEAL_MUDA = new Color(0xD9F2EE);
    public static final Color BIRU = new Color(0x2F6FDE);
    public static final Color BIRU_MUDA = new Color(0xE0EBFF);
    public static final Color UNGU = new Color(0x6D5BD0);
    public static final Color UNGU_MUDA = new Color(0xE8E4FA);
    public static final Color MERAH = new Color(0xD92D20);
    public static final Color MERAH_MUDA = new Color(0xFDE4E1);
    public static final Color COKLAT = new Color(0x7A6A3C);
    public static final Color COKLAT_MUDA = new Color(0xF1EAD3);
    public static final Color TEKS = new Color(0x1C1B1A);
    public static final Color REDUP = new Color(0x7A756A);

    // ---------- huruf ----------
    private static final String SANS = keluarga(Font.SANS_SERIF,
            "Helvetica Neue", "Segoe UI", "Inter", "Noto Sans", "DejaVu Sans");
    private static final String SERIF = keluarga(Font.SERIF,
            "Georgia", "Palatino", "Times New Roman", "Noto Serif", "DejaVu Serif");

    /** Memilih huruf pertama yang tersedia di komputer; jika tidak ada pakai huruf logis Java. */
    private static String keluarga(String cadangan, String... pilihan) {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String p : pilihan) {
            if (ada.contains(p)) {
                return p;
            }
        }
        return cadangan;
    }

    public static Font sans(int gaya, float ukuran) {
        return new Font(SANS, gaya, 12).deriveFont(gaya, ukuran);
    }

    public static Font serif(int gaya, float ukuran) {
        return new Font(SERIF, gaya, 12).deriveFont(gaya, ukuran);
    }

    // ---------- pemasangan tema ----------

    /** Dipanggil sekali di Main sebelum jendela pertama dibuat. */
    public static void pasang() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
        } catch (Exception e) {
            // tetap memakai tampilan bawaan
        }
        // semua huruf bawaan diganti satu keluarga huruf
        for (Object kunci : Collections.list(UIManager.getDefaults().keys())) {
            if (UIManager.get(kunci) instanceof FontUIResource) {
                UIManager.put(kunci, new FontUIResource(sans(Font.PLAIN, 13f)));
            }
        }
        UIManager.put("Panel.background", KERTAS);
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("OptionPane.background", KERTAS);
        UIManager.put("OptionPane.messageForeground", TEKS);
        UIManager.put("OptionPane.messageFont", new FontUIResource(sans(Font.PLAIN, 14f)));
        UIManager.put("OptionPane.buttonAreaBorder", BorderFactory.createEmptyBorder(8, 12, 12, 12));
        UIManager.put("List.selectionBackground", AKSEN_MUDA);
        UIManager.put("List.selectionForeground", TEKS);
        UIManager.put("ComboBox.background", KARTU);
        UIManager.put("ComboBox.selectionBackground", AKSEN_MUDA);
        UIManager.put("ComboBox.selectionForeground", TEKS);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("SplitPane.background", KERTAS);
        UIManager.put("SplitPane.dividerSize", 14);
        UIManager.put("SplitPaneUI", "javax.swing.plaf.basic.BasicSplitPaneUI");
        UIManager.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
        UIManager.put("Spinner.border", new BorderUIResource(new GarisBorder()));
        UIManager.put("ToolTip.background", INK);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(4, 8, 4, 8));

        Border isian = new BorderUIResource(BorderFactory.createCompoundBorder(
                new GarisBorder(), BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        for (String k : new String[] {"TextField", "PasswordField", "FormattedTextField"}) {
            UIManager.put(k + ".border", isian);
            UIManager.put(k + ".background", KARTU);
            UIManager.put(k + ".foreground", TEKS);
            UIManager.put(k + ".caretForeground", AKSEN_GELAP);
            UIManager.put(k + ".selectionBackground", AKSEN_MUDA);
            UIManager.put(k + ".selectionForeground", TEKS);
        }

        UIManager.put("ButtonUI", "siplab.view.Tema$TombolUI");
        UIManager.put("ComboBoxUI", "siplab.view.Tema$KomboUI");
        UIManager.put("ScrollBarUI", "siplab.view.Tema$GulirUI");

        // garis kolom isian berubah jingga saat fokus: gambar ulang komponen yang kehilangan/menerima fokus
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addPropertyChangeListener(
                "permanentFocusOwner", e -> {
                    for (Object o : new Object[] {e.getOldValue(), e.getNewValue()}) {
                        if (o instanceof JComponent jc) {
                            jc.repaint();
                        }
                    }
                });
    }

    // ---------- helper gaya ----------

    /** Jadikan tombol berwarna jingga (aksi utama). */
    public static JButton utama(JButton b) {
        b.putClientProperty("gaya", "utama");
        return b;
    }

    /** Tombol merah muda untuk aksi berbahaya (hapus). */
    public static JButton bahaya(JButton b) {
        b.putClientProperty("gaya", "bahaya");
        return b;
    }

    /** Tombol tanpa latar untuk aksi sekunder. */
    public static JButton ghost(JButton b) {
        b.putClientProperty("gaya", "ghost");
        return b;
    }

    /** Border kartu putih membulat dengan bayangan; judul (boleh null) digambar di sudut kiri atas. */
    public static Border kartu(String judul) {
        return new KartuBorder(judul);
    }

    // ---------- gambar ikon vektor ----------

    /** Menggambar ikon garis sederhana pada kotak 18x18 mulai dari (x, y). */
    public static void ikon(Graphics2D g, String nama, int x, int y, Color warna) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (nama) {
            case "beranda" -> {
                g2.fillRoundRect(1, 1, 7, 7, 2, 2);
                g2.fillRoundRect(10, 1, 7, 7, 2, 2);
                g2.fillRoundRect(1, 10, 7, 7, 2, 2);
                g2.fillRoundRect(10, 10, 7, 7, 2, 2);
            }
            case "anggota" -> {
                g2.drawOval(5, 1, 8, 8);
                g2.drawArc(2, 11, 14, 14, 0, 180);
            }
            case "alat" -> {
                Path2D p = new Path2D.Float();
                p.moveTo(6, 1);
                p.lineTo(12, 1);
                p.moveTo(7, 1);
                p.lineTo(7, 7);
                p.lineTo(2, 15);
                p.quadTo(1, 17, 3, 17);
                p.lineTo(15, 17);
                p.quadTo(17, 17, 16, 15);
                p.lineTo(11, 7);
                p.lineTo(11, 1);
                g2.draw(p);
                g2.drawLine(4, 12, 14, 12);
            }
            case "pinjam" -> {
                g2.drawLine(3, 8, 14, 8);
                g2.drawLine(10, 4, 14, 8);
                g2.drawLine(10, 12, 14, 8);
                g2.drawLine(2, 16, 16, 16);
            }
            case "kembali" -> {
                g2.drawLine(4, 8, 15, 8);
                g2.drawLine(8, 4, 4, 8);
                g2.drawLine(8, 12, 4, 8);
                g2.drawLine(2, 16, 16, 16);
            }
            case "laporan" -> {
                g2.drawRoundRect(3, 1, 12, 16, 3, 3);
                g2.drawLine(6, 6, 12, 6);
                g2.drawLine(6, 9, 12, 9);
                g2.drawLine(6, 12, 10, 12);
            }
            case "keluar" -> {
                Path2D p = new Path2D.Float();
                p.moveTo(8, 2);
                p.lineTo(3, 2);
                p.lineTo(3, 16);
                p.lineTo(8, 16);
                g2.draw(p);
                g2.drawLine(8, 9, 16, 9);
                g2.drawLine(12, 5, 16, 9);
                g2.drawLine(12, 13, 16, 9);
            }
            default -> g2.drawOval(2, 2, 14, 14);
        }
        g2.dispose();
    }

    // ---------- komponen UI yang digambar sendiri ----------

    /** Garis tipis 1 px untuk kolom isian; jadi jingga saat komponen sedang fokus. */
    static final class GarisBorder extends AbstractBorder {
        @Override
        public void paintBorder(java.awt.Component c, Graphics g, int x, int y, int w, int h) {
            g.setColor(!c.isEnabled() ? GARIS : c.hasFocus() ? AKSEN : GARIS_TEBAL);
            g.drawRect(x, y, w - 1, h - 1);
            if (c.isEnabled() && c.hasFocus()) {
                g.drawRect(x + 1, y + 1, w - 3, h - 3);
            }
        }

        @Override
        public Insets getBorderInsets(java.awt.Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }

    /** Border kartu: bayangan lembut, latar putih membulat, garis tepi, dan judul bergaris aksen. */
    static final class KartuBorder extends AbstractBorder {
        private final String judul;

        KartuBorder(String judul) {
            this.judul = judul;
        }

        @Override
        public Insets getBorderInsets(java.awt.Component c) {
            return new Insets(judul == null ? 14 : 50, 20, 16, 20);
        }

        @Override
        public void paintBorder(java.awt.Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(60, 40, 10, 14));
            g2.fillRoundRect(x, y + 3, w - 1, h - 3, 20, 20);
            g2.setColor(new Color(60, 40, 10, 12));
            g2.fillRoundRect(x + 1, y + 2, w - 3, h - 3, 18, 18);
            g2.setColor(KARTU);
            g2.fillRoundRect(x + 1, y + 1, w - 3, h - 4, 16, 16);
            g2.setColor(GARIS);
            g2.drawRoundRect(x + 1, y + 1, w - 4, h - 5, 16, 16);
            if (judul != null) {
                g2.setColor(AKSEN);
                g2.fillRoundRect(x + 20, y + 19, 4, 18, 3, 3);
                g2.setColor(TEKS);
                g2.setFont(serif(Font.BOLD, 16f));
                g2.drawString(judul, x + 32, y + 33);
            }
            g2.dispose();
        }
    }

    /** Tampilan tombol: membulat, warna menurut properti "gaya" (utama, bahaya, ghost, atau biasa). */
    public static class TombolUI extends BasicButtonUI {

        public static ComponentUI createUI(JComponent c) {
            return new TombolUI();
        }

        @Override
        protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            b.setOpaque(false);
            b.setRolloverEnabled(true);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setFont(sans(Font.BOLD, 12.5f));
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            boolean hover = m.isRollover() || m.isArmed();
            boolean tekan = m.isPressed();
            Color latar;
            Color huruf;
            Color garis = null;
            switch (String.valueOf(c.getClientProperty("gaya"))) {
                case "utama" -> {
                    latar = tekan ? AKSEN_GELAP.darker() : hover ? AKSEN_GELAP : AKSEN;
                    huruf = Color.WHITE;
                }
                case "bahaya" -> {
                    latar = hover ? MERAH : MERAH_MUDA;
                    huruf = hover ? Color.WHITE : MERAH;
                }
                case "ghost" -> {
                    latar = hover ? new Color(60, 40, 10, 22) : new Color(0, 0, 0, 0);
                    huruf = TEKS;
                }
                default -> {
                    latar = tekan ? new Color(0xEDE6D3) : hover ? new Color(0xF8F4EA) : KARTU;
                    huruf = TEKS;
                    garis = GARIS_TEBAL;
                }
            }
            if (!c.isEnabled()) {
                latar = new Color(0xEAE5D8);
                huruf = REDUP;
                garis = null;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
            if (garis != null) {
                g2.setColor(garis);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
            }
            g2.dispose();
            c.setForeground(huruf);
            super.paint(g, c);
        }
    }

    /** Combo box datar: kotak putih bergaris, panah chevron kecil. */
    public static class KomboUI extends BasicComboBoxUI {

        public static ComponentUI createUI(JComponent c) {
            return new KomboUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            comboBox.setBackground(KARTU);
            comboBox.setBorder(BorderFactory.createCompoundBorder(
                    new GarisBorder(), BorderFactory.createEmptyBorder(5, 6, 5, 0)));
        }

        @Override
        protected JButton createArrowButton() {
            JButton panah = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(REDUP);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            panah.setBorder(BorderFactory.createEmptyBorder());
            panah.setContentAreaFilled(false);
            panah.setPreferredSize(new Dimension(26, 20));
            return panah;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(KARTU);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    /** Scrollbar tipis tanpa tombol panah. */
    public static class GulirUI extends BasicScrollBarUI {

        public static ComponentUI createUI(JComponent c) {
            return new GulirUI();
        }

        private JButton kosong() {
            JButton b = new JButton();
            Dimension nol = new Dimension(0, 0);
            b.setPreferredSize(nol);
            b.setMinimumSize(nol);
            b.setMaximumSize(nol);
            return b;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return kosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return kosong();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(13, 13);
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(new Color(0xF1ECDF));
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? AKSEN : new Color(0xCBC2A8));
            g2.fillRoundRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6, 8, 8);
            g2.dispose();
        }
    }
}