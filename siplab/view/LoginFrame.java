package siplab.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import siplab.dao.PetugasDao;
import siplab.model.Petugas;
import siplab.util.Pesan;

public class LoginFrame extends JFrame {

    private final JTextField tfUsername = new JTextField(18);
    private final JPasswordField pfPassword = new JPasswordField(18);
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginFrame() {
        super("SIPLab - Login Petugas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // ---- sisi kanan: formulir
        JLabel judul = new JLabel("Selamat datang");
        judul.setFont(Tema.serif(Font.BOLD, 28f));
        JLabel sub = new JLabel("Masuk dengan akun petugas laboratorium.");
        sub.setFont(Tema.sans(Font.PLAIN, 13.5f));
        sub.setForeground(Tema.REDUP);

        JButton btnLogin = Tema.utama(new JButton("Masuk"));
        JButton btnKeluar = Tema.ghost(new JButton("Keluar"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(0, 0, 4, 0);
        form.add(judul, g);
        g.insets = new Insets(0, 0, 28, 0);
        form.add(sub, g);
        g.insets = new Insets(0, 0, 6, 0);
        form.add(Ui.keterangan("USERNAME"), g);
        g.insets = new Insets(0, 0, 16, 0);
        form.add(tfUsername, g);
        g.insets = new Insets(0, 0, 6, 0);
        form.add(Ui.keterangan("PASSWORD"), g);
        g.insets = new Insets(0, 0, 24, 0);
        form.add(pfPassword, g);
        g.insets = new Insets(0, 0, 8, 0);
        btnLogin.setPreferredSize(new Dimension(100, 42));
        form.add(btnLogin, g);
        g.insets = new Insets(0, 0, 0, 0);
        form.add(btnKeluar, g);

        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.add(form);
        form.setPreferredSize(new Dimension(340, 380));

        // ---- sisi kiri: merek
        add(new PanelMerek(), BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);
        setPreferredSize(new Dimension(900, 540));

        tfUsername.setText("admin");
pfPassword.setText("admin123");btnLogin.addActionListener(e -> login());
        pfPassword.addActionListener(e -> login());
        btnKeluar.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        try {
            String username = tfUsername.getText().trim();
            String password = new String(pfPassword.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                throw new IllegalArgumentException("Username dan password wajib diisi.");
            }
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                Pesan.peringatan(this, "Username atau password salah.");
                pfPassword.setText("");
                return;
            }
            new MainFrame(petugas).setVisible(true);
            dispose();
        } catch (IllegalArgumentException | SQLException e) {
            Pesan.galat(this, e);
        }
    }

    /** Panel kiri bergaya gelap: pola titik, lingkaran jingga, nama aplikasi, dan tiga poin fitur. */
    private static class PanelMerek extends JComponent {
        PanelMerek() {
            setPreferredSize(new Dimension(400, 540));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, Tema.INK, w, h, new Color(0x2A1F3A)));
            g2.fillRect(0, 0, w, h);

            // pola titik
            g2.setColor(new Color(255, 255, 255, 22));
            for (int x = 28; x < w; x += 28) {
                for (int y = 28; y < h; y += 28) {
                    g2.fillOval(x, y, 3, 3);
                }
            }
            // lingkaran dekoratif
            g2.setColor(new Color(0xF2, 0x76, 0x2E, 70));
            g2.fillOval(w - 170, h - 190, 330, 330);
            g2.setColor(new Color(0xF2, 0x76, 0x2E, 120));
            g2.fillOval(w - 90, h - 120, 150, 150);
            g2.setColor(new Color(255, 255, 255, 40));
            g2.drawOval(-120, -120, 300, 300);

            // logo
            g2.setPaint(new GradientPaint(0, 0, Tema.AKSEN, 48, 48, Tema.AKSEN_GELAP));
            g2.fillRoundRect(44, 48, 48, 48, 15, 15);
            Tema.ikon(g2, "alat", 59, 63, Color.WHITE);

            g2.setColor(Color.WHITE);
            g2.setFont(Tema.serif(Font.BOLD, 54f));
            g2.drawString("SIPLab", 44, 190);
            g2.setColor(new Color(0xC9C6D6));
            g2.setFont(Tema.sans(Font.PLAIN, 15f));
            g2.drawString("Sistem Informasi Peminjaman", 46, 222);
            g2.drawString("Alat Laboratorium", 46, 244);

            String[] poin = {"Data anggota dan alat dalam satu tempat",
                "Peminjaman banyak alat dengan satu transaksi",
                "Denda otomatis dan laporan siap cetak"};
            int y = 318;
            for (String p : poin) {
                g2.setColor(Tema.AKSEN);
                g2.fillOval(46, y - 9, 9, 9);
                g2.setColor(Color.WHITE);
                g2.setFont(Tema.sans(Font.PLAIN, 13.5f));
                g2.drawString(p, 66, y);
                y += 32;
            }
            g2.setColor(new Color(0x8A8799));
            g2.setFont(Tema.sans(Font.PLAIN, 11.5f));
            g2.drawString("UAS Pemrograman Berorientasi Objek", 46, h - 40);
            g2.dispose();
        }
    }
}