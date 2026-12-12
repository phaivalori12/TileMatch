package com.tilematch.ui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Tombol custom bergaya soft 2.5D dengan sudut membulat, shadow bawah, dan efek hover/tekan.
 */
public class RoundedButton extends JButton {
    private Color topColor;
    private Color bottomColor;
    private Color shadowColor;
    private Color textColor;
    private int cornerRadius = 18;
    private boolean hovered;
    private boolean pressed;

    public RoundedButton(String text, Color baseColor, Color shadowColor, Color textColor) {
        super(text);
        this.topColor = lighten(baseColor, 0.14f);
        this.bottomColor = baseColor;
        this.shadowColor = shadowColor;
        this.textColor = textColor;

        setFont(ThemePalette.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }

    public void setPalette(Color baseColor, Color shadowColor, Color textColor) {
        this.topColor = lighten(baseColor, 0.14f);
        this.bottomColor = baseColor;
        this.shadowColor = shadowColor;
        this.textColor = textColor;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension base = super.getPreferredSize();
        return new Dimension(Math.max(base.width + 26, 92), Math.max(base.height + 16, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        ThemePalette.enableQuality(g2);

        int w = getWidth();
        int h = getHeight();
        int depth = 4;
        int yOffset = pressed ? 2 : (hovered && isEnabled() ? -1 : 0);

        Color top = isEnabled() ? (hovered ? lighten(topColor, 0.12f) : topColor) : new Color(0xEAE4DB);
        Color bot = isEnabled() ? (hovered ? lighten(bottomColor, 0.08f) : bottomColor) : new Color(0xDFD8CD);
        Color shd = isEnabled() ? shadowColor : new Color(0xC9C1B5);
        Color txt = isEnabled() ? textColor : new Color(0x9E95A8);

        // Lapisan ketebalan 2.5D di bawah tombol
        g2.setColor(shd);
        g2.fill(new RoundRectangle2D.Double(1, depth + 1, w - 2, h - depth - 2, cornerRadius, cornerRadius));

        // Permukaan tombol
        int faceY = Math.max(0, 1 + yOffset);
        int faceH = h - depth - 2;
        g2.setPaint(new GradientPaint(0, faceY, top, 0, faceY + faceH, bot));
        g2.fill(new RoundRectangle2D.Double(1, faceY, w - 2, faceH, cornerRadius, cornerRadius));

        // Highlight atas tipis
        g2.setColor(new Color(255, 255, 255, 130));
        g2.draw(new RoundRectangle2D.Double(1.5, faceY + 0.5, w - 3, faceH - 1, cornerRadius, cornerRadius));

        // Teks tombol
        Font f = getFont();
        g2.setFont(f);
        g2.setColor(txt);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = faceY + ((faceH - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(getText(), tx, ty);

        g2.dispose();
    }

    private static Color lighten(Color c, float amount) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * amount));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * amount));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * amount));
        return new Color(r, g, b, c.getAlpha());
    }
}
