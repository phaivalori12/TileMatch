package com.tilematch.ui;

import com.tilematch.assets.AssetManager;
import com.tilematch.model.BoardLayout;
import com.tilematch.model.FlowerType;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Halaman menu utama dengan pemilih layout taman bunga dan preview tile floral.
 */
public class MainMenuPanel extends AbstractGameScreen {
    private final AssetManager assetManager;
    private final Consumer<BoardLayout> onStartGame;
    private final Runnable onShowHowToPlay;
    private final Runnable onShowAssetStatus;

    private BoardLayout selectedLayout = BoardLayout.CLASSIC_GARDEN;
    private final Map<BoardLayout, LayoutCard> layoutCards = new EnumMap<>(BoardLayout.class);
    private TilePreviewStrip previewStrip;

    public MainMenuPanel(
        AssetManager assetManager,
        Consumer<BoardLayout> onStartGame,
        Runnable onShowHowToPlay,
        Runnable onShowAssetStatus
    ) {
        this.assetManager = assetManager;
        this.onStartGame = onStartGame;
        this.onShowHowToPlay = onShowHowToPlay;
        this.onShowAssetStatus = onShowAssetStatus;

        setLayout(new GridBagLayout());
        add(buildMainCard());
    }

    @Override
    public void onScreenShown() {
        refreshPreviews();
    }

    @Override
    public void onScreenHidden() {
    }

    public void refreshPreviews() {
        if (previewStrip != null) {
            previewStrip.repaint();
        }
        repaint();
    }

    @Override
    protected BufferedImage getBackdropImage() {
        return assetManager.getMenuBackground();
    }

    private JPanel buildMainCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                ThemePalette.enableQuality(g2);
                int w = getWidth();
                int h = getHeight();

                // Soft 2.5D shadow card
                g2.setColor(new Color(80, 62, 88, 36));
                g2.fill(new RoundRectangle2D.Double(6, 10, w - 12, h - 12, 30, 30));

                g2.setPaint(new GradientPaint(0, 0, new Color(255, 253, 249, 245), 0, h, new Color(249, 242, 232, 242)));
                g2.fill(new RoundRectangle2D.Double(0, 0, w - 8, h - 10, 28, 28));

