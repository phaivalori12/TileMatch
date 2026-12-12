package com.tilematch.ui;

import com.tilematch.assets.AssetManager;
import com.tilematch.model.AbstractTile;
import com.tilematch.model.GameEngine;
import com.tilematch.model.GameEventListener;
import com.tilematch.model.GameState;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Layar utama permainan: memuat HUD atas, papan 2.5D, bar status bawah,
 * serta overlay Pause / Win / Game Over.
 */
public class GameScreenPanel extends AbstractGameScreen implements GameEventListener {
    private final GameEngine engine;
    private final AssetManager assetManager;
    private final Runnable onNavigateMenu;
    private final Runnable onOpenAssetStatus;
    private final Runnable onTimerWakeUp;

    private final JLayeredPane layeredPane;
    private final JPanel mainContent;
    private final BoardPanel boardPanel;
    private final OverlayModalPanel overlayModal;

    private JLabel layoutLabel;
    private JLabel scoreLabel;
    private JLabel comboLabel;
    private JLabel pairsLabel;
    private JLabel timerLabel;
    private JProgressBar timerBar;
    private JLabel statusLabel;

    private RoundedButton hintBtn;
    private RoundedButton shuffleBtn;
    private RoundedButton pauseBtn;

    public GameScreenPanel(
        GameEngine engine,
        AssetManager assetManager,
        Runnable onNavigateMenu,
        Runnable onOpenAssetStatus,
        Runnable onTimerWakeUp
    ) {
        this.engine = engine;
        this.assetManager = assetManager;
        this.onNavigateMenu = onNavigateMenu;
        this.onOpenAssetStatus = onOpenAssetStatus;
        this.onTimerWakeUp = onTimerWakeUp;

        setLayout(new BorderLayout());

        boardPanel = new BoardPanel(engine, assetManager);
        overlayModal = new OverlayModalPanel();
        overlayModal.setVisible(false);

        mainContent = new JPanel(new BorderLayout(0, 8));
        mainContent.setOpaque(false);
        mainContent.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        mainContent.add(buildTopHud(), BorderLayout.NORTH);
        mainContent.add(boardPanel, BorderLayout.CENTER);
        mainContent.add(buildBottomBar(), BorderLayout.SOUTH);

        layeredPane = new JLayeredPane() {
            @Override
            public void doLayout() {
                int w = getWidth();
                int h = getHeight();
                mainContent.setBounds(0, 0, w, h);
                overlayModal.setBounds(0, 0, w, h);
            }
        };
        layeredPane.add(mainContent, JLayeredPane.DEFAULT_LAYER);
        layeredPane.add(overlayModal, JLayeredPane.MODAL_LAYER);
        add(layeredPane, BorderLayout.CENTER);

        engine.addListener(this);
    }

    @Override
    public void onScreenShown() {
        refreshControls();
        boardPanel.repaint();
        repaint();
    }

    @Override
    public void onScreenHidden() {
    }

    public void refreshAfterAssetReload() {
        boardPanel.repaint();
        repaint();
    }

    @Override
    protected BufferedImage getBackdropImage() {
        return assetManager.getBoardBackground();
    }

    private JPanel buildTopHud() {
        JPanel hudCard = new JPanel(new BorderLayout(14, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                ThemePalette.enableQuality(g2);
                g2.setColor(ThemePalette.CARD_SURFACE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22, 22));
                g2.setColor(ThemePalette.CARD_BORDER);
                g2.setStroke(new BasicStroke(1.3f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 22, 22));
                g2.dispose();
            }
        };
        hudCard.setOpaque(false);
        hudCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        // Kiri: Menu & nama layout
        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftGroup.setOpaque(false);

        RoundedButton menuBtn = new RoundedButton("Menu", ThemePalette.CREAM, new Color(0xCBBFAD), ThemePalette.INK_DARK);
        menuBtn.addActionListener(e -> {
            engine.returnToMenu();
            onNavigateMenu.run();
        });

