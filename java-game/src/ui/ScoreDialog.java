package ui;

import app.MainFrame;
import game.GameEngine;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Popup Score — muncul setelah semua soal selesai.
 * Menampilkan skor akhir, grade bintang, tombol Main Lagi dan Kembali ke Menu.
 */
public class ScoreDialog extends JDialog {

    private final MainFrame mainFrame;
    private final int       finalScore;
    private final int       totalQuestions;

    public ScoreDialog(MainFrame frame, int score, int total) {
        super(frame, "Game Selesai!", true);
        this.mainFrame      = frame;
        this.finalScore     = score;
        this.totalQuestions = total;

        setSize(420, 350);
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
        JLabel title = new JLabel("HASIL AKHIR", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(MainMenuPanel.ACCENT_CYAN);
        header.add(title);

        // ---- Body ----
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(new Color(18, 18, 30));
        body.setBorder(new EmptyBorder(20, 30, 16, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;

        // Grade bintang
        JLabel gradeLabel = new JLabel(computeGrade(), SwingConstants.CENTER);
        gradeLabel.setFont(new Font("Arial", Font.BOLD, 38));
        gradeLabel.setForeground(new Color(255, 200, 50));
        gbc.gridy  = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        body.add(gradeLabel, gbc);

        // Angka skor besar
        JLabel scoreLabel = new JLabel("SKOR: " + finalScore, SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 34));
        scoreLabel.setForeground(new Color(50, 220, 120));
        gbc.gridy  = 1;
        gbc.insets = new Insets(0, 0, 6, 0);
        body.add(scoreLabel, gbc);

        // Deskripsi motivasi
        JLabel descLabel = new JLabel(gradeDescription(), SwingConstants.CENTER);
        descLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        descLabel.setForeground(MainMenuPanel.TEXT_GRAY);
        gbc.gridy  = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        body.add(descLabel, gbc);

        // ---- Footer: tombol ----
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 14));
        footer.setBackground(new Color(26, 26, 46));

        MainMenuPanel.RoundedButton btnAgain =
                new MainMenuPanel.RoundedButton("MAIN LAGI", MainMenuPanel.ACCENT_CYAN, Color.BLACK);
        btnAgain.setPreferredSize(new Dimension(150, 42));
        btnAgain.addActionListener(e -> {
            dispose();
            mainFrame.startGame();
        });

        MainMenuPanel.RoundedButton btnMenu =
                new MainMenuPanel.RoundedButton("MENU", new Color(30, 30, 54),
                        MainMenuPanel.TEXT_WHITE);
        btnMenu.setBorderColor(MainMenuPanel.ACCENT_CYAN);
        btnMenu.setPreferredSize(new Dimension(120, 42));
        btnMenu.addActionListener(e -> {
            dispose();
            mainFrame.showMenu();
        });

        footer.add(btnAgain);
        footer.add(btnMenu);

        root.add(header, BorderLayout.NORTH);
        root.add(body,   BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    /** Hitung grade bintang berdasarkan persentase skor. */
    private String computeGrade() {
        double pct = percentage();
        if (pct >= 0.9) return "★ ★ ★";
        if (pct >= 0.7) return "★ ★ ☆";
        if (pct >= 0.5) return "★ ☆ ☆";
        return "☆ ☆ ☆";
    }

    /** Pesan motivasi sesuai performa. */
    private String gradeDescription() {
        double pct = percentage();
        if (pct >= 0.9) return "Luar biasa! Kamu ahli kode morse!";
        if (pct >= 0.7) return "Bagus! Terus berlatih!";
        if (pct >= 0.5) return "Cukup baik. Masih bisa ditingkatkan!";
        return "Jangan menyerah, coba lagi!";
    }

    /** Hitung persentase skor dari skor maksimum. */
    private double percentage() {
        int maxScore = totalQuestions * GameEngine.SCORE_CORRECT;
        return (maxScore > 0) ? (finalScore / (double) maxScore) : 0;
    }
}