                g2.setColor(ThemePalette.CARD_BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 9, h - 11, 28, 28));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26, 36, 30, 42));
        card.setPreferredSize(new Dimension(640, 520));

        previewStrip = new TilePreviewStrip(assetManager);
        previewStrip.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Tile Match", SwingConstants.CENTER);
        title.setFont(ThemePalette.FONT_TITLE);
        title.setForeground(ThemePalette.INK_DARK);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Floral Puzzle Game • Soft 2.5D Prototype", SwingConstants.CENTER);
        subtitle.setFont(ThemePalette.FONT_SUBTITLE);
        subtitle.setForeground(ThemePalette.INK_MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel chooseLabel = new JLabel("Pilih Papan Taman Bunga:");
        chooseLabel.setFont(ThemePalette.FONT_BODY_BOLD);
        chooseLabel.setForeground(ThemePalette.INK_DARK);
        chooseLabel.setAlignmentX(CENTER_ALIGNMENT);

        JPanel layoutsGrid = new JPanel(new GridLayout(1, 3, 12, 0));
        layoutsGrid.setOpaque(false);
        layoutsGrid.setMaximumSize(new Dimension(560, 122));
        layoutsGrid.setAlignmentX(CENTER_ALIGNMENT);

        for (BoardLayout layout : BoardLayout.values()) {
            LayoutCard lc = new LayoutCard(layout);
            layoutCards.put(layout, lc);
            layoutsGrid.add(lc);
        }
        updateSelectedCard();

        RoundedButton playBtn = new RoundedButton(
            "Mulai Bermain",
            ThemePalette.SOFT_PINK,
            ThemePalette.ACCENT_ROSE_DARK,
            ThemePalette.INK_DARK
        );
        playBtn.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        playBtn.setPreferredSize(new Dimension(240, 48));
        playBtn.setMaximumSize(new Dimension(240, 48));
        playBtn.setAlignmentX(CENTER_ALIGNMENT);
        playBtn.addActionListener(e -> onStartGame.accept(selectedLayout));

        JPanel secondaryRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        secondaryRow.setOpaque(false);
        secondaryRow.setAlignmentX(CENTER_ALIGNMENT);

        RoundedButton howToBtn = new RoundedButton(
            "Cara Bermain",
            ThemePalette.SAGE_GREEN,
            ThemePalette.ACCENT_SAGE_DARK,
            ThemePalette.INK_DARK
        );
        howToBtn.addActionListener(e -> onShowHowToPlay.run());

        RoundedButton assetBtn = new RoundedButton(
            "Nama & Status Aset",
            ThemePalette.LAVENDER,
            new Color(0x8D74C3),
            ThemePalette.INK_DARK
        );
        assetBtn.addActionListener(e -> onShowAssetStatus.run());

        secondaryRow.add(howToBtn);
        secondaryRow.add(assetBtn);

        card.add(previewStrip);
        card.add(Box.createVerticalStrut(10));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(22));
        card.add(chooseLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(layoutsGrid);
        card.add(Box.createVerticalStrut(24));
        card.add(playBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(secondaryRow);

        return card;
    }

    private void updateSelectedCard() {
        for (Map.Entry<BoardLayout, LayoutCard> entry : layoutCards.entrySet()) {
            entry.getValue().setSelected(entry.getKey() == selectedLayout);
        }
    }

    private final class LayoutCard extends JPanel {
        private final BoardLayout layout;
        private boolean selected;
        private boolean hovered;

        LayoutCard(BoardLayout layout) {
            this.layout = layout;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel name = new JLabel(layout.getTitle());
            name.setFont(ThemePalette.FONT_BODY_BOLD);
            name.setForeground(ThemePalette.INK_DARK);
            name.setAlignmentX(CENTER_ALIGNMENT);

            String[] parts = layout.getSubtitle().split("•");
            JLabel count = new JLabel(parts.length > 0 ? parts[0].trim() : "");
            count.setFont(ThemePalette.FONT_SMALL);
            count.setForeground(ThemePalette.ACCENT_ROSE_DARK);
            count.setAlignmentX(CENTER_ALIGNMENT);

            JLabel layers = new JLabel(parts.length > 1 ? parts[1].trim() : "");
            layers.setFont(ThemePalette.FONT_SMALL);
            layers.setForeground(ThemePalette.INK_MUTED);
            layers.setAlignmentX(CENTER_ALIGNMENT);

            JLabel time = new JLabel("Waktu: " + (layout.getTimeLimitSeconds() / 60) + "m " + String.format("%02ds", layout.getTimeLimitSeconds() % 60));
            time.setFont(ThemePalette.FONT_SMALL);
            time.setForeground(ThemePalette.INK_MUTED);
            time.setAlignmentX(CENTER_ALIGNMENT);

            add(name);
            add(Box.createVerticalStrut(6));
            add(count);
            add(Box.createVerticalStrut(2));
            add(layers);
            add(Box.createVerticalStrut(6));
            add(time);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectedLayout = layout;
                    updateSelectedCard();
                }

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

        void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            ThemePalette.enableQuality(g2);
            int w = getWidth();
            int h = getHeight();

            Color fill = selected
                ? ThemePalette.BUTTER_YELLOW
                : (hovered ? ThemePalette.CREAM : new Color(0xFAF5EC));
            g2.setColor(ThemePalette.TILE_SIDE_BOTTOM);
            g2.fill(new RoundRectangle2D.Double(0, 3, w - 1, h - 4, 18, 18));

            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 5, 18, 18));

            g2.setColor(selected ? ThemePalette.ACCENT_ROSE : ThemePalette.CARD_BORDER);
            g2.setStroke(new BasicStroke(selected ? 2.4f : 1.2f));
            g2.draw(new RoundRectangle2D.Double(1, 1, w - 3, h - 7, 18, 18));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class TilePreviewStrip extends JPanel {
        private final AssetManager assetManager;
        private final FlowerType[] previewTypes = {
            FlowerType.CHERRY_BLOSSOM,
            FlowerType.SUNFLOWER,
            FlowerType.LAVENDER,
            FlowerType.HYDRANGEA
        };

        TilePreviewStrip(AssetManager assetManager) {
            this.assetManager = assetManager;
            setOpaque(false);
            setPreferredSize(new Dimension(260, 68));
            setMaximumSize(new Dimension(260, 68));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            ThemePalette.enableQuality(g2);

            int tileW = 48;
            int tileH = 56;
            int gap = 10;
            int startX = (getWidth() - (previewTypes.length * tileW + (previewTypes.length - 1) * gap)) / 2;
            int y = 4;

            for (int i = 0; i < previewTypes.length; i++) {
                int x = startX + i * (tileW + gap);
                g2.setColor(ThemePalette.TILE_SIDE_BOTTOM);
                g2.fill(new RoundRectangle2D.Double(x + 2, y + 4, tileW, tileH, 12, 12));

                g2.setPaint(new GradientPaint(x, y, ThemePalette.TILE_FACE_TOP, x, y + tileH, ThemePalette.TILE_FACE_BOTTOM));
                g2.fill(new RoundRectangle2D.Double(x, y, tileW, tileH, 12, 12));

                g2.setColor(ThemePalette.TILE_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(new RoundRectangle2D.Double(x, y, tileW, tileH, 12, 12));

                BufferedImage img = assetManager.getTileImage(previewTypes[i]);
                if (img != null) {
                    g2.drawImage(img, x + 7, y + 10, tileW - 14, tileW - 14, null);
                }
            }
            g2.dispose();
        }
    }
}
