package ui;

import app.MainFrame;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Popup Konfirmasi Keluar — ditampilkan saat player menekan tombol Keluar.
 * Memberikan pilihan: YA (keluar aplikasi) atau TIDAK (kembali).
 */
public class ExitConfirmDialog extends JDialog {

    public ExitConfirmDialog(MainFrame frame) {
        super(frame, "Konfirmasi Keluar", true);

        setSize(360, 210);
        setResizable(false);
        setLocationRelativeTo(frame);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(18, 18, 30));

        // ---- Header ----
        JPanel header = new JPanel();
        header.setBackground(new Color(26, 26, 46));
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("KELUAR DARI GAME?", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(new Color(220, 80, 80));
        header.add(title);

        // ---- Body ----
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(new Color(18, 18, 30));
        body.setBorder(new EmptyBorder(22, 30, 10, 30));
        JLabel msg = new JLabel("Apakah kamu yakin ingin keluar?", SwingConstants.CENTER);
        msg.setFont(new Font("Arial", Font.PLAIN, 14));
        msg.setForeground(MainMenuPanel.TEXT_GRAY);
        body.add(msg);

        // ---- Footer ----
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 14));
        footer.setBackground(new Color(26, 26, 46));

        // Tombol YA — aksi keluar aplikasi
        MainMenuPanel.RoundedButton btnYes =
                new MainMenuPanel.RoundedButton("YA, KELUAR", new Color(180, 40, 60), Color.WHITE);
        btnYes.setBorderColor(new Color(220, 50, 80));
        btnYes.setPreferredSize(new Dimension(150, 42));
        btnYes.addActionListener(e -> System.exit(0));

        // Tombol TIDAK — tutup dialog, kembali ke menu
        MainMenuPanel.RoundedButton btnNo =
                new MainMenuPanel.RoundedButton("TIDAK", new Color(30, 30, 54),
                        MainMenuPanel.TEXT_WHITE);
        btnNo.setBorderColor(MainMenuPanel.ACCENT_CYAN);
        btnNo.setPreferredSize(new Dimension(120, 42));
        btnNo.addActionListener(e -> dispose());

        footer.add(btnYes);
        footer.add(btnNo);

        root.add(header, BorderLayout.NORTH);
        root.add(body,   BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }
}
