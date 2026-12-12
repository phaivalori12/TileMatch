package com.tilematch.model;

import java.awt.Color;

/**
 * Kelas abstrak dasar untuk semua komponen tile pada papan permainan.
 * Menerapkan enkapsulasi posisi 2.5D (row, col, layer) dan status interaksi tile.
 */
public abstract class AbstractTile implements Matchable {
    private final int id;
    private final int row;
    private final int col;
    private final int layer;
    private boolean selected;
    private boolean matched;
    private boolean hinted;

    protected AbstractTile(int id, int row, int col, int layer) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.layer = layer;
    }

    public int getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getLayer() {
        return layer;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(boolean matched) {
        this.matched = matched;
        if (matched) {
            this.selected = false;
            this.hinted = false;
        }
    }

    public boolean isHinted() {
        return hinted;
    }

    public void setHinted(boolean hinted) {
        this.hinted = hinted;
    }

    /**
     * Memeriksa apakah dua tile berada dalam jangkauan tumpang tindih 2x2 half-unit.
     */
    public boolean overlapsFootprint(AbstractTile other) {
        return Math.abs(this.row - other.row) < 2 && Math.abs(this.col - other.col) < 2;
    }

    public abstract String getDisplayName();

    public abstract String getAssetFileName();

    public abstract Color getAccentColor();

    public abstract Color getSoftTintColor();
}
