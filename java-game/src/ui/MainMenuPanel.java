package ui;

import app.MainFrame;
import game.GameEngine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Panel Halaman Menu Utama.
 * Menampilkan judul game dan tombol: Main, Setting, Keluar.
 */
public class MainMenuPanel extends JPanel {

    private final MainFrame mainFrame;

    // ---- Palet warna tema gelap ----
    public static final Color BG_COLOR      = new Color(18, 18, 30);
    public static final Color PANEL_COLOR   = new Color(26, 26, 46);
    public static final Color ACCENT_CYAN   = new Color(0, 212, 255);
    public static final Color ACCENT_PURPLE = new Color(138, 43, 226);
    public static final Color TEXT_WHITE    = new Color(230, 230, 230);
    public static final Color TEXT_GRAY     = new Color(160, 160, 180);
    public static final Color BTN_BG        = new Color(30, 30, 54);
    public static final Color BTN_DANGER    = new Color(220, 50, 80);

    public MainMenuPanel(MainFrame frame) {
        this.mainFrame = frame;
        setBackground(BG_COLOR);
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;

        // ---- Ikon morse dekoratif ----
        JPanel iconPanel = createMorseIcon();
        gbc.gridy  = 0;
        gbc.insets = new Insets(40, 60, 4, 60);
        add(iconPanel, gbc);

        // ---- Judul utama ----
        JLabel titleLabel = new JLabel("TEBAK KODE MORSE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setForeground(ACCENT_CYAN);
        gbc.gridy  = 1;
        gbc.insets = new Insets(0, 60, 4, 60);
        add(titleLabel, gbc);

        // ---- Sub-judul ----
        JLabel subLabel = new JLabel("Uji kemampuan membaca sinyal morse!", SwingConstants.CENTER);
        subLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subLabel.setForeground(TEXT_GRAY);
        gbc.gridy  = 2;
        gbc.insets = new Insets(0, 60, 34, 60);
        add(subLabel, gbc);

        // ---- Tombol MAIN ----
        RoundedButton btnPlay = new RoundedButton("  MAIN", ACCENT_CYAN, Color.BLACK);
        btnPlay.addActionListener(e -> mainFrame.startGame());
        gbc.gridy  = 3;
        gbc.insets = new Insets(6, 80, 6, 80);
        add(btnPlay, gbc);

        // ---- Tombol PENGATURAN ----
        RoundedButton btnSettings = new RoundedButton("  PENGATURAN", BTN_BG, TEXT_WHITE);
        btnSettings.setBorderColor(ACCENT_CYAN);
        btnSettings.addActionListener(e -> openSettings());
        gbc.gridy  = 4;
        add(btnSettings, gbc);

        // ---- Tombol KELUAR ----
        RoundedButton btnExit = new RoundedButton("  KELUAR", BTN_BG, TEXT_WHITE);
        btnExit.setBorderColor(BTN_DANGER);
        btnExit.addActionListener(e -> confirmExit());
        gbc.gridy  = 5;
        gbc.insets = new Insets(6, 80, 40, 80);
        add(btnExit, gbc);
    }

    /**
     * Panel dekorasi: menampilkan pola titik dan garis morse secara visual.
     */
    private JPanel createMorseIcon() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_CYAN);
                // Pola: . - . - (titik-garis berselang)
                int[][] shapes = {{10, 10}, {28, 28}, {64, 10}, {82, 28}};
                for (int[] s : shapes) {
                    if (s[1] == 10) {
                        // Titik
                        g2.fillOval(s[0], getHeight() / 2 - 5, 10, 10);
                    } else {
                        // Garis
                        g2.fillRoundRect(s[0], getHeight() / 2 - 5, s[1], 10, 8, 8);
                    }
                }
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(130, 30));
        return p;
    }

    private void openSettings() {
        SettingsDialog dialog = new SettingsDialog(mainFrame, mainFrame.getGameEngine());
        dialog.setVisible(true);
    }

    private void confirmExit() {
        ExitConfirmDialog dialog = new ExitConfirmDialog(mainFrame);
        dialog.setVisible(true);
    }

    // ==================================================================
    // Inner class: RoundedButton — tombol sudut bulat dengan efek hover
    // ==================================================================

    public static class RoundedButton extends JButton {

        private Color bgColor;
        private Color fgColor;
        private Color borderColor;
        private boolean hovered = false;

        public RoundedButton(String text, Color bg, Color fg) {
            super(text);
            this.bgColor     = bg;
            this.fgColor     = fg;
            this.borderColor = bg;

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setFont(new Font("Arial", Font.BOLD, 15));
            setForeground(fg);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 46));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setBorderColor(Color c) {
            this.borderColor = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Gambar background tombol
            Color paintBg = hovered
                    ? new Color(
                        Math.min(255, bgColor.getRed()   + 25),
                        Math.min(255, bgColor.getGreen() + 25),
                        Math.min(255, bgColor.getBlue()  + 25))
                    : bgColor;
            g2.setColor(paintBg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

            // Gambar border
            g2.setColor(hovered ? borderColor.brighter() : borderColor);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 24, 24);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
