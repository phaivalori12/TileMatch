package tilematch;

import java.awt.*;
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

    private JLabel lblModeTitle;
    private JLabel lblScore;
    private JLabel lblCombo;
    private JLabel lblPairs;
    private JLabel lblTimerText;
    private JProgressBar timerBar;

    public GamePanel(MainFrame frame) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        setBorder(new EmptyBorder(16, 22, 20, 22));

        // 1. Bagian Atas: Header HUD + Bar Indikator Waktu di bawahnya
        add(buildHeaderSection(frame), BorderLayout.NORTH);

        // 2. Bagian Tengah: Alas Papan Taman Bunga (Placeholder UI untuk Tile nanti)
        add(buildBoardPlaceholder(), BorderLayout.CENTER);

        // Catatan: Bagian bawah ("Pilih dua tile...") sudah dihapus sesuai permintaan
    }

    // Dipanggil dari MenuPanel saat tombol "Mulai Bermain" ditekan
    public void setupDisplay(String modeName) {
        lblModeTitle.setText(modeName);
        switch (modeName) {
            case "Quick Meadow":
                lblPairs.setText("Pasangan: 12");
                lblTimerText.setText("03:00");
                break;
            case "Bloom Terrace":
                lblPairs.setText("Pasangan: 32");
                lblTimerText.setText("05:20");
                break;
            default: // Garden Pavilion
                lblPairs.setText("Pasangan: 24");
                lblTimerText.setText("04:00");
                break;
        }
        lblScore.setText("Skor: 0");
        lblCombo.setText("Combo: x0");
        timerBar.setValue(100);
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
        btnMenu.addActionListener(e -> frame.showMenuScreen(frame.getCurrentPlayer()));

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

        JButton btnHint = createButton("Hint (3)", BTN_YELLOW, new Dimension(84, 34), 12);
        JButton btnShuffle = createButton("Shuffle (3)", BTN_PURPLE, new Dimension(96, 34), 12);
        JButton btnRestart = createButton("Restart", BTN_GREEN, new Dimension(80, 34), 12);
        JButton btnPause = createButton("Pause", BTN_PINK, new Dimension(76, 34), 12);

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

    private JPanel buildBoardPlaceholder() {
        JPanel boardArea = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Alas papan permainan lembut di tengah layar
                int padX = 110;
                int padY = 18;
                int w = getWidth() - (padX * 2);
                int h = getHeight() - (padY * 2);

                if (w > 200 && h > 150) {
                    g2.setColor(new Color(255, 252, 246, 185));
                    g2.fillRoundRect(padX, padY, w, h, 30, 30);
                    g2.setColor(new Color(216, 206, 190, 200));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(padX, padY, w - 1, h - 1, 30, 30);
                }
                g2.dispose();
            }
        };
        boardArea.setOpaque(false);

        JLabel placeholderText = new JLabel("Area Papan Tile Bunga (Siap Diisi di Tahap Berikutnya)");
        placeholderText.setFont(new Font("SansSerif", Font.ITALIC, 14));
        placeholderText.setForeground(TEXT_MUTED);
        boardArea.add(placeholderText);

        return boardArea;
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
        return btn;
    }
}