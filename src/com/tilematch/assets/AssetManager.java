package com.tilematch.assets;

import com.tilematch.model.FlowerType;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mengelola pemuatan aset gambar dari folder assets/ dengan fallback otomatis ke placeholder.
 * Memprioritaskan file eksternal di folder assets/ agar pengguna dapat mengganti gambar kapan saja
 * tanpa perlu melakukan kompilasi ulang.
 */
public class AssetManager {
    private static final int PLACEHOLDER_SIZE = 160;
    private static final AssetManager INSTANCE = new AssetManager();

    private final Map<FlowerType, BufferedImage> tileImages = new EnumMap<>(FlowerType.class);
    private final Map<FlowerType, Boolean> tileFromFile = new EnumMap<>(FlowerType.class);
    private BufferedImage menuBackground;
    private BufferedImage boardBackground;
    private boolean menuBgFromFile;
    private boolean boardBgFromFile;

    private AssetManager() {
        reloadAllAssets();
    }

    public static AssetManager getInstance() {
        return INSTANCE;
    }

    public synchronized void reloadAllAssets() {
        tileImages.clear();
        tileFromFile.clear();

        for (FlowerType type : FlowerType.values()) {
            BufferedImage loaded = loadImage("tiles/" + type.getAssetFileName());
            if (loaded != null) {
                tileImages.put(type, loaded);
                tileFromFile.put(type, true);
            } else {
                tileImages.put(type, PlaceholderRenderer.createFlowerPlaceholder(type, PLACEHOLDER_SIZE));
                tileFromFile.put(type, false);
            }
        }

        menuBackground = loadImage("backgrounds/bg_menu.png");
        menuBgFromFile = (menuBackground != null);

        boardBackground = loadImage("backgrounds/bg_board.png");
        boardBgFromFile = (boardBackground != null);
    }

    public synchronized BufferedImage getTileImage(FlowerType type) {
        return tileImages.get(type);
    }

    public synchronized boolean isTileLoadedFromFile(FlowerType type) {
        return Boolean.TRUE.equals(tileFromFile.get(type));
    }

    public synchronized BufferedImage getMenuBackground() {
        return menuBackground;
    }

    public synchronized BufferedImage getBoardBackground() {
        return boardBackground;
    }

    public synchronized boolean isMenuBgFromFile() {
        return menuBgFromFile;
    }

    public synchronized boolean isBoardBgFromFile() {
        return boardBgFromFile;
    }

    public synchronized Map<String, Boolean> getAssetStatusReport() {
        Map<String, Boolean> report = new LinkedHashMap<>();
        for (FlowerType type : FlowerType.values()) {
            report.put("assets/tiles/" + type.getAssetFileName(), isTileLoadedFromFile(type));
        }
        report.put("assets/backgrounds/bg_menu.png", menuBgFromFile);
        report.put("assets/backgrounds/bg_board.png", boardBgFromFile);
        return report;
    }

    public static Path resolveAssetsRoot() {
        Path direct = Paths.get("assets");
        if (Files.isDirectory(direct)) {
            return direct.toAbsolutePath().normalize();
        }
        Path nested = Paths.get("TileMatch", "assets");
        if (Files.isDirectory(nested)) {
            return nested.toAbsolutePath().normalize();
        }
        return direct.toAbsolutePath().normalize();
    }

    private BufferedImage loadImage(String relativePath) {
        Path[] candidates = new Path[]{
            Paths.get("assets", relativePath),
            Paths.get("TileMatch", "assets", relativePath)
        };

        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                try {
                    BufferedImage img = ImageIO.read(candidate.toFile());
                    if (img != null) {
                        return img;
                    }
                } catch (IOException ignored) {
                }
            }
        }

        try (InputStream is = AssetManager.class.getResourceAsStream("/assets/" + relativePath)) {
            if (is != null) {
                return ImageIO.read(is);
            }
        } catch (IOException ignored) {
        }

        return null;
    }
}
