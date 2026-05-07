package game;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * Database kode morse untuk huruf A-Z dan angka 0-9.
 * Menyediakan lookup dua arah: karakter -> morse dan morse -> karakter.
 */
public class MorseCode {

    // Map karakter ke kode morse
    private static final Map<Character, String> CHAR_TO_MORSE = new HashMap<>();

    // Map kode morse ke karakter (reverse lookup)
    private static final Map<String, Character> MORSE_TO_CHAR = new HashMap<>();

    // Inisialisasi database kode morse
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

    /**
     * Mendapatkan kode morse dari sebuah karakter.
     * @param c Karakter yang dicari (A-Z, 0-9)
     * @return String kode morse, atau null jika tidak ditemukan
     */
    public static String getMorse(char c) {
        return CHAR_TO_MORSE.get(Character.toUpperCase(c));
    }

    /**
     * Mendapatkan karakter dari kode morse.
     * @param morse String kode morse
     * @return Karakter yang sesuai, atau null jika tidak ditemukan
     */
    public static Character getChar(String morse) {
        return MORSE_TO_CHAR.get(morse);
    }

    /**
     * Mendapatkan semua entri kode morse sebagai list.
     * @return List berisi semua pasangan karakter-morse
     */
    public static List<Map.Entry<Character, String>> getAllEntries() {
        return new ArrayList<>(CHAR_TO_MORSE.entrySet());
    }

    /**
     * Mendapatkan semua karakter yang tersedia (A-Z, 0-9).
     * @return List karakter
     */
    public static List<Character> getAllChars() {
        return new ArrayList<>(CHAR_TO_MORSE.keySet());
    }

    /**
     * Mendapatkan seluruh map karakter ke morse (untuk referensi/tutorial).
     * @return Salinan map karakter -> morse
     */
    public static Map<Character, String> getFullMap() {
        return new HashMap<>(CHAR_TO_MORSE);
    }
}
