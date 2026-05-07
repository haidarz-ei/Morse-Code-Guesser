package game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Engine utama game yang mengelola logika permainan:
 * soal acak, validasi jawaban, sistem score, dan pengaturan timer.
 */
public class GameEngine {

    // --- Pengaturan Difficulty ---
    public enum Difficulty {
        EASY(30),    // 30 detik per soal
        MEDIUM(20),  // 20 detik per soal
        HARD(10);    // 10 detik per soal

        private final int timerSeconds;

        Difficulty(int seconds) {
            this.timerSeconds = seconds;
        }

        public int getTimerSeconds() {
            return timerSeconds;
        }

        public String getLabel() {
            switch (this) {
                case EASY:   return "Mudah (30s)";
                case MEDIUM: return "Sedang (20s)";
                case HARD:   return "Sulit (10s)";
                default:     return "?";
            }
        }
    }

    // --- Konstanta ---
    public static final int SCORE_CORRECT  = 10;   // Poin per jawaban benar
    public static final int SCORE_WRONG    = -5;   // Penalti jawaban salah
    public static final int TOTAL_QUESTIONS = 15;  // Total soal per sesi

    // --- State game ---
    private int score;
    private int questionNumber;   // Soal ke-n (1-based)
    private char currentAnswer;   // Jawaban benar soal aktif
    private String currentMorse;  // Kode morse soal aktif
    private Difficulty difficulty;
    private boolean soundEnabled;

    // Daftar soal yang sudah diacak untuk sesi ini
    private List<Map.Entry<Character, String>> questionQueue;
    private final Random random = new Random();

    /**
     * Konstruktor dengan difficulty default MEDIUM.
     */
    public GameEngine() {
        this.difficulty   = Difficulty.MEDIUM;
        this.soundEnabled = true;
        resetGame();
    }

    /**
     * Reset semua state ke awal sesi baru.
     */
    public void resetGame() {
        score          = 0;
        questionNumber = 0;

        // Ambil semua entri morse, acak, lalu ambil sebanyak TOTAL_QUESTIONS
        List<Map.Entry<Character, String>> all = new ArrayList<>(MorseCode.getAllEntries());
        Collections.shuffle(all, random);
        questionQueue = all.subList(0, Math.min(TOTAL_QUESTIONS, all.size()));
    }

    /**
     * Maju ke soal berikutnya.
     * @return true jika masih ada soal, false jika game selesai
     */
    public boolean nextQuestion() {
        if (questionNumber >= questionQueue.size()) {
            return false; // Semua soal sudah habis
        }
        Map.Entry<Character, String> entry = questionQueue.get(questionNumber);
        currentAnswer = entry.getKey();
        currentMorse  = entry.getValue();
        questionNumber++;
        return true;
    }

    /**
     * Validasi jawaban yang dimasukkan player.
     * @param input Teks yang diketik player
     * @return true jika benar, false jika salah
     */
    public boolean checkAnswer(String input) {
        if (input == null || input.trim().isEmpty()) return false;
        char inputChar = Character.toUpperCase(input.trim().charAt(0));
        boolean correct = (inputChar == currentAnswer);
        if (correct) {
            score += SCORE_CORRECT;
        } else {
            score = Math.max(0, score + SCORE_WRONG); // Skor tidak negatif
        }
        return correct;
    }

    // --- Getters ---

    public int getScore()           { return score; }
    public int getQuestionNumber()  { return questionNumber; }
    public int getTotalQuestions()  { return Math.min(TOTAL_QUESTIONS, questionQueue.size()); }
    public char getCurrentAnswer()  { return currentAnswer; }
    public String getCurrentMorse() { return currentMorse; }
    public Difficulty getDifficulty(){ return difficulty; }
    public boolean isSoundEnabled() { return soundEnabled; }

    public int getTimerSeconds()    { return difficulty.getTimerSeconds(); }

    /** Apakah game sudah selesai (semua soal terjawab). */
    public boolean isGameOver()     { return questionNumber >= getTotalQuestions(); }

    /** Progress dalam persen (0-100). */
    public int getProgressPercent() {
        return (int) ((questionNumber / (double) getTotalQuestions()) * 100);
    }

    // --- Setters ---

    public void setDifficulty(Difficulty d)  { this.difficulty    = d; }
    public void setSoundEnabled(boolean s)   { this.soundEnabled   = s; }
}
