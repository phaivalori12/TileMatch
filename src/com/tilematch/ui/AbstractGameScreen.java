package com.tilematch.ui;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Kelas dasar abstrak untuk layar UI utama (MainMenuPanel, GameScreenPanel).
 */
public abstract class AbstractGameScreen extends JPanel {
    protected AbstractGameScreen() {
        setOpaque(true);
    }

    public abstract void onScreenShown();

    public abstract void onScreenHidden();

    protected abstract BufferedImage getBackdropImage();

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        ThemePalette.paintBotanicalBackdrop(g2, getWidth(), getHeight(), getBackdropImage());
        g2.dispose();
    }
}
