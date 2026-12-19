package tilematch;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class MenuPanel extends JPanel {
    private static final Color BG_CARD = new Color(252, 249, 242, 242);
    private static final Color BORDER_SOFT = new Color(216, 206, 190);
    private static final Color BORDER_SELECTED = new Color(217, 138, 156);
    private static final Color BTN_PINK = new Color(246, 214, 224);
    private static final Color BTN_GREEN = new Color(214, 235, 214);
    private static final Color BTN_BLUE = new Color(212, 228, 246);
    private static final Color BTN_PURPLE = new Color(226, 214, 242);
    private static final Color TEXT_DARK = new Color(68, 58, 52);
    private static final Color TEXT_MUTED = new Color(120, 110, 102);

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

        JButton btnLogout = createButton("← Logout", BTN_PINK, new Dimension(95, 28), 11);
        btnLogout.addActionListener(e -> frame.showAuthScreen());

        lblPlayerName = new JLabel("Pemain: Tamu");
        lblPlayerName.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPlayerName.setForeground(new Color(180, 95, 115));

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
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
            titleLabel.setForeground(TEXT_DARK);
        }
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitleLabel = new JLabel("Floral Puzzle Game • Soft 2.5D Prototype");
        subTitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subTitleLabel.setForeground(TEXT_MUTED);
        subTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel chooseLabel = new JLabel("Pilih Papan Taman Bunga:");
        chooseLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        chooseLabel.setForeground(TEXT_DARK);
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
        JButton btnStart = createButton("Mulai Bermain", BTN_PINK, new Dimension(260, 44), 16);
        btnStart.addActionListener(e -> frame.showGameScreen(selectedMode));

        // ==================== 6. 3 TOMBOL BAWAH ====================
        JPanel bottomBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        bottomBtnRow.setOpaque(false);

        JButton btnHowTo = createButton("Cara Bermain", BTN_GREEN, new Dimension(145, 36), 13);
        btnHowTo.addActionListener(e -> new HowToPlayDialog(frame).setVisible(true));

        JButton btnHistory = createButton("History", BTN_BLUE, new Dimension(130, 36), 13);
        btnHistory.addActionListener(e ->
            new HistoryDialog(frame, frame.getCurrentPlayer(), frame.getHistoryForCurrentPlayer()).setVisible(true)
        );
        
        JButton btnLeaderboard = createButton("Leaderboard", BTN_PURPLE, new Dimension(145, 36), 13);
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
        g2.setColor(BG_CARD);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
        g2.setColor(BORDER_SOFT);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
        g2.dispose();
        super.paintComponent(g);
    }

    // Kotak preview bunga sudut membulat dengan efek 2.5D tipis
    // private JLabel createRoundedTileBox(String path) {
    //     JLabel box = new JLabel("", SwingConstants.CENTER) {
    //         @Override
    //         protected void paintComponent(Graphics g) {
    //             Graphics2D g2 = (Graphics2D) g.create();
    //             g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    //             int w = getWidth();
    //             int h = getHeight();
    //             int radius = 14;

    //             // Bayangan bawah 2.5D
    //             g2.setColor(BORDER_SOFT);
    //             g2.fillRoundRect(0, 3, w, h - 3, radius, radius);

    //             // Permukaan tile putih krem
    //             g2.setColor(new Color(253, 250, 245));
    //             g2.fillRoundRect(0, 0, w, h - 3, radius, radius);

    //             // Garis tepi membulat halus
    //             g2.setColor(new Color(230, 222, 210));
    //             g2.drawRoundRect(0, 0, w - 1, h - 4, radius, radius);

    //             g2.dispose();
    //             super.paintComponent(g);
    //         }
    //     };
    //     box.setPreferredSize(new Dimension(50, 54));
    //     box.setOpaque(false);

    //     ImageIcon icon = new ImageIcon(path);
    //     if (icon.getIconWidth() > 0) {
    //         box.setIcon(scalePreservingRatio(icon, 38, 38));
    //     }
    //     return box;
    // }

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
            lblTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
            lblTitle.setForeground(TEXT_DARK);
            lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblTiles = new JLabel(tiles);
            lblTiles.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lblTiles.setForeground(new Color(200, 110, 120));
            lblTiles.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblLayers = new JLabel(layers);
            lblLayers.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lblLayers.setForeground(TEXT_MUTED);
            lblLayers.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblTime = new JLabel(time);
            lblTime.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lblTime.setForeground(TEXT_MUTED);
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
            g2.setColor(selected ? BORDER_SELECTED : BORDER_SOFT);
            g2.fillRoundRect(0, shadowDepth, w, h - shadowDepth, radius, radius);

            // 2. Permukaan kartu
            Color cardBg = selected ? new Color(255, 247, 238) : (hovered ? new Color(252, 248, 240) : new Color(248, 244, 236));
            g2.setColor(cardBg);
            g2.fillRoundRect(0, yOffset, w, h - shadowDepth, radius, radius);

            // 3. Garis tepi membulat
            g2.setStroke(new BasicStroke(selected ? 2f : 1f));
            g2.setColor(selected ? BORDER_SELECTED : new Color(226, 218, 205));
            g2.drawRoundRect(0, yOffset, w - 1, h - shadowDepth - 1, radius, radius);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JButton createButton(String text, Color bg, Dimension size, int fontSize) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int radius = 18;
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
        btn.setMaximumSize(size);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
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