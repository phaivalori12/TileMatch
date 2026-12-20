package tilematch.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import tilematch.ui.dialog.HistoryDialog;
import tilematch.ui.dialog.HowToPlayDialog;
import tilematch.ui.dialog.LeaderboardDialog;
import tilematch.util.SoundManager;

public class MenuPanel extends JPanel {
    private JLabel lblPlayerName;
    private String selectedMode = "Garden Pavilion";

    public MenuPanel(MainFrame frame) {
        setOpaque(false);
        setPreferredSize(new Dimension(620, 540));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(18, 32, 24, 32));

        // ==================== 1. BARIS ATAS KIRI: LOGOUT & NAMA PEMAIN ====================
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setMaximumSize(new Dimension(560, 32));

        JPanel leftUserPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftUserPanel.setOpaque(false);

        JButton btnLogout = new RoundedButton("← Logout", Theme.BTN_PINK, new Dimension(95, 28), 11);
        btnLogout.addActionListener(e -> frame.showAuthScreen());

        lblPlayerName = new JLabel("Pemain: Tamu");
        lblPlayerName.setFont(Theme.bold(12));
        lblPlayerName.setForeground(Theme.TEXT_ACCENT);

        leftUserPanel.add(btnLogout);
        leftUserPanel.add(lblPlayerName);
        topBar.add(leftUserPanel, BorderLayout.WEST);

        // ==================== 2. LOGO HEADER & SUBJUDUL ====================
        JLabel titleLabel = new JLabel("", SwingConstants.CENTER);
        ImageIcon rawHeader = new ImageIcon("assets/header_mainMenu.png");
        if (rawHeader.getIconWidth() > 0) {
            titleLabel.setIcon(scalePreservingRatio(rawHeader, 140, 140));
        } else {
            titleLabel.setText("Tile Match");
            titleLabel.setFont(Theme.bold(34));
            titleLabel.setForeground(Theme.TEXT_DARK);
        }
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitleLabel = new JLabel("Floral Puzzle Game • Soft 2.5D Prototype");
        subTitleLabel.setFont(Theme.plain(14));
        subTitleLabel.setForeground(Theme.TEXT_MUTED);
        subTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel chooseLabel = new JLabel("Pilih Papan Taman Bunga:");
        chooseLabel.setFont(Theme.bold(13));
        chooseLabel.setForeground(Theme.TEXT_DARK);
        chooseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ==================== 4. 3 KARTU PILIHAN MODE (ROUNDED & TIMBUL) ====================
        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        cardsRow.setOpaque(false);
        cardsRow.setMaximumSize(new Dimension(540, 118));

        LevelCard card1 = new LevelCard("Quick Meadow", "24 Tiles", "2 Layers", "Waktu: 3m 00s");
        LevelCard card2 = new LevelCard("Garden Pavilion", "48 Tiles", "3 Layers", "Waktu: 4m 00s");
        LevelCard card3 = new LevelCard("Bloom Terrace", "64 Tiles", "4 Layers", "Waktu: 5m 20s");

        LevelCard[] allCards = {card1, card2, card3};
        card2.setSelected(true); // Default terpilih: Garden Pavilion

        attachCardClick(card1, allCards, "Quick Meadow");
        attachCardClick(card2, allCards, "Garden Pavilion");
        attachCardClick(card3, allCards, "Bloom Terrace");

        cardsRow.add(card1);
        cardsRow.add(card2);
        cardsRow.add(card3);

        // ==================== 5. TOMBOL MULAI BERMAIN ====================
        JButton btnStart = new RoundedButton("Mulai Bermain", Theme.BTN_PINK, new Dimension(260, 44), 16);
        btnStart.addActionListener(e -> frame.showGameScreen(selectedMode));

        // ==================== 6. 3 TOMBOL BAWAH ====================
        JPanel bottomBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        bottomBtnRow.setOpaque(false);

        JButton btnHowTo = new RoundedButton("Cara Bermain", Theme.BTN_GREEN, new Dimension(145, 36), 13);
        btnHowTo.addActionListener(e -> new HowToPlayDialog(frame).setVisible(true));

        JButton btnHistory = new RoundedButton("History", Theme.BTN_BLUE, new Dimension(130, 36), 13);
        btnHistory.addActionListener(e -> {
            JButton src = (JButton) e.getSource();
            src.setEnabled(false);
            String player = frame.getCurrentPlayer();

            Runnable task = () -> {
                List<String[]> rows = frame.getHistoryForCurrentPlayer();   // query DB di background
                SwingUtilities.invokeLater(() -> {                          // buka dialog di EDT
                    src.setEnabled(true);
                    new HistoryDialog(frame, player, rows).setVisible(true);
                });
            };
            new Thread(task, "history-thread").start();
        });

