package game;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Database kode morse untuk huruf A-Z dan angka 0-9.
 * Menyediakan lookup dua arah serta encoder untuk kata dan kalimat.
 */
public class MorseCode {

    // Map karakter ke kode morse
    private static final Map<Character, String> CHAR_TO_MORSE = new HashMap<>();

    // Map kode morse ke karakter (reverse lookup)
    private static final Map<String, Character> MORSE_TO_CHAR = new HashMap<>();

    static {
        // Huruf A-Z
        CHAR_TO_MORSE.put('A', ".-");
        CHAR_TO_MORSE.put('B', "-...");
        CHAR_TO_MORSE.put('C', "-.-.");
        CHAR_TO_MORSE.put('D', "-..");
        CHAR_TO_MORSE.put('E', ".");
        CHAR_TO_MORSE.put('F', "..-.");
        CHAR_TO_MORSE.put('G', "--.");
        CHAR_TO_MORSE.put('H', "....");
        CHAR_TO_MORSE.put('I', "..");
        CHAR_TO_MORSE.put('J', ".---");
        CHAR_TO_MORSE.put('K', "-.-");
        CHAR_TO_MORSE.put('L', ".-..");
        CHAR_TO_MORSE.put('M', "--");
        CHAR_TO_MORSE.put('N', "-.");
        CHAR_TO_MORSE.put('O', "---");
        CHAR_TO_MORSE.put('P', ".--.");
        CHAR_TO_MORSE.put('Q', "--.-");
        CHAR_TO_MORSE.put('R', ".-.");
        CHAR_TO_MORSE.put('S', "...");
        CHAR_TO_MORSE.put('T', "-");
        CHAR_TO_MORSE.put('U', "..-");
        CHAR_TO_MORSE.put('V', "...-");
        CHAR_TO_MORSE.put('W', ".--");
        CHAR_TO_MORSE.put('X', "-..-");
        CHAR_TO_MORSE.put('Y', "-.--");
        CHAR_TO_MORSE.put('Z', "--..");

        // Angka 0-9
        CHAR_TO_MORSE.put('0', "-----");
        CHAR_TO_MORSE.put('1', ".----");
        CHAR_TO_MORSE.put('2', "..---");
        CHAR_TO_MORSE.put('3', "...--");
        CHAR_TO_MORSE.put('4', "....-");
        CHAR_TO_MORSE.put('5', ".....");
        CHAR_TO_MORSE.put('6', "-....");
        CHAR_TO_MORSE.put('7', "--...");
        CHAR_TO_MORSE.put('8', "---..");
        CHAR_TO_MORSE.put('9', "----.");

        // Buat reverse map otomatis
        for (Map.Entry<Character, String> entry : CHAR_TO_MORSE.entrySet()) {
            MORSE_TO_CHAR.put(entry.getValue(), entry.getKey());
        }
    }

    // ---------------------------------------------------------------
    // Lookup dasar
    // ---------------------------------------------------------------

    /**
     * Mendapatkan kode morse dari sebuah karakter.
     * @param c Karakter (A-Z, 0-9)
     * @return Kode morse, atau null jika tidak ditemukan
     */
    public static String getMorse(char c) {
        return CHAR_TO_MORSE.get(Character.toUpperCase(c));
    }

    /**
     * Mendapatkan karakter dari kode morse.
     * @param morse String kode morse
     * @return Karakter yang sesuai, atau null
     */
    public static Character getChar(String morse) {
        return MORSE_TO_CHAR.get(morse);
    }

    // ---------------------------------------------------------------
    // Encoder kata dan kalimat
    // ---------------------------------------------------------------

    /**
     * Encode satu kata menjadi kode morse.
     * Setiap huruf dipisahkan oleh satu spasi.
     * Contoh: "HI" → ".... .."
     *
     * @param word Kata yang akan di-encode (huruf A-Z saja)
     * @return String kode morse, atau null jika ada karakter tidak dikenal
     */
    public static String encodeWord(String word) {
        if (word == null || word.trim().isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (char c : word.toUpperCase().toCharArray()) {
            String morse = getMorse(c);
            if (morse == null) return null; // Karakter tidak dikenal
            if (sb.length() > 0) sb.append("  "); // 2 spasi antar huruf
            sb.append(morse);
        }
        return sb.toString();
    }

    /**
     * Encode kalimat (beberapa kata) menjadi kode morse.
     * Antar huruf dipisah 2 spasi, antar kata dipisah " / ".
     * Contoh: "HI TU" → ".... ..  /  - ..-"
     *
     * @param sentence Kalimat yang akan di-encode
     * @return String kode morse lengkap
     */
    public static String encodeSentence(String sentence) {
        if (sentence == null || sentence.trim().isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        String[] words = sentence.toUpperCase().trim().split("\\s+");
        for (int i = 0; i < words.length; i++) {
            if (i > 0) sb.append("  /  "); // Pemisah antar kata
            String encoded = encodeWord(words[i]);
            if (encoded == null) return null;
            sb.append(encoded);
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------
    // Koleksi data
    // ---------------------------------------------------------------

    /**
     * Semua entri karakter-morse.
     */
    public static List<Map.Entry<Character, String>> getAllEntries() {
        return new ArrayList<>(CHAR_TO_MORSE.entrySet());
    }

    /**
     * Semua karakter yang tersedia (A-Z, 0-9).
     */
    public static List<Character> getAllChars() {
        return new ArrayList<>(CHAR_TO_MORSE.keySet());
    }

    /**
     * Seluruh map karakter -> morse (untuk referensi/tutorial).
     */
    public static Map<Character, String> getFullMap() {
        return new HashMap<>(CHAR_TO_MORSE);
    }
}