        layoutLabel = new JLabel("Garden Pavilion");
        layoutLabel.setFont(ThemePalette.FONT_BODY_BOLD);
        layoutLabel.setForeground(ThemePalette.INK_DARK);
        layoutLabel.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));

        leftGroup.add(menuBtn);
        leftGroup.add(layoutLabel);

        // Tengah: Skor, Combo, Sisa Pasangan, Timer
        JPanel statsGroup = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        statsGroup.setOpaque(false);

        scoreLabel = createStatPill("Skor: 0", ThemePalette.BUTTER_YELLOW);
        comboLabel = createStatPill("Combo: x0", ThemePalette.SOFT_PINK);
        pairsLabel = createStatPill("Pasangan: 0", ThemePalette.SAGE_GREEN);

        JPanel timerBox = new JPanel();
        timerBox.setOpaque(true);
        timerBox.setBackground(ThemePalette.POWDER_BLUE);
        timerBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xACC4D6), 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        timerBox.setLayout(new BoxLayout(timerBox, BoxLayout.Y_AXIS));

        timerLabel = new JLabel("04:00", SwingConstants.CENTER);
        timerLabel.setFont(ThemePalette.FONT_BODY_BOLD);
        timerLabel.setForeground(ThemePalette.INK_DARK);
        timerLabel.setAlignmentX(CENTER_ALIGNMENT);

        timerBar = new JProgressBar(0, 100);
        timerBar.setValue(100);
        timerBar.setPreferredSize(new Dimension(92, 6));
        timerBar.setMaximumSize(new Dimension(92, 6));
        timerBar.setForeground(ThemePalette.ACCENT_SAGE);
        timerBar.setBackground(new Color(0xE8F1F7));
        timerBar.setBorderPainted(false);

        timerBox.add(timerLabel);
        timerBox.add(Box.createVerticalStrut(3));
        timerBox.add(timerBar);

        statsGroup.add(scoreLabel);
        statsGroup.add(comboLabel);
        statsGroup.add(pairsLabel);
        statsGroup.add(timerBox);

        // Kanan: Tombol kontrol
        JPanel controlGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controlGroup.setOpaque(false);

        hintBtn = new RoundedButton("Hint (3)", ThemePalette.BUTTER_YELLOW, new Color(0xC9B17B), ThemePalette.INK_DARK);
        hintBtn.addActionListener(e -> {
            if (engine.useHint()) {
                boardPanel.notifyHintActivated();
                refreshControls();
            }
        });

        shuffleBtn = new RoundedButton("Shuffle (3)", ThemePalette.LAVENDER, new Color(0x9E8DC4), ThemePalette.INK_DARK);
        shuffleBtn.addActionListener(e -> {
            engine.shuffleRemainingTiles();
            refreshControls();
        });

        RoundedButton restartBtn = new RoundedButton("Restart", ThemePalette.SAGE_GREEN, ThemePalette.ACCENT_SAGE_DARK, ThemePalette.INK_DARK);
        restartBtn.addActionListener(e -> {
            engine.restartGame();
            onTimerWakeUp.run();
        });

        pauseBtn = new RoundedButton("Pause", ThemePalette.SOFT_PINK, ThemePalette.ACCENT_ROSE_DARK, ThemePalette.INK_DARK);
        pauseBtn.addActionListener(e -> {
            if (engine.getGameState() == GameState.PLAYING) {
                engine.pauseGame();
            } else if (engine.getGameState() == GameState.PAUSED) {
                engine.resumeGame();
                onTimerWakeUp.run();
            }
        });

        controlGroup.add(hintBtn);
        controlGroup.add(shuffleBtn);
        controlGroup.add(restartBtn);
        controlGroup.add(pauseBtn);

        hudCard.add(leftGroup, BorderLayout.WEST);
        hudCard.add(statsGroup, BorderLayout.CENTER);
        hudCard.add(controlGroup, BorderLayout.EAST);

        return hudCard;
    }

    private JPanel buildBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                ThemePalette.enableQuality(g2);
                g2.setColor(ThemePalette.CARD_SURFACE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
                g2.setColor(ThemePalette.CARD_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 18, 18));
                g2.dispose();
            }
        };
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 12));

        statusLabel = new JLabel("Pilih dua tile bunga yang sama dan bebas.");
        statusLabel.setFont(ThemePalette.FONT_BODY);
        statusLabel.setForeground(ThemePalette.INK_DARK);

        RoundedButton checkAssetsBtn = new RoundedButton(
            "Status Aset PNG",
            ThemePalette.CREAM,
            new Color(0xCBBFAD),
            ThemePalette.INK_DARK
        );
        checkAssetsBtn.setPreferredSize(new Dimension(138, 32));
        checkAssetsBtn.addActionListener(e -> onOpenAssetStatus.run());

        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(checkAssetsBtn, BorderLayout.EAST);
        return bottom;
    }

    private JLabel createStatPill(String initialText, Color bg) {
        JLabel pill = new JLabel(initialText);
        pill.setFont(ThemePalette.FONT_BODY_BOLD);
        pill.setForeground(ThemePalette.INK_DARK);
        pill.setOpaque(true);
        pill.setBackground(bg);
        pill.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.darker(), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        return pill;
    }

    private void refreshControls() {
        layoutLabel.setText(engine.getCurrentLayout().getTitle());
        hintBtn.setText("Hint (" + engine.getHintsLeft() + ")");
        hintBtn.setEnabled(engine.getHintsLeft() > 0 && engine.getGameState() == GameState.PLAYING);

        shuffleBtn.setText("Shuffle (" + engine.getShufflesLeft() + ")");
        shuffleBtn.setEnabled(engine.getShufflesLeft() > 0 && engine.getGameState() == GameState.PLAYING);

        pauseBtn.setText(engine.getGameState() == GameState.PAUSED ? "Resume" : "Pause");
    }

    @Override
    public void onBoardUpdated() {
        boardPanel.repaint();
        refreshControls();
    }

    @Override
    public void onScoreUpdated(int score, int combo, int remainingPairs) {
        scoreLabel.setText("Skor: " + score);
        comboLabel.setText("Combo: x" + combo);
        pairsLabel.setText("Pasangan: " + remainingPairs);
    }

    @Override
    public void onTimerUpdated(int remainingSeconds, int totalSeconds) {
        int mins = remainingSeconds / 60;
        int secs = remainingSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d", mins, secs));
        int pct = totalSeconds > 0 ? (int) Math.round((remainingSeconds * 100.0) / totalSeconds) : 0;
        timerBar.setValue(pct);
        timerBar.setForeground(remainingSeconds <= 30 ? ThemePalette.ACCENT_ROSE : ThemePalette.ACCENT_SAGE);
    }

    @Override
    public void onGameStateChanged(GameState newState, String reason) {
        refreshControls();
        switch (newState) {
            case PLAYING -> overlayModal.setVisible(false);
            case PAUSED -> {
                overlayModal.configurePaused();
                overlayModal.setVisible(true);
            }
            case WON -> {
                overlayModal.configureResult(
                    true,
                    reason,
                    engine.getScore(),
                    engine.getMoves(),
                    engine.getMaxCombo()
                );
                overlayModal.setVisible(true);
            }
            case GAME_OVER -> {
                overlayModal.configureResult(
                    false,
                    reason,
                    engine.getScore(),
                    engine.getMoves(),
                    engine.getMaxCombo()
                );
                overlayModal.setVisible(true);
            }
            case MENU -> overlayModal.setVisible(false);
        }
    }

    @Override
    public void onMatchAttempted(AbstractTile first, AbstractTile second, boolean matched) {
        boardPanel.triggerMatchFeedback(first, second, matched);
    }

    @Override
    public void onStatusMessage(String message) {
        statusLabel.setText(message);
    }

    private final class OverlayModalPanel extends JPanel {
        private final JLabel modalTitle = new JLabel("", SwingConstants.CENTER);
        private final JLabel modalBody = new JLabel("", SwingConstants.CENTER);
        private final RoundedButton primaryBtn = new RoundedButton(
            "Lanjutkan",
            ThemePalette.SAGE_GREEN,
            ThemePalette.ACCENT_SAGE_DARK,
            ThemePalette.INK_DARK
        );
        private final RoundedButton secondaryBtn = new RoundedButton(
            "Kembali ke Menu",
            ThemePalette.CREAM,
            new Color(0xCBBFAD),
            ThemePalette.INK_DARK
        );

        OverlayModalPanel() {
            setOpaque(false);
            setLayout(new GridBagLayout());

            // Tangkap klik mouse agar tidak menembus ke papan di belakang overlay
            addMouseListener(new MouseAdapter() {
            });

            JPanel card = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    ThemePalette.enableQuality(g2);
                    g2.setColor(new Color(65, 50, 74, 48));
                    g2.fill(new RoundRectangle2D.Double(4, 8, getWidth() - 8, getHeight() - 8, 28, 28));

                    g2.setColor(new Color(255, 252, 246, 248));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 6, getHeight() - 8, 26, 26));
                    g2.setColor(ThemePalette.CARD_BORDER);
                    g2.setStroke(new BasicStroke(1.6f));
                    g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 7, getHeight() - 9, 26, 26));
                    g2.dispose();
                }
            };
            card.setOpaque(false);
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createEmptyBorder(28, 34, 28, 40));
            card.setPreferredSize(new Dimension(410, 270));

            modalTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24));
            modalTitle.setForeground(ThemePalette.INK_DARK);
            modalTitle.setAlignmentX(CENTER_ALIGNMENT);

            modalBody.setFont(ThemePalette.FONT_BODY);
            modalBody.setForeground(ThemePalette.INK_MUTED);
            modalBody.setAlignmentX(CENTER_ALIGNMENT);

            primaryBtn.setAlignmentX(CENTER_ALIGNMENT);
            primaryBtn.setMaximumSize(new Dimension(210, 42));
            secondaryBtn.setAlignmentX(CENTER_ALIGNMENT);
            secondaryBtn.setMaximumSize(new Dimension(210, 42));

            card.add(modalTitle);
            card.add(Box.createVerticalStrut(12));
            card.add(modalBody);
            card.add(Box.createVerticalStrut(24));
            card.add(primaryBtn);
            card.add(Box.createVerticalStrut(10));
            card.add(secondaryBtn);

            add(card);
        }

        void configurePaused() {
            modalTitle.setText("Permainan Dijeda");
            modalBody.setText("<html><center>Tarik napas sejenak di taman bunga.<br>Timer berhenti sementara.</center></html>");

            clearListeners(primaryBtn);
            primaryBtn.setText("Lanjutkan Bermain");
            primaryBtn.setPalette(ThemePalette.SAGE_GREEN, ThemePalette.ACCENT_SAGE_DARK, ThemePalette.INK_DARK);
            primaryBtn.addActionListener(e -> {
                engine.resumeGame();
                onTimerWakeUp.run();
            });

            clearListeners(secondaryBtn);
            secondaryBtn.setText("Kembali ke Menu");
            secondaryBtn.addActionListener(e -> {
                engine.returnToMenu();
                onNavigateMenu.run();
            });
        }

        void configureResult(boolean won, String reason, int score, int moves, int maxCombo) {
            modalTitle.setText(won ? "Taman Selesai!" : "Permainan Berakhir");
            modalBody.setText(
                "<html><center>" + reason + "<br><br>"
                    + "<b>Skor Akhir:</b> " + score
                    + " &nbsp;|&nbsp; <b>Langkah:</b> " + moves
                    + " &nbsp;|&nbsp; <b>Max Combo:</b> x" + maxCombo
                    + "</center></html>"
            );

            clearListeners(primaryBtn);
            primaryBtn.setText("Main Lagi");
            primaryBtn.setPalette(
                won ? ThemePalette.SOFT_PINK : ThemePalette.BUTTER_YELLOW,
                won ? ThemePalette.ACCENT_ROSE_DARK : new Color(0xC9B17B),
                ThemePalette.INK_DARK
            );
            primaryBtn.addActionListener(e -> {
                engine.restartGame();
                onTimerWakeUp.run();
            });

            clearListeners(secondaryBtn);
            secondaryBtn.setText("Pilih Papan Lain");
            secondaryBtn.addActionListener(e -> {
                engine.returnToMenu();
                onNavigateMenu.run();
            });
        }

        private void clearListeners(RoundedButton btn) {
            for (var al : btn.getActionListeners()) {
                btn.removeActionListener(al);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(45, 36, 56, 110));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
