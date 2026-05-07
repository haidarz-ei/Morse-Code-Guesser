package ui;

import app.MainFrame;
import game.GameEngine;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Panel Halaman Gameplay.
 * Menampilkan kode morse, input jawaban, score, timer, dan progress soal.
 */
public class GameplayPanel extends JPanel {

    private final MainFrame  mainFrame;
    private final GameEngine engine;

    // ---- Komponen UI ----
    private JLabel       morseLabel;       // Tampilan kode morse besar
    private JLabel       scoreLabel;       // Tampilan skor
    private JLabel       timerLabel;       // Hitungan mundur
    private JLabel       questionLabel;    // Soal ke-n dari total
    private JLabel       feedbackLabel;    // Umpan balik benar/salah
    private JTextField   inputField;       // Input jawaban
    private JButton      submitButton;     // Tombol submit
    private JProgressBar progressBar;      // Progress timer (horizontal)
    private JProgressBar questionProgress; // Progress soal

    // Timer Swing untuk countdown
    private Timer countdownTimer;
    private int   secondsLeft;

    // Mencegah submit ganda dalam satu soal
    private boolean answered = false;

    public GameplayPanel(MainFrame frame, GameEngine eng) {
        this.mainFrame = frame;
        this.engine    = eng;
        setBackground(MainMenuPanel.BG_COLOR);
        setLayout(new BorderLayout());
        buildUI();
    }

    // ---------------------------------------------------------------
    // Build UI
    // ---------------------------------------------------------------

