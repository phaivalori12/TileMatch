package tilematch;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import javax.swing.*;
import javax.swing.border.*;

public class GamePanel extends JPanel {
    private static final Color CARD_SURFACE = new Color(252, 249, 242, 242);
    private static final Color CARD_BORDER = new Color(216, 206, 190);
    private static final Color BTN_CREAM = new Color(245, 240, 230);
    private static final Color BTN_YELLOW = new Color(252, 240, 198);
    private static final Color BTN_PINK = new Color(246, 214, 224);
    private static final Color BTN_GREEN = new Color(214, 235, 214);
    private static final Color BTN_PURPLE = new Color(226, 214, 242);
    private static final Color TEXT_DARK = new Color(68, 58, 52);
    private static final Color TEXT_MUTED = new Color(120, 110, 102);

    private static final int TILE_W = 60;
    private static final int TILE_H = 68;
    private static final int TILE_GAP = 6;

    private MainFrame frame;
    private GameLogic logic = new GameLogic();
    private HashMap<String, ImageIcon> flowerIcons = new HashMap<>();
    private HashMap<Integer, JButton> tileButtons = new HashMap<>();

    private JLabel lblModeTitle;
    private JLabel lblScore;
    private JLabel lblCombo;
    private JLabel lblPairs;
    private JLabel lblTimerText;
    private JProgressBar timerBar;

    private JButton btnHint;
    private JButton btnShuffle;
    private JButton btnRestart;
    private JButton btnPause;

    private JLayeredPane boardPane;
    private JLabel lblPauseOverlay;
    private JPanel particleOverlay;
    private ArrayList<Particle> particles = new ArrayList<>();
    private Timer particleTimer;

    private Timer gameTimer;
    private int timeLeftSeconds;
    private boolean isPaused = false;
    private boolean isGameOver = false;