        JButton btnLeaderboard = new RoundedButton("Leaderboard", Theme.BTN_PURPLE, new Dimension(145, 36), 13);
        btnLeaderboard.addActionListener(e -> new LeaderboardDialog(frame, selectedMode).setVisible(true));

        bottomBtnRow.add(btnHowTo);
        bottomBtnRow.add(btnHistory);
        bottomBtnRow.add(btnLeaderboard);

        // Susun semua komponen ke dalam MenuPanel
        add(topBar);
        add(Box.createVerticalStrut(8));
        add(titleLabel);
        add(Box.createVerticalStrut(2));
        add(subTitleLabel);
        add(Box.createVerticalStrut(16));
        add(chooseLabel);
        add(Box.createVerticalStrut(8));
        add(cardsRow);
        add(Box.createVerticalStrut(20));
        add(btnStart);
        add(Box.createVerticalStrut(14));
        add(bottomBtnRow);
    }

    public void setPlayerName(String name) {
        lblPlayerName.setText("Pemain: " + name);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.BG_CARD_ALPHA);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
        g2.setColor(Theme.BORDER_SOFT);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
        g2.dispose();
        super.paintComponent(g);
    }

    private ImageIcon scalePreservingRatio(ImageIcon raw, int maxW, int maxH) {
        int w = raw.getIconWidth();
        int h = raw.getIconHeight();
        double ratio = Math.min((double) maxW / w, (double) maxH / h);
        int newW = Math.max(1, (int) Math.round(w * ratio));
        int newH = Math.max(1, (int) Math.round(h * ratio));
        return new ImageIcon(raw.getImage().getScaledInstance(newW, newH, Image.SCALE_SMOOTH));
    }

    private void attachCardClick(LevelCard card, LevelCard[] allCards, String modeName) {
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                SoundManager.playSFX("sfx_click.wav");
                selectedMode = modeName;
                for (LevelCard c : allCards) {
                    c.setSelected(c == card);
                }
            }
        });
    }

    // Class kartu level membulat dengan efek tombol 2.5D (maju/timbul saat dipilih)
    private static class LevelCard extends JPanel {
        private boolean selected = false;
        private boolean hovered = false;

        public LevelCard(String title, String tiles, String layers, String time) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(12, 8, 14, 8));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel lblTitle = new JLabel(title);
            lblTitle.setFont(Theme.bold(13));
            lblTitle.setForeground(Theme.TEXT_DARK);
            lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblTiles = new JLabel(tiles);
            lblTiles.setFont(Theme.plain(12));
            lblTiles.setForeground(Theme.TEXT_HIGHLIGHT);
            lblTiles.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblLayers = new JLabel(layers);
            lblLayers.setFont(Theme.plain(12));
            lblLayers.setForeground(Theme.TEXT_MUTED);
            lblLayers.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblTime = new JLabel(time);
            lblTime.setFont(Theme.plain(11));
            lblTime.setForeground(Theme.TEXT_MUTED);
            lblTime.setAlignmentX(Component.CENTER_ALIGNMENT);

            add(lblTitle);
            add(Box.createVerticalStrut(5));
            add(lblTiles);
            add(lblLayers);
            add(Box.createVerticalStrut(5));
            add(lblTime);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int radius = 18;
            int shadowDepth = selected ? 5 : 4;
            // Kartu maju/terangkat ke atas (y = 0) saat dipilih atau di-hover
            int yOffset = (selected || hovered) ? 0 : 2;

            // 1. Lapisan bawah 2.5D (bayangan tebal)
            g2.setColor(selected ? Theme.BORDER_SELECTED : Theme.BORDER_SOFT);
            g2.fillRoundRect(0, shadowDepth, w, h - shadowDepth, radius, radius);

            // 2. Permukaan kartu
            Color cardBg = selected ? Theme.LEVEL_BG_SELECTED : (hovered ? Theme.LEVEL_BG_HOVER : Theme.LEVEL_BG);
            g2.setColor(cardBg);
            g2.fillRoundRect(0, yOffset, w, h - shadowDepth, radius, radius);

            // 3. Garis tepi membulat
            g2.setStroke(new BasicStroke(selected ? 2f : 1f));
            g2.setColor(selected ? Theme.BORDER_SELECTED : Theme.LEVEL_BORDER);
            g2.drawRoundRect(0, yOffset, w - 1, h - shadowDepth - 1, radius, radius);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}