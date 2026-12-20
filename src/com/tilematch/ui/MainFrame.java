package tilematch.ui;

import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import tilematch.dao.GameHistoryDAO;
import tilematch.dao.PlayerDAO;
import tilematch.model.GameHistory;
import tilematch.model.Player;
import tilematch.util.SoundManager;

public class MainFrame extends JFrame {
    static final int DEFAULT_WIDTH = 1024;
    static final int DEFAULT_HEIGHT = 720;

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContainer = new JPanel(cardLayout);
    private JPanel bgPanel;

    // Penanda apakah sedang di layar bermain atau menu/auth
    private boolean isPlaying = false;

    // Akses database
    private final PlayerDAO playerDao = new PlayerDAO();
    private final GameHistoryDAO historyDao = new GameHistoryDAO();

    // Sesi pemain yang sedang login (null = belum login).
    // volatile karena ditulis dari thread login dan dibaca dari EDT.
    private volatile Player currentPlayer = null;

    private AuthPanel authPanel;
    private MenuPanel menuPanel;
    private GamePanel gamePanel;

    public MainFrame() {
        setTitle("Tile Match");
        setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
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
                    g.setColor(Theme.BG_FALLBACK);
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
        currentPlayer = null; // sesi dibersihkan saat logout / kembali ke layar login
        isPlaying = false;
        bgPanel.repaint();
        SoundManager.playBGM(-26.0f);
        cardLayout.show(mainContainer, "AUTH");
    }

    public void showMenuScreen(String playerName) {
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

    // --- Sesi Pemain ---
    public String getCurrentPlayer() {
        Player p = currentPlayer;
        return p != null ? p.getPlayerName() : "Tamu";
    }

    public int getCurrentPlayerId() {
        Player p = currentPlayer;
        return p != null ? p.getPlayerId() : -1;
    }

    public boolean isLoggedIn() {
        return currentPlayer != null;
    }

    // --- Logika Register & Login (sumber data: database) ---
    // Method ini blocking, jadi HARUS dipanggil dari background thread (lihat AuthPanel)
    public boolean registerUser(String rawName, String password) {
        String playerName = rawName.trim();
        try {
            if (playerDao.isUsernameTaken(playerName)) {
                return false;
            }
            return playerDao.registerPlayer(new Player(0, playerName, password));
        } catch (SQLException e) {
            System.err.println("Registrasi gagal: " + e.getMessage());
            return false;
        }
    }

    public Player loginPlayer(String rawName, String password) {
        try {
            Player player = playerDao.loginPlayer(rawName.trim(), password);
            if (player != null) {
                currentPlayer = player; // simpan id & nama pemain yang login
            }
            return player;
        } catch (SQLException e) {
            System.err.println("Login gagal: " + e.getMessage());
            return null;
        }
    }

    // --- Riwayat Permainan (sumber data: database) ---

    // Menyimpan hasil permainan untuk pemain yang sedang login, di thread terpisah.
    // Parameter playerName dipertahankan agar pemanggilan lama tetap valid;
    // yang dipakai tetap ID dari sesi login.
    public void addHistory(String playerName, String mode, int score, int timeUsedSec) {
        if (!isLoggedIn()) {
            return;
        }
        // Objek dibuat sekarang di EDT, jadi aman kalau pemain logout sebelum thread selesai
        final GameHistory history = new GameHistory(getCurrentPlayerId(), mode, score, timeUsedSec);

        Runnable task = () -> {
            try {
                historyDao.saveGameHistory(history);
            } catch (SQLException e) {
                System.err.println("Gagal menyimpan riwayat permainan: " + e.getMessage());
            }
        };
        new Thread(task, "save-history-thread").start();
    }

    // Mengambil riwayat pemain yang sedang login, format sesuai HistoryDialog:
    // { Mode, Skor, Waktu, Tanggal }. Blocking, panggil dari background thread (lihat MenuPanel).
    public List<String[]> getHistoryForCurrentPlayer() {
        List<String[]> rows = new ArrayList<>();
        if (!isLoggedIn()) {
            return rows;
        }
        try {
            for (GameHistory h : historyDao.getHistoryByPlayer(getCurrentPlayerId())) {
                rows.add(new String[] {
                    h.getDifficulty(),
                    String.valueOf(h.getScore()),
                    formatTime(h.getTimeUsed()),
                    formatDate(h)
                });
            }
        } catch (SQLException e) {
            System.err.println("Gagal mengambil riwayat permainan: " + e.getMessage());
        }
        return rows;
    }

    private String formatTime(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    private String formatDate(GameHistory h) {
        return h.getPlayedAt() != null
                ? h.getPlayedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "-";
    }
}