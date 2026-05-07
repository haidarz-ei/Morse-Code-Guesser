package ui;

import app.MainFrame;
import game.GameEngine;
import game.MorseCode;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;

/**
 * Popup Pengaturan — berisi pilihan level, toggle suara,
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

        // ---- Tabs ----
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(18, 18, 30));
        tabs.setForeground(MainMenuPanel.TEXT_WHITE);
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("Level & Suara", buildGeneralTab());
        tabs.addTab("Tutorial",      buildTutorialTab());
        tabs.addTab("Tentang",       buildAboutTab());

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
    // Tab 1: Level & Suara
    // ---------------------------------------------------------------

    private JPanel buildGeneralTab() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(18, 18, 30));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // ---- Pilih Level ----
        JLabel levelTitle = sectionLabel("Pilih Level");
        panel.add(levelTitle);
        panel.add(Box.createVerticalStrut(10));

        // Tiga tombol pilih level, disusun horizontal
        JPanel levelRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        levelRow.setBackground(new Color(18, 18, 30));
        levelRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        ButtonGroup levelGroup = new ButtonGroup();
        for (GameEngine.Level lv : GameEngine.Level.values()) {
            JToggleButton btn = buildLevelButton(lv, engine.getLevel() == lv);
            levelGroup.add(btn);
            btn.addActionListener(e -> engine.setLevel(lv));
            levelRow.add(btn);
        }
        panel.add(levelRow);
        panel.add(Box.createVerticalStrut(14));

        // Kotak deskripsi level
        JPanel descBox = new JPanel(new GridLayout(3, 1, 0, 4));
        descBox.setBackground(new Color(26, 26, 46));
        descBox.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 50, 80), 1),
                new EmptyBorder(10, 14, 10, 14)));
        descBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        String[][] rows = {
            {"LV 1 — Huruf  ", "Tebak 1 huruf/angka  |  Timer 15 detik"},
            {"LV 2 — Kata   ", "Tebak sebuah kata    |  Timer 30 detik"},
            {"LV 3 — Kalimat", "Tebak kalimat pendek |  Timer 50 detik"},
        };
        Color[] lvColors = {new Color(0, 200, 150), new Color(255, 170, 0), new Color(220, 60, 120)};
        for (int i = 0; i < rows.length; i++) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            row.setBackground(new Color(26, 26, 46));
            JLabel lbl1 = new JLabel(rows[i][0]);
            lbl1.setFont(new Font("Courier New", Font.BOLD, 12));
            lbl1.setForeground(lvColors[i]);
            JLabel lbl2 = new JLabel(rows[i][1]);
            lbl2.setFont(new Font("Arial", Font.PLAIN, 12));
            lbl2.setForeground(MainMenuPanel.TEXT_GRAY);
            row.add(lbl1);
            row.add(lbl2);
            descBox.add(row);
        }
        panel.add(descBox);
        panel.add(Box.createVerticalStrut(20));

        // ---- Toggle Suara ----
        JLabel soundTitle = sectionLabel("Suara Efek");
        panel.add(soundTitle);
        panel.add(Box.createVerticalStrut(8));

        JPanel soundRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        soundRow.setBackground(new Color(18, 18, 30));
        soundRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JToggleButton soundToggle = new JToggleButton(engine.isSoundEnabled() ? "ON" : "OFF");
        soundToggle.setSelected(engine.isSoundEnabled());
        styleToggle(soundToggle);
        soundToggle.addActionListener(e -> {
            boolean on = soundToggle.isSelected();
            engine.setSoundEnabled(on);
            soundToggle.setText(on ? "ON" : "OFF");
            soundToggle.setForeground(on ? new Color(50, 220, 120) : MainMenuPanel.TEXT_GRAY);
        });
        soundRow.add(soundToggle);
        panel.add(soundRow);

        // ---- Info skor ----
        panel.add(Box.createVerticalStrut(20));
        JTextArea scoreInfo = new JTextArea(
                "Benar  = +" + GameEngine.SCORE_CORRECT + " poin\n"
              + "Salah  = "  + GameEngine.SCORE_WRONG   + " poin\n"
              + "Total  = "  + GameEngine.TOTAL_QUESTIONS + " soal per sesi"
        );
        scoreInfo.setEditable(false);
        scoreInfo.setBackground(new Color(26, 26, 46));
        scoreInfo.setForeground(MainMenuPanel.TEXT_GRAY);
        scoreInfo.setFont(new Font("Courier New", Font.PLAIN, 13));
        scoreInfo.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 50, 80), 1),
                new EmptyBorder(8, 12, 8, 12)));
        scoreInfo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        panel.add(scoreInfo);

        return panel;
    }

    /** Buat toggle button untuk pemilihan level. */
    private JToggleButton buildLevelButton(GameEngine.Level lv, boolean selected) {
        JToggleButton btn = new JToggleButton(lv.getLabel());
        btn.setSelected(selected);
        btn.setBackground(selected ? levelColor(lv) : new Color(30, 30, 54));
        btn.setForeground(selected ? Color.BLACK : MainMenuPanel.TEXT_WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(levelColor(lv), 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 38));
        btn.addItemListener(e -> {
            boolean sel = btn.isSelected();
            btn.setBackground(sel ? levelColor(lv) : new Color(30, 30, 54));
            btn.setForeground(sel ? Color.BLACK : MainMenuPanel.TEXT_WHITE);
        });
        return btn;
    }

    private Color levelColor(GameEngine.Level lv) {
        switch (lv) {
            case LEVEL_1: return new Color(0, 200, 150);
            case LEVEL_2: return new Color(255, 170, 0);
            case LEVEL_3: return new Color(220, 60, 120);
            default:      return MainMenuPanel.ACCENT_CYAN;
        }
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
              + "  Level 1 — Huruf :\n"
              + "    Lihat kode morse, ketik 1 huruf/angka.\n\n"
              + "  Level 2 — Kata  :\n"
              + "    Lihat kode morse huruf per huruf (dipisah\n"
              + "    spasi), ketik kata yang terbentuk.\n\n"
              + "  Level 3 — Kalimat:\n"
              + "    Kata dipisah tanda  /  dalam morse.\n"
              + "    Ketik kalimat lengkap (spasi antar kata).\n\n"
              + "Tekan SUBMIT atau Enter untuk menjawab.\n\n"
              + "Selamat bermain!"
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

    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setForeground(MainMenuPanel.ACCENT_CYAN);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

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
