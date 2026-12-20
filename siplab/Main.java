package siplab;

import javax.swing.SwingUtilities;

import siplab.view.LoginFrame;
import siplab.view.Tema;

/**
 * Titik masuk aplikasi (T1).
 *   java -cp ... siplab.Main          -> membuka aplikasi GUI (form login)
 *   java -cp ... siplab.Main --demo   -> demo polymorphism di konsol (tanpa database)
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--demo")) {
            DemoPolimorfisme.jalankan();
            return;
        }
        Tema.pasang(); // tema tampilan SIPLab (warna, huruf, tombol)
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
