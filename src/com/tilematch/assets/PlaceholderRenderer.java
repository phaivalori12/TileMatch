package com.tilematch.assets;

import com.tilematch.model.FlowerType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Menghasilkan ilustrasi vektor floral pastel berkualitas tinggi sebagai placeholder
 * ketika file gambar PNG belum tersedia di folder assets/.
 */
public final class PlaceholderRenderer {
    private PlaceholderRenderer() {
    }

    public static BufferedImage createFlowerPlaceholder(FlowerType type, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        enableQualityHints(g2);

        double cx = size / 2.0;
        double cy = size * 0.45;
        double r = size * 0.30;

        // Lingkaran latar pastel lembut
        g2.setPaint(new GradientPaint(
            0, (float) (cy - r * 1.15), brighten(type.getSoftTintColor(), 0.25f),
            0, (float) (cy + r * 1.15), type.getSoftTintColor()
        ));
        g2.fill(new Ellipse2D.Double(cx - r * 1.05, cy - r * 1.05, r * 2.1, r * 2.1));

        // Daun kecil di kiri bawah
        drawLeaves(g2, cx, cy + r * 0.65, r * 0.42);

        switch (type) {
            case CHERRY_BLOSSOM -> drawCherryBlossom(g2, cx, cy, r);
            case SUNFLOWER -> drawSunflower(g2, cx, cy, r);
            case LAVENDER -> drawLavender(g2, cx, cy, r);
            case DAISY -> drawDaisy(g2, cx, cy, r);
            case TULIP -> drawTulip(g2, cx, cy, r);
            case HYDRANGEA -> drawHydrangea(g2, cx, cy, r);
            case ROSE -> drawRose(g2, cx, cy, r);
            case LOTUS -> drawLotus(g2, cx, cy, r);
        }

        // Badge label kecil di bawah agar mudah dikenali sebagai placeholder
        int pillW = (int) (size * 0.80);
        int pillH = (int) (size * 0.17);
        int pillX = (size - pillW) / 2;
        int pillY = (int) (size * 0.80);
        g2.setColor(new Color(255, 252, 247, 225));
        g2.fill(new RoundRectangle2D.Double(pillX, pillY, pillW, pillH, pillH, pillH));
        g2.setColor(new Color(type.getAccentColor().getRed(), type.getAccentColor().getGreen(), type.getAccentColor().getBlue(), 140));
        g2.setStroke(new BasicStroke(Math.max(1f, size * 0.012f)));
        g2.draw(new RoundRectangle2D.Double(pillX, pillY, pillW, pillH, pillH, pillH));

        g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(9, (int) (size * 0.095))));
        g2.setColor(new Color(0x4A3F55));
        FontMetrics fm = g2.getFontMetrics();
        String label = shortLabel(type);
        int tx = pillX + (pillW - fm.stringWidth(label)) / 2;
        int ty = pillY + ((pillH - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(label, tx, ty);

        g2.dispose();
        return img;
    }

    private static String shortLabel(FlowerType type) {
        return switch (type) {
            case CHERRY_BLOSSOM -> "Sakura";
            case SUNFLOWER -> "Sunflower";
            case LAVENDER -> "Lavender";
            case DAISY -> "Daisy";
            case TULIP -> "Tulip";
            case HYDRANGEA -> "Hydrangea";
            case ROSE -> "Rose";
            case LOTUS -> "Lotus";
        };
    }

    private static void drawLeaves(Graphics2D g2, double cx, double cy, double scale) {
        g2.setColor(new Color(0x88B98F));
        AffineTransform old = g2.getTransform();

        g2.translate(cx - scale * 0.7, cy);
        g2.rotate(-0.45);
        g2.fill(new Ellipse2D.Double(-scale * 0.65, -scale * 0.25, scale * 1.3, scale * 0.5));
        g2.setTransform(old);

        g2.translate(cx + scale * 0.7, cy);
        g2.rotate(0.45);
        g2.fill(new Ellipse2D.Double(-scale * 0.65, -scale * 0.25, scale * 1.3, scale * 0.5));
        g2.setTransform(old);
    }

    private static void drawCherryBlossom(Graphics2D g2, double cx, double cy, double r) {
        Color petalOuter = new Color(0xF6B3C7);
        Color petalInner = new Color(0xFDE4EC);
        AffineTransform old = g2.getTransform();
        for (int i = 0; i < 5; i++) {
            g2.setTransform(old);
            g2.translate(cx, cy);
            g2.rotate(i * (2 * Math.PI / 5));
            g2.setPaint(new GradientPaint(0, 0, petalInner, 0, (float) (-r * 0.95), petalOuter));
            Path2D petal = new Path2D.Double();
            petal.moveTo(0, 0);
            petal.curveTo(-r * 0.42, -r * 0.35, -r * 0.36, -r * 0.88, -r * 0.08, -r * 0.92);
            petal.lineTo(0, -r * 0.78);
            petal.lineTo(r * 0.08, -r * 0.92);
            petal.curveTo(r * 0.36, -r * 0.88, r * 0.42, -r * 0.35, 0, 0);
            petal.closePath();
            g2.fill(petal);
            g2.setColor(new Color(0xDE82A0));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(petal);
        }
        g2.setTransform(old);
        g2.setColor(new Color(0xF4C86A));
        g2.fill(new Ellipse2D.Double(cx - r * 0.19, cy - r * 0.19, r * 0.38, r * 0.38));
    }

    private static void drawSunflower(Graphics2D g2, double cx, double cy, double r) {
        AffineTransform old = g2.getTransform();
        for (int i = 0; i < 12; i++) {
            g2.setTransform(old);
            g2.translate(cx, cy);
            g2.rotate(i * (2 * Math.PI / 12));
            g2.setColor(i % 2 == 0 ? new Color(0xF7CA52) : new Color(0xF0B538));
            g2.fill(new Ellipse2D.Double(-r * 0.17, -r * 0.98, r * 0.34, r * 0.65));
        }
        g2.setTransform(old);
        g2.setColor(new Color(0x7E5238));
        g2.fill(new Ellipse2D.Double(cx - r * 0.40, cy - r * 0.40, r * 0.80, r * 0.80));
        g2.setColor(new Color(0xA67252));
        g2.fill(new Ellipse2D.Double(cx - r * 0.18, cy - r * 0.18, r * 0.20, r * 0.20));
    }

    private static void drawLavender(Graphics2D g2, double cx, double cy, double r) {
        g2.setColor(new Color(0x7DA77E));
        g2.setStroke(new BasicStroke((float) (r * 0.10), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine((int) cx, (int) (cy + r * 0.85), (int) cx, (int) (cy - r * 0.65));

        for (int i = 0; i < 4; i++) {
            double y = cy + r * 0.35 - i * r * 0.32;
            double spread = r * (0.28 - i * 0.03);
            g2.setColor(i % 2 == 0 ? new Color(0xA78CE0) : new Color(0xBFA9EC));
            g2.fill(new Ellipse2D.Double(cx - spread - r * 0.13, y - r * 0.12, r * 0.30, r * 0.24));
            g2.fill(new Ellipse2D.Double(cx + spread - r * 0.17, y - r * 0.12, r * 0.30, r * 0.24));
        }
        g2.setColor(new Color(0x9577D6));
        g2.fill(new Ellipse2D.Double(cx - r * 0.16, cy - r * 0.92, r * 0.32, r * 0.32));
    }

    private static void drawDaisy(Graphics2D g2, double cx, double cy, double r) {
        AffineTransform old = g2.getTransform();
        for (int i = 0; i < 10; i++) {
            g2.setTransform(old);
            g2.translate(cx, cy);
            g2.rotate(i * (2 * Math.PI / 10));
            g2.setColor(new Color(0xFFFDF8));
            g2.fill(new Ellipse2D.Double(-r * 0.18, -r * 0.94, r * 0.36, r * 0.62));
            g2.setColor(new Color(0xCFDCD0));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new Ellipse2D.Double(-r * 0.18, -r * 0.94, r * 0.36, r * 0.62));
        }
        g2.setTransform(old);
        g2.setColor(new Color(0xF6C75A));
        g2.fill(new Ellipse2D.Double(cx - r * 0.32, cy - r * 0.32, r * 0.64, r * 0.64));
    }

    private static void drawTulip(Graphics2D g2, double cx, double cy, double r) {
        g2.setColor(new Color(0x7DA77E));
        g2.setStroke(new BasicStroke((float) (r * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine((int) cx, (int) (cy + r * 0.85), (int) cx, (int) (cy + r * 0.1));

        g2.setColor(new Color(0xE87A90));
        g2.fill(new Ellipse2D.Double(cx - r * 0.48, cy - r * 0.62, r * 0.56, r * 0.92));
        g2.fill(new Ellipse2D.Double(cx - r * 0.08, cy - r * 0.62, r * 0.56, r * 0.92));
        g2.setColor(new Color(0xF59CAC));
        g2.fill(new Ellipse2D.Double(cx - r * 0.28, cy - r * 0.78, r * 0.56, r * 1.02));
    }

    private static void drawHydrangea(Graphics2D g2, double cx, double cy, double r) {
        double[][] offsets = {
            {-0.36, -0.24}, {0.36, -0.24}, {0.0, -0.45},
            {-0.34, 0.24}, {0.34, 0.24}, {0.0, 0.02}
        };
        Color[] blues = {
            new Color(0x9AC3E6), new Color(0xB4D4EE), new Color(0x88B6DE),
            new Color(0xA4CBEB), new Color(0x90BDE3), new Color(0xBFE0F5)
        };
        for (int i = 0; i < offsets.length; i++) {
            double bx = cx + offsets[i][0] * r;
            double by = cy + offsets[i][1] * r;
            g2.setColor(blues[i]);
            g2.fill(new Ellipse2D.Double(bx - r * 0.30, by - r * 0.30, r * 0.60, r * 0.60));
            g2.setColor(new Color(0xFFF6D6));
            g2.fill(new Ellipse2D.Double(bx - r * 0.08, by - r * 0.08, r * 0.16, r * 0.16));
        }
    }

    private static void drawRose(Graphics2D g2, double cx, double cy, double r) {
        g2.setColor(new Color(0xDC6B82));
        g2.fill(new Ellipse2D.Double(cx - r * 0.68, cy - r * 0.62, r * 1.36, r * 1.24));
        g2.setColor(new Color(0xEE8CA0));
        g2.fill(new Ellipse2D.Double(cx - r * 0.50, cy - r * 0.50, r * 1.00, r * 0.98));
        g2.setColor(new Color(0xF8B4C2));
        g2.fill(new Ellipse2D.Double(cx - r * 0.30, cy - r * 0.32, r * 0.60, r * 0.60));
        g2.setColor(new Color(0xC64D67));
        g2.setStroke(new BasicStroke(Math.max(1.5f, (float) (r * 0.07)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc((int) (cx - r * 0.26), (int) (cy - r * 0.26), (int) (r * 0.52), (int) (r * 0.52), 20, 260);
    }

    private static void drawLotus(Graphics2D g2, double cx, double cy, double r) {
        AffineTransform old = g2.getTransform();
        double[] angles = {-0.75, -0.38, 0.38, 0.75, 0.0};
        for (int i = 0; i < angles.length; i++) {
            g2.setTransform(old);
            g2.translate(cx, cy + r * 0.35);
            g2.rotate(angles[i]);
            g2.setColor(i == 4 ? new Color(0xF6C7E0) : new Color(0xE29AC2));
            g2.fill(new Ellipse2D.Double(-r * 0.24, -r * 1.12, r * 0.48, r * 1.08));
        }
        g2.setTransform(old);
        g2.setColor(new Color(0xF5D276));
        g2.fill(new Ellipse2D.Double(cx - r * 0.20, cy + r * 0.10, r * 0.40, r * 0.22));
    }

    private static Color brighten(Color c, float factor) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * factor));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * factor));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * factor));
        return new Color(r, g, b, c.getAlpha());
    }

    private static void enableQualityHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
}
