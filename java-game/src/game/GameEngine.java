package game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Engine utama game yang mengelola logika permainan.
 *
 * Sistem Level:
 *   Level 1 — Huruf  : 1 karakter acak (A-Z, 0-9)
 *   Level 2 — Kata   : 1 kata acak (3–5 huruf)
 *   Level 3 — Kalimat: kalimat pendek (2–3 kata)
 */
public class GameEngine {

    // ---------------------------------------------------------------
    // Enum Level
    // ---------------------------------------------------------------

    public enum Level {
        LEVEL_1(1, "Level 1 — Huruf",   "Tebak 1 huruf atau angka",  15),
        LEVEL_2(2, "Level 2 — Kata",    "Tebak sebuah kata",          30),
        LEVEL_3(3, "Level 3 — Kalimat", "Tebak kalimat pendek",       50);

        private final int    number;
        private final String label;
        private final String description;
        private final int    timerSeconds;

        Level(int number, String label, String desc, int seconds) {
            this.number       = number;
            this.label        = label;
            this.description  = desc;
            this.timerSeconds = seconds;
        }

        public int    getNumber()      { return number; }
        public String getLabel()       { return label; }
        public String getDescription() { return description; }
        public int    getTimerSeconds(){ return timerSeconds; }
    }

    // ---------------------------------------------------------------
    // Daftar kata untuk Level 2
    // ---------------------------------------------------------------

    private static final List<String> WORD_LIST = Arrays.asList(
        "HALO", "KODE", "JAVA", "MAIN", "DATA",
        "GAME", "BACA", "TULIS", "RADIO", "SINYAL",
        "BENAR", "SALAH", "MUDAH", "SULIT", "HURUF",
        "ANGKA", "BIRU", "MERAH", "PUTIH", "HITAM",
        "BUMI", "LAUT", "UDARA", "ANGIN", "CAHAYA",
        "MORSE", "KUNCI", "PINTU", "RUMAH", "MEJA",
        "KERJA", "BUKU", "WAKTU", "DUNIA", "ALAM"
    );

    // ---------------------------------------------------------------
    // Daftar kalimat untuk Level 3
    // ---------------------------------------------------------------

    private static final List<String> SENTENCE_LIST = Arrays.asList(
        "HALO DUNIA",
        "KODE MORSE",
        "MAIN GAME",
        "BELAJAR KODE",
        "DATA BARU",
        "BACA SINYAL",
        "HURUF BESAR",
        "ANGKA SATU",
        "JAVA MAIN",
        "DUNIA BARU",
        "KUNCI PINTU",
        "ANGIN SEGAR",
        "CAHAYA BIRU",
        "WAKTU LUANG",
        "BUKU BARU"
    );

    // ---------------------------------------------------------------
    // Konstanta
    // ---------------------------------------------------------------

    public static final int SCORE_CORRECT   = 10;
    public static final int SCORE_WRONG     = -5;
    public static final int TOTAL_QUESTIONS = 10;

    // ---------------------------------------------------------------
    // State game
    // ---------------------------------------------------------------

    private int    score;
    private int    questionNumber;
    private String currentAnswer;   // Jawaban benar (uppercase)
    private String currentMorse;    // Kode morse soal aktif
    private Level  level;
    private boolean soundEnabled;

    // Antrian soal sesi ini
    private List<String[]> questionQueue; // [answer, morse]

    private final Random random = new Random();

    // ---------------------------------------------------------------
    // Konstruktor
    // ---------------------------------------------------------------

    public GameEngine() {
        this.level        = Level.LEVEL_1;
        this.soundEnabled = true;
        resetGame();
    }

    // ---------------------------------------------------------------
    // Kontrol Game
    // ---------------------------------------------------------------

    /**
     * Reset semua state dan buat antrian soal baru sesuai level.
     */
    public void resetGame() {
        score          = 0;
        questionNumber = 0;
        questionQueue  = buildQueue();
    }

    /**
     * Buat daftar soal acak sesuai level aktif.
     */
    private List<String[]> buildQueue() {
        List<String[]> queue = new ArrayList<>();

        switch (level) {
            case LEVEL_1: {
                // Kumpulkan semua karakter, acak, ambil TOTAL_QUESTIONS buah
                List<Map.Entry<Character, String>> all = new ArrayList<>(MorseCode.getAllEntries());
                Collections.shuffle(all, random);
                for (int i = 0; i < Math.min(TOTAL_QUESTIONS, all.size()); i++) {
                    char   c     = all.get(i).getKey();
                    String morse = all.get(i).getValue();
                    queue.add(new String[]{ String.valueOf(c), morse });
                }
                break;
            }
            case LEVEL_2: {
                List<String> words = new ArrayList<>(WORD_LIST);
                Collections.shuffle(words, random);
                for (int i = 0; i < Math.min(TOTAL_QUESTIONS, words.size()); i++) {
                    String word  = words.get(i);
                    String morse = MorseCode.encodeWord(word);
                    if (morse != null) queue.add(new String[]{ word, morse });
                }
                break;
            }
            case LEVEL_3: {
                List<String> sentences = new ArrayList<>(SENTENCE_LIST);
                Collections.shuffle(sentences, random);
                for (int i = 0; i < Math.min(TOTAL_QUESTIONS, sentences.size()); i++) {
                    String sent  = sentences.get(i);
                    String morse = MorseCode.encodeSentence(sent);
                    if (morse != null) queue.add(new String[]{ sent, morse });
                }
                break;
            }
        }
        return queue;
    }

    /**
     * Maju ke soal berikutnya.
     * @return true jika masih ada soal, false jika sudah habis
     */
    public boolean nextQuestion() {
        if (questionNumber >= questionQueue.size()) return false;
        String[] entry  = questionQueue.get(questionNumber);
        currentAnswer   = entry[0];
        currentMorse    = entry[1];
        questionNumber++;
        return true;
    }

    /**
     * Validasi jawaban player.
     * @param input Teks yang diketik player
     * @return true jika benar
     */
    public boolean checkAnswer(String input) {
        if (input == null || input.trim().isEmpty()) return false;
        boolean correct = input.trim().toUpperCase().equals(currentAnswer.toUpperCase());
        if (correct) {
            score += SCORE_CORRECT;
        } else {
            score = Math.max(0, score + SCORE_WRONG);
        }
        return correct;
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------

    public int     getScore()           { return score; }
    public int     getQuestionNumber()  { return questionNumber; }
    public int     getTotalQuestions()  { return Math.min(TOTAL_QUESTIONS, questionQueue.size()); }
    public String  getCurrentAnswer()   { return currentAnswer; }
    public String  getCurrentMorse()    { return currentMorse; }
    public Level   getLevel()           { return level; }
    public boolean isSoundEnabled()     { return soundEnabled; }
    public int     getTimerSeconds()    { return level.getTimerSeconds(); }
    public boolean isGameOver()         { return questionNumber >= getTotalQuestions(); }

    /**
     * Petunjuk tipe input untuk player (ditampilkan di UI).
     */
    public String getInputHint() {
        switch (level) {
            case LEVEL_1: return "Ketik 1 huruf atau angka";
            case LEVEL_2: return "Ketik sebuah kata";
            case LEVEL_3: return "Ketik kalimat (pisah kata dengan spasi)";
            default:      return "";
        }
    }

    // ---------------------------------------------------------------
    // Setters
    // ---------------------------------------------------------------

    public void setLevel(Level l) {
        this.level = l;
    }

    public void setSoundEnabled(boolean s) {
        this.soundEnabled = s;
    }
}