    private int hintId1 = -1;
    private int hintId2 = -1;

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        loadFlowerIcons();

        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(16, 22, 20, 22));

        // 1. Bagian Atas: Header HUD + Bar Indikator Waktu di bawahnya
        add(buildHeaderSection(frame), BorderLayout.NORTH);

        // 2. Bagian Tengah: Alas Papan Taman Bunga + Papan Tile
        add(buildBoardArea(), BorderLayout.CENTER);

        // 3. Timer Countdown (berjalan setiap 1 detik di EDT)
        gameTimer = new Timer(1000, e -> onTimerTick());

        // 4. Timer Animasi Partikel Lembut (25 ms per frame)
        particleTimer = new Timer(25, e -> updateParticles());
    }

    private void loadFlowerIcons() {
        for (String flower : GameLogic.FLOWER_TYPES) {
            String path = "assets/tiles/tile_" + flower + ".png";
            ImageIcon raw = new ImageIcon(path);
            if (raw.getIconWidth() > 0) {
                flowerIcons.put(flower, scalePreservingRatio(raw, 48, 48));
            }
        }
    }

    private ImageIcon scalePreservingRatio(ImageIcon raw, int maxW, int maxH) {
        int w = raw.getIconWidth();
        int h = raw.getIconHeight();
        double ratio = Math.min((double) maxW / w, (double) maxH / h);
        int newW = Math.max(1, (int) Math.round(w * ratio));
        int newH = Math.max(1, (int) Math.round(h * ratio));
        return new ImageIcon(raw.getImage().getScaledInstance(newW, newH, Image.SCALE_SMOOTH));
    }

    // Dipanggil dari MenuPanel saat tombol "Mulai Bermain" ditekan
    public void setupDisplay(String modeName) {
        if (gameTimer.isRunning()) {
            gameTimer.stop();
        }

        isPaused = false;
        isGameOver = false;
        hintId1 = -1;
        hintId2 = -1;

        logic.initGame(modeName);
        timeLeftSeconds = logic.getTotalSeconds();

        lblModeTitle.setText(logic.getCurrentMode());
        btnPause.setText("Pause");
        btnHint.setEnabled(true);
        btnShuffle.setEnabled(true);

        updateHud();
        updateTimerUI();
        renderBoard();

        SoundManager.playBGM(-16.0f);
        gameTimer.start();
    }

    private void onTimerTick() {
        if (isPaused || isGameOver) {
            return;
        }
        timeLeftSeconds--;
        updateTimerUI();

        if (timeLeftSeconds <= 0) {
            gameTimer.stop();
            isGameOver = true;
            SoundManager.stopBGM();
            SoundManager.playSFX("sfx_lose.wav");
            CustomDialog.showMessage(
                this,
                "Waktu Habis!",
                "Yah, waktu bermain sudah habis.<br>Skor akhir kamu: <b>" + logic.getScore() + "</b>",
                false
            );
        }
    }

    private void updateTimerUI() {
        int mins = Math.max(0, timeLeftSeconds) / 60;
        int secs = Math.max(0, timeLeftSeconds) % 60;
        lblTimerText.setText(String.format("Waktu: %02d:%02d", mins, secs));

        int total = Math.max(1, logic.getTotalSeconds());
        int percent = (int) Math.round((timeLeftSeconds * 100.0) / total);
        timerBar.setValue(Math.max(0, Math.min(100, percent)));
        timerBar.repaint();
    }

    private void updateHud() {
        lblScore.setText("Skor: " + logic.getScore());
        lblCombo.setText("Combo: x" + logic.getCombo());
        lblPairs.setText("Pasangan: " + logic.getRemainingPairs());
        btnHint.setText("Hint (" + logic.getHintCount() + ")");
        btnShuffle.setText("Shuffle (" + logic.getShuffleCount() + ")");
        btnHint.setEnabled(logic.getHintCount() > 0 && !isPaused && !isGameOver);
        btnShuffle.setEnabled(logic.getShuffleCount() > 0 && !isPaused && !isGameOver);
    }

    private void renderBoard() {
        boardPane.removeAll();
        tileButtons.clear();

        if (isPaused) {
            lblPauseOverlay.setBounds(0, 0, Math.max(300, boardPane.getWidth()), Math.max(200, boardPane.getHeight()));
            boardPane.add(lblPauseOverlay, Integer.valueOf(10));
            boardPane.revalidate();
            boardPane.repaint();
            return;
        }

        if (particleOverlay != null) {
            particleOverlay.setBounds(0, 0, Math.max(300, boardPane.getWidth()), Math.max(200, boardPane.getHeight()));
            boardPane.add(particleOverlay, Integer.valueOf(50));
        }

        // Hitung batas baris & kolom untuk memposisikan papan tepat di tengah
        int maxRow = 0;
        int maxCol = 0;
        for (Tile t : logic.getTiles()) {
            if (t.getRow() > maxRow) maxRow = t.getRow();
            if (t.getCol() > maxCol) maxCol = t.getCol();
        }

        int gridW = (maxCol + 1) * (TILE_W + TILE_GAP) - TILE_GAP;
        int gridH = (maxRow + 1) * (TILE_H + TILE_GAP) - TILE_GAP;

        int paneW = boardPane.getWidth() > 0 ? boardPane.getWidth() : 900;
        int paneH = boardPane.getHeight() > 0 ? boardPane.getHeight() : 500;
        int startX = (paneW - gridW) / 2;
        int startY = (paneH - gridH) / 2 + 6;

        for (Tile tile : logic.getTiles()) {
            if (tile.isMatched()) {
                continue;
            }
            JButton btn = createTileButton(tile);
            int x = startX + tile.getCol() * (TILE_W + TILE_GAP) - tile.getLayer() * 4;
            int y = startY + tile.getRow() * (TILE_H + TILE_GAP) - tile.getLayer() * 5;
            btn.setBounds(x, y, TILE_W, TILE_H);

            tileButtons.put(tile.getId(), btn);
            boardPane.add(btn, Integer.valueOf(tile.getLayer()));
        }

        boardPane.revalidate();
        boardPane.repaint();
    }

    private void refreshTileStates() {
        for (Tile tile : logic.getTiles()) {
            JButton btn = tileButtons.get(tile.getId());
            if (btn == null) {
                continue;
            }
            if (tile.isMatched()) {
                boardPane.remove(btn);
                tileButtons.remove(tile.getId());
            } else {
                btn.setIcon(flowerIcons.get(tile.getFlowerType()));
                boolean accessible = logic.isTileAccessible(tile);
                btn.setCursor(new Cursor(accessible ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                btn.repaint();
            }
        }
        boardPane.revalidate();
        boardPane.repaint();
    }

    private JButton createTileButton(Tile tile) {
        JButton btn = new JButton(flowerIcons.get(tile.getFlowerType())) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int radius = 14;
                int shadow = 4;

                boolean accessible = logic.isTileAccessible(tile);
                boolean isHinted = (tile.getId() == hintId1 || tile.getId() == hintId2);

                Color cardBg;
                Color borderColor;
                Color shadowColor = new Color(188, 176, 158);

                if (tile.isSelected()) {
                    cardBg = new Color(255, 236, 242);
                    borderColor = new Color(217, 138, 156);
                } else if (isHinted) {
                    cardBg = new Color(255, 248, 212);
                    borderColor = new Color(224, 170, 55);
                } else if (!accessible) {
                    cardBg = new Color(230, 224, 214);
                    borderColor = new Color(196, 188, 174);
                } else if (getModel().isRollover()) {
                    cardBg = new Color(255, 255, 252);
                    borderColor = new Color(190, 178, 160);
                } else {
                    cardBg = new Color(252, 249, 242);
                    borderColor = new Color(210, 200, 184);
                }

                // Efek bayangan 2.5D di bawah tile
                g2.setColor(shadowColor);
                g2.fillRoundRect(0, shadow, w, h - shadow, radius, radius);

                // Badan tile utama
                int yOffset = (accessible && getModel().isPressed()) ? 2 : 0;
                g2.setColor(cardBg);
                g2.fillRoundRect(0, yOffset, w, h - shadow, radius, radius);

                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(tile.isSelected() || isHinted ? 2.2f : 1.3f));
                g2.drawRoundRect(0, yOffset, w - 1, h - shadow - 1, radius, radius);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(logic.isTileAccessible(tile) ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));

        btn.addActionListener(e -> handleTileClick(tile));
        return btn;
    }

    private void handleTileClick(Tile tile) {
        if (isPaused || isGameOver) {
            return;
        }

        hintId1 = -1;
        hintId2 = -1;

        String result = logic.selectTile(tile);
        if ("IGNORED".equals(result)) {
            return;
        }

        if ("MATCH".equals(result)) {
            SoundManager.playSFX("sfx_match.wav");
            spawnParticlesForMatchedTiles();
        } else if ("MISMATCH".equals(result)) {
            SoundManager.playSFX("sfx_mismatch.wav");
        } else {
            SoundManager.playSFX("sfx_click.wav");
        }

        updateHud();
        refreshTileStates();

        if (logic.isWin()) {
            gameTimer.stop();
            isGameOver = true;
            SoundManager.stopBGM();
            SoundManager.playSFX("sfx_win.wav");
            int timeUsed = logic.getTotalSeconds() - timeLeftSeconds;
                        frame.addHistory(frame.getCurrentPlayer(), logic.getCurrentMode(), logic.getScore(), timeUsed);
            CustomDialog.showMessage(
                this,
                "Selamat, Menang!",
                "Semua pasangan bunga berhasil dicocokkan!<br>Skor: <b>" + logic.getScore() + "</b> | Waktu: <b>" + timeUsed + " detik</b>",
                true
            );
            frame.showMenuScreen(frame.getCurrentPlayer());
            return;
        }

        if ("MATCH".equals(result) && logic.findValidPair() == null) {
            if (logic.getShuffleCount() > 0) {
                CustomDialog.showMessage(
                    this,
                    "Tidak Ada Langkah!",
                    "Tidak ada pasangan yang bisa diambil. Tekan tombol <b>Shuffle</b> untuk mengacak ulang papan.",
                    false
                );
            } else {
                gameTimer.stop();
                isGameOver = true;
                SoundManager.stopBGM();
                SoundManager.playSFX("sfx_lose.wav");
                CustomDialog.showMessage(
                    this,
                    "Permainan Buntu!",
                    "Tidak ada pasangan yang bisa diambil dan Shuffle sudah habis.<br>Skor akhir: <b>" + logic.getScore() + "</b>",
                    false
                );
            }
        }
    }

    private JPanel buildHeaderSection(MainFrame frame) {
        JPanel topWrapper = new JPanel();
        topWrapper.setOpaque(false);
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));

        // --- BARIS 1: HEADER UTAMA (Menu, Judul Mode, Stat Pills, Tombol Kontrol) ---
        JPanel hudCard = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.dispose();
            }
        };
        hudCard.setOpaque(false);
        hudCard.setBorder(new EmptyBorder(10, 14, 10, 14));

        // Kiri: Tombol Menu & Nama Mode
        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftGroup.setOpaque(false);

        JButton btnMenu = createButton("← Menu", BTN_CREAM, new Dimension(88, 34), 12);
        btnMenu.addActionListener(e -> {
            SoundManager.stopBGM();
            if (gameTimer != null && gameTimer.isRunning()) {
                gameTimer.stop();
            }
            frame.showMenuScreen(frame.getCurrentPlayer());
        });

        lblModeTitle = new JLabel("Garden Pavilion");
        lblModeTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblModeTitle.setForeground(TEXT_DARK);

        leftGroup.add(btnMenu);
        leftGroup.add(lblModeTitle);

        // Tengah: Skor, Combo, Sisa Pasangan
        JPanel statsGroup = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        statsGroup.setOpaque(false);

        lblScore = createStatPill("Skor: 0", BTN_YELLOW);
        lblCombo = createStatPill("Combo: x0", BTN_PINK);
        lblPairs = createStatPill("Pasangan: 24", BTN_GREEN);

        statsGroup.add(lblScore);
        statsGroup.add(lblCombo);
        statsGroup.add(lblPairs);

        // Kanan: Tombol Kontrol (Hint, Shuffle, Restart, Pause)
        JPanel controlGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controlGroup.setOpaque(false);

        btnHint = createButton("Hint (3)", BTN_YELLOW, new Dimension(84, 34), 12);
        btnShuffle = createButton("Shuffle (3)", BTN_PURPLE, new Dimension(96, 34), 12);
        btnRestart = createButton("Restart", BTN_GREEN, new Dimension(80, 34), 12);
        btnPause = createButton("Pause", BTN_PINK, new Dimension(76, 34), 12);

        btnHint.addActionListener(e -> onHintClicked());
        btnShuffle.addActionListener(e -> onShuffleClicked());
        btnRestart.addActionListener(e -> setupDisplay(logic.getCurrentMode()));
        btnPause.addActionListener(e -> onPauseClicked());

        controlGroup.add(btnHint);
        controlGroup.add(btnShuffle);
        controlGroup.add(btnRestart);
        controlGroup.add(btnPause);

        hudCard.add(leftGroup, BorderLayout.WEST);
        hudCard.add(statsGroup, BorderLayout.CENTER);
        hudCard.add(controlGroup, BorderLayout.EAST);

        // --- BARIS 2: INDIKATOR WAKTU DI BAWAH HEADER (Teks Waktu + Garis Panjang) ---
        JPanel timerRow = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(252, 249, 242, 220));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        timerRow.setOpaque(false);
        timerRow.setBorder(new EmptyBorder(6, 16, 6, 16));

        lblTimerText = new JLabel("Waktu: 04:00");
        lblTimerText.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTimerText.setForeground(TEXT_DARK);

        // Custom Progress Bar membulat panjang sebagai indikator waktu
        timerBar = new JProgressBar(0, 100) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int radius = h;

                // Track latar belakang bar
                g2.setColor(new Color(232, 225, 214));
                g2.fillRoundRect(0, 0, w, h, radius, radius);

                // Isi bar waktu (hijau sage pastel)
                int fillW = (int) (w * (getValue() / 100.0));
                if (fillW > 0) {
                    g2.setColor(new Color(146, 196, 148));
                    g2.fillRoundRect(0, 0, fillW, h, radius, radius);
                }
                g2.dispose();
            }
        };
        timerBar.setValue(100);
        timerBar.setPreferredSize(new Dimension(400, 10));
        timerBar.setBorderPainted(false);
        timerBar.setOpaque(false);

        timerRow.add(lblTimerText, BorderLayout.WEST);
        timerRow.add(timerBar, BorderLayout.CENTER);

        topWrapper.add(hudCard);
        topWrapper.add(Box.createVerticalStrut(8));
        topWrapper.add(timerRow);

        return topWrapper;
    }

    private void onHintClicked() {
        if (isPaused || isGameOver) {
            return;
        }
        Tile[] pair = logic.useHint();
        if (pair != null) {
            hintId1 = pair[0].getId();
            hintId2 = pair[1].getId();
            updateHud();
            refreshTileStates();
        } else {
            CustomDialog.showMessage(this, "Hint Tidak Tersedia", "Tidak ada pasangan yang bisa disorot saat ini.", false);
        }
    }

    private void onShuffleClicked() {
        if (isPaused || isGameOver) {
            return;
        }
        if (logic.useShuffle()) {
            hintId1 = -1;
            hintId2 = -1;
            updateHud();
            refreshTileStates();
        }
    }

    private void onPauseClicked() {
        if (isGameOver) {
            return;
        }
        isPaused = !isPaused;
        if (isPaused) {
            gameTimer.stop();
            btnPause.setText("Resume");
        } else {
            btnPause.setText("Pause");
            gameTimer.start();
        }
        updateHud();
        renderBoard();
    }

    private JPanel buildBoardArea() {
        JPanel boardArea = new JPanel(new BorderLayout());
        boardArea.setOpaque(false);

        boardPane = new JLayeredPane();
        boardPane.setOpaque(false);
        boardPane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (!logic.getTiles().isEmpty()) {
                    renderBoard();
                }
            }
        });

        lblPauseOverlay = new JLabel("Permainan Dijeda", SwingConstants.CENTER);
        lblPauseOverlay.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblPauseOverlay.setForeground(TEXT_MUTED);

        particleOverlay = new JPanel() {
            @Override
            public boolean contains(int x, int y) {
                return false; // Agar klik mouse tetap tembus ke tile di bawahnya
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (particles.isEmpty()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (Particle p : particles) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, p.life)));
                    g2.setColor(p.color);
                    g2.fillOval((int) p.x, (int) p.y, p.size, p.size);
                }
                g2.dispose();
            }
        };
        particleOverlay.setOpaque(false);

        boardArea.add(boardPane, BorderLayout.CENTER);
        return boardArea;
    }

    private void spawnParticlesForMatchedTiles() {
        Color[] palette = {
            new Color(246, 185, 205), // Soft pink
            new Color(250, 224, 150), // Butter yellow
            new Color(186, 220, 186), // Sage green
            new Color(220, 198, 240)  // Lavender
        };

        for (Tile tile : logic.getTiles()) {
            if (tile.isMatched() && tileButtons.containsKey(tile.getId())) {
                JButton btn = tileButtons.get(tile.getId());
                double cx = btn.getX() + btn.getWidth() / 2.0;
                double cy = btn.getY() + btn.getHeight() / 2.0;

                for (int i = 0; i < 7; i++) {
                    double angle = (Math.PI * 2 * i) / 7.0 + Math.random() * 0.4;
                    double speed = 1.6 + Math.random() * 1.8;
                    int size = 6 + (int) (Math.random() * 4);
                    Color color = palette[(int) (Math.random() * palette.length)];
                    particles.add(new Particle(cx, cy, Math.cos(angle) * speed, Math.sin(angle) * speed, size, color));
                }
            }
        }

        if (!particles.isEmpty() && !particleTimer.isRunning()) {
            particleTimer.start();
        }
    }

    private void updateParticles() {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x += p.vx;
            p.y += p.vy;
            p.life -= 0.08f;
            if (p.life <= 0f) {
                it.remove();
            }
        }
        if (particles.isEmpty()) {
            particleTimer.stop();
        }
        if (particleOverlay != null) {
            particleOverlay.repaint();
        }
    }

    private static class Particle {
        double x, y, vx, vy;
        int size;
        Color color;
        float life = 1.0f;

        Particle(double x, double y, double vx, double vy, int size, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.size = size;
            this.color = color;
        }
    }

    private JLabel createStatPill(String text, Color bg) {
        JLabel pill = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(bg.darker());
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setFont(new Font("SansSerif", Font.BOLD, 12));
        pill.setForeground(TEXT_DARK);
        pill.setOpaque(false);
        pill.setBorder(new EmptyBorder(7, 14, 7, 14));
        return pill;
    }

    private JButton createButton(String text, Color bg, Dimension size, int fontSize) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int radius = 16;
                int shadow = 3;

                Color fill = getModel().isRollover() ? bg.brighter() : bg;
                int yOffset = getModel().isPressed() ? 2 : 0;

                g2.setColor(bg.darker());
                g2.fillRoundRect(0, shadow, w, h - shadow, radius, radius);

                g2.setColor(fill);
                g2.fillRoundRect(0, yOffset, w, h - shadow, radius, radius);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(size);
        btn.setForeground(TEXT_DARK);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> SoundManager.playSFX("sfx_click.wav"));
        return btn;
    }
}
