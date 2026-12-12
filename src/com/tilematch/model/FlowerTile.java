package com.tilematch.model;

import java.awt.Color;

/**
 * Representasi konkret tile bunga pada permainan Tile Match.
 */
public class FlowerTile extends AbstractTile {
    private FlowerType flowerType;

    public FlowerTile(int id, int row, int col, int layer, FlowerType flowerType) {
        super(id, row, col, layer);
        this.flowerType = flowerType;
    }

    public FlowerType getFlowerType() {
        return flowerType;
    }

    public void setFlowerType(FlowerType flowerType) {
        this.flowerType = flowerType;
    }

    @Override
    public String getMatchKey() {
        return flowerType.name();
    }

    @Override
    public boolean matches(Matchable other) {
        if (other == null || other == this) {
            return false;
        }
        return getMatchKey().equals(other.getMatchKey());
    }

    @Override
    public String getDisplayName() {
        return flowerType.getDisplayName();
    }

    @Override
    public String getAssetFileName() {
        return flowerType.getAssetFileName();
    }

    @Override
    public Color getAccentColor() {
        return flowerType.getAccentColor();
    }

    @Override
    public Color getSoftTintColor() {
        return flowerType.getSoftTintColor();
    }
}
