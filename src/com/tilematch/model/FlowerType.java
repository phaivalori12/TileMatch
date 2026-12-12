package com.tilematch.model;

import java.awt.Color;

/**
 * Daftar jenis simbol bunga beserta nama file aset PNG dan warna pastel identitasnya.
 */
public enum FlowerType {
    CHERRY_BLOSSOM(
        "Cherry Blossom",
        "tile_cherry_blossom.png",
        new Color(0xE88BA7),
        new Color(0xF7DDE5)
    ),
    SUNFLOWER(
        "Sunflower",
        "tile_sunflower.png",
        new Color(0xE0A83C),
        new Color(0xF8EBCB)
    ),
    LAVENDER(
        "Lavender",
        "tile_lavender.png",
        new Color(0x9E84D6),
        new Color(0xE7DDF5)
    ),
    DAISY(
        "Daisy",
        "tile_daisy.png",
        new Color(0x6FA87C),
        new Color(0xDCEBDD)
    ),
    TULIP(
        "Tulip",
        "tile_tulip.png",
        new Color(0xDF7587),
        new Color(0xFCE4E8)
    ),
    HYDRANGEA(
        "Hydrangea",
        "tile_hydrangea.png",
        new Color(0x6F9EC7),
        new Color(0xC9DDEB)
    ),
    ROSE(
        "Rose",
        "tile_rose.png",
        new Color(0xD4687B),
        new Color(0xF6D9E0)
    ),
    LOTUS(
        "Lotus",
        "tile_lotus.png",
        new Color(0xC77DB4),
        new Color(0xF3E0EE)
    );

    private final String displayName;
    private final String assetFileName;
    private final Color accentColor;
    private final Color softTintColor;

    FlowerType(String displayName, String assetFileName, Color accentColor, Color softTintColor) {
        this.displayName = displayName;
        this.assetFileName = assetFileName;
        this.accentColor = accentColor;
        this.softTintColor = softTintColor;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getAssetFileName() {
        return assetFileName;
    }

    public Color getAccentColor() {
        return accentColor;
    }

    public Color getSoftTintColor() {
        return softTintColor;
    }
}
