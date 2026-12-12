package com.tilematch.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;

/**
 * Palet warna pastel floral, tipografi, dan helper visual soft 2.5D.
 */
public final class ThemePalette {
    public static final Color SOFT_PINK = new Color(0xF7DDE5);
    public static final Color LAVENDER = new Color(0xE7DDF5);
    public static final Color SAGE_GREEN = new Color(0xDCEBDD);
    public static final Color BUTTER_YELLOW = new Color(0xF8EBCB);
    public static final Color CREAM = new Color(0xF7F0E4);
    public static final Color POWDER_BLUE = new Color(0xC9DDEB);

    public static final Color INK_DARK = new Color(0x3D354B);
    public static final Color INK_MUTED = new Color(0x6D637D);
    public static final Color CARD_SURFACE = new Color(255, 252, 246, 232);
    public static final Color CARD_BORDER = new Color(0xE3D6C6);

    public static final Color ACCENT_ROSE = new Color(0xDC7A98);
    public static final Color ACCENT_ROSE_DARK = new Color(0xC05F7D);
    public static final Color ACCENT_SAGE = new Color(0x74A67F);
    public static final Color ACCENT_SAGE_DARK = new Color(0x588663);
    public static final Color ACCENT_LAVENDER = new Color(0x9C83D4);
    public static final Color ACCENT_GOLD = new Color(0xDFAA43);

    public static final Color TILE_FACE_TOP = new Color(0xFFFDF8);
    public static final Color TILE_FACE_BOTTOM = new Color(0xF7EFE2);
    public static final Color TILE_LOCKED_TOP = new Color(0xEFE7DC);
    public static final Color TILE_LOCKED_BOTTOM = new Color(0xE2D7C8);
    public static final Color TILE_SIDE_RIGHT = new Color(0xD8CBB8);
    public static final Color TILE_SIDE_BOTTOM = new Color(0xC7B6A0);
    public static final Color TILE_BORDER = new Color(0xD9CBB8);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 34);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    private ThemePalette() {
    }

    public static void enableQuality(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public static void paintBotanicalBackdrop(Graphics2D g2, int w, int h, BufferedImage customBg) {
        enableQuality(g2);

        if (customBg != null) {
            drawCoverImage(g2, customBg, w, h);
            g2.setColor(new Color(247, 240, 228, 125));
            g2.fillRect(0, 0, w, h);
            return;
        }

        // Gradasi langit taman pastel lembut
        g2.setPaint(new GradientPaint(0, 0, CREAM, 0, h, SAGE_GREEN));
        g2.fillRect(0, 0, w, h);

        // Lingkaran cahaya lembut (soft bokeh botanical)
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        g2.setColor(SOFT_PINK);
        g2.fill(new Ellipse2D.Double(-w * 0.08, -h * 0.12, w * 0.42, w * 0.42));

        g2.setColor(LAVENDER);
        g2.fill(new Ellipse2D.Double(w * 0.68, -h * 0.08, w * 0.38, w * 0.38));

        g2.setColor(BUTTER_YELLOW);
        g2.fill(new Ellipse2D.Double(w * 0.25, h * 0.18, w * 0.46, w * 0.36));

        // Siluet bukit taman di bagian bawah
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        g2.setColor(new Color(0xCDE2CE));
        g2.fill(new Ellipse2D.Double(-w * 0.15, h * 0.72, w * 0.75, h * 0.55));
        g2.setColor(new Color(0xC3DBC6));
        g2.fill(new Ellipse2D.Double(w * 0.35, h * 0.68, w * 0.80, h * 0.60));
        g2.setComposite(old);
    }

    private static void drawCoverImage(Graphics2D g2, BufferedImage img, int targetW, int targetH) {
        double scale = Math.max((double) targetW / img.getWidth(), (double) targetH / img.getHeight());
        int drawW = (int) Math.ceil(img.getWidth() * scale);
        int drawH = (int) Math.ceil(img.getHeight() * scale);
        int x = (targetW - drawW) / 2;
        int y = (targetH - drawH) / 2;
        g2.drawImage(img, x, y, drawW, drawH, null);
    }
}
