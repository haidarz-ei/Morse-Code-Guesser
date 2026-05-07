package ui;

import app.MainFrame;
import game.GameEngine;
import game.MorseCode;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;

/**
 * Popup Pengaturan — berisi toggle suara, pilihan difficulty,
 * tabel tutorial kode morse lengkap, dan info tentang game.
 */
public class SettingsDialog extends JDialog {

    private final MainFrame  mainFrame;
    private final GameEngine engine;

    public SettingsDialog(MainFrame frame, GameEngine eng) {
        super(frame, "Pengaturan", true);
        this.mainFrame = frame;
        this.engine    = eng;

        setSize(520, 560);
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
        JLabel title = new JLabel("PENGATURAN", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(MainMenuPanel.ACCENT_CYAN);
        header.add(title);

        // ---- Tabbed Pane ----
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(18, 18, 30));
        tabs.setForeground(MainMenuPanel.TEXT_WHITE);
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("Umum",    buildGeneralTab());
        tabs.addTab("Tutorial", buildTutorialTab());
        tabs.addTab("Tentang", buildAboutTab());

        // ---- Footer ----
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        footer.setBackground(new Color(26, 26, 46));
        MainMenuPanel.RoundedButton btnClose =
                new MainMenuPanel.RoundedButton("TUTUP", MainMenuPanel.ACCENT_CYAN, Color.BLACK);
        btnClose.setPreferredSize(new Dimension(160, 42));
        btnClose.addActionListener(e -> dispose());
        footer.add(btnClose);

        root.add(header, BorderLayout.NORTH);
        root.add(tabs,   BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    // ---------------------------------------------------------------
    // Tab 1: Umum
    // ---------------------------------------------------------------

    private JPanel buildGeneralTab() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 18, 30));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // --- Toggle Suara ---
        JPanel soundRow = buildRow("Suara Efek");
        JToggleButton soundToggle = new JToggleButton(engine.isSoundEnabled() ? "ON" : "OFF");
        soundToggle.setSelected(engine.isSoundEnabled());
        styleToggle(soundToggle);
        soundToggle.addActionListener(e -> {
            boolean on = soundToggle.isSelected();
            engine.setSoundEnabled(on);
            soundToggle.setText(on ? "ON" : "OFF");
            soundToggle.setForeground(on ? new Color(50, 220, 120) : MainMenuPanel.TEXT_GRAY);
        });
        soundRow.add(soundToggle, BorderLayout.EAST);
        panel.add(soundRow);
        panel.add(Box.createVerticalStrut(14));

        // --- Pilih Difficulty ---
        JPanel diffRow = buildRow("Tingkat Kesulitan");
        String[] opts = {
                GameEngine.Difficulty.EASY.getLabel(),
                GameEngine.Difficulty.MEDIUM.getLabel(),
                GameEngine.Difficulty.HARD.getLabel()
        };
        JComboBox<String> diffCombo = new JComboBox<>(opts);
        diffCombo.setBackground(new Color(30, 30, 54));
        diffCombo.setForeground(Color.WHITE);
        diffCombo.setFont(new Font("Arial", Font.PLAIN, 13));
        diffCombo.setSelectedIndex(engine.getDifficulty().ordinal());
        diffCombo.addActionListener(e ->
                engine.setDifficulty(GameEngine.Difficulty.values()[diffCombo.getSelectedIndex()]));
        diffRow.add(diffCombo, BorderLayout.EAST);
        panel.add(diffRow);
        panel.add(Box.createVerticalStrut(20));

