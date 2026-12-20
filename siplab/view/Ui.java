package siplab.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/** Utilitas kecil untuk membangun form Swing agar kode di panel tidak berulang. */
final class Ui {

    /** Nama kolom (huruf kecil) yang isinya angka dan diratakan ke kanan. */
    private static final Set<String> KOLOM_ANGKA = Set.of("stok", "jumlah", "unit", "denda", "total denda");

    /** Teks yang ditampilkan sebagai lencana: [label tampilan, warna huruf, warna latar]. */
    private static final Map<String, Object[]> LENCANA = Map.of(
            "MAHASISWA", new Object[] {"Mahasiswa", Tema.TEAL, Tema.TEAL_MUDA},
            "DOSEN", new Object[] {"Dosen", Tema.UNGU, Tema.UNGU_MUDA},
            "ELEKTRONIK", new Object[] {"Elektronik", Tema.BIRU, Tema.BIRU_MUDA},
            "NONELEKTRONIK", new Object[] {"Non-elektronik", Tema.COKLAT, Tema.COKLAT_MUDA},
            "DIPINJAM", new Object[] {"Dipinjam", Tema.AKSEN_GELAP, Tema.AKSEN_MUDA},
            "KEMBALI", new Object[] {"Kembali", Tema.TEAL, Tema.TEAL_MUDA});

    private Ui() {
    }

    /** Menambah pasangan label + komponen pada baris tertentu di panel ber-GridBagLayout. */
    static void tambahBaris(JPanel panel, int baris, String label, JComponent komponen) {
        tambahBaris(panel, baris, new JLabel(label), komponen);
    }

    /** Overload: label berupa JLabel yang teksnya bisa diubah kemudian (mis. NIM/NIDN). */
    static void tambahBaris(JPanel panel, int baris, JLabel label, JComponent komponen) {
        label.setFont(Tema.sans(Font.BOLD, 12f));
        label.setForeground(Tema.REDUP);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 0, 5, 16);
        g.gridy = baris;
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        panel.add(label, g);

        g.gridx = 1;
        g.weightx = 1;
        g.insets = new Insets(5, 0, 5, 0);
        g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(komponen, g);
    }

    static JPanel panelForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    /** Label kecil berwarna redup untuk keterangan di samping kolom isian. */
    static JLabel keterangan(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.sans(Font.BOLD, 12f));
        l.setForeground(Tema.REDUP);
        return l;
    }

    static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
    }

    static JTable tabel(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(false);
        t.setRowHeight(38);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xF0EBDD));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setFont(Tema.sans(Font.PLAIN, 13f));
        t.setForeground(Tema.TEKS);
        t.setBackground(Tema.KARTU);
        t.setSelectionBackground(Tema.AKSEN_MUDA);
        t.setSelectionForeground(Tema.TEKS);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new RendererJudul());
        t.getTableHeader().setPreferredSize(new Dimension(100, 36));

        // renderer sel dipilih per kolom berdasarkan nama kolom
        t.setDefaultRenderer(Object.class, new RendererSel());
        for (int i = 0; i < t.getColumnCount(); i++) {
            TableColumn kolom = t.getColumnModel().getColumn(i);
            String nama = String.valueOf(kolom.getHeaderValue()).toLowerCase();
            if (nama.equals("jenis") || nama.equals("status")) {
                kolom.setCellRenderer(new RendererLencana());
            } else if (nama.contains("denda")) {
                kolom.setCellRenderer(new RendererRupiah());
            }
        }
        return t;
    }

    /** Membungkus tabel dalam scroll pane dengan garis tepi tipis. */
    static JScrollPane gulir(JTable tabel) {
        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(Tema.GARIS_TEBAL));
        sp.getViewport().setBackground(Tema.KARTU);
        return sp;
    }

    /** Memecah format tanggal yyyy-MM-dd dengan pesan error yang ramah. */
    static LocalDate parseTanggal(String teks, String namaField) {
        if (teks == null || teks.isBlank()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(namaField + " harus berformat yyyy-MM-dd, misalnya 2026-12-18.");
        }
    }

    static String rupiah(long nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,d", nilai);
    }

    // ---------- renderer tabel ----------

    /** Sel biasa: ada ruang di kiri-kanan, angka diratakan ke kanan. */
    private static class RendererSel extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, dipilih, false, baris, kolom);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            setBackground(dipilih ? Tema.AKSEN_MUDA : Tema.KARTU);
            setForeground(Tema.TEKS);
            String nama = String.valueOf(t.getColumnModel().getColumn(kolom).getHeaderValue()).toLowerCase();
            setHorizontalAlignment(KOLOM_ANGKA.contains(nama) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return this;
        }
    }

    /** Sel denda: format rupiah; nol ditampilkan redup. */
    private static class RendererRupiah extends RendererSel {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, dipilih, fokus, baris, kolom);
            if (nilai instanceof Number n) {
                setText(rupiah(n.longValue()));
                setForeground(n.longValue() == 0 ? Tema.REDUP : Tema.MERAH);
            }
            return this;
        }
    }

    /** Header kolom: huruf kapital kecil, latar krem tua. */
    private static class RendererJudul extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai == null ? "" : nilai.toString().toUpperCase(),
                    false, false, baris, kolom);
            String nama = String.valueOf(nilai).toLowerCase();
            setFont(Tema.sans(Font.BOLD, 11f));
            setForeground(Tema.REDUP);
            setBackground(new Color(0xF3EEE0));
            setOpaque(true);
            setHorizontalAlignment(KOLOM_ANGKA.contains(nama) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS_TEBAL),
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)));
            return this;
        }
    }

    /** Sel berupa lencana (pill) berwarna untuk jenis anggota, jenis alat, dan status. */
    private static class RendererLencana extends DefaultTableCellRenderer {
        private final Pill pill = new Pill();

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                boolean fokus, int baris, int kolom) {
            String kunci = String.valueOf(nilai);
            Object[] gaya = LENCANA.get(kunci);
            pill.latar = dipilih ? Tema.AKSEN_MUDA : Tema.KARTU;
            if (gaya == null) {
                pill.setText(kunci);
                pill.huruf = Tema.TEKS;
                pill.warnaPill = Tema.GARIS;
            } else {
                pill.setText((String) gaya[0]);
                pill.huruf = (Color) gaya[1];
                pill.warnaPill = (Color) gaya[2];
            }
            return pill;
        }
    }

    private static class Pill extends JLabel {
        Color latar = Tema.KARTU;
        Color huruf = Tema.TEKS;
        Color warnaPill = Tema.GARIS;

        Pill() {
            setOpaque(false);
            setFont(Tema.sans(Font.BOLD, 11.5f));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(latar);
            g2.fillRect(0, 0, getWidth(), getHeight());
            FontMetrics fm = g2.getFontMetrics(getFont());
            int tinggi = fm.getHeight() + 6;
            int lebar = fm.stringWidth(getText()) + 22;
            int y = (getHeight() - tinggi) / 2;
            g2.setColor(warnaPill);
            g2.fillRoundRect(14, y, lebar, tinggi, tinggi, tinggi);
            g2.setColor(huruf);
            g2.setFont(getFont());
            g2.drawString(getText(), 14 + 11, y + 3 + fm.getAscent());
            g2.dispose();
        }
    }
}