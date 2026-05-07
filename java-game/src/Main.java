import app.MainFrame;
import javax.swing.SwingUtilities;

/**
 * Entry point utama untuk game Tebak Kode Morse.
 * Memastikan UI dijalankan di Event Dispatch Thread (EDT) untuk thread safety.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