        // --- Info aturan ---
        JTextArea infoArea = new JTextArea(
                "Mudah  : 30 detik per soal\n"
              + "Sedang : 20 detik per soal  (default)\n"
              + "Sulit  : 10 detik per soal\n\n"
              + "Benar  = +" + GameEngine.SCORE_CORRECT + " poin\n"
              + "Salah  = "  + GameEngine.SCORE_WRONG   + " poin\n"
              + "Total  = "  + GameEngine.TOTAL_QUESTIONS + " soal per sesi"
        );
        infoArea.setEditable(false);
        infoArea.setBackground(new Color(26, 26, 46));
        infoArea.setForeground(MainMenuPanel.TEXT_GRAY);
        infoArea.setFont(new Font("Courier New", Font.PLAIN, 13));
        infoArea.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 50, 80), 1),
                new EmptyBorder(10, 14, 10, 14)));
        panel.add(infoArea);

        return panel;
    }

    // ---------------------------------------------------------------
    // Tab 2: Tutorial — tabel kode morse A-Z, 0-9
    // ---------------------------------------------------------------

    private JPanel buildTutorialTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(18, 18, 30));

        JLabel hint = new JLabel("Daftar lengkap kode morse A-Z dan 0-9",
                SwingConstants.CENTER);
        hint.setFont(new Font("Arial", Font.BOLD, 13));
        hint.setForeground(MainMenuPanel.TEXT_GRAY);
        hint.setBorder(new EmptyBorder(12, 0, 8, 0));

        // Buat data tabel dari MorseCode database
        Map<Character, String> fullMap = new TreeMap<>(MorseCode.getFullMap());
        String[]   columns = {"Karakter", "Kode Morse"};
        Object[][] data    = new Object[fullMap.size()][2];
        int row = 0;
        for (Map.Entry<Character, String> e : fullMap.entrySet()) {
            data[row][0] = String.valueOf(e.getKey());
            data[row][1] = e.getValue();
            row++;
        }

        JTable table = new JTable(data, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table.setBackground(new Color(26, 26, 46));
        table.setForeground(MainMenuPanel.TEXT_WHITE);
        table.setGridColor(new Color(50, 50, 80));
        table.setFont(new Font("Courier New", Font.PLAIN, 14));
        table.getTableHeader().setBackground(new Color(30, 30, 54));
        table.getTableHeader().setForeground(MainMenuPanel.ACCENT_CYAN);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setRowHeight(26);
        table.setSelectionBackground(new Color(0, 100, 140));
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(26, 26, 46));
        scroll.setBorder(new EmptyBorder(0, 10, 10, 10));

        panel.add(hint,   BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ---------------------------------------------------------------
    // Tab 3: Tentang
    // ---------------------------------------------------------------

    private JPanel buildAboutTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(18, 18, 30));

        JTextArea about = new JTextArea(
                "TEBAK KODE MORSE  v1.0\n\n"
              + "Dibuat dengan: Java Swing\n"
              + "Bahasa       : Indonesia\n\n"
              + "Cara Bermain:\n"
              + "  1. Klik MAIN di menu utama.\n"
              + "  2. Baca kode morse yang ditampilkan.\n"
              + "  3. Ketik 1 huruf atau angka yang sesuai.\n"
              + "  4. Tekan SUBMIT atau Enter sebelum timer habis.\n"
              + "  5. Kumpulkan poin sebanyak mungkin!\n\n"
              + "Kode Morse adalah sistem komunikasi yang\n"
              + "menggunakan titik (.) dan garis (-) untuk\n"
              + "merepresentasikan huruf dan angka.\n\n"
              + "Selamat bermain dan terus belajar!"
        );
        about.setEditable(false);
        about.setBackground(new Color(26, 26, 46));
        about.setForeground(MainMenuPanel.TEXT_WHITE);
        about.setFont(new Font("Arial", Font.PLAIN, 13));
        about.setLineWrap(true);
        about.setWrapStyleWord(true);
        about.setBorder(new EmptyBorder(16, 20, 16, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill    = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.insets  = new Insets(16, 16, 16, 16);
        panel.add(about, gbc);
        return panel;
    }

    // ---------------------------------------------------------------
    // Helper
    // ---------------------------------------------------------------

    /** Baris label + komponen kontrol (BorderLayout). */
    private JPanel buildRow(String labelText) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(new Color(18, 18, 30));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Arial", Font.PLAIN, 14));
        lbl.setForeground(MainMenuPanel.TEXT_WHITE);
        row.add(lbl, BorderLayout.WEST);
        return row;
    }

    /** Styling JToggleButton ON/OFF. */
    private void styleToggle(JToggleButton btn) {
        btn.setBackground(new Color(30, 30, 54));
        btn.setForeground(btn.isSelected() ? new Color(50, 220, 120) : MainMenuPanel.TEXT_GRAY);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 100), 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(70, 32));
    }
}
