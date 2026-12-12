package com.tilematch.ui;

import com.tilematch.assets.AssetManager;
import com.tilematch.model.AbstractTile;
import com.tilematch.model.FlowerTile;
import com.tilematch.model.GameEngine;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Cursor;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Panel papan permainan soft 2.5D dengan rendering berlapis (painter's order),
 * efek kedalaman tile, status interaktif, dan partikel kelopak bunga saat cocok.
 */
public class BoardPanel extends JPanel {
    private static final double TILE_ASPECT_RATIO = 1.15;

    private final GameEngine engine;
    private final AssetManager assetManager;
    private final List<PetalParticle> particles = new ArrayList<>();
    private final Random random = new Random();
    private final Timer animTimer;

    private AbstractTile hoveredTile;
    private AbstractTile mismatchFirst;
    private AbstractTile mismatchSecond;
    private int mismatchTicks;
    private double hintPulsePhase;

    public BoardPanel(GameEngine engine, AssetManager assetManager) {
        this.engine = engine;
        this.assetManager = assetManager;
        setOpaque(false);

        animTimer = new Timer(16, e -> stepAnimations());

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHover(e.getPoint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredTile != null) {
                    hoveredTile = null;
                    setCursor(Cursor.getDefaultCursor());
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                AbstractTile clicked = findTopTileAt(e.getPoint());
                if (clicked != null) {
                    engine.selectTile(clicked);
                }
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    public void triggerMatchFeedback(AbstractTile first, AbstractTile second, boolean matched) {
        if (matched) {
            BoardMetrics m = computeMetrics();
            if (m != null) {
                Rectangle r1 = m.tileFaceRect(first);
                Rectangle r2 = m.tileFaceRect(second);
                spawnPetals(r1.getCenterX(), r1.getCenterY(), first.getSoftTintColor(), first.getAccentColor());
                spawnPetals(r2.getCenterX(), r2.getCenterY(), second.getSoftTintColor(), second.getAccentColor());
            }
        } else {
            mismatchFirst = first;
            mismatchSecond = second;
            mismatchTicks = 18;
        }
        ensureAnimTimerRunning();
    }

    public void notifyHintActivated() {
        ensureAnimTimerRunning();
    }

    private void spawnPetals(double cx, double cy, Color tint, Color accent) {
        for (int i = 0; i < 12; i++) {
            double angle = (Math.PI * 2 * i) / 12.0 + random.nextDouble() * 0.4;
            double speed = 1.6 + random.nextDouble() * 2.8;
            Color c = (i % 2 == 0) ? tint : accent;
            particles.add(new PetalParticle(
                cx,
                cy,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed - 0.8,
                6 + random.nextDouble() * 6,
                random.nextDouble() * Math.PI,
                c
            ));
        }
    }

    private void ensureAnimTimerRunning() {
        if (!animTimer.isRunning()) {
            animTimer.start();
        }
    }

    private void stepAnimations() {
        boolean needsMoreFrames = false;

        if (!particles.isEmpty()) {
            Iterator<PetalParticle> it = particles.iterator();
            while (it.hasNext()) {
                PetalParticle p = it.next();
                p.x += p.vx;
                p.y += p.vy;
                p.vy += 0.08;
                p.vx *= 0.98;
                p.rotation += 0.08;
                p.life -= 0.032f;
                if (p.life <= 0f) {
                    it.remove();
                }
            }
            needsMoreFrames = !particles.isEmpty();
        }

        if (mismatchTicks > 0) {
            mismatchTicks--;
            if (mismatchTicks == 0) {
                mismatchFirst = null;
                mismatchSecond = null;
            } else {
                needsMoreFrames = true;
            }
        }

        boolean anyHinted = false;
        for (AbstractTile tile : engine.getTilesInRenderOrder()) {
            if (!tile.isMatched() && tile.isHinted()) {
                anyHinted = true;
                break;
            }
        }
        if (anyHinted) {
            hintPulsePhase += 0.14;
            needsMoreFrames = true;
        }

        repaint();
        if (!needsMoreFrames) {
            animTimer.stop();
        }
    }

    private void updateHover(Point point) {
        AbstractTile top = findTopTileAt(point);
        AbstractTile nextHover = (top != null && engine.isTileFree(top)) ? top : null;
        if (nextHover != hoveredTile) {
            hoveredTile = nextHover;
            setCursor(hoveredTile != null
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
            repaint();
        }
    }

    private AbstractTile findTopTileAt(Point point) {
        BoardMetrics metrics = computeMetrics();
        if (metrics == null) {
            return null;
        }
        List<AbstractTile> ordered = engine.getTilesInRenderOrder();
        for (int i = ordered.size() - 1; i >= 0; i--) {
            AbstractTile tile = ordered.get(i);
            if (tile.isMatched()) {
                continue;
            }
            Rectangle face = metrics.tileFaceRect(tile);
            if (face.contains(point)) {
                return tile;
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        ThemePalette.enableQuality(g2);

        List<AbstractTile> ordered = engine.getTilesInRenderOrder();
        BoardMetrics m = computeMetrics();
        if (m == null) {
            g2.dispose();
            return;
        }

        // Alas taman lembut di bawah susunan tile agar kontras selalu terjaga
        int padX = Math.max(22, m.tileW / 2);
        int padY = Math.max(18, m.tileH / 3);
        int matX = Math.max(8, m.boardBounds.x - padX);
        int matY = Math.max(8, m.boardBounds.y - padY);
        int matW = Math.min(getWidth() - 16, m.boardBounds.width + padX * 2);
        int matH = Math.min(getHeight() - 16, m.boardBounds.height + padY * 2);

        g2.setColor(new Color(255, 252, 246, 175));
        g2.fill(new RoundRectangle2D.Double(matX, matY, matW, matH, 28, 28));
        g2.setColor(new Color(220, 208, 192, 180));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Double(matX, matY, matW, matH, 28, 28));

        for (AbstractTile tile : ordered) {
            if (!tile.isMatched()) {
                drawTile25D(g2, tile, m);
            }
        }

        drawParticles(g2);
        g2.dispose();
    }

    private void drawTile25D(Graphics2D g2, AbstractTile tile, BoardMetrics m) {
        boolean free = engine.isTileFree(tile);
        boolean selected = tile.isSelected();
        boolean hovered = (tile == hoveredTile && free);
        boolean hinted = tile.isHinted();
        boolean mismatch = (mismatchTicks > 0 && (tile == mismatchFirst || tile == mismatchSecond));

        int liftY = selected ? -5 : (hovered ? -2 : 0);
        int shakeX = mismatch ? (int) Math.round(Math.sin(mismatchTicks * 1.4) * 4) : 0;

        Rectangle face = m.tileFaceRect(tile);
        int fx = face.x + shakeX;
        int fy = face.y + liftY;
        int fw = face.width;
        int fh = face.height;
        int arc = Math.max(12, fw / 5);
        int bevelX = m.bevelX;
        int bevelY = m.bevelY;

        // 1. Bayangan jatuh lembut ke permukaan/layer bawah
        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, selected ? 0.28f : 0.18f));
        g2.setColor(new Color(0x4E3F52));
        g2.fill(new RoundRectangle2D.Double(
            fx + bevelX + 3,
            fy + bevelY + 4,
            fw,
            fh,
            arc,
            arc
        ));
        g2.setComposite(oldComp);

        // 2. Ketebalan 2.5D (sisi kanan & bawah)
        Path2D depthBlock = new Path2D.Double();
        depthBlock.moveTo(fx + arc * 0.4, fy + fh);
        depthBlock.lineTo(fx + bevelX + arc * 0.4, fy + fh + bevelY);
        depthBlock.lineTo(fx + fw + bevelX - arc * 0.35, fy + fh + bevelY);
        depthBlock.quadTo(fx + fw + bevelX, fy + fh + bevelY, fx + fw + bevelX, fy + fh + bevelY - arc * 0.35);
        depthBlock.lineTo(fx + fw + bevelX, fy + bevelY + arc * 0.4);
        depthBlock.lineTo(fx + fw, fy + arc * 0.3);
        depthBlock.closePath();

        g2.setPaint(new GradientPaint(
            fx, fy + fh, ThemePalette.TILE_SIDE_BOTTOM,
            fx + fw + bevelX, fy, ThemePalette.TILE_SIDE_RIGHT
        ));
        g2.fill(depthBlock);
        g2.setColor(new Color(0xBAAB96));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(depthBlock);

        // 3. Permukaan utama tile
        Color topFace = free ? ThemePalette.TILE_FACE_TOP : ThemePalette.TILE_LOCKED_TOP;
        Color botFace = free ? ThemePalette.TILE_FACE_BOTTOM : ThemePalette.TILE_LOCKED_BOTTOM;
        g2.setPaint(new GradientPaint(fx, fy, topFace, fx, fy + fh, botFace));
        RoundRectangle2D faceShape = new RoundRectangle2D.Double(fx, fy, fw, fh, arc, arc);
        g2.fill(faceShape);

        // Aksen warna pastel lembut di tepi dalam atas
        g2.setColor(new Color(
            tile.getSoftTintColor().getRed(),
            tile.getSoftTintColor().getGreen(),
            tile.getSoftTintColor().getBlue(),
            free ? 130 : 60
        ));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Double(fx + 3, fy + 3, fw - 6, fh - 6, Math.max(8, arc - 3), Math.max(8, arc - 3)));

        // 4. Ilustrasi bunga (PNG eksternal jika ada, atau placeholder otomatis)
        if (tile instanceof FlowerTile ft) {
            BufferedImage img = assetManager.getTileImage(ft.getFlowerType());
            if (img != null) {
                int pad = Math.max(6, (int) (fw * 0.12));
                int imgW = fw - pad * 2;
                int imgH = fh - pad * 2;
                int drawSize = Math.min(imgW, imgH);
                int ix = fx + (fw - drawSize) / 2;
                int iy = fy + (fh - drawSize) / 2;

                if (!free) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.52f));
                }
                g2.drawImage(img, ix, iy, drawSize, drawSize, null);
                g2.setComposite(oldComp);
            }
        }

        // 5. Border & highlight status
        if (mismatch) {
            g2.setColor(new Color(0xDC5E74));
            g2.setStroke(new BasicStroke(3f));
            g2.draw(faceShape);
        } else if (selected) {
            g2.setColor(ThemePalette.ACCENT_ROSE);
            g2.setStroke(new BasicStroke(3.2f));
            g2.draw(faceShape);
        } else if (hinted) {
            float alpha = (float) (0.55 + 0.45 * Math.sin(hintPulsePhase));
            g2.setColor(new Color(223, 170, 67, Math.min(255, Math.max(80, (int) (alpha * 255)))));
            g2.setStroke(new BasicStroke(3.2f));
            g2.draw(faceShape);
        } else if (hovered) {
            g2.setColor(ThemePalette.ACCENT_SAGE);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(faceShape);
        } else {
            g2.setColor(free ? ThemePalette.TILE_BORDER : new Color(0xCFC3B4));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(faceShape);
        }
    }

    private void drawParticles(Graphics2D g2) {
        if (particles.isEmpty()) {
            return;
        }
        Composite old = g2.getComposite();
        for (PetalParticle p : particles) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, p.life))));
            Graphics2D pg = (Graphics2D) g2.create();
            pg.translate(p.x, p.y);
            pg.rotate(p.rotation);
            pg.setColor(p.color);
            pg.fill(new Ellipse2D.Double(-p.size / 2, -p.size / 3, p.size, p.size * 0.66));
            pg.dispose();
        }
        g2.setComposite(old);
    }

    private BoardMetrics computeMetrics() {
        List<AbstractTile> all = engine.getTilesInRenderOrder();
        if (all.isEmpty()) {
            return null;
        }

        int minRow = Integer.MAX_VALUE;
        int maxRow = Integer.MIN_VALUE;
        int minCol = Integer.MAX_VALUE;
        int maxCol = Integer.MIN_VALUE;
        int maxLayer = 0;

        for (AbstractTile t : all) {
            minRow = Math.min(minRow, t.getRow());
            maxRow = Math.max(maxRow, t.getRow());
            minCol = Math.min(minCol, t.getCol());
            maxCol = Math.max(maxCol, t.getCol());
            maxLayer = Math.max(maxLayer, t.getLayer());
        }

        double gridColsInTiles = ((maxCol - minCol) + 2) / 2.0;
        double gridRowsInTiles = ((maxRow - minRow) + 2) / 2.0;

        int availW = Math.max(240, getWidth() - 90);
        int availH = Math.max(200, getHeight() - 70);

        double maxTileWByWidth = availW / (gridColsInTiles + 0.35 + maxLayer * 0.09);
        double maxTileWByHeight = availH / ((gridRowsInTiles + 0.35 + maxLayer * 0.09) * TILE_ASPECT_RATIO);
        int tileW = (int) Math.max(40, Math.min(76, Math.min(maxTileWByWidth, maxTileWByHeight)));
        int tileH = (int) Math.round(tileW * TILE_ASPECT_RATIO);

        int bevelX = Math.max(5, (int) Math.round(tileW * 0.10));
        int bevelY = Math.max(6, (int) Math.round(tileH * 0.10));
        int layerShiftX = Math.max(4, (int) Math.round(tileW * 0.09));
        int layerShiftY = Math.max(5, (int) Math.round(tileH * 0.09));

        int totalW = (int) Math.round(gridColsInTiles * tileW + bevelX + maxLayer * layerShiftX);
        int totalH = (int) Math.round(gridRowsInTiles * tileH + bevelY + maxLayer * layerShiftY);

        int originX = (getWidth() - totalW) / 2 + maxLayer * layerShiftX;
        int originY = (getHeight() - totalH) / 2 + maxLayer * layerShiftY;

        Rectangle bounds = new Rectangle(
            originX - maxLayer * layerShiftX,
            originY - maxLayer * layerShiftY,
            totalW,
            totalH
        );

        return new BoardMetrics(minRow, minCol, tileW, tileH, bevelX, bevelY, layerShiftX, layerShiftY, originX, originY, bounds);
    }

    private record BoardMetrics(
        int minRow,
        int minCol,
        int tileW,
        int tileH,
        int bevelX,
        int bevelY,
        int layerShiftX,
        int layerShiftY,
        int originX,
        int originY,
        Rectangle boardBounds
    ) {
        Rectangle tileFaceRect(AbstractTile tile) {
            int x = (int) Math.round(originX + ((tile.getCol() - minCol) * tileW) / 2.0 - tile.getLayer() * layerShiftX);
            int y = (int) Math.round(originY + ((tile.getRow() - minRow) * tileH) / 2.0 - tile.getLayer() * layerShiftY);
            return new Rectangle(x, y, tileW, tileH);
        }
    }

    private static final class PetalParticle {
        double x;
        double y;
        double vx;
        double vy;
        double size;
        double rotation;
        Color color;
        float life = 1.0f;

        PetalParticle(double x, double y, double vx, double vy, double size, double rotation, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.size = size;
            this.rotation = rotation;
            this.color = color;
        }
    }
}
