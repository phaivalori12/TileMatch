package tilematch;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContainer = new JPanel(cardLayout);
    private JPanel bgPanel;

    // Penanda apakah sedang di layar bermain atau menu/auth
    private boolean isPlaying = false;

    // Data akun pemain tersimpan di sini agar bisa diakses semua layar
    private Map<String, String> accounts = new HashMap<>();
    private Map<String, String> displayNames = new HashMap<>();
    private String currentPlayer = "Tamu";

    // Di bagian atribut MainFrame:
    private Map<String, java.util.List<String[]>> playerHistory = new HashMap<>();

    private AuthPanel authPanel;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;

    public MainFrame() {
        setTitle("Tile Match");
        setSize(1024, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        ImageIcon appIcon = new ImageIcon("assets/header_mainMenu.png");
        if (appIcon.getIconWidth() > 0) {
            setIconImage(appIcon.getImage());
        }

        bgPanel = new JPanel(new BorderLayout()) {
            private final Image bgMenu = new ImageIcon("assets/backgrounds/bg_menu.png").getImage();
            private final Image bgBoard = new ImageIcon("assets/backgrounds/bg_board.png").getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Pilih gambar berdasarkan status layar saat ini
                Image activeBg = isPlaying ? bgBoard : bgMenu;

                if (activeBg != null && activeBg.getWidth(null) > 0) {
                    g.drawImage(activeBg, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(242, 245, 235));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        // Inisialisasi masing-masing layar
        authPanel = new AuthPanel(this);
        menuPanel = new MenuPanel(this);
        gamePanel = new GamePanel(this);

        mainContainer.setOpaque(false);
        mainContainer.add(wrapCentered(authPanel), "AUTH");
        mainContainer.add(wrapCentered(menuPanel), "MENU");
        mainContainer.add(gamePanel, "GAME");

        bgPanel.add(mainContainer, BorderLayout.CENTER);
        add(bgPanel);

        // Layar pertama yang tampil saat aplikasi dibuka
        showAuthScreen();
    }

    private JPanel wrapCentered(JPanel panel) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(panel);
        return wrapper;
    }

    // --- Method Navigasi Antar Layar ---
    public void showAuthScreen() {
        isPlaying = false;
        bgPanel.repaint();
        SoundManager.playBGM(-26.0f);
        cardLayout.show(mainContainer, "AUTH");
    }

    public void showMenuScreen(String playerName) {
        this.currentPlayer = playerName;
        menuPanel.setPlayerName(playerName);
        isPlaying = false;
        bgPanel.repaint();
        SoundManager.playBGM(-26.0f);
        cardLayout.show(mainContainer, "MENU");
    }

    public void showGameScreen(String modeName) {
        gamePanel.setupDisplay(modeName);
        isPlaying = true;
        bgPanel.repaint(); // Gambar ulang background menjadi bg_board.png
        cardLayout.show(mainContainer, "GAME");
    }

    // --- Logika Register & Login ---
    public boolean registerUser(String rawName, String password) {
        String key = rawName.trim().toLowerCase();
        if (accounts.containsKey(key)) {
            return false;
        }
        accounts.put(key, password);
        displayNames.put(key, rawName.trim());
        return true;
    }

    public String loginUser(String rawName, String password) {
        String key = rawName.trim().toLowerCase();
        if (accounts.containsKey(key) && accounts.get(key).equals(password)) {
            return displayNames.get(key);
        }
        return null;
    }

    public String getCurrentPlayer() {
        return currentPlayer;
    }

    // Method untuk menambah histori baru (dipanggil saat permainan selesai nanti)
    public void addHistory(String playerName, String mode, int score, int timeUsedSec) {
        String key = playerName.trim().toLowerCase();
        String timeFormatted = String.format("%02d:%02d", timeUsedSec / 60, timeUsedSec % 60);
        String dateNow = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        playerHistory.computeIfAbsent(key, k -> new java.util.ArrayList<>())
                .add(0, new String[] { mode, String.valueOf(score), timeFormatted, dateNow });
    }

    // Method untuk mengambil histori pemain yang sedang login
    public java.util.List<String[]> getHistoryForCurrentPlayer() {
        String key = currentPlayer.trim().toLowerCase();
        return playerHistory.getOrDefault(key, new java.util.ArrayList<>());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}