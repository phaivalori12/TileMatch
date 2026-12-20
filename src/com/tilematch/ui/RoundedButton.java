package tilematch.ui;

import java.awt.*;
import javax.swing.*;

import tilematch.util.SoundManager;

public class RoundedButton extends JButton {
    private final Color bg;

    public RoundedButton(String text, Color bg, Dimension size, int fontSize) {
        super(text);
        this.bg = bg;
        setPreferredSize(size);
        setMaximumSize(size);
        setAlignmentX(Component.CENTER_ALIGNMENT);
        setForeground(Theme.TEXT_DARK);
        setFont(Theme.bold(fontSize));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addActionListener(e -> SoundManager.playSFX("sfx_click.wav"));
    }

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
}