    private void buildUI() {
        add(buildTopBar(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
    }

    /** Bar atas: label soal, judul, skor, timer */
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(22, 22, 40));
        bar.setBorder(new EmptyBorder(12, 20, 12, 20));

        questionLabel = new JLabel("Soal 0 / 0");
        questionLabel.setFont(new Font("Arial", Font.BOLD, 13));
        questionLabel.setForeground(MainMenuPanel.TEXT_GRAY);

        JLabel titleLabel = new JLabel("TEBAK KODE MORSE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(MainMenuPanel.ACCENT_CYAN);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightPanel.setOpaque(false);

        scoreLabel = new JLabel("Skor: 0");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        scoreLabel.setForeground(new Color(50, 220, 120));

        timerLabel = new JLabel("00");
        timerLabel.setFont(new Font("Courier New", Font.BOLD, 18));
        timerLabel.setForeground(MainMenuPanel.ACCENT_CYAN);

        rightPanel.add(scoreLabel);
        rightPanel.add(timerLabel);

        bar.add(questionLabel, BorderLayout.WEST);
        bar.add(titleLabel,    BorderLayout.CENTER);
        bar.add(rightPanel,    BorderLayout.EAST);
        return bar;
    }

    /** Area tengah: timer bar, kode morse, feedback, input, submit */
    private JPanel buildCenter() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(MainMenuPanel.BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill  = GridBagConstraints.HORIZONTAL;

        // --- Timer bar (progress waktu) ---
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(100);
        progressBar.setStringPainted(false);
        progressBar.setForeground(MainMenuPanel.ACCENT_CYAN);
        progressBar.setBackground(new Color(40, 40, 60));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(500, 10));
        gbc.gridy  = 0;
        gbc.insets = new Insets(18, 50, 2, 50);
        center.add(progressBar, gbc);

        // --- Progress soal ---
        questionProgress = new JProgressBar(0, 100);
        questionProgress.setValue(0);
        questionProgress.setStringPainted(false);
        questionProgress.setForeground(new Color(138, 43, 226));
        questionProgress.setBackground(new Color(40, 40, 60));
        questionProgress.setBorderPainted(false);
        questionProgress.setPreferredSize(new Dimension(500, 4));
        gbc.gridy  = 1;
        gbc.insets = new Insets(0, 50, 18, 50);
        center.add(questionProgress, gbc);

        // --- Kotak kode morse ---
        JPanel morseBox = buildMorseBox();
        gbc.gridy  = 2;
        gbc.insets = new Insets(0, 50, 14, 50);
        center.add(morseBox, gbc);

        // --- Label feedback benar/salah ---
        feedbackLabel = new JLabel(" ", SwingConstants.CENTER);
        feedbackLabel.setFont(new Font("Arial", Font.BOLD, 15));
        feedbackLabel.setForeground(new Color(50, 220, 120));
        gbc.gridy  = 3;
        gbc.insets = new Insets(0, 50, 8, 50);
        center.add(feedbackLabel, gbc);

        // --- Input jawaban ---
        inputField = new JTextField();
        inputField.setFont(new Font("Arial", Font.BOLD, 22));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        inputField.setBackground(new Color(30, 30, 54));
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(MainMenuPanel.ACCENT_CYAN);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 100), 2),
                new EmptyBorder(10, 20, 10, 20)));
        inputField.setPreferredSize(new Dimension(200, 52));
        // Batasi input satu karakter dan dukung Enter untuk submit
        inputField.addKeyListener(new KeyAdapter() {
            @Override public void keyTyped(KeyEvent e) {
                if (inputField.getText().length() >= 1) e.consume();
            }
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) submitAnswer();
            }
        });
        gbc.gridy  = 4;
        gbc.insets = new Insets(0, 120, 10, 120);
        center.add(inputField, gbc);

        // --- Tombol Submit ---
        submitButton = new MainMenuPanel.RoundedButton("SUBMIT", MainMenuPanel.ACCENT_CYAN, Color.BLACK);
        submitButton.addActionListener(e -> submitAnswer());
        gbc.gridy  = 5;
        gbc.insets = new Insets(0, 120, 18, 120);
        center.add(submitButton, gbc);

        return center;
    }

    /** Kotak tampilan kode morse dengan border rounded. */
    private JPanel buildMorseBox() {
        JPanel box = new JPanel(new BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(26, 26, 46));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(0, 140, 180));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setBorder(new EmptyBorder(18, 30, 18, 30));

        JLabel morseTitle = new JLabel("KODE MORSE:", SwingConstants.CENTER);
        morseTitle.setFont(new Font("Arial", Font.PLAIN, 11));
        morseTitle.setForeground(MainMenuPanel.TEXT_GRAY);
        box.add(morseTitle, BorderLayout.NORTH);

        morseLabel = new JLabel("", SwingConstants.CENTER);
        morseLabel.setFont(new Font("Courier New", Font.BOLD, 52));
        morseLabel.setForeground(MainMenuPanel.ACCENT_CYAN);
        box.add(morseLabel, BorderLayout.CENTER);

        return box;
    }

    /** Bar bawah: tombol kembali ke menu */
    private JPanel buildBottomBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
        bar.setBackground(new Color(22, 22, 40));

        MainMenuPanel.RoundedButton btnMenu =
                new MainMenuPanel.RoundedButton("< MENU", new Color(30, 30, 54),
                        MainMenuPanel.TEXT_WHITE);
        btnMenu.setPreferredSize(new Dimension(110, 36));
        btnMenu.addActionListener(e -> confirmBackToMenu());
        bar.add(btnMenu);

        return bar;
    }

    // ---------------------------------------------------------------
    // Logika Game
    // ---------------------------------------------------------------

    /** Dipanggil dari MainFrame untuk memulai sesi baru. */
    public void startNewGame() {
        stopTimer();
        answered = false;
        updateScore();
        showNextQuestion();
    }

    /** Tampilkan soal berikutnya atau akhiri game. */
    private void showNextQuestion() {
        answered = false;
        inputField.setEnabled(true);
        inputField.setText("");
        inputField.requestFocusInWindow();
        feedbackLabel.setText(" ");
        submitButton.setEnabled(true);
        progressBar.setForeground(MainMenuPanel.ACCENT_CYAN);

        boolean hasNext = engine.nextQuestion();
        if (!hasNext) {
            endGame();
            return;
        }

        // Update label soal dan progress
        morseLabel.setText(engine.getCurrentMorse());
        questionLabel.setText("Soal " + engine.getQuestionNumber()
                + " / " + engine.getTotalQuestions());
        int qPct = (int) (((engine.getQuestionNumber() - 1)
                / (double) engine.getTotalQuestions()) * 100);
        questionProgress.setValue(qPct);

        // Animasi fade-in pada kode morse
        animateMorseEntry();
        startTimer();
    }

    /** Efek fade-in sederhana pada label morse saat soal baru muncul. */
    private void animateMorseEntry() {
        morseLabel.setForeground(new Color(0, 212, 255, 40));
        Timer fade = new Timer(25, null);
        final int[] alpha = {40};
        fade.addActionListener(e -> {
            alpha[0] = Math.min(255, alpha[0] + 30);
            morseLabel.setForeground(new Color(0, 212, 255, alpha[0]));
            if (alpha[0] >= 255) fade.stop();
        });
        fade.start();
    }

    /** Mulai countdown timer. */
    private void startTimer() {
        stopTimer();
        secondsLeft = engine.getTimerSeconds();
        progressBar.setMaximum(secondsLeft);
        progressBar.setValue(secondsLeft);
        updateTimerDisplay();

        countdownTimer = new Timer(1000, e -> {
            secondsLeft--;
            updateTimerDisplay();
            progressBar.setValue(Math.max(0, secondsLeft));
            if (secondsLeft <= 5) {
                timerLabel.setForeground(new Color(220, 80, 80));
                progressBar.setForeground(new Color(220, 80, 80));
            }
            if (secondsLeft <= 0) {
                stopTimer();
                handleTimeout();
            }
        });
        countdownTimer.start();
    }

    /** Hentikan timer. */
    private void stopTimer() {
        if (countdownTimer != null && countdownTimer.isRunning()) {
            countdownTimer.stop();
        }
    }

    /** Refresh tampilan timer. */
    private void updateTimerDisplay() {
        timerLabel.setText(String.format("%02d", secondsLeft));
        if (secondsLeft > 5) {
            timerLabel.setForeground(MainMenuPanel.ACCENT_CYAN);
            progressBar.setForeground(MainMenuPanel.ACCENT_CYAN);
        }
    }

    /** Dipanggil saat waktu habis tanpa jawaban. */
    private void handleTimeout() {
        if (answered) return;
        answered = true;
        inputField.setEnabled(false);
        submitButton.setEnabled(false);
        showFeedback(false, "Waktu Habis! Jawaban: " + engine.getCurrentAnswer());
        Timer delay = new Timer(1500, e -> showNextQuestion());
        delay.setRepeats(false);
        delay.start();
    }

    /** Proses jawaban yang dikirim player. */
    private void submitAnswer() {
        if (answered) return;
        String input = inputField.getText().trim();
        if (input.isEmpty()) {
            shakeComponent(inputField);
            return;
        }
        answered = true;
        stopTimer();
        inputField.setEnabled(false);
        submitButton.setEnabled(false);

        boolean correct = engine.checkAnswer(input);
        updateScore();

        if (correct) {
            showFeedback(true, "BENAR! +" + GameEngine.SCORE_CORRECT + " poin");
        } else {
            showFeedback(false, "Salah! Jawaban: " + engine.getCurrentAnswer()
                    + "  (" + GameEngine.SCORE_WRONG + " poin)");
        }

        Timer delay = new Timer(1400, e -> showNextQuestion());
        delay.setRepeats(false);
        delay.start();
    }

    /** Tampilkan pesan feedback benar/salah dengan warna. */
    private void showFeedback(boolean correct, String message) {
        feedbackLabel.setText(message);
        feedbackLabel.setForeground(correct
                ? new Color(50, 220, 120)
                : new Color(220, 80, 80));
    }

    /** Efek getaran pada komponen saat input kosong. */
    private void shakeComponent(JComponent comp) {
        final int origX   = comp.getLocation().x;
        final int[] tick  = {0};
        Timer shake = new Timer(28, null);
        shake.addActionListener(e -> {
            tick[0]++;
            int off = (tick[0] % 2 == 0) ? 6 : -6;
            comp.setLocation(origX + off, comp.getLocation().y);
            if (tick[0] >= 8) {
                shake.stop();
                comp.setLocation(origX, comp.getLocation().y);
            }
        });
        shake.start();
    }

    /** Refresh tampilan skor. */
    private void updateScore() {
        scoreLabel.setText("Skor: " + engine.getScore());
    }

    /** Akhiri game dan tampilkan popup ScoreDialog. */
    private void endGame() {
        stopTimer();
        questionProgress.setValue(100);
        ScoreDialog dialog = new ScoreDialog(mainFrame, engine.getScore(),
                engine.getTotalQuestions());
        dialog.setVisible(true);
    }

    /** Konfirmasi sebelum kembali ke menu (game aktif). */
    private void confirmBackToMenu() {
        stopTimer();
        int result = JOptionPane.showConfirmDialog(
                mainFrame,
                "Kembali ke menu? Progress game akan hilang.",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            mainFrame.showMenu();
        } else {
            if (!answered) startTimer();
        }
    }
}
