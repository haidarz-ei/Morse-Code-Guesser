package app;

import game.GameEngine;
import ui.MainMenuPanel;
import ui.GameplayPanel;

import javax.swing.*;
import java.awt.*;

/**
 * JFrame utama yang menampung semua panel menggunakan CardLayout.
 * Bertindak sebagai controller navigasi antar halaman.
 */
public class MainFrame extends JFrame {

    // Nama kartu untuk CardLayout
    public static final String CARD_MENU     = "MENU";
    public static final String CARD_GAMEPLAY = "GAMEPLAY";

    private CardLayout    cardLayout;
    private JPanel        cardPanel;

    private GameEngine    gameEngine;
    private MainMenuPanel mainMenuPanel;
    private GameplayPanel gameplayPanel;

    public MainFrame() {
        gameEngine = new GameEngine();
        initFrame();
        initPanels();
    }

    // ---------------------------------------------------------------
    // Inisialisasi JFrame
    // ---------------------------------------------------------------

    private void initFrame() {
        setTitle("Tebak Kode Morse");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 560);
        setMinimumSize(new Dimension(600, 480));
        setLocationRelativeTo(null);   // Tengah layar
        setResizable(false);
        setIconImage(createIcon());
    }

    /** Membuat ikon kustom: titik dan garis morse di atas background gelap. */
    private Image createIcon() {
        int size = 64;
        java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(size, size,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(18, 18, 30));
        g.fillRect(0, 0, size, size);
        g.setColor(new Color(0, 212, 255));
        g.fillOval(8, 22, 16, 16);        // titik
        g.fillRoundRect(32, 22, 24, 16, 8, 8); // garis
        g.dispose();
        return img;
    }

    // ---------------------------------------------------------------
    // Inisialisasi Panel
    // ---------------------------------------------------------------

    private void initPanels() {
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setBackground(new Color(18, 18, 30));

        mainMenuPanel = new MainMenuPanel(this);
        gameplayPanel = new GameplayPanel(this, gameEngine);

        cardPanel.add(mainMenuPanel, CARD_MENU);
        cardPanel.add(gameplayPanel, CARD_GAMEPLAY);

        add(cardPanel);
    }

    // ---------------------------------------------------------------
    // Navigasi
    // ---------------------------------------------------------------

    /** Tampilkan halaman menu utama. */
    public void showMenu() {
        cardLayout.show(cardPanel, CARD_MENU);
    }

    /** Reset game dan pindah ke halaman gameplay. */
    public void startGame() {
        gameEngine.resetGame();
        gameplayPanel.startNewGame();
        cardLayout.show(cardPanel, CARD_GAMEPLAY);
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------

    public GameEngine getGameEngine() { return gameEngine; }
}
